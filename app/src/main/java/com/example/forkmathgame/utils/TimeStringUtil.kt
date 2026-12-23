package com.example.forkmathgame.utils

import android.content.Context
import android.text.format.DateFormat
import com.example.forkmathgame.R
import com.example.forkmathgame.utils.AppUtil
import com.example.forkmathgame.utils.TimeUtil
import java.text.SimpleDateFormat
import java.util.*

object TimeStringUtil {
    fun getWeekAbbrList(context: Context): List<String> {
        val dayNameList = ArrayList<String>(7)
        dayNameList.add(context.resources.getString(R.string.bed_sunday))
        dayNameList.add(context.resources.getString(R.string.bed_monday))
        dayNameList.add(context.resources.getString(R.string.bed_tuesday))
        dayNameList.add(context.resources.getString(R.string.bed_wednesday))
        dayNameList.add(context.resources.getString(R.string.bed_thursday))
        dayNameList.add(context.resources.getString(R.string.bed_friday))
        dayNameList.add(context.resources.getString(R.string.bed_saturday))
        return dayNameList
    }

    fun getWeekList(context: Context): List<String> {
        val dayNameList = ArrayList<String>(7)
        dayNameList.add(context.resources.getString(R.string.sunday))
        dayNameList.add(context.resources.getString(R.string.monday))
        dayNameList.add(context.resources.getString(R.string.tuesday))
        dayNameList.add(context.resources.getString(R.string.wednesday))
        dayNameList.add(context.resources.getString(R.string.thursday))
        dayNameList.add(context.resources.getString(R.string.friday))
        dayNameList.add(context.resources.getString(R.string.saturday))
        return dayNameList
    }

    //本年：May 非本年 2017-05
    fun getCalendarTitleMonthString(context: Context, timestamp: Long): String {
        val nowCalendar = Calendar.getInstance()
        val resultCalendar = Calendar.getInstance()
        resultCalendar.timeInMillis = timestamp

        return if (nowCalendar.get(Calendar.YEAR) == resultCalendar.get(Calendar.YEAR)) {
            val simpleDateFormat = SimpleDateFormat(DateFormat.getBestDateTimePattern(context.resources.configuration.locale, "MMMM"), context.resources.configuration.locale)
            simpleDateFormat.format(Date(timestamp))
        } else {
            getYearAndMonthFormatString(timestamp, LanguageUtil.getLocale(context))
        }
    }

    fun getReminderString(context: Context, timestamp: Long): String {
        val hour = timestamp / TimeUtil.TIMESTAMP_ONE_HOUR
        val minute = timestamp % TimeUtil.TIMESTAMP_ONE_HOUR / TimeUtil.TIMESTAMP_ONE_MINUTE

        val hourString: String = if (AppUtil.is24HourFormat(context)) {
            hour.toString()
        } else {
            if (hour > 12) {
                if (hour - 12 < 10) {
                    "0${hour - 12}"
                } else {
                    "${hour - 12}"
                }
            } else {
                if (hour < 10) {
                    "0$hour"
                } else {
                    "$hour"
                }
            }
        }
        val minuteString = if (minute < 10) {
            "0$minute"
        } else {
            minute.toString()
        }
        val unitString = if (AppUtil.is24HourFormat(context)) {
            ""
        } else {
            if (hour >= 12) {
                "pm"
            } else {
                "am"
            }
        }
        return if (unitString.isEmpty()) {
            "$hourString:$minuteString"
        } else {
            "$hourString:$minuteString $unitString"
        }
    }


    private fun getYearAndMonthFormatString(timestamp: Long, local: Locale): String {
        val simpleDateFormat = if (arrayOf("mk", "sq", "ur", "iw", "in").contains(local.language)) {
            SimpleDateFormat("MM yyyy", local)
        } else {
            getYearAndMonthFormatByLocal(local)
        }
        return simpleDateFormat.format(Date(timestamp))
    }

    private fun getYearAndMonthFormatByLocal(local: Locale): SimpleDateFormat {
        val pattern = DateFormat.getBestDateTimePattern(local, "MMM")
        val format = when (local.language) {
            "ko" -> {
                "yyyy년 M월"
            }
            "ja" -> {
                "yyyy年M月"
            }
            "zh" -> {
                "yyyy年M月"
            }
            "ru" -> {
                "MM.yyyy"
            }
            "pt" -> {
                if ("PT" == local.country) {
                    "MM/yyyy"
                } else {
                    "$pattern 'de' yyyy"
                }
            }
            "sr" -> {
                "$pattern yyyy."
            }
            "bg" -> {
                "MM.yyyy 'г.'"
            }
            "uk" -> {
                "MM yyyy"
            }
            "pl" -> {
                "MM.yyyy"
            }
            "hu" -> {
                "yyyy. $pattern"
            }
            "mk" -> {
                "$pattern yyyy 'г.'"
            }
            "hr" -> {
                "$pattern yyyy."
            }
            "cs" -> {
                "M. yyyy"
            }
            "fi" -> {
                "M. yyyy"
            }
            else -> {
                "$pattern yyyy"
            }
        }
        return SimpleDateFormat(format, local)
    }
}