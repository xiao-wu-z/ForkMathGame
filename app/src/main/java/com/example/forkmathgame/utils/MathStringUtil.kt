package com.example.forkmathgame.utils
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.text.SpannableString
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.text.style.ImageSpan
import android.text.style.StyleSpan
import com.example.forkmathgame.R

object MathStringUtil {
    fun getComboCorrectTextSpanned(context: Context, timeString: String): Spanned {
        val rawString = context.resources.getString(R.string.combo_correct_x)
        val beginPosition = rawString.indexOf("%s")
        val replacedString = rawString.replace("%s", timeString)

        val spannableString = SpannableString(replacedString)
        spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#36CD6B")), beginPosition, beginPosition + timeString.length, 0)
        return spannableString
    }

    fun getWrongResultWithIconSpanned(context: Context, rawString: String): Spanned {
        val retrofitString = "$rawString "
        val spannableString = SpannableString(retrofitString)
        spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#F63D31")), 0, rawString.length, 0)

        val drawable = context.getDrawable(R.drawable.vector_ic_wrong)
        drawable?.let {
            it.setBounds(0, 0, it.intrinsicWidth, it.intrinsicHeight)
            spannableString.setSpan(WrongAnswerImageSpan(it), retrofitString.length - 1, retrofitString.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return spannableString
    }

    fun getHowManyTenBoldSpanned(context: Context, valueString: String, stringID: Int): Spanned {
        val rawString = context.resources.getString(stringID)
        val beginPosition = rawString.indexOf("%s")
        val replacedString = rawString.replace("%s", valueString)

        val spannableString = SpannableString(replacedString)
//        spannableString.setSpan(AbsoluteSizeSpan(context.resources.getDimension(R.dimen.dp_40).toInt(), false), beginPosition, beginPosition + valueString.length, 0)
        spannableString.setSpan(StyleSpan(Typeface.BOLD), beginPosition, beginPosition + valueString.length, 0)
        return spannableString
    }

    fun getEquationWithQuestionMaskTextSpanned(string: String): Spanned {
        val spannableString = SpannableString(string)
        if (string.contains("?")) {
            val index = string.indexOf("?")
            spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#095FFE")), index, index + 1, 0)
        }
        return spannableString
    }

    fun getEquationWithQuestionMaskTextSpanned(string: String, indexes: List<Pair<Int, Int>>): Spanned {
        val spannableString = SpannableString(string)
        for ((startIndex, endIndex) in indexes) {
            spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#095FFE")), startIndex, endIndex, 0)
        }
        return spannableString
    }

    fun getEquationWithAnswerTextSpanned(string: String, answer: String): Spanned {
        var spannableString = SpannableString(string)
        if (string.contains("?")) {
            val index = string.indexOf("?")
            var endIndex = index + 1
            if (!TextUtils.isEmpty(answer)) {
                spannableString = SpannableString(string.replace("?", answer))
                endIndex = index + answer.length
            }
            spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#095FFE")), index, endIndex, 0)
        }
        return spannableString
    }

    fun getHpRestoreTimeTextSpanned(context: Context, remainTimestamp: Long): Spanned {
        val hour = remainTimestamp / TimeUtil.TIMESTAMP_ONE_HOUR
        val minute = remainTimestamp % TimeUtil.TIMESTAMP_ONE_HOUR / TimeUtil.TIMESTAMP_ONE_MINUTE
        val second = remainTimestamp % TimeUtil.TIMESTAMP_ONE_MINUTE / TimeUtil.TIMESTAMP_ONE_SECOND

        val timeStringBuilder = StringBuilder()
        if (hour != 0L) {
            timeStringBuilder.append(hour).append("h ")
        }
        if (minute != 0L) {
            timeStringBuilder.append(minute).append("m ")
        }
        if (second != 0L) {
            timeStringBuilder.append(second).append("s ")
        }
        val timeString = timeStringBuilder.trimEnd().toString()
        val rawString = context.resources.getString(R.string.next_heart_in_x)
        val beginPosition = rawString.indexOf("%s")
        val replacedString = rawString.replace("%s", timeString)

        val spannableString = SpannableString(replacedString)
        spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#FB4628")), beginPosition, beginPosition + timeString.length, 0)
        return spannableString
    }

    fun getDrawableStringSpanned(context: Context, text: String, drawable: Drawable, replaceString: String, sp: Float): SpannableString? {
        return try {
            val start = text.indexOf(replaceString)
            val spannableString = SpannableString(text)
            if (start < 0) {
                return spannableString
            }
            drawable.setBounds(0, 0, sp.toInt(), sp.toInt())
            val imageSpan = ImageSpan(drawable)
            spannableString.setSpan(imageSpan, start, start + replaceString.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
            spannableString
        } catch (e: Exception) {
            SpannableString(text)
        }
    }

    fun getMathSupperManBetterThanTextSpanned(rawString: String, formatString: String): Spanned {
        val spannableString = SpannableString(rawString)
        val index = rawString.indexOf(formatString)
        if (index != -1) {
            spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#36CD6B")), index, index + formatString.length, 0)
            spannableString.setSpan(StyleSpan(Typeface.BOLD), index, index + formatString.length, 0)
        }
        return spannableString
    }

    fun getCalendarXDaysStreakTextSpanned(context: Context, days: Int): Spanned {
        val rawString = if (days == 1) {
            context.resources.getString(R.string.one_day_streak)
        } else {
            context.resources.getString(R.string.x_day_streak)
        }
        val beginPosition = rawString.indexOf("%s")
        val replacedString = rawString.replace("%s", days.toString())

        val spannableString = SpannableString(replacedString)
        spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#41BD3F")), beginPosition, beginPosition + days.toString().length, 0)
        return spannableString
    }
}

