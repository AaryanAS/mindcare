package com.example.mindcare.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: Long,
    val mood: String,
    val note: String,
    val tags: String = "" // Comma-separated tags like "Work,Sleep,Exercise"
)
