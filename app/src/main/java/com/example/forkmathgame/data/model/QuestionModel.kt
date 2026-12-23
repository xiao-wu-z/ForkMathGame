package com.example.forkmathgame.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.forkmathgame.data.db.DBTypeConverter
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "question_tab")
data class QuestionModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Long = 0,

    @ColumnInfo(name = "set_index")
    var setIndex: Int = 0,
    @ColumnInfo(name = "group_index")
    var groupIndex: Int = 0,
    @ColumnInfo(name = "index")
    var index: Int = 0,
    @ColumnInfo(name = "group_finished_times")
    var groupFinishedTimes: Int = 0,

    @ColumnInfo(name = "answer_page_type")
    @TypeConverters(DBTypeConverter::class)
    var answerPageType: AnswerPageType = AnswerPageType.WRITING_HORIZONTAL,
    @ColumnInfo(name = "answer_page_state")
    var answerPageState: Int = 0,

    @ColumnInfo(name = "question_type")
    @TypeConverters(DBTypeConverter::class)
    var questionType: QuestionType = QuestionType.NORMAL,

    @ColumnInfo(name = "formula_result_index")
    var formulaResultIndex: Int = 0,
    @ColumnInfo(name = "formula_model")
    @TypeConverters(DBTypeConverter::class)
    var formulaModel: FormulaModel = FormulaModel(),

    @ColumnInfo(name = "wrong_times")
    var wrongTimes: Int = 0,

    @ColumnInfo(name = "option_result_index")
    var optionResultIndex: Int = 0,
    @ColumnInfo(name = "option_string_list")
    @TypeConverters(DBTypeConverter::class)
    var optionStringList: ArrayList<String> = ArrayList(),
    @ColumnInfo(name = "option_formula_list")
    @TypeConverters(DBTypeConverter::class)
    var optionFormulaList: ArrayList<FormulaModel> = ArrayList(),

    @ColumnInfo(name = "start_timestamp")
    var startTimestamp: Long = 0L,
    @ColumnInfo(name = "end_timestamp")
    var endTimestamp: Long = 0L
) {

    fun copyMe(): QuestionModel {
        val copyModel = QuestionModel()
        copyModel.setIndex = setIndex
        copyModel.groupIndex = groupIndex
        copyModel.index = index
        copyModel.groupFinishedTimes = groupFinishedTimes
        copyModel.answerPageType = answerPageType
        copyModel.answerPageState = answerPageState
        copyModel.questionType = questionType
        copyModel.formulaResultIndex = formulaResultIndex
        copyModel.formulaModel = formulaModel.copyMe()
        copyModel.wrongTimes = wrongTimes
        copyModel.optionResultIndex = optionResultIndex
        for (item in optionStringList) {
            copyModel.optionStringList.add(item)
        }
        for (item in optionFormulaList) {
            copyModel.optionFormulaList.add(item.copyMe())
        }
        copyModel.startTimestamp = startTimestamp
        copyModel.endTimestamp = endTimestamp
        return copyModel
    }

    fun isSameQuestion(questionModel: QuestionModel): Boolean {
        if (answerPageType == questionModel.answerPageType && formulaModel.isSame(questionModel.formulaModel) && formulaResultIndex == questionModel.formulaResultIndex) {
            if (optionFormulaList.isEmpty()) {
                return true
            } else {
                if (optionFormulaList.size == questionModel.optionFormulaList.size) {
                    var isSame = true
                    for (i in optionFormulaList.indices) {
                        if (!optionFormulaList[i].isSame(questionModel.optionFormulaList[i])) {
                            isSame = false
                            break
                        }
                    }
                    if (isSame) {
                        return true
                    }
                }
            }
        }
        return false
    }

    fun toJson(): JSONObject {
        val jsonObject = JSONObject()
        jsonObject.put(JSON_NAME_ID, id)
        jsonObject.put(JSON_NAME_SET_INDEX, setIndex)
        jsonObject.put(JSON_NAME_GROUP_INDEX, groupIndex)
        jsonObject.put(JSON_NAME_INDEX, index)
        jsonObject.put(JSON_NAME_GROUP_FINISHED_TIMES, groupFinishedTimes)
        jsonObject.put(JSON_NAME_ANSWER_PAGE_TYPE, answerPageType.name)
        jsonObject.put(JSON_NAME_ANSWER_PAGE_STATE, answerPageState)
        jsonObject.put(JSON_NAME_QUESTION_TYPE, questionType.name)
        jsonObject.put(JSON_NAME_FORMULA_RESULT_INDEX, formulaResultIndex)
        jsonObject.put(JSON_NAME_FORMULA_MODEL, formulaModel.toJson())
        jsonObject.put(JSON_NAME_WRONG_TIMES, wrongTimes)
        jsonObject.put(JSON_NAME_OPTION_RESULT_INDEX, optionResultIndex)
        jsonObject.put(JSON_NAME_START_TIMESTAMP, startTimestamp)
        jsonObject.put(JSON_NAME_END_TIMESTAMP, endTimestamp)

        val optionStringListJSONArray = JSONArray()
        for (s in optionStringList) {
            optionStringListJSONArray.put(s)
        }
        val optionFormulaListJSONArray = JSONArray()
        for (formulaModel in optionFormulaList) {
            optionFormulaListJSONArray.put(formulaModel.toJson())
        }
        jsonObject.put(JSON_NAME_OPTION_STRING_LIST, optionStringListJSONArray)
        jsonObject.put(JSON_NAME_OPTION_FORMULA_LIST, optionFormulaListJSONArray)

        return jsonObject
    }

    fun getResultNum(): Int {
        if (formulaModel.list[formulaResultIndex].num != null) {
            return formulaModel.list[formulaResultIndex].num!!
        }
        return 0
    }

    fun getResultString(): String {
        if (optionStringList.isNotEmpty()) {
            return optionStringList[optionResultIndex]
        }
        if (formulaModel.list[formulaResultIndex].num != null) {
            return formulaModel.list[formulaResultIndex].num.toString()
        }
        return "0"
    }

    //是否是双选题
    fun isDoubleChoiceResultQuestion(): Boolean {
        if (optionStringList.size == 2 || optionFormulaList.size == 2) {
            return true
        }
        return false
    }

    //是否是选择题
    fun isChoiceResultQuestion(): Boolean {
        if (optionStringList.size >= 2 || optionFormulaList.size >= 2) {
            return true
        }
        return false
    }

    override fun toString(): String {
        return "QuestionModel(id=$id, setIndex=$setIndex, groupIndex=$groupIndex, index=$index, groupFinishedTimes=$groupFinishedTimes, answerPageType=$answerPageType, answerPageState=$answerPageState, questionType=$questionType, formulaResultIndex=$formulaResultIndex, formulaModel=$formulaModel, wrongTimes=$wrongTimes, optionResultIndex=$optionResultIndex, optionStringList=$optionStringList, optionFormulaList=$optionFormulaList, startTimestamp=$startTimestamp, endTimestamp=$endTimestamp)"
    }

    companion object {
        fun fromJson(jsonObject: JSONObject): QuestionModel {
            val questionModel = QuestionModel()
            try {
                questionModel.id = jsonObject.getLong(JSON_NAME_ID)
                questionModel.setIndex = jsonObject.getInt(JSON_NAME_SET_INDEX)
                questionModel.groupIndex = jsonObject.getInt(JSON_NAME_GROUP_INDEX)
                questionModel.index = jsonObject.getInt(JSON_NAME_INDEX)
                questionModel.groupFinishedTimes = jsonObject.getInt(JSON_NAME_GROUP_FINISHED_TIMES)
                questionModel.answerPageType = AnswerPageType.valueOf(jsonObject.getString(JSON_NAME_ANSWER_PAGE_TYPE))
                questionModel.answerPageState = jsonObject.getInt(JSON_NAME_ANSWER_PAGE_STATE)
                questionModel.questionType = QuestionType.valueOf(jsonObject.getString(JSON_NAME_QUESTION_TYPE))
                questionModel.formulaResultIndex = jsonObject.getInt(JSON_NAME_FORMULA_RESULT_INDEX)
                questionModel.formulaModel = FormulaModel.fromJson(jsonObject.getJSONObject(JSON_NAME_FORMULA_MODEL))
                questionModel.wrongTimes = jsonObject.getInt(JSON_NAME_WRONG_TIMES)
                questionModel.optionResultIndex = jsonObject.getInt(JSON_NAME_OPTION_RESULT_INDEX)
                questionModel.startTimestamp = jsonObject.getLong(JSON_NAME_START_TIMESTAMP)
                questionModel.endTimestamp = jsonObject.getLong(JSON_NAME_END_TIMESTAMP)
                val optionStringListJSONArray = jsonObject.getJSONArray(JSON_NAME_OPTION_STRING_LIST)
                for (i in 0 until optionStringListJSONArray.length()) {
                    questionModel.optionStringList.add(optionStringListJSONArray.getString(i))
                }
                val optionFormulaListJSONArray = jsonObject.getJSONArray(JSON_NAME_OPTION_FORMULA_LIST)
                for (i in 0 until optionFormulaListJSONArray.length()) {
                    questionModel.optionFormulaList.add(FormulaModel.fromJson(optionFormulaListJSONArray.getJSONObject(i)))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return questionModel
        }

        const val SINGLE_WRONG_TIMES = 1
        const val SKIP_WRONG_TIMES = 1

        private const val JSON_NAME_ID = "id"
        private const val JSON_NAME_SET_INDEX = "si"
        private const val JSON_NAME_GROUP_INDEX = "gi"
        private const val JSON_NAME_INDEX = "i"
        private const val JSON_NAME_GROUP_FINISHED_TIMES = "gft"
        private const val JSON_NAME_ANSWER_PAGE_TYPE = "apt"
        private const val JSON_NAME_ANSWER_PAGE_STATE = "aps"
        private const val JSON_NAME_QUESTION_TYPE = "qt"
        private const val JSON_NAME_FORMULA_RESULT_INDEX = "fri"
        private const val JSON_NAME_FORMULA_MODEL = "fm"
        private const val JSON_NAME_WRONG_TIMES = "wt"
        private const val JSON_NAME_OPTION_RESULT_INDEX = "ori"
        private const val JSON_NAME_OPTION_STRING_LIST = "osl"
        private const val JSON_NAME_OPTION_FORMULA_LIST = "ofl"
        private const val JSON_NAME_START_TIMESTAMP = "st"
        private const val JSON_NAME_END_TIMESTAMP = "et"
    }
}

enum class AnswerPageType {
    TWO_VALUE_WRITING_PIC,
    THREE_VALUE_WRITING_PIC,
    TWO_VALUE_OPTION,
    THREE_OPTION_PIC_WITHIN_20,
    THREE_OPTION_COUNTING_WITHIN_20,
    WRITING_HORIZONTAL,
    WRITING_VERTICAL,
    FIND_DISAPPEAR_STAR,
    FIND_MISSING_NUM,
    FIND_TRUE_EQUATION,
    KNOW_THE_TENS,
    WRITING_HORIZONTAL_PIC,
}

enum class QuestionType {
    NORMAL, //正常题
    REVIEW, //复习题
    TEST,   //测试题
    JUMP,   //跳级题
    GET_HP  //获取心题
}