package com.example.forkmathgame.data.repo

import android.content.Context
import android.text.TextUtils
import com.example.forkmathgame.Helper.ViewStateUpdateHelper
import com.example.forkmathgame.data.enumrate.AchieveType
import com.example.forkmathgame.data.model.AchieveModel
import com.example.forkmathgame.data.model.MathGroupModel
import com.example.forkmathgame.utils.TimeUtil
import com.example.forkmathgame.utils.common.SharePrefUtil
import org.json.JSONArray

class AchieveRepository(context: Context) {

    private var goalStudyTime: Long = DEFAULT_GOAL_STUDY_TIME

    var totalStudyTime: Long = 0L   //总学习时间
    var todayStudyTime: Long = 0L   //今日学习时间
    private var lastStudyTimestamp: Long = 0L    //上次学习结束时时间戳

    private var lastGoalAchieveTimestamp: Long = 0L //上次达成目标时间戳
    private var goalAchieveTimes: Int = 0    //达成目标次数

    private var targetCompleteDaysTimestampSet = HashSet<Int>()   //2010820格式

    private var lastShowCompletePageTimestamp: Long = 0L   //上一次展示完成页时间戳 一天最多展示一次

    var todayCompleteDays: Int = 0  //连续打卡天数
    var achieveModelList: ArrayList<AchieveModel> = ArrayList()

    init {
        achieveModelList = getAchieveModelListFromPref(context)

        lastShowCompletePageTimestamp = SharePrefUtil.getInstance(context).getLong(PREF_LONG_LAST_SHOW_COMPLETE_PAGE_TIMESTAMP)
        totalStudyTime = SharePrefUtil.getInstance(context).getLong(PREF_LONG_TOTAL_STUDY_TIME)
        todayStudyTime = SharePrefUtil.getInstance(context).getLong(PREF_LONG_TODAY_STUDY_TIME)
        lastStudyTimestamp = SharePrefUtil.getInstance(context).getLong(PREF_LONG_LAST_STUDY_TIMESTAMP)
        goalAchieveTimes = SharePrefUtil.getInstance(context).getInt(PREF_INT_GOAL_ACHIEVE_TIMES)
        lastGoalAchieveTimestamp = SharePrefUtil.getInstance(context).getLong(PREF_LONG_LAST_GOAL_ACHIEVE_TIMESTAMP)

        val jsonArrayString = SharePrefUtil.getInstance(context).getString(PREF_STRING_COMPLETE_DAYS_TIME_LIST, "")
        if (!TextUtils.isEmpty(jsonArrayString)) {
            try {
                val jsonArray = JSONArray(jsonArrayString)
                for (i in 0 until jsonArray.length()) {
                    targetCompleteDaysTimestampSet.add(jsonArray.getInt(i))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        updateTodayComboCompleteDay()
        updateAchieveData(context)
    }

    fun getAchieveModelByType(achieveType: AchieveType): AchieveModel {
        for (achieveModel in achieveModelList) {
            if (achieveModel.achieveType == achieveType) {
                return achieveModel
            }
        }
        return AchieveModel()
    }

    fun addStudyTime(context: Context, studyTime: Long) {
        if (studyTime > TimeUtil.TIMESTAMP_ONE_DAY) {
            return
        }
        totalStudyTime += studyTime

        if (TimeUtil.isSameDay(TimeUtil.getNowTimestamp(), lastStudyTimestamp)) {
            todayStudyTime += studyTime
        } else {
            todayStudyTime = studyTime
        }
        lastStudyTimestamp = TimeUtil.getNowTimestamp()

        if (todayStudyTime > goalStudyTime && !TimeUtil.isSameDay(TimeUtil.getNowTimestamp(), lastGoalAchieveTimestamp)) {
            goalAchieveTimes++
            lastGoalAchieveTimestamp = TimeUtil.getNowTimestamp()

            SharePrefUtil.getInstance(context).setInt(PREF_INT_GOAL_ACHIEVE_TIMES, goalAchieveTimes)
            SharePrefUtil.getInstance(context).setLong(PREF_LONG_LAST_GOAL_ACHIEVE_TIMESTAMP, lastGoalAchieveTimestamp)
        }

        SharePrefUtil.getInstance(context).setLong(PREF_LONG_TOTAL_STUDY_TIME, totalStudyTime)
        SharePrefUtil.getInstance(context).setLong(PREF_LONG_TODAY_STUDY_TIME, todayStudyTime)
        SharePrefUtil.getInstance(context).setLong(PREF_LONG_LAST_STUDY_TIMESTAMP, lastStudyTimestamp)
    }

    fun updateAchieveData(context: Context): AchieveModel? {
        var changedAchieveModel: AchieveModel? = null
        var isLevelUpdate = false // 是否升级level
        var totalLevelSum = 0 // 目前level总数(四种成就总数)

        val mathSupermanAchieveModel = getAchieveModel(AchieveType.MATH_SUPERMAN)
        if (mathSupermanAchieveModel != null) {
            val judgeLevelValue = MathDataRepository.getInstance(context).getGroupCompleteCount()
            var level = 0
            for (i in ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY.indices) {
                if (judgeLevelValue < ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY[i]) {
                    level = i
                    break
                }
                level = i + 1
            }
            if (level == ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY.size) {
                mathSupermanAchieveModel.nextLevelNeed = 0
                mathSupermanAchieveModel.progress = 1f
            } else {
                mathSupermanAchieveModel.nextLevelNeed = ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY[level]
                mathSupermanAchieveModel.progress = 1.0f * (judgeLevelValue - ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY[level - 1]) / (ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY[level] - ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY[level - 1])
            }
            if (mathSupermanAchieveModel.level != level) { // level升级了
                mathSupermanAchieveModel.level = level
                changedAchieveModel = mathSupermanAchieveModel
                isLevelUpdate = true
//                BigQueryAnalyticsUtil.logAchieveTime(TimeUtil.getUseDays(context), "MS$level")
            }
            mathSupermanAchieveModel.value = judgeLevelValue
            totalLevelSum += mathSupermanAchieveModel.level - 1
        }

        val tickTockAchieveModel = getAchieveModel(AchieveType.TICK_TOCK)
        if (tickTockAchieveModel != null) {
            val judgeLevelValue = totalStudyTime / TimeUtil.TIMESTAMP_ONE_MINUTE
            var level = 0
            for (i in ACHIEVE_TICK_TOCK_LEVEL_ARRAY.indices) {
                if (judgeLevelValue < ACHIEVE_TICK_TOCK_LEVEL_ARRAY[i]) {
                    level = i
                    break
                }
                level = i + 1
            }
            if (level == ACHIEVE_TICK_TOCK_LEVEL_ARRAY.size) {
                tickTockAchieveModel.nextLevelNeed = 0
                tickTockAchieveModel.progress = 1f
            } else {
                tickTockAchieveModel.nextLevelNeed = ACHIEVE_TICK_TOCK_LEVEL_ARRAY[level]
                tickTockAchieveModel.progress = 1.0f * (judgeLevelValue - ACHIEVE_TICK_TOCK_LEVEL_ARRAY[level - 1]) / (ACHIEVE_TICK_TOCK_LEVEL_ARRAY[level] - ACHIEVE_TICK_TOCK_LEVEL_ARRAY[level - 1])
            }
            if (tickTockAchieveModel.level != level) { // level升级了
                tickTockAchieveModel.level = level
                changedAchieveModel = tickTockAchieveModel
                isLevelUpdate = true
            }
            tickTockAchieveModel.value = judgeLevelValue.toInt()
            totalLevelSum += tickTockAchieveModel.level - 1
        }

        val bigWinnerAchieveModel = getAchieveModel(AchieveType.BIG_WINNER)
        if (bigWinnerAchieveModel != null) {
            val judgeLevelValue = MathDataRepository.getInstance(context).availableSetIndex
            var level = 0
            for (i in ACHIEVE_BIG_WINNER_LEVEL_ARRAY.indices) {
                if (judgeLevelValue < ACHIEVE_BIG_WINNER_LEVEL_ARRAY[i]) {
                    level = i
                    break
                }
                level = i + 1
            }
            if (level == ACHIEVE_BIG_WINNER_LEVEL_ARRAY.size) {
                bigWinnerAchieveModel.nextLevelNeed = 0
                bigWinnerAchieveModel.progress = 1f
            } else {
//                val thisLevelGroupCount = CommonGenerateUtil.getSetMaxGroupIndex(judgeLevelValue) + 3
                val thisLevelGroupCount = 3
                val currentGroupCount = if (MathDataRepository.getInstance(context).availableGroupIndex == MathGroupModel.TEST_INDEX) {
//                    CommonGenerateUtil.getSetMaxGroupIndex(judgeLevelValue) + 3
                    3
                } else {
                    MathDataRepository.getInstance(context).availableGroupIndex + 1
                }
                bigWinnerAchieveModel.nextLevelNeed = ACHIEVE_BIG_WINNER_LEVEL_ARRAY[level]
                bigWinnerAchieveModel.progress = 1.0f * currentGroupCount / thisLevelGroupCount
            }
            if (bigWinnerAchieveModel.level != level) { // level升级了
                bigWinnerAchieveModel.level = level
                changedAchieveModel = bigWinnerAchieveModel
                isLevelUpdate = true
            }
            bigWinnerAchieveModel.value = judgeLevelValue + 1
            totalLevelSum += bigWinnerAchieveModel.level - 1
        }

        val goalAchieveModel = getAchieveModel(AchieveType.GOAL_ACHIEVED)
        if (goalAchieveModel != null) {
            val judgeLevelValue = goalAchieveTimes
            var level = 0
            for (i in ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY.indices) {
                if (judgeLevelValue < ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY[i]) {
                    level = i
                    break
                }
                level = i + 1
            }
            if (level == ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY.size) {
                goalAchieveModel.nextLevelNeed = 0
                goalAchieveModel.progress = 1f
            } else {
                goalAchieveModel.nextLevelNeed = ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY[level]
                goalAchieveModel.progress = 1.0f * (judgeLevelValue - ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY[level - 1]) / (ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY[level] - ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY[level - 1])
            }
            if (goalAchieveModel.level != level) {
                goalAchieveModel.level = level
                changedAchieveModel = goalAchieveModel
                isLevelUpdate = true
            }
            goalAchieveModel.value = judgeLevelValue
            totalLevelSum += goalAchieveModel.level - 1
        }
        if (changedAchieveModel != null) {
            saveAchieveModelList(context)
        }
//        if (isLevelUpdate) { // 成就升级
//            BigQueryAnalyticsUtil.logAchieveTime(TimeUtil.getUseDays(context), "升$totalLevelSum" + "个Level")
//        }
        return changedAchieveModel
    }

    private fun getAchieveModel(achieveType: AchieveType): AchieveModel? {
        for (achieveModel in achieveModelList) {
            if (achieveType == achieveModel.achieveType) {
                return achieveModel
            }
        }
        return null
    }

    private fun saveAchieveModelList(context: Context) {
        if (achieveModelList.size == 0) {
            return
        }
        try {
            val jsonArray = JSONArray()
            for (achieveModel in achieveModelList) {
                jsonArray.put(achieveModel.toJson())
            }
            val jsonString = jsonArray.toString()
            SharePrefUtil.getInstance(context).setString(PREF_STRING_ACHIEVE_MODEL_LIST_JSON, jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getAchieveModelListFromPref(context: Context): ArrayList<AchieveModel> {
        val list = ArrayList<AchieveModel>(4)
        try {
            val jsonString = SharePrefUtil.getInstance(context).getString(PREF_STRING_ACHIEVE_MODEL_LIST_JSON)
            if (TextUtils.isEmpty(jsonString)) {
                list.add(AchieveModel(AchieveType.MATH_SUPERMAN))
                list.add(AchieveModel(AchieveType.TICK_TOCK))
                list.add(AchieveModel(AchieveType.BIG_WINNER))
                list.add(AchieveModel(AchieveType.GOAL_ACHIEVED))
                saveAchieveModelList(context)
            } else {
                val jsonArray = JSONArray(jsonString)
                for (i in 0 until jsonArray.length()) {
                    list.add(AchieveModel.fromJson(jsonArray.getJSONObject(i)))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun updateTodayComboCompleteDay() {
        val list = ArrayList<Int>(targetCompleteDaysTimestampSet)
        list.sortDescending()

        var comboDay = 0

        val todayFormatInt = TimeUtil.getYearMonthDayFormatInt()
        if (!targetCompleteDaysTimestampSet.contains(todayFormatInt)) {
            list.add(todayFormatInt)
            list.sortDescending()
        } else {
            comboDay = 1
        }

        for (i in 1 until list.size) {
            if (TimeUtil.getDayFormatIntervalDays(list[i - 1], list[i]) <= 1) {
                comboDay++
            } else {
                break
            }
        }
        todayCompleteDays = comboDay
    }

    fun addCompleteDays(context: Context) {
        val dayFormatInt = TimeUtil.getYearMonthDayFormatInt()
        if (targetCompleteDaysTimestampSet.contains(dayFormatInt)) {
            return
        }
        targetCompleteDaysTimestampSet.add(dayFormatInt)
        val jsonArray = JSONArray()
        for (day in targetCompleteDaysTimestampSet) {
            jsonArray.put(day)
        }
        SharePrefUtil.getInstance(context).setString(PREF_STRING_COMPLETE_DAYS_TIME_LIST, jsonArray.toString())

        updateTodayComboCompleteDay()
    }

    fun getLongestComboCompleteDay(): Int {
        if (targetCompleteDaysTimestampSet.isEmpty()) {
            return 0
        }

        val list = ArrayList<Int>(targetCompleteDaysTimestampSet)
        list.sortDescending()

        var comboDay = 1
        var maxComboDay = 1

        for (i in 1 until list.size) {
            if (TimeUtil.getDayFormatIntervalDays(list[i - 1], list[i]) <= 1) {
                comboDay++
            } else {
                comboDay = 1
            }
            if (comboDay > maxComboDay) {
                maxComboDay = comboDay
            }
        }
        return maxComboDay
    }

    fun getTotalCompleteDayCount() = targetCompleteDaysTimestampSet.size

    fun isThisDayComplete(dayFormatInt: Int): Boolean = targetCompleteDaysTimestampSet.contains(dayFormatInt)

    fun isCanShowCompletePage(): Boolean {
        if (TimeUtil.isToday(lastShowCompletePageTimestamp)) {
            return false
        }
        return true
    }

    fun setShowedCompletePage(context: Context) {
        lastShowCompletePageTimestamp = TimeUtil.getNowTimestamp()
        SharePrefUtil.getInstance(context).setLong(PREF_LONG_LAST_SHOW_COMPLETE_PAGE_TIMESTAMP, lastShowCompletePageTimestamp)
    }

    fun debugAddLevel(context: Context, achieveType: AchieveType) {
        val achieveModel = getAchieveModel(achieveType)
        if (achieveModel != null) {
            val currentLevel = achieveModel.level

            when (achieveModel.achieveType) {
                AchieveType.MATH_SUPERMAN -> {
                    if (currentLevel >= ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY.size) {
                        return
                    }
                    val currentValue = achieveModel.value
                    val nextLevelNeed = ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY[currentLevel]
                    val needAdd = nextLevelNeed - currentValue
                    MathDataRepository.getInstance(context).addGroupCompleteCount(context, 0, 0, needAdd)
                }
                AchieveType.TICK_TOCK -> {
                    if (currentLevel >= ACHIEVE_TICK_TOCK_LEVEL_ARRAY.size) {
                        return
                    }
                    val currentValue = achieveModel.value
                    val nextLevelNeed = ACHIEVE_TICK_TOCK_LEVEL_ARRAY[currentLevel]
                    val needAdd = nextLevelNeed - currentValue
                    addStudyTime(context, needAdd * TimeUtil.TIMESTAMP_ONE_MINUTE)
                }
                AchieveType.BIG_WINNER -> {
                    if (currentLevel >= ACHIEVE_BIG_WINNER_LEVEL_ARRAY.size) {
                        return
                    }
                    val nextLevelNeed = ACHIEVE_BIG_WINNER_LEVEL_ARRAY[currentLevel]
                    MathDataRepository.getInstance(context).setAvailableSetIndex(context, nextLevelNeed, 0)
                }
                AchieveType.GOAL_ACHIEVED -> {
                    if (currentLevel >= ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY.size) {
                        return
                    }
                    val nextLevelNeed = ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY[currentLevel]
                    goalAchieveTimes = nextLevelNeed
                    SharePrefUtil.getInstance(context).setInt(PREF_INT_GOAL_ACHIEVE_TIMES, goalAchieveTimes)
                }
            }
        }
    }

    fun debugSubLevel(context: Context, achieveType: AchieveType) {
        val achieveModel = getAchieveModel(achieveType)
        if (achieveModel != null) {
            val currentLevel = achieveModel.level
            if (currentLevel <= 1) {
                return
            }
            when (achieveModel.achieveType) {
                AchieveType.MATH_SUPERMAN -> {
                    val nextLevelNeed = ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY[currentLevel - 2]
                    MathDataRepository.getInstance(context).resetGroupCompleteTimes(context)
                    MathDataRepository.getInstance(context).addGroupCompleteCount(context, 0, 0, nextLevelNeed)
                    ViewStateUpdateHelper.getInstance().groupFinishedUpdateProgressFragment = true
                }
                AchieveType.TICK_TOCK -> {
                    val nextLevelNeed = ACHIEVE_TICK_TOCK_LEVEL_ARRAY[currentLevel - 2]
                    totalStudyTime = nextLevelNeed * TimeUtil.TIMESTAMP_ONE_MINUTE
                    todayStudyTime = totalStudyTime
                    SharePrefUtil.getInstance(context).setLong(PREF_LONG_TOTAL_STUDY_TIME, totalStudyTime)
                    SharePrefUtil.getInstance(context).setLong(PREF_LONG_TODAY_STUDY_TIME, todayStudyTime)
                }
                AchieveType.BIG_WINNER -> {
                    val nextLevelNeed = ACHIEVE_BIG_WINNER_LEVEL_ARRAY[currentLevel - 2]
                    MathDataRepository.getInstance(context).setAvailableSetIndex(context, nextLevelNeed, 0)
                }
                AchieveType.GOAL_ACHIEVED -> {
                    val nextLevelNeed = ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY[currentLevel - 2]
                    goalAchieveTimes = nextLevelNeed
                    SharePrefUtil.getInstance(context).setInt(PREF_INT_GOAL_ACHIEVE_TIMES, goalAchieveTimes)
                }
            }
        }
    }

    fun debugAddOrCancelCompleteDays(context: Context, dayTimestamp: Long) {
        val dayFormatInt = TimeUtil.getYearMonthDayFormatInt(dayTimestamp)

        if (targetCompleteDaysTimestampSet.contains(dayFormatInt)) {
            targetCompleteDaysTimestampSet.remove(dayFormatInt)
        } else {
            targetCompleteDaysTimestampSet.add(dayFormatInt)
        }

        val jsonArray = JSONArray()
        for (day in targetCompleteDaysTimestampSet) {
            jsonArray.put(day)
        }
        SharePrefUtil.getInstance(context).setString(PREF_STRING_COMPLETE_DAYS_TIME_LIST, jsonArray.toString())

        updateTodayComboCompleteDay()
    }

    companion object {
        private const val DEFAULT_GOAL_STUDY_TIME = 5 * TimeUtil.TIMESTAMP_ONE_MINUTE

        val ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY = arrayOf(0, 3, 7, 10, 15, 20, 30, 50, 125)
        val ACHIEVE_TICK_TOCK_LEVEL_ARRAY = arrayOf(0, 20, 40, 60, 120, 180, 300, 420, 720)
        val ACHIEVE_BIG_WINNER_LEVEL_ARRAY = arrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15)
        val ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY = arrayOf(0, 1, 2, 3, 7, 10, 20, 30, 60)

        private const val PREF_STRING_ACHIEVE_MODEL_LIST_JSON = "ps_amlj"
        private const val PREF_LONG_TOTAL_STUDY_TIME = "pl_ttst"
        private const val PREF_LONG_TODAY_STUDY_TIME = "pl_tdst"
        private const val PREF_LONG_LAST_STUDY_TIMESTAMP = "pl_lst"
        private const val PREF_INT_GOAL_ACHIEVE_TIMES = "pi_gat"
        private const val PREF_LONG_LAST_GOAL_ACHIEVE_TIMESTAMP = "pl_lgat"
        private const val PREF_STRING_COMPLETE_DAYS_TIME_LIST = "ps_cdtl"
        private const val PREF_LONG_LAST_SHOW_COMPLETE_PAGE_TIMESTAMP = "pl_lscpt"

        @Volatile
        private var instance: AchieveRepository? = null

        fun getInstance(context: Context): AchieveRepository {
            return instance ?: synchronized(this) {
                instance ?: AchieveRepository(context).also { instance = it }
            }
        }
    }
}