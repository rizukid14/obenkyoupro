package com.obenkyou.pro.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.obenkyou.pro.data.entity.QuizQuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizQuestionDao {

    @Query("SELECT * FROM quiz_questions WHERE module = :module")
    fun getQuestionsByModule(module: String): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions WHERE module = :module AND (jlptLevel = :jlptLevel OR :jlptLevel = 0)")
    fun getQuestionsByModuleAndLevel(module: String, jlptLevel: Int): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions WHERE module = :module AND (jlptLevel = :jlptLevel OR :jlptLevel = 0) AND (:category = 'ALL' OR :category = '' OR category = :category)")
    fun getQuestionsScoped(module: String, jlptLevel: Int, category: String): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions WHERE targetItemId = :targetItemId")
    fun getQuestionsForTarget(targetItemId: String): Flow<List<QuizQuestionEntity>>

    @Query("SELECT COUNT(*) FROM quiz_questions WHERE module = :module")
    suspend fun getCountByModule(module: String): Int

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun getTotalQuestionCount(): Int

    @Query("SELECT * FROM quiz_questions")
    suspend fun getAllQuestionsRaw(): List<QuizQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuizQuestionEntity>)
}
