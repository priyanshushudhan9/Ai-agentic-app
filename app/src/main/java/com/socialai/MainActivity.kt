package com.socialai

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var barChart: BarChart
    private lateinit var pieChart: PieChart
    private lateinit var permissionButton: Button
    private lateinit var db: AppDatabase
    private lateinit var usageStatsTracker: UsageStatsTracker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.getDatabase(this)
        usageStatsTracker = UsageStatsTracker(this, db.usageStatDao())

        barChart = findViewById(R.id.bar_chart)
        pieChart = findViewById(R.id.pie_chart)
        permissionButton = findViewById(R.id.permission_button)

        permissionButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        setupCharts()
        checkPermissions()
    }

    override fun onResume() {
        super.onResume()
        loadDashboardData()
    }

    private fun checkPermissions() {
        if (!usageStatsTracker.hasUsageStatsPermission()) {
            usageStatsTracker.requestUsageStatsPermission()
        }
    }

    private fun setupCharts() {
        barChart.description.isEnabled = false
        barChart.setDrawGridBackground(false)
        barChart.setDrawBarShadow(false)

        pieChart.description.isEnabled = false
        pieChart.isDrawHoleEnabled = true
        pieChart.setHoleColor(Color.WHITE)
    }

    private fun loadDashboardData() {
        lifecycleScope.launch {
            val usageStats = db.usageStatDao().getUsageForPackage("com.instagram.android")
            populateBarChart(usageStats)

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val todayStartMillis = calendar.timeInMillis
            val contentStats = db.contentStatDao().getContentStatsForDate(todayStartMillis)
            populatePieChart(contentStats)
        }
    }

    private fun populateBarChart(usageStats: List<UsageStat>) {
        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()
        val last7DaysStats = usageStats.sortedBy { it.date }.takeLast(7)

        last7DaysStats.forEachIndexed { index, stat ->
            val usageMinutes = TimeUnit.MILLISECONDS.toMinutes(stat.usageTime)
            entries.add(BarEntry(index.toFloat(), usageMinutes.toFloat()))
            labels.add(SimpleDateFormat("MM/dd", Locale.US).format(Date(stat.date)))
        }

        val dataSet = BarDataSet(entries, "Minutes per day")
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()

        barChart.data = BarData(dataSet)
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        barChart.xAxis.granularity = 1f
        barChart.invalidate()
    }

    private fun populatePieChart(contentStats: List<ContentStat>) {
        val entries = ArrayList<PieEntry>()
        contentStats.forEach {
            entries.add(PieEntry(it.count.toFloat(), it.category))
        }

        val dataSet = PieDataSet(entries, "Content Categories")
        dataSet.colors = ColorTemplate.VORDIPLOM_COLORS.toList()
        dataSet.valueTextSize = 12f
        dataSet.valueTextColor = Color.BLACK

        pieChart.data = PieData(dataSet)
        pieChart.invalidate()
    }
}
