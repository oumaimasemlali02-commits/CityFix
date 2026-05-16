package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.databinding.ActivityAdminBinding

class AdminActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- L-ISLA7 DYAL RJOU3 B ANIMATION ---
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val intent = Intent(this@AdminActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)

                // Animation bach l-Admin rje3 l-Login (Slide Out)
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)

                finish()
            }
        })

        binding.rvAdmin.layoutManager = GridLayoutManager(this, 2)
        val categories = listOf("Routes", "Éclairage", "Propreté", "Eau", "Espace Vert", "Autres")
        binding.rvAdmin.adapter = CategoryAdapter(categories)
    }

    inner class CategoryAdapter(val list: List<String>) : RecyclerView.Adapter<CategoryAdapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val txt: TextView = v.findViewById(R.id.tvFolderName)
        }

        override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
            val view = LayoutInflater.from(p.context).inflate(R.layout.item_admin_folder, p, false)
            return VH(view)
        }

        override fun onBindViewHolder(h: VH, p: Int) {
            val name = list[p]
            h.txt.text = name
            h.itemView.setOnClickListener {
                val intent = Intent(this@AdminActivity, ReportListActivity::class.java)
                intent.putExtra("CAT_NAME", name)
                startActivity(intent)
                // Animation mli i-d-khoul l-Admin l chi dossier
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }

        override fun getItemCount() = list.size
    }
}