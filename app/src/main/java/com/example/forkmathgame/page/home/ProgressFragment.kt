package com.example.forkmathgame.page.home

import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import com.example.forkmathgame.R
import com.example.forkmathgame.base.BaseFragment
import com.example.forkmathgame.databinding.FragmentProgressBinding
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.forkmathgame.data.repo.MathDataRepository
import com.example.forkmathgame.utils.MathStringUtil
import com.example.forkmathgame.utils.TimeUtil
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.compareTo
import kotlin.time.Duration.Companion.milliseconds
import kotlin.toString
import androidx.core.graphics.toColorInt
import com.example.forkmathgame.Helper.ViewStateUpdateHelper

class ProgressFragment : BaseFragment() {

    private val binding get() = _binding!!

    var _binding: FragmentProgressBinding? = null

    private lateinit var hpIV: AppCompatImageView

    private lateinit var hpTV: AppCompatTextView

    private lateinit var hpClickView: View

    private lateinit var toastBGView: View

    private lateinit var hpToastView: View

    private lateinit var rootSV: ScrollView

    private lateinit var rootSVCL: View

    private lateinit var rootSVCLLL: LinearLayout

    private lateinit var bottomMoreIV: View

    private lateinit var bottomMoreTV: View

    private lateinit var progressBar: ProgressBar

    private lateinit var popDialogView: View

    private lateinit var popDialogTitleTV: AppCompatTextView

    private lateinit var popDialogContentTV: AppCompatTextView

    private lateinit var popDialogActionTV: AppCompatTextView

    private lateinit var groupCompleteTimesTV: AppCompatTextView

    private val hpToastFullHpView: View by lazy { hpToastView.findViewById<View>(R.id.cl_full_hp) }

    private val hpToastLeftHpView: View by lazy { hpToastView.findViewById<View>(R.id.cl_left_hp) }

    private val hpToastLeftHpTitleTV: AppCompatTextView by lazy { hpToastLeftHpView.findViewById<AppCompatTextView>(R.id.tv_heart_left_title) }

    private val hpToastLeftHpHintTV: AppCompatTextView by lazy { hpToastLeftHpView.findViewById<AppCompatTextView>(R.id.tv_heart_left_hint) }

    private val hpToastLeftReviewBGView: View by lazy { hpToastLeftHpView.findViewById<View>(R.id.view_bg_review) }

    private var isHPFull = false

    private var isFirstShowing = true

    private var hpRestoreJob: Job? = null

    private var isViewInited = true

    private var isIAmShowingInvokedBeforeViewInited = false

    private val mathViewLayoutRes = arrayListOf<Int>(
        R.layout.layout_math_set_group_6,
        R.layout.layout_math_set_group_9
    )


    override fun initData() {
    }

    override fun initView() {
        hpIV = binding.ivHp
        hpTV = binding.tvHpCount
        hpClickView = binding.viewHpClickHelp
        toastBGView = binding.viewToastBg
        hpToastView = binding.layoutHpExplanationToast.root
        bottomMoreIV = binding.ivBottomMore
        bottomMoreTV = binding.tvBottomMore
        rootSV = binding.svRoot
        rootSVCL = binding.clRoot
        rootSVCLLL = binding.llRoot
        progressBar = binding.progressBar
        popDialogView = binding.llPopDialog
        popDialogTitleTV = binding.tvPopTitle
        popDialogActionTV = binding.tvBtPopAction
        popDialogContentTV = binding.tvPopContent
        groupCompleteTimesTV = binding.tvCrownCount

        hpClickView.setOnClickListener {
            if (isHpExplanationViewShowed()) {
                hideHpExplanationView()
            } else {
                showHpExplanationView()
            }
        }

        rootSVCL.setOnClickListener {
            if (popDialogView.isVisible) {
                popDialogView.visibility = View.GONE
            }
        }

        toastBGView.setOnClickListener {
            hideHpExplanationView()
        }

        findMathView()
    }

    override fun iAmShow() {
        super.iAmShow()
        if (!isViewInited) {
            isIAmShowingInvokedBeforeViewInited = true
            return
        }
        isIAmShowingInvokedBeforeViewInited = false
        activity?.let {
            groupCompleteTimesTV.text = MathDataRepository.getInstance(it).getGroupCompleteCount().toString()
        }
        if (ViewStateUpdateHelper.getInstance().progressNeedCheckHP) {
            ViewStateUpdateHelper.getInstance().progressNeedCheckHP = false
            activity?.let {
                if (MathDataRepository.getInstance(it).remainingHP == 0) {
                    showHpExplanationView()
                }
            }
        }

        activity?.let {
            isHPFull = MathDataRepository.getInstance(it).remainingHP == MathDataRepository.MAX_HP
        }
        updateHpView()
    }

    private fun showHpExplanationView() {
        activity?.let { context ->
            hpToastView.visibility = View.VISIBLE
            toastBGView.visibility = View.VISIBLE
            if (MathDataRepository.getInstance(context).remainingHP == MathDataRepository.MAX_HP) {
                hpToastFullHpView.visibility = View.VISIBLE
                hpToastLeftHpView.visibility = View.GONE
            } else {
                hpToastLeftHpHintTV.visibility = View.VISIBLE
                hpToastFullHpView.visibility = View.GONE

                if (MathDataRepository.getInstance(context).remainingHP == 0) {
                    val heartDrawable = ContextCompat.getDrawable(context, R.drawable.vector_ic_heart)
                    heartDrawable?.let {
                        hpToastLeftHpTitleTV.text = MathStringUtil.getDrawableStringSpanned(context, context.resources.getString(R.string.you_have_no_hearts_left, "#1"), it, "#1", context.resources.getDimension(R.dimen.sp_19))
                    }
                } else {
                    if (MathDataRepository.getInstance(context).remainingHP == 1) {
                        hpToastLeftHpTitleTV.text = getString(R.string.you_have_1_heart_left, "1")
                    } else {
                        hpToastLeftHpTitleTV.text = getString(R.string.you_have_x_hearts_left, MathDataRepository.getInstance(context).remainingHP.toString())
                    }
                }
                startHpRestoreTimer()
            }
        }
    }

    private fun hideHpExplanationView() {
        hpToastView.visibility = View.GONE
        toastBGView.visibility = View.GONE
        stopHpRestoreTimer()
    }

    private fun startHpRestoreTimer() {
        stopHpRestoreTimer()
        hpRestoreJob = lifecycleScope.launch {
            while (isActive) {
                updateHpRestoreTimeOnce()
                delay(1_000L.milliseconds)
            }
        }
    }

    private fun updateHpRestoreTimeOnce() {
        activity?.let {
            val todayRemainTimestamp = TimeUtil.getTodayRemainTimestamp()
            if (todayRemainTimestamp <= 5 * TimeUtil.TIMESTAMP_ONE_HOUR) {
                hpToastLeftHpView.visibility = View.VISIBLE
                hpToastLeftHpHintTV.text = MathStringUtil.getHpRestoreTimeTextSpanned(it, todayRemainTimestamp)
            } else {
                hpToastLeftHpHintTV.visibility = View.GONE
            }

            MathDataRepository.getInstance(it).updateHP(it)
            if (!isHPFull && MathDataRepository.getInstance(it).remainingHP == MathDataRepository.MAX_HP) {
                isHPFull = true
                updateHpView()
                hpToastView.visibility = View.GONE
                toastBGView.visibility = View.GONE
                stopHpRestoreTimer()
            }
        }
    }

    private fun updateHpView() {
        activity?.let {
            if (MathDataRepository.getInstance(it).remainingHP > 0) {
                hpIV.setImageResource(R.drawable.vector_ic_heart_available)
                hpTV.text = MathDataRepository.getInstance(it).remainingHP.toString()
                hpTV.setTextColor("#FB4628".toColorInt())
            } else {
                hpIV.setImageResource(R.drawable.vector_ic_heart_unavailable)
                hpTV.text = "0"
                hpTV.setTextColor("#B7C0C8".toColorInt())
            }
        }
    }

    private fun stopHpRestoreTimer() {
        hpRestoreJob?.cancel()
        hpRestoreJob = null
    }

    private fun isHpExplanationViewShowed() = hpToastView.isVisible

    private fun findMathView() {
        rootSVCLLL.removeAllViews()

        mathViewLayoutRes.forEachIndexed { index, layoutRes ->
            val itemView = layoutInflater.inflate(layoutRes, rootSVCLLL, false)

            itemView.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT)

            rootSVCLLL.addView(itemView)
            progressBar.progress = index + 1
        }

        progressBar.visibility = View.GONE
    }

    override fun getLayoutRes(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToParent: Boolean
    ): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, attachToParent)
        return binding.root
    }
}