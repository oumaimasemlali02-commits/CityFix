package com.example.myapp

import android.Manifest
import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.myapp.databinding.ActivityMainBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var selectedCategory: String = ""
    private var imageBase64: String = ""
    private var userLocation: String = "Location non définie"
    private var notifCount = 0

    private val DATABASE_URL = "https://cityfixv2-4ab26-default-rtdb.europe-west1.firebasedatabase.app"

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.CAMERA] == true &&
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            getLocationAndOpen()
        } else {
            Toast.makeText(this, "Permissions refusées!", Toast.LENGTH_SHORT).show()
        }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as Bitmap
            binding.ivSelectedImage.setImageBitmap(imageBitmap)
            val outputStream = ByteArrayOutputStream()
            imageBitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            imageBase64 = Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        listenForStatusChanges()

        val sharedPref = getSharedPreferences("CityFixPrefs", Context.MODE_PRIVATE)
        binding.etRayon.setText(sharedPref.getInt("rayon_alerte", 0).toString())

        binding.btnSaveRayon.setOnClickListener {
            val valStr = binding.etRayon.text.toString()
            if (valStr.isNotEmpty()) {
                sharedPref.edit().putInt("rayon_alerte", valStr.toInt()).apply()
                Toast.makeText(this, "Rayon sauvegardé", Toast.LENGTH_SHORT).show()
            }
        }

        binding.cardRoutes.setOnClickListener { handleCategory("Routes") }
        binding.cardEclairage.setOnClickListener { handleCategory("Éclairage") }
        binding.cardProprete.setOnClickListener { handleCategory("Propreté") }
        binding.cardAutres.setOnClickListener { handleCategory("Autres") }

        binding.btnSubmit.setOnClickListener {
            val description = binding.etDescription.text.toString()
            if (selectedCategory.isEmpty() || imageBase64.isEmpty()) {
                Toast.makeText(this, "Sowwer l-mouchkil u khtar catégorie!", Toast.LENGTH_SHORT).show()
            } else {
                sendReport(selectedCategory, description, imageBase64, userLocation)
            }
        }

        binding.btnMyReports.setOnClickListener {
            startActivity(Intent(this, UserReportListActivity::class.java))
        }

        binding.notifIcon.setOnClickListener {
            showNotificationHistory()
        }

        // --- ISLA7 L-BOTTOM NAVIGATION (PROFIL) ---
        binding.btnNavProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val intent = Intent(this@MainActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            }
        })
    }

    private fun listenForStatusChanges() {
        val database = FirebaseDatabase.getInstance(DATABASE_URL)
        val reportsRef = database.getReference("Reports")
        reportsRef.addChildEventListener(object : ChildEventListener {
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                val status = snapshot.child("status").getValue(String::class.java)
                val category = snapshot.child("category").getValue(String::class.java) ?: "Signalement"
                val dateReport = snapshot.child("date").getValue(String::class.java) ?: ""
                if (status != null && status.trim().equals("Réparé", ignoreCase = true)) {
                    notifCount++
                    updateUIWithBadge()
                    val msg = "Le problème de $category ($dateReport) a été réparé."
                    showNotification("CityFix Update", msg)
                    saveNotificationToHistory(msg)
                }
            }
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun updateUIWithBadge() {
        runOnUiThread {
            if (notifCount > 0) {
                binding.tvNotifBadge.text = notifCount.toString()
                binding.tvNotifBadge.visibility = View.VISIBLE
                binding.tvNotifBadge.bringToFront()
            } else {
                binding.tvNotifBadge.visibility = View.GONE
            }
        }
    }

    private fun saveNotificationToHistory(message: String) {
        val sharedPref = getSharedPreferences("CityFixNotifs", Context.MODE_PRIVATE)
        val current = sharedPref.getString("history", "") ?: ""
        sharedPref.edit().putString("history", "$message\n---\n$current").apply()
    }

    private fun showNotificationHistory() {
        val sharedPref = getSharedPreferences("CityFixNotifs", Context.MODE_PRIVATE)
        val history = sharedPref.getString("history", "Aucune nouvelle notification.")
        AlertDialog.Builder(this)
            .setTitle("Historique des réparations")
            .setMessage(history)
            .setPositiveButton("OK", null)
            .setNeutralButton("Vider") { _, _ ->
                sharedPref.edit().remove("history").apply()
                notifCount = 0
                updateUIWithBadge()
                Toast.makeText(this, "Historique vidé", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showNotification(title: String, message: String) {
        val channelId = "cityfix_notifs"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Alertes", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    private fun handleCategory(category: String) {
        selectedCategory = category
        if (hasPermissions()) {
            getLocationAndOpen()
        } else {
            requestPermissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION))
        }
    }

    private fun hasPermissions() = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun getLocationAndOpen() {
        try {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            cameraLauncher.launch(intent)
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) userLocation = "${location.latitude},${location.longitude}"
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun sendReport(cat: String, desc: String, img: String, loc: String) {
        val dateNow = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        lifecycleScope.launch(Dispatchers.IO) {
            val entity = ReportEntity(category = cat, description = desc, imageData = img, location = loc, date = dateNow)
            AppDatabase.getInstance(this@MainActivity).reportDao().insertReport(entity)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, "Signalement envoyé!", Toast.LENGTH_SHORT).show()
                binding.ivSelectedImage.setImageResource(android.R.drawable.ic_menu_camera)
                binding.etDescription.text.clear()
                imageBase64 = ""
                selectedCategory = ""
            }
        }
        val database = FirebaseDatabase.getInstance(DATABASE_URL).getReference("Reports")
        database.push().setValue(mapOf(
            "category" to cat, "description" to desc, "imageData" to img,
            "location" to loc, "status" to "En attente", "date" to dateNow
        ))
    }
}