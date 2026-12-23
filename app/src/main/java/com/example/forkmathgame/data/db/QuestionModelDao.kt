package com.example.forkmathgame.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.forkmathgame.data.model.QuestionModel


@Dao
interface QuestionModelDao {

    @Query("SELECT * FROM question_tab ORDER BY end_timestamp")
    fun getQuestionList(): List<QuestionModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateQuestion(questionModel: QuestionModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateQuestion(questionModelList: List<QuestionModel>)

    @Delete
    fun delete(list: List<QuestionModel>)
}