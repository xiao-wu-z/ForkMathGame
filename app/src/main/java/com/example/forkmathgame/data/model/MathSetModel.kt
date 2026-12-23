package com.example.forkmathgame.data.model

import org.json.JSONArray
import org.json.JSONObject

data class MathSetModel(
    var index: Int = 0,
    var groupList: ArrayList<MathGroupModel> = ArrayList(),
    var testGroup: MathGroupModel = MathGroupModel()
) {
    fun getGroupCompleteCount(): Int {
        var count = 0
        for (mathGroupModel in groupList) {
            count += mathGroupModel.finishedTimes
        }
        count += testGroup.finishedTimes
        return count
    }

    fun toJson(): JSONObject {
        val jsonObject = JSONObject()
        jsonObject.put(JSON_NAME_INT_INDEX, index)

        val groupListJsonArray = JSONArray()
        for (mathGroupModel in groupList) {
            groupListJsonArray.put(mathGroupModel.toJson())
        }
        jsonObject.put(JSON_NAME_JSON_ARRAY_GROUP_LIST, groupListJsonArray)
        jsonObject.put(JSON_NAME_JSON_OBJECT_TEST_GROUP, testGroup.toJson())
        return jsonObject
    }

    companion object {
        private const val JSON_NAME_INT_INDEX = "i"
        private const val JSON_NAME_JSON_ARRAY_GROUP_LIST = "g"
        private const val JSON_NAME_JSON_OBJECT_TEST_GROUP = "t"

        const val GET_HP_INDEX = -1
        const val RESTORE_INDEX = -2

        fun fromJson(jsonObject: JSONObject): MathSetModel {
            val mathSetModel = MathSetModel()
            try {
                mathSetModel.index = jsonObject.getInt(JSON_NAME_INT_INDEX)
                val groupListJsonArray = jsonObject.getJSONArray(JSON_NAME_JSON_ARRAY_GROUP_LIST)
                for (i in 0 until groupListJsonArray.length()) {
                    val mathGroupModel = MathGroupModel.fromJson(groupListJsonArray.getJSONObject(i))
                    mathSetModel.groupList.add(mathGroupModel)
                }
                mathSetModel.testGroup = MathGroupModel.fromJson(jsonObject.getJSONObject(JSON_NAME_JSON_OBJECT_TEST_GROUP))
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return mathSetModel
        }
    }
}