package com.example.myapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp.databinding.ActivityReportListBinding
import com.google.firebase.database.*

class ReportListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReportListBinding
    private lateinit var adapter: ReportAdapter
    private val reportList = mutableListOf<Report>()
    private val reportKeys = mutableListOf<String>()

    // URL dyal Firebase Europe li 3ndek
    private val DATABASE_URL = "https://cityfixv2-4ab26-default-rtdb.europe-west1.firebasedatabase.app"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categoryName = intent.getStringExtra("CAT_NAME") ?: "Autres"
        supportActionBar?.title = "Signalements: $categoryName"

        binding.rvReports.layoutManager = LinearLayoutManager(this)

        // Hna fin k-i-t7el mouchkil 'isAdmin': n-3tiwh 'true'
        adapter = ReportAdapter(reportList, reportKeys, true)
        binding.rvReports.adapter = adapter

        loadReportsFromFirebase(categoryName)
    }

    private fun loadReportsFromFirebase(category: String) {
        val db = FirebaseDatabase.getInstance(DATABASE_URL).getReference("Reports")
        val query = db.orderByChild("category").equalTo(category)

        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                reportList.clear()
                reportKeys.clear()
                for (data in snapshot.children) {
                    val report = data.getValue(Report::class.java)
                    if (report != null) {
                        reportList.add(report)
                        reportKeys.add(data.key!!)
                    }
                }
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ReportListActivity, "Erreur Database", Toast.LENGTH_SHORT).show()
            }
        })
    }
}