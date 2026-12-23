package com.example.forkmathgame.page.home.dialog

import android.content.Context
import android.view.View
import com.example.forkmathgame.R
import com.example.forkmathgame.base.BaseBottomSheetDialog
import com.example.forkmathgame.utils.AppUtil
import com.example.forkmathgame.view.AnimImageView
import com.example.forkmathgame.view.npv.NumberPickerView
import com.example.forkmathgame.view.npv.NumberPickerViewUtil
import java.util.*

class AlarmBottomDialog(context: Context, private val listener: OnTimeSelectedListener) : BaseBottomSheetDialog(context) {
    private var hourNPV: NumberPickerView? = null
    private var minuteNPV: NumberPickerView? = null
    private var amOrPmNPV: NumberPickerView? = null
    private val is24hTimeFormat = AppUtil.is24HourFormat(context)

    private var animDogIV: AnimImageView? = null
    private var initialHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    private var initialMinute = Calendar.getInstance().get(Calendar.MINUTE)

    fun setView() {
        setCancelable(true)
        setContentView(R.layout.layout_bottom_dialog_alarm)

        hourNPV = findViewById(R.id.npv_hour)
        minuteNPV = findViewById(R.id.npv_minute)
        amOrPmNPV = findViewById(R.id.npv_am_pm)

        findViewById<View>(R.id.tv_bt_done)?.setOnClickListener {
            onTimeSelected()
            dismissMe()
        }
        findViewById<View>(R.id.tv_bt_skip)?.setOnClickListener {
            listener.onCancel()
            dismissMe()
        }
        initNPV()

        animDogIV = findViewById(R.id.aiv_top)
        animDogIV?.setAnimResources(arrayListOf(R.drawable.pic_anim_bottom_dialog_dog_open_eyes, R.drawable.pic_anim_bottom_dialog_dog_close_eyes, R.drawable.pic_anim_bottom_dialog_dog_open_eyes), arrayListOf(1500, 200, 1500))
    }

    private fun initNPV() {
        hourNPV?.let {
            NumberPickerViewUtil.setTypeface(context, it, R.string.roboto_medium)
            if (is24hTimeFormat) {
                NumberPickerViewUtil.setDisplay24HourFormatValue(it, 0, 23)
            } else {
                NumberPickerViewUtil.setDisplayValue(it, 1, 12)
            }
        }
        minuteNPV?.let {
            NumberPickerViewUtil.setTypeface(context, it, R.string.roboto_medium)
            NumberPickerViewUtil.setDisplayMinuteValue(it, 0, 59)
        }
        if (is24hTimeFormat) {
            amOrPmNPV?.visibility = View.GONE
        } else {
            amOrPmNPV?.let {
                NumberPickerViewUtil.setTypeface(context, it, R.string.roboto_medium)
                NumberPickerViewUtil.setDisplayValue(it, arrayOf(context.getString(R.string.am), context.getString(R.string.pm)))
            }
        }

        val hours = initialHour
        var minutes = initialMinute
        minutes = if (minutes > 30) {
            30
        } else {
            0
        }

        minuteNPV?.value = minutes
        if (is24hTimeFormat) {
            hourNPV?.value = hours
        } else {
            when {
                hours == 0 -> {
                    hourNPV?.value = 11
                    amOrPmNPV?.value = 0
                }
                hours == 12 -> {
                    hourNPV?.value = 11
                    amOrPmNPV?.value = 1
                }
                hours > 12 -> {
                    hourNPV?.value = hours - 13
                    amOrPmNPV?.value = 1
                }
                else -> {
                    hourNPV?.value = hours - 1
                    amOrPmNPV?.value = 0
                }
            }
        }

        if (!is24hTimeFormat) {
            hourNPV?.setOnValueChangeListenerInScrolling { _, oldVal, newVal ->
                if ((oldVal == 11 && newVal == 0) || (oldVal == 0 && newVal == 11)) {
                    amOrPmNPV?.value = if (amOrPmNPV?.value == 0) {
                        1
                    } else {
                        0
                    }
                }
            }
        }
    }

    private fun onTimeSelected() {
        var hours = 0
        var minuets = 0

        hourNPV?.let {
            hours = if (is24hTimeFormat) {
                it.value
            } else {
                if (it.value == 11) {
                    //12
                    if (amOrPmNPV?.value == 1) 12 else 0
                } else {
                    if (amOrPmNPV?.value == 1) it.value + 13 else it.value + 1
                }
            }
        }

        minuteNPV?.let {
            minuets = it.value
        }

        listener.onTimeSelected(hours, minuets, hours != initialHour || minuets != initialMinute)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animDogIV?.destroy()
    }

    interface OnTimeSelectedListener {
        fun onTimeSelected(hour: Int, minute: Int, isEdit: Boolean)
        fun onCancel()
    }

    companion object {
        fun getInstance(context: Context, listener: OnTimeSelectedListener): AlarmBottomDialog {
            val instance = AlarmBottomDialog(context, listener)
            instance.setView()
            return instance
        }
    }
}