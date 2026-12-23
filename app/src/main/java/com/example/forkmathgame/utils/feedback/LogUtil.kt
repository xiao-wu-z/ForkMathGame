package com.example.forkmathgame.utils.feedback

import android.content.Context
import com.example.forkmathgame.utils.common.APPFileProvider

import java.io.*
import java.util.*

object LogUtil {
    private const val SPACE_LIMIT = 5000

    fun logToFile(context: Context, content: String) {
        var fileOutputStream: FileOutputStream? = null
        try {
            val logFile = getLogFile(context)
            if (logFile.exists()) {
                fileOutputStream = FileOutputStream(logFile, true)
                fileOutputStream.write("${getCurTimeString()} ".toByteArray())
                fileOutputStream.write("$content\n".toByteArray())
                fileOutputStream.flush()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (e: Error) {
            e.printStackTrace()
        } finally {
            fileOutputStream?.close()
        }
    }

    fun getLogFile(context: Context): File {
        try {
            checkLogFileSize(context)
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (e: Error) {
            e.printStackTrace()
        }
        return File(getLogFileDirPath(context) + "/crash.log")
    }

    private fun getLogFileDirPath(context: Context): String {
        val storageContext = APPFileProvider.getDeviceProtectedStorageContext(context)
        val file = File(storageContext.cacheDir.absolutePath + "/crash/")

        if (!file.exists()) {
            file.mkdirs()
        }
        return file.absolutePath
    }

    private fun checkLogFileSize(context: Context) {
        val logFile = File(getLogFileDirPath(context) + "/crash.log")
        if (logFile.exists()) {
            var fileInputStream: FileInputStream? = null
            try {
                fileInputStream = FileInputStream(logFile)
                val size = fileInputStream.available()
                if (size / 1024 > SPACE_LIMIT) {
                    logFile.delete()
                    logFile.createNewFile()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } catch (e: Error) {
                e.printStackTrace()
            } finally {
                fileInputStream?.close()
            }
        } else {
            logFile.createNewFile()
        }
    }

    private fun getCurTimeString(): String {
        val calendar = Calendar.getInstance()
        return "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH) + 1}-${calendar.get(Calendar.DAY_OF_MONTH)} ${calendar.get(Calendar.HOUR_OF_DAY)}:${calendar.get(Calendar.MINUTE)}:${calendar.get(Calendar.SECOND)}"
    }

    fun clearLog(context: Context) {
        try {
            val logFile = getLogFile(context)
            logFile.delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getLogString(context: Context): String {
        val logFile = getLogFile(context)
        val logStringBuilder = StringBuilder()
        var bufferedReader: BufferedReader? = null
        try {
            bufferedReader = BufferedReader(FileReader(logFile))
            var tempString: String? = null

            tempString = bufferedReader.readLine()
            while (tempString != null) {
                logStringBuilder.append(tempString).append("\n")
                tempString = bufferedReader.readLine()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
        return logStringBuilder.toString()
    }
}