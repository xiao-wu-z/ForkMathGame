package com.example.forkmathgame.utils.common

import android.content.Context
import android.content.SharedPreferences

class SharePrefUtil(context: Context) {
    private var prefs: SharedPreferences = context.getSharedPreferences(PREF_FILE_NAME, Context.MODE_PRIVATE)


    fun getBoolean(key: String, defaultValue: Boolean = false) = prefs.getBoolean(key, defaultValue)

    fun getInt(key: String, defaultValue: Int = 0) = prefs.getInt(key, defaultValue)

    fun getFloat(key: String, defaultValue: Float = 0F) = prefs.getFloat(key, defaultValue)

    fun getString(key: String, defaultValue: String = "") = prefs.getString(key, defaultValue) ?: ""

    fun getLong(key: String, defaultValue: Long = 0L) = prefs.getLong(key, defaultValue)

    fun setBoolean(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()

    fun setInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()

    fun setFloat(key: String, value: Float) = prefs.edit().putFloat(key, value).apply()

    fun setString(key: String, value: String) = prefs.edit().putString(key, value).apply()

    fun setLong(key: String, value: Long) = prefs.edit().putLong(key, value).apply()

    fun isContainKey(key: String) = prefs.contains(key)

    fun removeKey(key: String) = prefs.edit().remove(key).commit()

    fun getPrefs(): SharedPreferences {
        return prefs
    }

    fun clearData() {
        prefs.edit().clear().apply()
    }

    companion object{
        private const val PREF_FILE_NAME = "prefs3"

        @Volatile
        private var instance: SharePrefUtil? = null

        fun getInstance(context: Context): SharePrefUtil {
            return instance?: synchronized(this) {
                instance?: SharePrefUtil(context.applicationContext).also { instance = it }
            }
        }
    }
}