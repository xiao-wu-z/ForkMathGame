package com.example.forkmathgame.view.npv

import android.content.Context
import android.graphics.Typeface
import androidx.annotation.StringRes

class NumberPickerViewUtil {
    companion object{
        fun setTypeface(context: Context, numberPickerView: NumberPickerView, @StringRes fontResId: Int) {
            val fontString = context.getString(fontResId)
            val typeface = Typeface.create(fontString, Typeface.NORMAL)
            numberPickerView.setContentTextTypeface(typeface)
        }

        fun setDisplay24HourFormatValue(numberPickerView: NumberPickerView, min: Int, max: Int) {
            setDisplayValue(numberPickerView, Array(max - min + 1) {
                if (it + min < 10) {
                    "0${it + min}"
                } else {
                    (it + min).toString()
                }
            })
        }

        fun setDisplayMinuteValue(numberPickerView: NumberPickerView, min: Int, max: Int) {
            setDisplayValue(numberPickerView, Array(max - min + 1) {
                if (it + min < 10) {
                    "0${it + min}"
                } else {
                    (it + min).toString()
                }
            })
        }

        fun setDisplayValue(numberPickerView: NumberPickerView, min: Int, max: Int) {
            setDisplayValue(numberPickerView, Array(max - min + 1) { (it + min).toString() })
        }

        fun setDisplayValue(numberPickerView: NumberPickerView, values: Array<String>) {
            numberPickerView.displayedValues = values
            numberPickerView.minValue = 0
            numberPickerView.maxValue = values.size - 1
        }
    }
}