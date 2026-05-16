package com.example.myapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp.databinding.ActivityUserReportListBinding
import com.google.firebase.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class UserReportListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserReportListBinding
    private lateinit var adapter: ReportAdapter
    private val reportList = mutableListOf<Report>()
    private val reportKeys = mutableListOf<String>()

    private val DATABASE_URL = "https://cityfixv2-4ab26-default-rtdb.europe-west1.firebasedatabase.app"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserReportListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Mes Signalements"

        // Setup RecyclerView
        binding.rvUserReports.layoutManager = LinearLayoutManager(this)
        // isAdmin = false hit hada user
        adapter = ReportAdapter(reportList, reportKeys, false)
        binding.rvUserReports.adapter = adapter

        // 1. Jbed l-data li m-sejjla localement (Room)
        loadFromRoom()

        // 2. Jbed l-data mn Firebase u dima bqa m-connecté (Real-time Sync)
        loadFromFirebase()
    }

    private fun loadFromRoom() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getInstance(applicationContext)
                val localData = db.reportDao().getAllReports()

                // Iṣlaḥ dyal l-erṛeur "it": Darori n-esta3mlu map { ... } s-7i7a
                val converted = localData.map { item ->
                    Report(
                        category = item.category,
                        description = item.description,
                        location = item.location,
                        imageData = item.imageData,
                        date = item.date,
                        status = item.status ?: "En attente"
                    )
                }

                withContext(Dispatchers.Main) {
                    reportList.clear()
                    reportKeys.clear()
                    reportList.addAll(converted)
                    // Zid empty keys ghir bash l-adapter ma-i-t-bloquach
                    converted.forEach { _ -> reportKeys.add("") }
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@UserReportListActivity, "Error Room: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadFromFirebase() {
        val db = FirebaseDatabase.getInstance(DATABASE_URL).getReference("Reports")

        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    // Map bash n-jma3ou Room u Firebase bla duplicates
                    val allReportsMap = mutableMapOf<String, Report>()

                    // 1. N-7tou data dyal Room
                    reportList.forEach {
                        val key = it.date ?: UUID.randomUUID().toString()
                        allReportsMap[key] = it
                    }

                    // 2. N-zidu data dyal Firebase (Firebase k-i-ghleb f status)
                    for (data in snapshot.children) {
                        val report = data.getValue(Report::class.java)
                        if (report != null) {
                            allReportsMap[report.date ?: data.key!!] = report
                            // Sync l-status jdid (Réparé) m3a Room
                            updateRoomCache(report)
                        }
                    }

                    // 3. Clear u rjje3 kolchi m-staf (Newest First)
                    reportList.clear()
                    reportKeys.clear()

                    val sortedList = allReportsMap.values.sortedByDescending { it.date }
                    reportList.addAll(sortedList)
                    sortedList.forEach { _ -> reportKeys.add("") }

                    adapter.notifyDataSetChanged()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@UserReportListActivity, "Firebase Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateRoomCache(report: Report) {
        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getInstance(applicationContext)
            // Had l-query khass t-koun m-definiya f ReportDao
            db.reportDao().updateStatusByDate(report.date ?: "", report.status ?: "En attente")
        }
    }
}