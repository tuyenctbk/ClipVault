package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clips")
data class ClipItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val category: String, // "TEXT", "LINK", "COLOR", "CODE", "EMAIL", "PHONE", "JSON"
    val isPinned: Boolean = false,
    val isSensitive: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val copyCount: Int = 0,
    val label: String = "",
    val sourceApp: String = "Clipboard"
)
