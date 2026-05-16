package com.example.myapp

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polygon

class MapActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))

        val map = MapView(this)
        setContentView(map)
        map.setMultiTouchControls(true)

        val lat = intent.getDoubleExtra("LAT", 0.0)
        val lon = intent.getDoubleExtra("LON", 0.0)
        val status = intent.getStringExtra("STATUS") ?: "En attente"

        if (lat == 0.0 && lon == 0.0) {
            Toast.makeText(this, "Coordonnées invalides", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val reportPoint = GeoPoint(lat, lon)
        map.controller.setZoom(19.0)
        map.controller.setCenter(reportPoint)

        // Rsem d-Dayra (Circle)
        val circle = Polygon()
        circle.points = Polygon.pointsAsCircle(reportPoint, 20.0) // Radius 20m bach t-ban sghira u mqadda

        if (status == "Réparé") {
            // Khdar (Reparé)
            circle.fillPaint.color = Color.argb(100, 0, 255, 0) // Dakhili transparent
            circle.outlinePaint.color = Color.GREEN             // L-iṭar
            circle.outlinePaint.strokeWidth = 5f
        } else {
            // Hmar (En attente)
            circle.fillPaint.color = Color.argb(100, 255, 0, 0) // Dakhili transparent
            circle.outlinePaint.color = Color.RED               // L-iṭar
            circle.outlinePaint.strokeWidth = 5f
        }

        map.overlays.add(circle)
        map.invalidate()
    }
}