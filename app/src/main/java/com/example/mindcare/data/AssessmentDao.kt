package com.example.mindcare.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AssessmentDao {
    @Query("SELECT * FROM assessment_results ORDER BY date DESC")
    fun getAllResults(): Flow<List<AssessmentResult>>

    @Insert
    suspend fun insert(result: AssessmentResult)
}
