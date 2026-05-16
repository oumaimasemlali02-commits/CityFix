package com.example.myapp

data class Report(
    val category: String? = null,
    val description: String? = null,
    val location: String? = null,
    val imageData: String? = null,
    val date: String? = null,
    val status: String? = "En attente"
) {
    fun getLat(): Double? {
        return try {
            val raw = location ?: return null
            val clean = if (raw.contains("?q=")) raw.substringAfter("?q=") else raw
            clean.split(",").getOrNull(0)?.trim()?.toDoubleOrNull()
        } catch (e: Exception) { null }
    }

    fun getLon(): Double? {
        return try {
            val raw = location ?: return null
            val clean = if (raw.contains("?q=")) raw.substringAfter("?q=") else raw
            clean.split(",").getOrNull(1)?.trim()?.toDoubleOrNull()
        } catch (e: Exception) { null }
    }
}