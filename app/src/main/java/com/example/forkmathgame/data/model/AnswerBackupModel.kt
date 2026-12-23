package com.example.forkmathgame.data.model

import org.json.JSONArray
import org.json.JSONObject

data class AnswerBackupModel(
    var timestamp: Long = 0L,
    var mathSetIndex: Int = 0,
    var mathGroupIndex: Int = 0,
    var currentQuestionIndex: Int = 0,
    var continuousCorrectCount: Int = 0,
    var questionList: ArrayList<QuestionModel> = ArrayList()
) {
    fun toJson(): JSONObject {
        val jsonObject = JSONObject()
        jsonObject.put(JSON_NAME_TIMESTAMP, timestamp)
        jsonObject.put(JSON_NAME_MATH_SET_INDEX, mathSetIndex)
        jsonObject.put(JSON_NAME_MATH_GROUP_INDEX, mathGroupIndex)
        jsonObject.put(JSON_NAME_CURRENT_QUESTION_INDEX, currentQuestionIndex)
        jsonObject.put(JSON_NAME_CONTINUOUS_CORRECT_COUNT, continuousCorrectCount)
        val jsonArray = JSONArray()
        for (questionModel in questionList) {
            jsonArray.put(questionModel.toJson())
        }
        jsonObject.put(JSON_NAME_QUESTION_LIST, jsonArray)
        return jsonObject
    }

    companion object {
        private const val JSON_NAME_TIMESTAMP = "t"
        private const val JSON_NAME_MATH_SET_INDEX = "msi"
        private const val JSON_NAME_MATH_GROUP_INDEX = "mgi"
        private const val JSON_NAME_CURRENT_QUESTION_INDEX = "cqi"
        private const val JSON_NAME_CONTINUOUS_CORRECT_COUNT = "ccc"
        private const val JSON_NAME_QUESTION_LIST = "ql"

        fun fromJson(jsonObject: JSONObject): AnswerBackupModel {
            val answerBackupModel = AnswerBackupModel()
            try {
                answerBackupModel.timestamp = jsonObject.getLong(JSON_NAME_TIMESTAMP)
                answerBackupModel.mathSetIndex = jsonObject.getInt(JSON_NAME_MATH_SET_INDEX)
                answerBackupModel.mathGroupIndex = jsonObject.getInt(JSON_NAME_MATH_GROUP_INDEX)
                answerBackupModel.currentQuestionIndex = jsonObject.getInt(JSON_NAME_CURRENT_QUESTION_INDEX)
                answerBackupModel.continuousCorrectCount = jsonObject.getInt(JSON_NAME_CONTINUOUS_CORRECT_COUNT)
                val questionListJSONArray = jsonObject.getJSONArray(JSON_NAME_QUESTION_LIST)
                for (i in 0 until questionListJSONArray.length()) {
                    answerBackupModel.questionList.add(QuestionModel.fromJson(questionListJSONArray.getJSONObject(i)))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return answerBackupModel
        }
    }
}