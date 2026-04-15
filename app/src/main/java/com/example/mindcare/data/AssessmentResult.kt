package com.example.mindcare.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assessment_results")
data class AssessmentResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: Long,
    val score: Int,
    val riskLevel: String,
    val category: String // e.g., "General", "Anxiety", "Depression"
)
