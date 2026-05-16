package com.example.myapp

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

class ReportAdapter(
    private val list: List<Report>,
    private val keys: List<String>,
    private val isAdmin: Boolean
) : RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

    class ReportViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val ivReportImage: ImageView = v.findViewById(R.id.ivReportImage)
        val tvReportCategory: TextView = v.findViewById(R.id.tvReportCategory)
        val tvReportLocation: TextView = v.findViewById(R.id.tvReportLocation)
        val tvReportDate: TextView = v.findViewById(R.id.tvReportDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_report, parent, false)
        return ReportViewHolder(v)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = list[position]
        val key = keys[position]

        // 1. Affichage dyal Category u Date
        holder.tvReportCategory.text = report.category
        holder.tvReportDate.text = report.date

        // 2. Logic dyal l-alwan: Khdar l-Réparé u 7mer l-En attente
        if (report.status?.trim().equals("Réparé", ignoreCase = true)) {
            // Lon khdar professional
            holder.tvReportCategory.setTextColor(Color.parseColor("#4CAF50"))
            holder.tvReportCategory.text = "${report.category} - Réparé"
        } else {
            // Lon 7mer professional
            holder.tvReportCategory.setTextColor(Color.parseColor("#F44336"))
            holder.tvReportCategory.text = "${report.category} - En attente"
        }

        // 3. Decode dyal l-image mn Base64
        if (!report.imageData.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(report.imageData, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                holder.ivReportImage.setImageBitmap(bitmap)
            } catch (e: Exception) {
                holder.ivReportImage.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        }

        // 4. Click 3la l-Location bach i-fte7 l-Map
        holder.tvReportLocation.setOnClickListener {
            val lat = report.getLat()
            val lon = report.getLon()

            if (lat != null && lon != null) {
                val intent = Intent(holder.itemView.context, MapActivity::class.java).apply {
                    putExtra("LAT", lat)
                    putExtra("LON", lon)
                    putExtra("STATUS", report.status)
                }
                holder.itemView.context.startActivity(intent)
            } else {
                Toast.makeText(holder.itemView.context, "Coordonnées GPS invalides", Toast.LENGTH_SHORT).show()
            }
        }

        // 5. Logic dyal l-Admin (Long Click bach i-beddel l-status)
        if (isAdmin) {
            holder.itemView.setOnLongClickListener {
                val options = arrayOf("En attente", "Réparé")
                android.app.AlertDialog.Builder(holder.itemView.context)
                    .setTitle("Changer le statut")
                    .setItems(options) { _, which ->
                        val newStatus = options[which]
                        FirebaseDatabase.getInstance("https://cityfixv2-4ab26-default-rtdb.europe-west1.firebasedatabase.app")
                            .getReference("Reports")
                            .child(key)
                            .child("status")
                            .setValue(newStatus)
                    }.show()
                true
            }
        }
    }

    override fun getItemCount() = list.size
}