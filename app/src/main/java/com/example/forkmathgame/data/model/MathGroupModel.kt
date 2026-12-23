package com.example.forkmathgame.data.model


import org.json.JSONObject

data class MathGroupModel(
    var index: Int = 0,
    var finishedTimes: Int = 0
) {

    fun toJson(): JSONObject {
        val jsonObject = JSONObject()
        jsonObject.put(JSON_NAME_INT_INDEX, index)
        jsonObject.put(JSON_NAME_INT_FINISHED_TIMES, finishedTimes)
        return jsonObject
    }

    companion object {
        private const val JSON_NAME_INT_INDEX = "i"
        private const val JSON_NAME_INT_FINISHED_TIMES = "f"

        const val JUMP_INDEX = -1
        const val TEST_INDEX = 999

        fun fromJson(jsonObject: JSONObject): MathGroupModel {
            val mathGroupModel = MathGroupModel()
            try {
                mathGroupModel.index = jsonObject.getInt(JSON_NAME_INT_INDEX)
                mathGroupModel.finishedTimes = jsonObject.getInt(JSON_NAME_INT_FINISHED_TIMES)
                return mathGroupModel
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return mathGroupModel
        }
    }
}