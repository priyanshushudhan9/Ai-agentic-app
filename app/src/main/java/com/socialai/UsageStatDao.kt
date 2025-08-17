package com.socialai

import androidx.room.*

@Dao
interface UsageStatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(usageStat: UsageStat)

    @Update
    suspend fun update(usageStat: UsageStat)

    @Query("SELECT * FROM usage_stats WHERE packageName = :packageName ORDER BY date DESC")
    suspend fun getUsageForPackage(packageName: String): List<UsageStat>

    @Query("SELECT * FROM usage_stats WHERE packageName = :packageName AND date = :date")
    suspend fun getUsageForPackageAndDate(packageName: String, date: Long): UsageStat?
}
