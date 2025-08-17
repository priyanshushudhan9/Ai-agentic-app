package com.socialai

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usage_stats")
data class UsageStat(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long,
    val packageName: String,
    val usageTime: Long
)
