package com.socialai

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "content_stats")
data class ContentStat(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long,
    val category: String,
    val count: Int
)
