package com.example.forkmathgame.utils

import android.content.Context
import java.util.*
import kotlin.math.abs
import kotlin.math.roundToInt

object TimeUtil {
    const val TIMESTAMP_ONE_SECOND = 1000L
    const val TIMESTAMP_ONE_MINUTE = 60 * TIMESTAMP_ONE_SECOND
    const val TIMESTAMP_ONE_HOUR = 60 * TIMESTAMP_ONE_MINUTE
    const val TIMESTAMP_ONE_DAY = 24 * TIMESTAMP_ONE_HOUR

    fun getNowTimestamp(): Long = System.currentTimeMillis()

    fun isSameDay(timestampOne: Long, timestampTwo: Long): Boolean {
        val calendarOne = Calendar.getInstance()
        calendarOne.timeInMillis = timestampOne
        val calendarTwo = Calendar.getInstance()
        calendarTwo.timeInMillis = timestampTwo

        if (calendarOne.get(Calendar.DAY_OF_YEAR) != calendarTwo.get(Calendar.DAY_OF_YEAR)) {
            return false
        }
        if (calendarOne.get(Calendar.MONTH) != calendarTwo.get(Calendar.MONTH)) {
            return false
        }
        return calendarOne.get(Calendar.YEAR) == calendarTwo.get(Calendar.YEAR)
    }

    fun isToday(timestampOne: Long): Boolean {
        return isSameDay(timestampOne, getNowTimestamp())
    }

    fun getTodayRemainTimestamp(): Long {
        val calendar = getZeroCalendar()
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        return calendar.timeInMillis - getNowTimestamp()
    }

    private fun getZeroCalendar(calendar: Calendar? = null): Calendar {
        val thisCalendar = calendar ?: Calendar.getInstance()
        thisCalendar.set(Calendar.HOUR_OF_DAY, 0)
        thisCalendar.set(Calendar.MINUTE, 0)
        thisCalendar.set(Calendar.SECOND, 0)
        thisCalendar.set(Calendar.MILLISECOND, 0)
        return thisCalendar
    }

    //20180805
    fun getYearMonthDayFormatInt(timestamp: Long? = null): Int {
        val calendar = Calendar.getInstance()
        if (timestamp != null) {
            calendar.timeInMillis = timestamp
        }
        return calendar.get(Calendar.YEAR) * 10000 + (calendar.get(Calendar.MONTH) + 1) * 100 + calendar.get(Calendar.DAY_OF_MONTH)
    }

    fun getDayFormatIntervalDays(dayFormatIntValue1: Int, dayFormatIntValue2: Int): Int {
        val value1Calendar = getZeroCalendar()
        value1Calendar.set(Calendar.YEAR, dayFormatIntValue1 / 10000)
        value1Calendar.set(Calendar.MONTH, dayFormatIntValue1 % 10000 / 100 - 1)
        value1Calendar.set(Calendar.DAY_OF_MONTH, dayFormatIntValue1 % 100)

        val value2Calendar = getZeroCalendar()
        value2Calendar.set(Calendar.YEAR, dayFormatIntValue2 / 10000)
        value2Calendar.set(Calendar.MONTH, dayFormatIntValue2 % 10000 / 100 - 1)
        value2Calendar.set(Calendar.DAY_OF_MONTH, dayFormatIntValue2 % 100)
        return abs(1.0 * (value2Calendar.timeInMillis - value1Calendar.timeInMillis) / TIMESTAMP_ONE_DAY).roundToInt()
    }

//    /**
//     * @return 从第一次安装到现在使用了多少天 (每过24小时算一天)
//     */
//    fun getUseDays(context: Context): Int = getDayDifference(getNowTimestamp(), MathDataRepository.getInstance(context).appFirstInstallTime) + 1
//
//    /**
//     * @return 从第一次安装到现在使用了多少周
//     */
//    fun getUseWeeks(context: Context): Int = getWeekDifference(getNowTimestamp(), MathDataRepository.getInstance(context).appFirstInstallTime) + 1

    /**
     * @return 两个Timestamp的天数差
     */
    private fun getDayDifference(l1: Long, l2: Long): Int = ((l1 - l2) / TIMESTAMP_ONE_DAY).toInt()

    /**
     * @return 两个Timestamp的周数差
     */
    private fun getWeekDifference(l1: Long, l2: Long): Int = ((l1 - l2) / (TIMESTAMP_ONE_DAY * 7)).toInt()

}