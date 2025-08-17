package com.socialai

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import java.util.Calendar
import java.util.concurrent.TimeUnit

class UsageStatsTracker(
    private val context: Context,
    private val usageStatDao: UsageStatDao
) {

    companion object {
        private const val INSTAGRAM_PACKAGE_NAME = "com.instagram.android"
    }

    fun hasUsageStatsPermission(): Boolean {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val time = System.currentTimeMillis()
        val stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, time - 1000 * 10, time)
        return stats != null && stats.isNotEmpty()
    }

    fun requestUsageStatsPermission() {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        context.startActivity(intent)
    }

    fun getInstagramUsageTime(): Long {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val time = System.currentTimeMillis()
        val stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, time - TimeUnit.DAYS.toMillis(1), time)

        if (stats != null) {
            for (usageStats in stats) {
                if (usageStats.packageName == INSTAGRAM_PACKAGE_NAME) {
                    return usageStats.totalTimeInForeground
                }
            }
        }
        return 0L
    }

    suspend fun saveInstagramUsageTime() {
        val usageTimeMillis = getInstagramUsageTime()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStartMillis = calendar.timeInMillis

        val existingStat = usageStatDao.getUsageForPackageAndDate(INSTAGRAM_PACKAGE_NAME, todayStartMillis)

        if (existingStat != null) {
            val updatedStat = existingStat.copy(usageTime = usageTimeMillis)
            usageStatDao.update(updatedStat)
        } else {
            val newStat = UsageStat(
                date = todayStartMillis,
                packageName = INSTAGRAM_PACKAGE_NAME,
                usageTime = usageTimeMillis
            )
            usageStatDao.insert(newStat)
        }
    }
}
