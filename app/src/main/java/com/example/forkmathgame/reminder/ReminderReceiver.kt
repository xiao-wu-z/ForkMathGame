package com.example.forkmathgame.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver: BroadcastReceiver() {
    @androidx.annotation.RequiresPermission(android.Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(p0: Context?, p1: Intent?) {
        try {
            p0?.let {
                ReminderUtil.receiveReminder(p0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}