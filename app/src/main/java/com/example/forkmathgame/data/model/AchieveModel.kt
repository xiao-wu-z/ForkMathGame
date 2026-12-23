package com.example.forkmathgame.data.model


import com.example.forkmathgame.data.enumrate.AchieveType
import org.json.JSONObject

data class AchieveModel(
    var achieveType: AchieveType = AchieveType.BIG_WINNER,
    var level: Int = 0,

    var value: Int = 0,

    var nextLevelNeed: Int = 0,
    var progress: Float = 0f
) {
    fun toJson(): JSONObject {
        val jsonObject = JSONObject()
        jsonObject.put(JSON_NAME_STRING_ACHIEVE_TYPE, achieveType.name)
        jsonObject.put(JSON_NAME_INT_LEVEL, level)
        return jsonObject
    }

    companion object {
        private const val JSON_NAME_STRING_ACHIEVE_TYPE = "a"
        private const val JSON_NAME_INT_LEVEL = "l"

        fun fromJson(jsonObject: JSONObject): AchieveModel {
            val achieveModel = AchieveModel()
            try {
                achieveModel.achieveType = AchieveType.valueOf(jsonObject.getString(JSON_NAME_STRING_ACHIEVE_TYPE))
                achieveModel.level = jsonObject.getInt(JSON_NAME_INT_LEVEL)
                return achieveModel
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return achieveModel
        }
    }
}