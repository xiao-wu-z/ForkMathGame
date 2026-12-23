package com.example.forkmathgame.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.appcompat.app.AlertDialog
import com.example.forkmathgame.utils.common.SharePrefUtil
import java.util.*

@SuppressLint("ApplySharedPref")
class LanguageUtil {

    companion object {
        private const val PREF_INT_APP_LANGUAGE_INDEX = "pi_ali"

        private val APP_LANGUAGE_NAME_LIST = arrayOf(
            "English", // en
            "العربية", // ar
            "Deutsch", // de
            "Español", // es
            "Français", // fr
            "Indonesia", // in
            "Italiano", // it
            "日本語", // ja
            "Melayu",// ms 马来语
            "Português", // pt
            "Русский", // ru
            "Việt",// vi
            "简体中文",
            "繁體中文"
        )

        fun changeAppLanguage(activity: Activity) {
            try {
                val languageIndex = SharePrefUtil.getInstance(activity).getInt(PREF_INT_APP_LANGUAGE_INDEX, getDefaultLanguageIndex(activity))

                AlertDialog.Builder(activity).setSingleChoiceItems(APP_LANGUAGE_NAME_LIST, languageIndex) { dialog, which ->
                    run {
                        changeAppLanguage(activity, which)
                        dialog.dismiss()
                        AppUtil.restartApp(activity)
                    }
                }.show()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun getLanguageText(context: Context): String {
            val languageIndex = SharePrefUtil.getInstance(context).getInt(PREF_INT_APP_LANGUAGE_INDEX, getDefaultLanguageIndex(context))
            if (languageIndex in APP_LANGUAGE_NAME_LIST.indices) {
                return APP_LANGUAGE_NAME_LIST[languageIndex]
            }
            return ""
        }

        fun getLanguageIndex(context: Context): Int {
            return SharePrefUtil.getInstance(context).getInt(PREF_INT_APP_LANGUAGE_INDEX, getDefaultLanguageIndex(context))
        }

        fun isFrenchUser(context: Context): Boolean {
            val locale = getLocale(context)
            val language = locale.language.lowercase()
            return "fr" == language
        }

        fun isSpanishUser(context: Context): Boolean {
            val locale = getLocale(context)
            val language = locale.language.lowercase()
            return "es" == language
        }

        fun isEnglishUser(context: Context): Boolean {
            val locale = getLocale(context)
            val language = locale.language.lowercase()
            return "en" == language
        }

        fun isChineseUser(context: Context): Boolean {
            val locale = getLocale(context)
            val language = locale.language.lowercase()
            return "zh" == language
        }

        fun isRtlUser(context: Context): Boolean {
            val locale = getLocale(context)
            val language = locale.language.lowercase()
            return "ar" == language
        }

        private fun changeAppLanguage(context: Context, index: Int) {
            try {
                val configuration = context.resources.configuration
                configuration.locale = getLocale(index)

                val prefs = SharePrefUtil.getInstance(context).getPrefs()
                val editor = prefs.edit()
                editor.putInt(PREF_INT_APP_LANGUAGE_INDEX, index)
                editor.commit()

                context.resources.updateConfiguration(configuration, null)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun changeLanguageWithContext(context: Context, index: Int): Context {
            var newContext = context
            try {
                val locale = getLocale(index)
                val configuration = newContext.resources.configuration
                configuration.setLocale(locale)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    newContext = newContext.createConfigurationContext(configuration)
                }
                newContext.resources.updateConfiguration(configuration, null)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return newContext
        }

        private fun getLocale(index: Int): Locale = when (index) {
            0 -> Locale.ENGLISH
            1 -> Locale("ar")
            2 -> Locale.GERMANY
            3 -> Locale("es")
            4 -> Locale.FRENCH
            5 -> Locale("in", "ID")
            6 -> Locale.ITALY
            7 -> Locale("ja")
            8 -> Locale("ms")
            9 -> Locale("pt")
            10 -> Locale("ru")
            11 -> Locale("vi")
            12 -> Locale.SIMPLIFIED_CHINESE
            13 -> Locale.TAIWAN
            else -> Locale.getDefault()
        }

        private fun getDefaultLanguageIndex(context: Context): Int {
            val locale = getLocale(context)
            val language = locale.language.lowercase()
            val country = locale.country.lowercase()
            return if ("ar" == language) {
                1
            } else if ("de" == language && "de" == country) {
                2
            } else if ("es" == language) {
                3
            } else if ("fr" == language) {
                4
            } else if ("in" == language && "id" == country) {
                5
            } else if ("it" == language && "it" == country) {
                6
            } else if ("ja" == language) {
                7
            } else if ("ms" == language) {
                8
            } else if ("pt" == language) {
                9
            } else if ("ru" == language) {
                10
            } else if ("vi" == language) {
                11
            } else if ("zh" == language && "cn" == country) {
                12
            } else if ("zh" == language && "tw" == country) {
                13
            } else {
                0
            }
        }

        fun getLocale(context: Context): Locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0]
        } else {
            context.resources.configuration.locale
        }
    }
}