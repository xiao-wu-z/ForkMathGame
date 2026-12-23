package com.example.forkmathgame.utils.feedback


import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.example.forkmathgame.R
import com.example.forkmathgame.utils.AppUtil
import com.example.forkmathgame.utils.PermissionUtil
import com.example.forkmathgame.utils.common.APPFileProvider
import java.util.*

object FeedbackUtil {
    private const val APP_FEEDBACK_EMAIL = "mathgamefeedback@gmail.com"
    private const val PACKAGE_GMAIL = "com.google.android.gm"
    private const val PACKAGE_EMAIL_APP = "com.android.email"

    fun sendFeedback(context: Activity, feedbackContent: String) {
        val feedbackSB = StringBuilder(feedbackContent)
        feedbackSB.append("\n\n")
        feedbackSB.append(context.getString(R.string.feedback_mail_text))
        feedbackSB.append("(App ${getAppVersionCode(context)}")
        feedbackSB.append(", Model " + Build.MODEL)
        feedbackSB.append(", OS v" + Build.VERSION.RELEASE)
        feedbackSB.append(", Screen ")
        feedbackSB.append(context.resources.displayMetrics.widthPixels.toString() + "x" + context.resources.displayMetrics.heightPixels)
        feedbackSB.append(", ")
        val locale = context.resources.configuration.locale
        feedbackSB.append(locale.language + " _ " + locale.country)
        feedbackSB.append(", ")
        feedbackSB.append(TimeZone.getDefault().getDisplayName(false, TimeZone.SHORT))
        feedbackSB.append(")")

        val feedbackEmailTitle = context.getString(R.string.td_feedback_email_title, context.getString(R.string.math_game_app_name))
        try {
            val intent = Intent(Intent.ACTION_SEND_MULTIPLE)
            intent.type = "application/octet-stream"
            intent.putExtra(Intent.EXTRA_EMAIL, arrayOf(APP_FEEDBACK_EMAIL))
            intent.putExtra(Intent.EXTRA_SUBJECT, feedbackEmailTitle)
            intent.putExtra(Intent.EXTRA_TEXT, feedbackSB.toString())

            val logFileUriList = ArrayList<Uri>()
            if (PermissionUtil.isHaveStoragePermissions(context)) {
                val logFile = LogUtil.getLogFile(context)
                if (logFile.exists()) {
                    val logFileUri = FileProvider.getUriForFile(context, APPFileProvider.authority(context), logFile)
                    logFileUriList.add(logFileUri)
                }

                intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, logFileUriList)
            }
            if (AppUtil.isThisAppInstalled(context, PACKAGE_GMAIL)) {
                intent.setPackage(PACKAGE_GMAIL)
            } else if (AppUtil.isThisAppInstalled(context, PACKAGE_EMAIL_APP)) {
                intent.setPackage(PACKAGE_EMAIL_APP)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            try {
                val intent = Intent(Intent.ACTION_SEND_MULTIPLE)
                intent.type = "application/octet-stream"
                intent.putExtra(Intent.EXTRA_EMAIL, arrayOf(APP_FEEDBACK_EMAIL))
                intent.putExtra(Intent.EXTRA_SUBJECT, feedbackEmailTitle)
                intent.putExtra(Intent.EXTRA_TEXT, feedbackSB.toString())

                val logFileUriList = ArrayList<Uri>()
                if (PermissionUtil.isHaveStoragePermissions(context)) {
                    val logFile = LogUtil.getLogFile(context)
                    if (logFile.exists()) {
                        if (Build.VERSION.SDK_INT >= 24) {
                            val logFileUri = FileProvider.getUriForFile(context, APPFileProvider.authority(context), logFile)
                            logFileUriList.add(logFileUri)
                        } else {
                            logFileUriList.add(Uri.fromFile(logFile))
                        }
                    }
                    intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, logFileUriList)
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            } catch (e: Error) {
                e.printStackTrace()
            }
        } catch (e: Error) {
            e.printStackTrace()
        }
    }

    fun getAppVersionCode(context: Context): String {
        try {
            val properties = Properties()
            properties.load(context.assets.open("config.properties"))
            if (properties.containsKey("version")) {
                return "v" + context.packageManager.getPackageInfo(context.packageName, 0).versionName + properties.getProperty("version")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (e: Error) {
            e.printStackTrace()
        }
        return ""
    }
}