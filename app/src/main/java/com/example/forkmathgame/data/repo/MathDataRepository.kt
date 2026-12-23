package com.example.forkmathgame.data.repo

import android.content.Context
import android.text.TextUtils
import com.example.forkmathgame.Helper.ViewStateUpdateHelper
import com.example.forkmathgame.data.db.AppDatabase
import com.example.forkmathgame.data.model.AnswerBackupModel
import com.example.forkmathgame.data.model.MathGroupModel
import com.example.forkmathgame.data.model.MathSetModel
import com.example.forkmathgame.data.model.QuestionModel
import com.example.forkmathgame.utils.TimeUtil
import com.example.forkmathgame.utils.common.SharePrefUtil
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class MathDataRepository(context: Context) {
    private val questionHistoryDao = AppDatabase.getInstance(context).questionModelDao()
    var mathSetModelList: ArrayList<MathSetModel> = ArrayList()
    var answerQuestionTimes: Int = 0
        private set
    var availableSetIndex: Int = 0
    var availableGroupIndex: Int = 0
    private var lastResetHPTime: Long = 0L
    var remainingHP: Int = 0

    var answerBackupModel: AnswerBackupModel? = null
    var questionHistoryList = ArrayList<QuestionModel>()
    var thisOpenTimeFinishedGroupCount = 0  //本次打开app完成关卡数
    var lastFinishedGroupTimestamp: Long = 0L
        private set
    var appFirstInstallTime = -1L // 首次安装时间(更新不算)
        private set

    init {
//        getMathSetModelListFromPref(context)
        answerQuestionTimes = SharePrefUtil.getInstance(context).getInt(PREF_INT_ANSWER_QUESTION_TIMES)

        availableSetIndex = SharePrefUtil.getInstance(context).getInt(PREF_INT_AVAILABLE_SET_INDEX)
        availableGroupIndex = SharePrefUtil.getInstance(context).getInt(PREF_INT_AVAILABLE_GROUP_INDEX)

        lastFinishedGroupTimestamp = SharePrefUtil.getInstance(context).getLong(PREF_LONG_LAST_FINISHED_GROUP_TIMESTAMP)

        lastResetHPTime = SharePrefUtil.getInstance(context).getLong(PREF_LONG_LAST_RESET_HP_TIME)
        remainingHP = SharePrefUtil.getInstance(context).getInt(PREF_INT_REMAINING_HP)
        if (SharePrefUtil.getInstance(context).getLong(PREF_LONG_FIRST_INSTALL_TIME) <= 0) { // 首次安装时间
            SharePrefUtil.getInstance(context).setLong(PREF_LONG_FIRST_INSTALL_TIME, System.currentTimeMillis())
        }
        appFirstInstallTime = SharePrefUtil.getInstance(context).getLong(PREF_LONG_FIRST_INSTALL_TIME)

        updateHP(context)

        val answerBackupModelJsonString = SharePrefUtil.getInstance(context).getString(PREF_STRING_ANSWER_BACKUP_MODEL)
        if (!TextUtils.isEmpty(answerBackupModelJsonString)) {
            answerBackupModel = AnswerBackupModel.fromJson(JSONObject(answerBackupModelJsonString))
        }
        GlobalScope.launch {
            questionHistoryList = ArrayList(questionHistoryDao.getQuestionList())
        }
    }

    fun addAnswerQuestionTimes(context: Context) {
        answerQuestionTimes++
        SharePrefUtil.getInstance(context).setInt(PREF_INT_ANSWER_QUESTION_TIMES, answerQuestionTimes)
    }

    fun getGroupCompleteCount(): Int {
        var count = 0
        for (mathSetModel in mathSetModelList) {
            count += mathSetModel.getGroupCompleteCount()
        }
        return count
    }

    fun getGroupModel(setIndex: Int, groupIndex: Int): MathGroupModel {
        for (mathSetModel in mathSetModelList) {
            if (mathSetModel.index == setIndex) {
                if (groupIndex == MathGroupModel.TEST_INDEX) {
                    return mathSetModel.testGroup
                } else {
                    for (mathGroupModel in mathSetModel.groupList) {
                        if (mathGroupModel.index == groupIndex) {
                            return mathGroupModel
                        }
                    }
                }
            }
        }
        return MathGroupModel(groupIndex)
    }

    fun getWrongQuestionList(setIndex: Int? = null): ArrayList<QuestionModel> {
        val list = ArrayList<QuestionModel>()
        for (questionModel in questionHistoryList) {
            if (questionModel.wrongTimes > 0) {
                if (setIndex != null && questionModel.setIndex == setIndex) {
                    list.add(questionModel)
                } else if (setIndex == null) {
                    list.add(questionModel)
                }
            }
        }
        return list
    }

    fun finishGroup(context: Context, setIndex: Int, groupIndex: Int, questionModelList: ArrayList<QuestionModel>): Boolean {

        thisOpenTimeFinishedGroupCount++

        var wrongQuestionCount = 0
        for (questionModel in questionModelList) {
            if (questionModel.wrongTimes > 0) {
                wrongQuestionCount++
            }
        }
        if (setIndex == MathSetModel.GET_HP_INDEX) {
            if (wrongQuestionCount >= GET_HP_MAX_WRONG_TIMES) {
                return false
            }
            return true
        }
        if (setIndex !in mathSetModelList.indices) {
            return false
        }

        var nextGroupSetIndex = 0
        var nextGroupGroupIndex = 0

        when (groupIndex) {
            MathGroupModel.JUMP_INDEX -> {
                if (wrongQuestionCount >= 2) {
                    return false
                }
                if (setIndex > availableSetIndex) {
                    nextGroupSetIndex = setIndex
                    nextGroupGroupIndex = 0
                }
            }
            MathGroupModel.TEST_INDEX -> {
                if (wrongQuestionCount >= 2) {
                    return false
                }
                if (setIndex + 1 > availableSetIndex) {
                    nextGroupSetIndex = setIndex + 1
                    nextGroupGroupIndex = 0
                }
                mathSetModelList[setIndex].testGroup.finishedTimes++
            }
            else -> {
                nextGroupSetIndex = setIndex
                nextGroupGroupIndex = if (groupIndex == mathSetModelList[setIndex].groupList.size - 1) {
                    MathGroupModel.TEST_INDEX
                } else {
                    groupIndex + 1
                }
                getGroupModel(setIndex, groupIndex).finishedTimes++
            }
        }
        saveMathSetModelList(context)

        if (nextGroupSetIndex > availableSetIndex || (nextGroupSetIndex == availableSetIndex && nextGroupGroupIndex > availableGroupIndex)) {
            availableSetIndex = nextGroupSetIndex
            availableGroupIndex = nextGroupGroupIndex
            SharePrefUtil.getInstance(context).setInt(PREF_INT_AVAILABLE_SET_INDEX, availableSetIndex)
            SharePrefUtil.getInstance(context).setInt(PREF_INT_AVAILABLE_GROUP_INDEX, availableGroupIndex)

            ViewStateUpdateHelper.getInstance().newUnlockSetIndex = nextGroupSetIndex
            ViewStateUpdateHelper.getInstance().newUnlockGroupIndex = nextGroupGroupIndex
        }

        lastFinishedGroupTimestamp = TimeUtil.getNowTimestamp()
        SharePrefUtil.getInstance(context).setLong(PREF_LONG_LAST_FINISHED_GROUP_TIMESTAMP, lastFinishedGroupTimestamp)
        return true
    }

//    private fun getMathSetModelListFromPref(context: Context) {
//        val mathSetListString = SharePrefUtil.getInstance(context).getString(PREF_STRING_MATH_SET_LIST)
//        if (TextUtils.isEmpty(mathSetListString)) {
//            mathSetModelList = MathDataGenerateUtil.generateMathSetList(context)
//            saveMathSetModelList(context)
//        } else {
//            try {
//                val jsonArray = JSONArray(mathSetListString)
//                for (i in 0 until jsonArray.length()) {
//                    mathSetModelList.add(MathSetModel.fromJson(jsonArray.getJSONObject(i)))
//                }
//                if (mathSetModelList.size != MathDataGenerateUtil.MATH_SET_COUNT) {
//                    val initList = MathDataGenerateUtil.generateMathSetList(context)
//                    val prefList = ArrayList(mathSetModelList)
//                    mathSetModelList.clear()
//                    for (i in 0 until MathDataGenerateUtil.MATH_SET_COUNT) {
//                        var isHave = false
//                        for (mathSetModel in prefList) {
//                            if (mathSetModel.index == i) {
//                                isHave = true
//                                mathSetModelList.add(mathSetModel)
//                                break
//                            }
//                        }
//                        if (!isHave) mathSetModelList.add(initList[i])
//                    }
//                    saveMathSetModelList(context)
//                }
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//    }

    private fun resetFullHP(context: Context) {
        this.remainingHP = MAX_HP
        SharePrefUtil.getInstance(context).setInt(PREF_INT_REMAINING_HP, this.remainingHP)
    }

    fun addHP(context: Context, addCount: Int) {
        if (remainingHP >= MAX_HP) {
            return
        }
        this.remainingHP += addCount
        SharePrefUtil.getInstance(context).setInt(PREF_INT_REMAINING_HP, this.remainingHP)
    }

    fun reduceHP(context: Context) {
        if (this.remainingHP == 0) {
            return
        }
        this.remainingHP -= 1
        SharePrefUtil.getInstance(context).setInt(PREF_INT_REMAINING_HP, this.remainingHP)
    }

    fun setHP(context: Context, hp: Int) {
        this.remainingHP = hp
        SharePrefUtil.getInstance(context).setInt(PREF_INT_REMAINING_HP, this.remainingHP)
    }

    fun updateHP(context: Context) {
        if (!TimeUtil.isToday(lastResetHPTime)) {
            resetFullHP(context)
            lastResetHPTime = TimeUtil.getNowTimestamp()
            SharePrefUtil.getInstance(context).setLong(PREF_LONG_LAST_RESET_HP_TIME, lastResetHPTime)
        }
    }

    fun saveAnswerBackupModel(context: Context, answerBackupModel: AnswerBackupModel) {
        this.answerBackupModel = answerBackupModel
        val jsonString = answerBackupModel.toJson().toString()
        SharePrefUtil.getInstance(context).setString(PREF_STRING_ANSWER_BACKUP_MODEL, jsonString)
    }

    fun removeAnswerBackupModel(context: Context) {
        this.answerBackupModel = null
        SharePrefUtil.getInstance(context).setString(PREF_STRING_ANSWER_BACKUP_MODEL, "")
    }

    private fun saveMathSetModelList(context: Context) {
        try {
            val jsonArray = JSONArray()
            for (mathSetModel in mathSetModelList) {
                jsonArray.put(mathSetModel.toJson())
            }
            SharePrefUtil.getInstance(context).setString(PREF_STRING_MATH_SET_LIST, jsonArray.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addQuestionHistory(questionModel: QuestionModel) {
        questionHistoryList.add(questionModel)
        GlobalScope.launch {
            questionHistoryDao.insertOrUpdateQuestion(questionModel)
        }
    }

    fun setAvailableSetIndex(context: Context, availableSetIndex: Int, availableGroupIndex: Int) {
        this.availableSetIndex = availableSetIndex
        this.availableGroupIndex = availableGroupIndex
        SharePrefUtil.getInstance(context).setInt(PREF_INT_AVAILABLE_SET_INDEX, availableSetIndex)
        SharePrefUtil.getInstance(context).setInt(PREF_INT_AVAILABLE_GROUP_INDEX, availableGroupIndex)
    }

    fun addGroupCompleteCount(context: Context, setIndex: Int, groupIndex: Int, addCount: Int) {
        getGroupModel(setIndex, groupIndex).finishedTimes += addCount
        saveMathSetModelList(context)
    }

    fun resetGroupCompleteTimes(context: Context) {
        for (mathSetModel in mathSetModelList) {
            for (mathGroupModel in mathSetModel.groupList) {
                mathGroupModel.finishedTimes = 0
            }
            mathSetModel.testGroup.finishedTimes = 0
        }
        saveMathSetModelList(context)
    }

    companion object {
        private const val PREF_STRING_MATH_SET_LIST = "ps_msl"
        private const val PREF_INT_ANSWER_QUESTION_TIMES = "pi_aqt"
        private const val PREF_INT_AVAILABLE_SET_INDEX = "pi_asi"
        private const val PREF_INT_AVAILABLE_GROUP_INDEX = "pi_agi"
        private const val PREF_LONG_LAST_RESET_HP_TIME = "pl_lrht"
        private const val PREF_LONG_LAST_FINISHED_GROUP_TIMESTAMP = "pl_lfgt"
        private const val PREF_INT_REMAINING_HP = "pi_rh"
        private const val PREF_STRING_ANSWER_BACKUP_MODEL = "ps_abm"
        private const val PREF_LONG_FIRST_INSTALL_TIME = "pl_fil"

        const val MAX_HP = 5
        const val ADD_HP_BY_REVIEW = 1

        const val JUMP_MAX_WRONG_TIMES = 2
        const val TEST_MAX_WRONG_TIMES = 2
        const val GET_HP_MAX_WRONG_TIMES = 2

        @Volatile
        private var instance: MathDataRepository? = null

        fun getInstance(context: Context): MathDataRepository {
            return instance ?: synchronized(this) {
                instance ?: MathDataRepository(context).also { instance = it }
            }
        }
    }
}