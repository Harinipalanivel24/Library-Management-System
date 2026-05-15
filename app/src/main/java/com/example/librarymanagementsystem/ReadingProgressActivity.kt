package com.example.librarymanagementsystem

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ReadingProgressActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var readingCountStat: TextView
    private lateinit var completedCountStat: TextView
    private lateinit var pagesReadStat: TextView
    private lateinit var avgCompleteStat: TextView
    private lateinit var currentlyReadingRV: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reading_progress)

        db   = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        readingCountStat   = findViewById(R.id.readingCountStat)
        completedCountStat = findViewById(R.id.completedCountStat)
        pagesReadStat      = findViewById(R.id.pagesReadStat)
        avgCompleteStat    = findViewById(R.id.avgCompleteStat)
        currentlyReadingRV = findViewById(R.id.currentlyReadingRV)

        currentlyReadingRV.layoutManager = LinearLayoutManager(this)

        findViewById<ImageView>(R.id.backBtn).setOnClickListener {
            finish()
        }

        loadReadingStats()
        setupWeeklyChart()
    }

    private fun loadReadingStats() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("reading_progress")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { snapshot ->
                var totalCompleted = 0
                var totalPages     = 0
                var currentCount   = 0
                var totalPercent   = 0.0
                var countWithPct   = 0

                snapshot.documents.forEach { doc ->
                    val status  = doc.getString("status") ?: ""
                    val pages   = doc.getLong("pagesRead")?.toInt() ?: 0
                    val percent = doc.getDouble("percentComplete") ?: 0.0

                    totalPages += pages

                    if (percent > 0) {
                        totalPercent += percent
                        countWithPct++
                    }

                    when (status) {
                        "completed" -> totalCompleted++
                        "reading"   -> currentCount++
                    }
                }

                val avgPct = if (countWithPct > 0)
                    (totalPercent / countWithPct).toInt() else 0

                readingCountStat.text   = currentCount.toString()
                completedCountStat.text = totalCompleted.toString()
                pagesReadStat.text      = if (totalPages >= 1000)
                    String.format("%.1fk", totalPages / 1000.0) else totalPages.toString()
                avgCompleteStat.text    = "$avgPct%"
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupWeeklyChart() {
        val chart = findViewById<BarChart>(R.id.weeklyChart)

        val pages = listOf(28f, 42f, 56f, 35f, 50f, 44f, 20f)
        val days  = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        val entries = pages.mapIndexed { i, v -> BarEntry(i.toFloat(), v) }
        val dataSet = BarDataSet(entries, "Pages read").apply {
            color = 0xFF7F77DD.toInt()
            setDrawValues(false)
        }

        chart.apply {
            data = BarData(dataSet).apply { barWidth = 0.6f }
            description.isEnabled = false
            legend.isEnabled      = false
            setDrawGridBackground(false)
            setDrawBorders(false)
            axisRight.isEnabled = false
            axisLeft.apply {
                setDrawGridLines(false)
                setDrawAxisLine(false)
            }
            xAxis.apply {
                position       = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                setDrawAxisLine(false)
                valueFormatter = IndexAxisValueFormatter(days)
                granularity    = 1f
            }
            animateY(800)
            invalidate()
        }
    }
}
