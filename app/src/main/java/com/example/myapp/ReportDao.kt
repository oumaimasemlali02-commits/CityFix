package com.example.myapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ReportDao {
    @Insert
    suspend fun insertReport(report: ReportEntity)

    @Query("SELECT * FROM local_reports ORDER BY id DESC")
    suspend fun getAllReports(): List<ReportEntity>

    // --- HAD L-KOUD HOUWA LI KHASSK BACH T-GHBER L-ERṚEUR ---
    @Query("UPDATE local_reports SET status = :newStatus WHERE date = :reportDate")
    fun updateStatusByDate(reportDate: String, newStatus: String)
}