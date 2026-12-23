package com.example.forkmathgame.utils.common

import android.content.Context

object DimensionUtil {
    private var statusBarHeight: Int? = null

    fun screenWidthDps(context: Context): Int {
        return pxTodp(context, screenWidthPixels(context).toFloat())
    }

    fun screenHeightDps(context: Context): Int {
        return pxTodp(context, screenHeightPixels(context).toFloat())
    }

    fun screenWidthPixels(context: Context): Int {
        return context.resources.displayMetrics.widthPixels
    }

    fun screenHeightPixels(context: Context): Int {
        return context.resources.displayMetrics.heightPixels
    }

    fun dpTopx(context: Context, dpValue: Float): Int {
        val scale = context.resources.displayMetrics.density
        return (dpValue * scale + 0.5).toInt()
    }

    fun pxTodp(context: Context, pxValue: Float): Int {
        val scale = context.resources.displayMetrics.density
        return (pxValue / scale + 0.5).toInt()
    }

    fun getStatusBarHeight(context: Context): Int {
        if (statusBarHeight != null) {
            return statusBarHeight as Int
        }
        statusBarHeight = dpTopx(context, 25f)
        try {
            val resourceId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
            if (resourceId != 0) {
                statusBarHeight = context.resources.getDimensionPixelSize(resourceId)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return statusBarHeight as Int
    }
}