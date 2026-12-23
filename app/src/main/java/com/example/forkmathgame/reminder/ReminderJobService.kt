package com.example.forkmathgame.reminder

import android.Manifest
import android.app.job.JobParameters
import android.app.job.JobService
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission

@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
class ReminderJobService: JobService() {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onStartJob(params: JobParameters?): Boolean {
        ReminderUtil.receiveReminder(this)
        jobFinished(params, false)
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        return false
    }
}