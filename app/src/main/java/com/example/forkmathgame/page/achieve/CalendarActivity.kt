package com.example.forkmathgame.page.achieve

import android.content.Context
import android.content.Intent
import android.view.View
import androidx.appcompat.widget.AppCompatTextView
import com.example.forkmathgame.R
import com.example.forkmathgame.base.BaseActivity
import com.example.forkmathgame.data.repo.AchieveRepository
import com.example.forkmathgame.databinding.ActivityCalendarLayoutBinding
import com.example.forkmathgame.utils.MathStringUtil

class CalendarActivity: BaseActivity() {

    private lateinit var binding: ActivityCalendarLayoutBinding
    private lateinit var totalTV: AppCompatTextView
    private lateinit var longestComboTV: AppCompatTextView
    private lateinit var completeDaysTV: AppCompatTextView

    override fun initData() {
        AchieveRepository.getInstance(this).updateTodayComboCompleteDay()
    }

    override fun initView() {
        totalTV = binding.tvTotalCount
        longestComboTV = binding.tvLongestComboCount
        completeDaysTV = binding.tvCompleteDays

        totalTV.text = AchieveRepository.getInstance(this).getTotalCompleteDayCount().toString()
        longestComboTV.text = AchieveRepository.getInstance(this).getLongestComboCompleteDay().toString()
        val completeDays = AchieveRepository.getInstance(this).todayCompleteDays
        completeDaysTV.text = if (completeDays == 0) {
            getString(R.string.x_day_streak, "0")
        } else {
            MathStringUtil.getCalendarXDaysStreakTextSpanned(this, completeDays)
        }

        binding.ivClose.setOnClickListener {
            finish()
        }
    }

    override fun getLayoutRes(): View {
        binding = ActivityCalendarLayoutBinding.inflate(layoutInflater)
        return binding.root
    }

    companion object {
        fun actionStart(context: Context) {
            val intent = Intent(context, CalendarActivity::class.java)
            context.startActivity(intent)
        }
    }
}
