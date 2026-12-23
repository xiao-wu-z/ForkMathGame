package com.example.forkmathgame.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PersistableBundle
import androidx.annotation.RequiresPermission
import com.example.forkmathgame.data.repo.UserDataRepository
import com.example.forkmathgame.utils.TimeUtil
import java.util.Calendar
import kotlin.math.abs

object ReminderUtil {
    private const val ACTION_REMIND = "com.example.forkmathgame.reminder"

    private const val REMIND_JOB_ID = 10

    private const val EXTRA_REMINDER_TIMESTAMP = "e_rt"

    fun resetReminder(context: Context) {
        try {
            cancelReminder(context)
            setReminder(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setReminder(context: Context) {
        val reminderTimestamp = getNextReminderTimestamp(context)
        if (reminderTimestamp <= 0) {
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val remindInterval: Long = reminderTimestamp - TimeUtil.getNowTimestamp()
            if (remindInterval <= 0) {
                return
            }
            UserDataRepository.getInstance(context).setLastReceiveReminderTimestamp(context, reminderTimestamp)
            val componentName = ComponentName(context, ReminderJobService::class.java)
            val bundle = PersistableBundle()
            bundle.putLong(EXTRA_REMINDER_TIMESTAMP, reminderTimestamp)
            val jobInfo = JobInfo.Builder(REMIND_JOB_ID, componentName)
                .setExtras(bundle)
                .setMinimumLatency(remindInterval)
                .build()
            val jobScheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
            jobScheduler.schedule(jobInfo)
        } else {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent()
            intent.action = ACTION_REMIND
            intent.putExtra(EXTRA_REMINDER_TIMESTAMP, reminderTimestamp)
            val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)
            alarmManager[AlarmManager.RTC_WAKEUP, reminderTimestamp] = pendingIntent
        }
    }

    private fun cancelReminder(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val jobScheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
            jobScheduler.cancelAll()
        } else {
            val intent = Intent()
            intent.action = ACTION_REMIND
            val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun receiveReminder(context: Context) {
        if (!judgeIsReminderAvailable(context, TimeUtil.getNowTimestamp())) {
            return
        }
        UserDataRepository.getInstance(context).setLastReceiveReminderTimestamp(context, TimeUtil.getNowTimestamp())
        NotificationsHelper.getInstance(context).showReminderNotification(context)
        resetReminder(context)
    }

    private fun judgeIsReminderAvailable(
        context: Context,
        nowTimestamp: Long
    ): Boolean {
        if (!isNeedSetReminder(context)) {
            return false
        }
        if (abs(nowTimestamp - UserDataRepository.getInstance(context).lastReceiveReminderTimestamp ) > 20 * TimeUtil.TIMESTAMP_ONE_HOUR) {
            return false
        }
        return true
    }

    private fun isNeedSetReminder(context: Context): Boolean = UserDataRepository.getInstance(context).isOpenReminder
            && UserDataRepository.getInstance(context).alarmTimestamp >= 0
            && UserDataRepository.getInstance(context).reminderRepeatDaysString.isNotEmpty()

    private fun getNextReminderTimestamp(context: Context): Long {
        val reminderTimestampList = ArrayList<Long>()
        val alarmTimestamp = UserDataRepository.getInstance(context).alarmTimestamp

        val hour = (alarmTimestamp / TimeUtil.TIMESTAMP_ONE_HOUR).toInt()
        val minute = (alarmTimestamp % TimeUtil.TIMESTAMP_ONE_HOUR / TimeUtil.TIMESTAMP_ONE_MINUTE).toInt()
        val reminderRepeatDayString = UserDataRepository.getInstance(context).reminderRepeatDaysString

        val calendar = Calendar.getInstance()
        val nowTimestamp = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        for (i in 0..8) {
            val weekDay = calendar.get(Calendar.DAY_OF_WEEK) - 1
            if (reminderRepeatDayString.contains(weekDay.toString())) {
                reminderTimestampList.add(calendar.timeInMillis)
            }
            calendar.add(Calendar.DAY_OF_WEEK, 1)
        }
        for (l in reminderTimestampList) {
            if (l > nowTimestamp) {
                return l
            }
        }
        return -1
    }
}