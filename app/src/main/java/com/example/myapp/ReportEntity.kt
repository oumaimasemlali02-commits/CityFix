package com.example.myapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val description: String,
    val imageData: String,
    val location: String,
    val date: String,
    val status: String = "En attente" // Hada houwa li khassk
)