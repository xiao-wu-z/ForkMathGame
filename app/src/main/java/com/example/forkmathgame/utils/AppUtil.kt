package com.example.forkmathgame.utils

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.text.format.DateFormat
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import com.example.forkmathgame.page.SplashActivity
import kotlin.system.exitProcess

object AppUtil {

    fun isThisAppInstalled(context: Context, packageName: String): Boolean {
        try {
            val installedPackageList = context.packageManager.getInstalledPackages(PackageManager.GET_UNINSTALLED_PACKAGES)
            for (packageInfo in installedPackageList) {
                if (!packageInfo.packageName.isNullOrEmpty() && packageName == packageInfo.packageName) {
                    return true
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (e: Error) {
            e.printStackTrace()
        }
        return false
    }

    fun is24HourFormat(context: Context) = DateFormat.is24HourFormat(context)

    fun setEditTextFocus(activity: Activity, editText: EditText) {
        editText.postDelayed({
            try {
                editText.isFocusable = true
                editText.isFocusableInTouchMode = true
                editText.requestFocus()
                val obj = activity.getSystemService(Context.INPUT_METHOD_SERVICE)
                if (obj is InputMethodManager) {
                    obj.showSoftInput(editText, 0)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, 100)
    }

    fun restartApp(activity: Activity) {
        SplashActivity.actionStart(activity)
        android.os.Process.killProcess(android.os.Process.myPid())
        exitProcess(0)
    }
}