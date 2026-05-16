package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Khbi l-Action Bar bach i-ban l-Profil pro
        supportActionBar?.hide()

        // 1. Logic dyal User Dynamique men Firebase
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val email = user.email

            // Hna k-n-khdu l-li qbel @ u n-rdouh smiya (Ex: kawtar.semlali -> Kawtar Semlali)
            val nameFromEmail = email?.substringBefore("@")
                ?.replace(".", " ")
                ?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }

            binding.tvUserName.text = nameFromEmail ?: "Utilisateur"
            binding.tvUserCity.text = email ?: "Oued Zem, Maroc"
        } else {
            // Ila l-user ma-m-connectych (ghaliban t-tra mli k-n-bdaw n-testiw)
            binding.tvUserName.text = "Visiteur"
            binding.tvUserCity.text = "Oued Zem, Maroc"
        }

        // 2. Jbed l-iḥṣa'iyat men Room
        loadStatsFromRoom()

        // 3. Button Logout b animation u SignOut
        binding.btnLogout.setOnClickListener {
            // Sign out men Firebase bach mli i-d-khoul user akhor tla3 smitou
            FirebaseAuth.getInstance().signOut()

            val intent = Intent(this, LoginActivity::class.java)
            // Clear l-activities li fatu bash may-rqderch i-rje3 b l-Back
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)

            // Animation dyal rjou3
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
            finish()
        }
    }

    private fun loadStatsFromRoom() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getInstance(applicationContext)
                val allReports = db.reportDao().getAllReports()

                // Iḥṣa'iyat dyal l-user (Total u Réparé)
                val total = allReports.size
                val repared = allReports.count { it.status?.trim().equals("Réparé", ignoreCase = true) }

                withContext(Dispatchers.Main) {
                    binding.countTotal.text = total.toString()
                    binding.countRepare.text = repared.toString()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    // Ila kan chi mouchkil f Room (Integrity error)
                    binding.countTotal.text = "0"
                    binding.countRepare.text = "0"
                }
            }
        }
    }
}