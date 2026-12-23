package com.example.forkmathgame.data.db

import androidx.room.TypeConverter
import com.example.forkmathgame.data.model.AnswerPageType
import com.example.forkmathgame.data.model.FormulaModel
import com.example.forkmathgame.data.model.QuestionType
import org.json.JSONArray
import org.json.JSONObject


class DBTypeConverter {
    @TypeConverter
    fun answerPageTypeToString(answerPageType: AnswerPageType): String {
        return answerPageType.name
    }

    @TypeConverter
    fun stringToAnswerPageType(string: String): AnswerPageType {
        return AnswerPageType.valueOf(string)
    }

    @TypeConverter
    fun questionTypeToString(questionType: QuestionType): String {
        return questionType.name
    }

    @TypeConverter
    fun stringToQuestionType(string: String): QuestionType {
        return QuestionType.valueOf(string)
    }

    @TypeConverter
    fun formulaModelToString(formulaModel: FormulaModel): String {
        return formulaModel.toJson().toString()
    }

    @TypeConverter
    fun stringToFormulaModel(string: String): FormulaModel {
        return FormulaModel.fromJson(JSONObject(string))
    }

    @TypeConverter
    fun optionStringListToString(optionStringList: ArrayList<String>): String {
        val jsonArray = JSONArray()
        for (s in optionStringList) {
            jsonArray.put(s)
        }
        return jsonArray.toString()
    }

    @TypeConverter
    fun stringToOptionStringList(string: String): ArrayList<String> {
        try {
            val dataList = ArrayList<String>()
            val jsonArray = JSONArray(string)
            for (i in 0 until jsonArray.length()) {
                dataList.add(jsonArray.getString(i))
            }
            return dataList
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ArrayList()
    }

    @TypeConverter
    fun optionFormulaListToString(optionFormulaList: ArrayList<FormulaModel>): String {
        val jsonArray = JSONArray()
        for (formulaModel in optionFormulaList) {
            jsonArray.put(formulaModel.toJson())
        }
        return jsonArray.toString()
    }

    @TypeConverter
    fun stringToOptionFormulaList(string: String): ArrayList<FormulaModel> {
        try {
            val dataList = ArrayList<FormulaModel>()
            val jsonArray = JSONArray(string)
            for (i in 0 until jsonArray.length()) {
                val itemModel = FormulaModel.fromJson(jsonArray.getJSONObject(i))
                dataList.add(itemModel)
            }
            return dataList
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ArrayList()
    }
}