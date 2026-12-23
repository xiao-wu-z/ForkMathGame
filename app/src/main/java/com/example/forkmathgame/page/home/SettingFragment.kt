package com.example.forkmathgame.page.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SwitchCompat
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.forkmathgame.base.BaseFragment
import com.example.forkmathgame.data.repo.UserDataRepository
import com.example.forkmathgame.databinding.FragmentSettingBinding
import com.example.forkmathgame.page.home.dialog.FeedbackDialog
import com.example.forkmathgame.page.setting.ReminderActivity
import com.example.forkmathgame.utils.LanguageUtil
import com.example.forkmathgame.utils.TimeStringUtil
import com.example.forkmathgame.utils.feedback.FeedbackUtil


class SettingFragment : BaseFragment() {
    private lateinit var soundSC: SwitchCompat
    private lateinit var reminderBG: ConstraintLayout
    private lateinit var languageBG: ConstraintLayout
    private lateinit var feedbackBG: ConstraintLayout
    private lateinit var policyBG: ConstraintLayout
    private val binding get() = _binding!!

    var _binding: FragmentSettingBinding? = null



    override fun initData() {

    }

    override fun initView() {
        soundSC = binding.scSounds
        reminderBG = binding.reminderBg
        languageBG = binding.languageBg
        feedbackBG = binding.feedbackBg
        policyBG = binding.policyBg

        reminderBG.setOnClickListener {
            activity?.let { context ->
                ReminderActivity.actionStart(context)
            }
        }

        languageBG.setOnClickListener {
            activity?.let {
                LanguageUtil.changeAppLanguage(it)
                updateLanguageText()
            }
        }

        feedbackBG.setOnClickListener {
            showFeedBackDialog()
        }

        updateLanguageText()

    }

    private fun updateLanguageText() {
        activity?.let {
            binding.tvLanguage.text = LanguageUtil.getLanguageText(it)
        }
    }

    private fun updateReminderTime() {
        activity?.let { context ->
            binding.tvReminder.text = if (UserDataRepository.getInstance(context).isOpenReminder && UserDataRepository.getInstance(context).alarmTimestamp >= 0) {
                TimeStringUtil.getReminderString(context, UserDataRepository.getInstance(context).alarmTimestamp)
            } else {
                ""
            }
        }
    }

    private fun showFeedBackDialog() {
        FeedbackDialog.getInstance(object : FeedbackDialog.OnItemClickListener {
            override fun onSubmitItemClick(feedback: String) {
                activity?.let {
                    FeedbackUtil.sendFeedback(it, feedback)
                }
            }
        }).show(childFragmentManager)
    }

    override fun getLayoutRes(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToParent: Boolean
    ): View {
        _binding = FragmentSettingBinding.inflate(inflater, container, attachToParent)
        return binding.root
    }
}