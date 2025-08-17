package com.socialai

import androidx.room.*

@Dao
interface ContentStatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contentStat: ContentStat)

    @Update
    suspend fun update(contentStat: ContentStat)

    @Query("SELECT * FROM content_stats WHERE date = :date AND category = :category")
    suspend fun getContentStatForDateAndCategory(date: Long, category: String): ContentStat?

    @Query("SELECT * FROM content_stats WHERE date = :date")
    suspend fun getContentStatsForDate(date: Long): List<ContentStat>
}
