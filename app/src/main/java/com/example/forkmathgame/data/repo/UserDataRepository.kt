package com.example.forkmathgame.data.repo

import android.content.Context
import android.text.TextUtils
import com.example.forkmathgame.data.enumrate.AgeType
import com.example.forkmathgame.reminder.ReminderUtil
import com.example.forkmathgame.utils.TimeUtil
import com.example.forkmathgame.utils.common.SharePrefUtil

class UserDataRepository(context: Context) {
    var appOpenTimes: Int = 0
        private set
    var ageType: AgeType? = null
        private set
    var isHasSounds: Boolean = true
        private set

    var isShowAlarmDialog = false
        private set
    var alarmTimestamp: Long = -1
        private set
    var isOpenReminder: Boolean = false
        private set
    var reminderRepeatDaysString: String = ""  //"0,1,2,3"
        private set
    var isFirstClickSkipAnswer: Boolean = false
        private set
    var isFirstWrongAnswer: Boolean = false
        private set
    var isShowedTestAsk: Boolean = false
        private set
    var isShowedWritingGuide: Boolean = false
        private set
    var isShowedFirstCorrectAnim: Boolean = false
        private set
    var lastSetReminderTimestamp: Long = 0
        private set
    var lastReceiveReminderTimestamp: Long = 0
        private set
    var isBeginner: Boolean = true // 是否第一次学习
        private set
    var isAbUseKeyboard: Boolean = false
        private set

    init {
        appOpenTimes = SharePrefUtil.getInstance(context).getInt(PREF_INT_APP_OPEN_TIMES, 0)

        val ageTypeString = SharePrefUtil.getInstance(context).getString(PREF_STRING_AGE_TYPE, "")
        if (!TextUtils.isEmpty(ageTypeString)) {
            ageType = AgeType.valueOf(ageTypeString)
        }
        isHasSounds = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_HAS_SOUNDS, true)

        isShowAlarmDialog = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_SHOW_ALARM_DIALOG, false)
        alarmTimestamp = SharePrefUtil.getInstance(context).getLong(PREF_LONG_ALARM_TIMESTAMP, -1)
        isOpenReminder = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_OPEN_REMINDER, false)
        reminderRepeatDaysString = SharePrefUtil.getInstance(context).getString(PREF_STRING_REMINDER_REPEAT_DAYS, "0,1,2,3,4,5,6")
        isFirstClickSkipAnswer = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_FIRST_CLICK_SKIP, true)
        isFirstWrongAnswer = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_FIRST_WRONG_ANSWER, true)

        isShowedTestAsk = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_SHOWED_TEST_ASK, false)
        isShowedWritingGuide = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_SHOWED_WRITING_GUIDE, false)
        isShowedFirstCorrectAnim = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_SHOWED_FIRST_CORRECT_ANIM, false)
        lastSetReminderTimestamp = SharePrefUtil.getInstance(context).getLong(PREF_LONG_LAST_SET_REMINDER_TIMESTAMP, 0L)
        lastReceiveReminderTimestamp = SharePrefUtil.getInstance(context).getLong(PREF_LONG_LAST_RECEIVE_REMINDER_TIMESTAMP, 0L)

        isBeginner = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_BEGINNER, true)
        isAbUseKeyboard = SharePrefUtil.getInstance(context).getBoolean(PREF_BOOLEAN_IS_AB_USE_KEYBOARD, false)
    }

    fun setAgeType(context: Context, ageType: AgeType) {
        this.ageType = ageType
        SharePrefUtil.getInstance(context).setString(PREF_STRING_AGE_TYPE, ageType.name)
    }

    fun setIsHasSounds(context: Context, boolean: Boolean) {
        this.isHasSounds = boolean
        SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_HAS_SOUNDS, boolean)
    }

    fun addAppOpenTimes(context: Context) {
        appOpenTimes++
        SharePrefUtil.getInstance(context).setInt(PREF_INT_APP_OPEN_TIMES, appOpenTimes)
    }

    fun setShowedAlarmDialog(context: Context) {
        isShowAlarmDialog = true
        SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_SHOW_ALARM_DIALOG, isShowAlarmDialog)
    }

    fun setAlarmTimestamp(context: Context, hour: Int, minute: Int) {
        ReminderUtil.resetReminder(context)
        alarmTimestamp = hour * TimeUtil.TIMESTAMP_ONE_HOUR + minute * TimeUtil.TIMESTAMP_ONE_MINUTE
        SharePrefUtil.getInstance(context).setLong(PREF_LONG_ALARM_TIMESTAMP, alarmTimestamp)
    }

    fun setIsOpenReminder(context: Context, boolean: Boolean) {
        this.isOpenReminder = boolean
        SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_OPEN_REMINDER, boolean)
    }

    fun setReminderRepeatDays(context: Context, list: ArrayList<Int>) {
        val stringBuilder = StringBuilder()
        for (i in list.indices) {
            if (i == 0) {
                stringBuilder.append(list[i])
            } else {
                stringBuilder.append(",${list[i]}")
            }
        }
        this.reminderRepeatDaysString = stringBuilder.toString()
        SharePrefUtil.getInstance(context).setString(PREF_STRING_REMINDER_REPEAT_DAYS, this.reminderRepeatDaysString)
    }

    fun setIsFirstClickSkipAnswer(context: Context, isFirst: Boolean) {
        this.isFirstClickSkipAnswer = isFirst
        SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_FIRST_CLICK_SKIP, isFirstClickSkipAnswer)
    }

    fun setIsFirstWrongAnswer(context: Context, isFirst: Boolean) {
        this.isFirstWrongAnswer = isFirst
        SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_FIRST_WRONG_ANSWER, isFirstWrongAnswer)
    }

    fun setShowedTestAsk(context: Context) {
        isShowedTestAsk = true
        SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_SHOWED_TEST_ASK, isShowedTestAsk)
    }

    fun setShowedWritingGuide(context: Context) {
        isShowedWritingGuide = true
        SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_SHOWED_WRITING_GUIDE, isShowedWritingGuide)
    }

    fun setShowedFirstCorrectAnim(context: Context) {
        isShowedFirstCorrectAnim = true
        SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_SHOWED_FIRST_CORRECT_ANIM, isShowedFirstCorrectAnim)
    }

    fun setLastReceiveReminderTimestamp(context: Context, timestamp: Long) {
        lastReceiveReminderTimestamp = timestamp
        SharePrefUtil.getInstance(context).setLong(PREF_LONG_LAST_RECEIVE_REMINDER_TIMESTAMP, lastReceiveReminderTimestamp)
    }

    fun setLastSetTimestamp(context: Context, timestamp: Long) {
        lastSetReminderTimestamp = timestamp
        SharePrefUtil.getInstance(context).setLong(PREF_LONG_LAST_SET_REMINDER_TIMESTAMP, lastSetReminderTimestamp)
    }

    fun setIsBeginner(context: Context, boolean: Boolean) {
        this.isBeginner = boolean
        SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_BEGINNER, boolean)
    }

    fun setIsAbUseKeyboard(context: Context) {
        this.isAbUseKeyboard = true
        if (!SharePrefUtil.getInstance(context).isContainKey(PREF_BOOLEAN_IS_AB_USE_KEYBOARD)) {
            SharePrefUtil.getInstance(context).setBoolean(PREF_BOOLEAN_IS_AB_USE_KEYBOARD, true)
        }

    }

    companion object {

        private const val PREF_INT_APP_OPEN_TIMES = "pi_aot"
        private const val PREF_STRING_AGE_TYPE = "ps_at2"
        private const val PREF_BOOLEAN_IS_HAS_SOUNDS = "pb_ishs"

        private const val PREF_BOOLEAN_IS_SHOW_ALARM_DIALOG = "pb_isad"
        private const val PREF_LONG_ALARM_TIMESTAMP = "pl_at"
        private const val PREF_BOOLEAN_IS_OPEN_REMINDER = "pb_ior"
        private const val PREF_STRING_REMINDER_REPEAT_DAYS = "ps_rrd"
        private const val PREF_BOOLEAN_IS_FIRST_CLICK_SKIP = "pb_ifcl"
        private const val PREF_BOOLEAN_IS_FIRST_WRONG_ANSWER = "pb_ifwa"
        private const val PREF_BOOLEAN_IS_SHOWED_TEST_ASK = "pb_ista"
        private const val PREF_BOOLEAN_IS_SHOWED_WRITING_GUIDE = "pb_iswg"
        private const val PREF_BOOLEAN_IS_SHOWED_FIRST_CORRECT_ANIM = "pb_isfca"
        private const val PREF_LONG_LAST_SET_REMINDER_TIMESTAMP = "pl_lsrt"
        private const val PREF_LONG_LAST_RECEIVE_REMINDER_TIMESTAMP = "pl_lrrt"

        private const val PREF_BOOLEAN_IS_BEGINNER = "pb_isbe"
        private const val PREF_BOOLEAN_IS_AB_USE_KEYBOARD = "pb_isabusekey"

        @Volatile
        private var instance: UserDataRepository? = null

        fun getInstance(context: Context): UserDataRepository {
            return instance ?: synchronized(this) {
                instance ?: UserDataRepository(context).also { instance = it }
            }
        }
    }
}