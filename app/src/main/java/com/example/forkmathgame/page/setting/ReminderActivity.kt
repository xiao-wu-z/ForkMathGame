package com.example.forkmathgame.page.setting

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import com.example.forkmathgame.base.BaseActivity
import com.example.forkmathgame.data.repo.UserDataRepository
import com.example.forkmathgame.databinding.ActivityReminderLayoutBinding
import com.example.forkmathgame.utils.AppUtil
import com.example.forkmathgame.view.npv.NumberPickerView
import androidx.core.graphics.toColorInt
import com.example.forkmathgame.R
import com.example.forkmathgame.reminder.ReminderUtil
import com.example.forkmathgame.utils.TimeStringUtil
import com.example.forkmathgame.utils.TimeUtil
import com.example.forkmathgame.view.npv.NumberPickerViewUtil
import java.util.Calendar

class ReminderActivity: BaseActivity() {

    val requestNotifyPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        grant ->
            if (grant) {
                UserDataRepository.getInstance(this).setIsOpenReminder(this, true)
                reminderSC.isChecked = true
                updateReminderTimeView()
                ReminderUtil.resetReminder(this)
            } else {
                UserDataRepository.getInstance(this).setIsOpenReminder(this, false)
                reminderSC.isChecked = false
            }

    }

    private lateinit var binding: ActivityReminderLayoutBinding

    private lateinit var hourNPV: NumberPickerView
    private lateinit var minuteNPV: NumberPickerView
    private lateinit var amOrPmNPV: NumberPickerView

    private lateinit var reminderSC: SwitchCompat
    private lateinit var repeatDaysTV: AppCompatTextView
    private lateinit var interruptNPVView: View

    private var is24hTimeFormat = false
    override fun initData() {
        is24hTimeFormat = AppUtil.is24HourFormat(this)
    }

    override fun initView() {
        hourNPV = binding.npvHour
        minuteNPV = binding.npvMinute
        amOrPmNPV = binding.npvAmPm
        reminderSC = binding.scReminder
        repeatDaysTV = binding.tvRepeatDays
        interruptNPVView = binding.viewInterruptNpv

        if (!hasNotificationPermission(this)) {
            UserDataRepository.getInstance(this).setIsOpenReminder(this, false)
        }
        reminderSC.isChecked = UserDataRepository.getInstance(this).isOpenReminder
        updateReminderTimeView()

        reminderSC.setOnCheckedChangeListener { _, checked ->
            if (checked) {
                if (!hasNotificationPermission(this)) {
                    requestNotifyPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    UserDataRepository.getInstance(this).setIsOpenReminder(this, true)
                }
            } else {
                UserDataRepository.getInstance(this).setIsOpenReminder(this, false)
            }
            updateReminderTimeView()
            ReminderUtil.resetReminder(this)
        }
        binding.ivClose.setOnClickListener { finish() }
        interruptNPVView.setOnClickListener {  }

        binding.clRepeatBg.setOnClickListener {
            showSelectReminderDaysDialog()
        }

        initNPV()
        updateReminderTimeView()

        updateReminderDaysTV()
    }

    override fun getLayoutRes(): View {
        binding = ActivityReminderLayoutBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onResume() {
        if (!hasNotificationPermission(this)) {
            UserDataRepository.getInstance(this).setIsOpenReminder(this, false)
        }
        super.onResume()
    }

    override fun onPause() {
        onTimeSelected()
        super.onPause()
    }

    private fun showSelectReminderDaysDialog() {
        SelectReminderDialog.getInstance(object : SelectReminderDialog.OnButtonClickListener {
            override fun onPositiveBTClick(daysList: List<Int>) {
                UserDataRepository.getInstance(this@ReminderActivity).setReminderRepeatDays(this@ReminderActivity,
                    daysList as ArrayList<Int>
                )
                updateReminderDaysTV()
            }
        }).show(supportFragmentManager)
    }

    private fun onTimeSelected() {
        var hours = 0
        var minuets = 0

        hourNPV.let {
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

        minuteNPV.let {
            minuets = it.value
        }

        if (UserDataRepository.getInstance(this).alarmTimestamp != hours * TimeUtil.TIMESTAMP_ONE_HOUR + minuets * TimeUtil.TIMESTAMP_ONE_MINUTE) {
            UserDataRepository.getInstance(this).setAlarmTimestamp(this, hours, minuets)
            ReminderUtil.resetReminder(this)
        }
    }

    private fun initNPV() {
        hourNPV.let {
            NumberPickerViewUtil.setTypeface(this, it, R.string.roboto_medium)
            if (is24hTimeFormat) {
                NumberPickerViewUtil.setDisplay24HourFormatValue(it, 0, 23)
            } else {
                NumberPickerViewUtil.setDisplayValue(it, 1, 12)
            }
        }
        minuteNPV.let {
            NumberPickerViewUtil.setTypeface(this, it, R.string.roboto_medium)
            NumberPickerViewUtil.setDisplayMinuteValue(it, 0, 59)
        }
        if (is24hTimeFormat) {
            amOrPmNPV.visibility = View.GONE
        } else {
            amOrPmNPV.let {
                NumberPickerViewUtil.setTypeface(this, it, R.string.roboto_medium)
                NumberPickerViewUtil.setDisplayValue(it, arrayOf(this.getString(R.string.am), this.getString(R.string.pm)))
            }
        }

        var hour: Int
        var minutes: Int
        if (UserDataRepository.getInstance(this).alarmTimestamp < 0) {
            hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            minutes = Calendar.getInstance().get(Calendar.MINUTE)
            minutes = if (minutes > 30) 30 else 0
        } else {
            hour = (UserDataRepository.getInstance(this).alarmTimestamp / TimeUtil.TIMESTAMP_ONE_HOUR).toInt()
            minutes = (UserDataRepository.getInstance(this).alarmTimestamp % TimeUtil.TIMESTAMP_ONE_HOUR / TimeUtil.TIMESTAMP_ONE_MINUTE).toInt()
        }

        minuteNPV.value = minutes
        if (is24hTimeFormat) {
            hourNPV.value = hour
        } else {
            when {
                hour == 0 -> {
                    hourNPV.value = 11
                    amOrPmNPV.value = 0
                }
                hour == 12 -> {
                    hourNPV.value = 11
                    amOrPmNPV.value = 1
                }
                hour > 12 -> {
                    hourNPV.value = hour - 13
                    amOrPmNPV.value = 1
                }
                else -> {
                    hourNPV.value = hour - 1
                    amOrPmNPV.value = 0
                }
            }
        }
        if (!is24hTimeFormat) {
            hourNPV.setOnValueChangeListenerInScrolling { _, oldVal, newVal ->
                if ((oldVal == 11 && newVal == 0) || (oldVal == 0 && newVal == 11)) {
                    amOrPmNPV.value = if (amOrPmNPV.value == 0) {
                        1
                    } else {
                        0
                    }
                }
            }
        }
    }

    private fun updateReminderDaysTV() {
        val stringBuilder = StringBuilder()
        val dayNameList = TimeStringUtil.getWeekList(this)
        for (i in 0 until 7) {
            if (UserDataRepository.getInstance(this).reminderRepeatDaysString.contains(i.toString())) {
                if (stringBuilder.isNotEmpty()) {
                    stringBuilder.append(",${dayNameList[i]}")
                } else {
                    stringBuilder.append(dayNameList[i])
                }
            }
        }
        repeatDaysTV.text = stringBuilder.toString()
    }

    private fun updateReminderTimeView() {
        if (UserDataRepository.getInstance(this).isOpenReminder) {
            interruptNPVView.visibility = View.GONE
            hourNPV.alpha = 1f
            minuteNPV.alpha = 1f
            amOrPmNPV.alpha = 1f

            hourNPV.setDividerColor("#36CD6B".toColorInt())
            minuteNPV.setDividerColor("#36CD6B".toColorInt())
            amOrPmNPV.setDividerColor("#36CD6B".toColorInt())
        } else {
            interruptNPVView.visibility = View.VISIBLE
            hourNPV.alpha = 0.5f
            minuteNPV.alpha = 0.5f
            amOrPmNPV.alpha = 0.5f

            hourNPV.setDividerColor("#FFFFFF".toColorInt())
            minuteNPV.setDividerColor("#FFFFFF".toColorInt())
            amOrPmNPV.setDividerColor("#FFFFFF".toColorInt())
        }
    }

    private fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
        } else {
            return true
        }
    }

    companion object {
        fun actionStart(context: Context) {
            val intent = Intent(context, ReminderActivity::class.java)
            context.startActivity(intent)
        }
    }
}