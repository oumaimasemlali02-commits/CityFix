package com.example.myapp

import androidx.room.Database
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.Room

// 1. Beddelna l-version l- 2 bash Room i-عرف belli kayn tghyir kbir
@Database(entities = [ReportEntity::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cityfix_db"
                )
                    // 2. Had l-koud houwa l-7ell: k-i-msa7 l-data l-qdima li fiha l-erṛeur
                    // u k-i-creer l-jadwal b l-column 'status' jdida bla mouchkil.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}