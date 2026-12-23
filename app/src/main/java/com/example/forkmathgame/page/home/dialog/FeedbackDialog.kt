package com.example.forkmathgame.page.home.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.core.widget.addTextChangedListener
import com.example.forkmathgame.base.BaseDialogFragment
import com.example.forkmathgame.databinding.LayoutDialogFeedbackBinding
import com.example.forkmathgame.utils.AppUtil

class FeedbackDialog(): BaseDialogFragment() {
    private var listener: OnItemClickListener? = null

    private val binding get() = _binding!!

    private var _binding: LayoutDialogFeedbackBinding? = null

    constructor(listener: OnItemClickListener?): this() {
        this.listener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = LayoutDialogFeedbackBinding.inflate(inflater, container, false)
        val root = binding.root
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        isCancelable = true
        initView(root)
        return root
    }

    private fun initView(root: View) {
        root.let {
            val submitBT = binding.tvBtPositive
            val feedbackET = binding.etContent

            feedbackET.addTextChangedListener {text ->
                if ((text?.length ?: 0) > 0) {
                    submitBT.alpha = 1.0f
                } else {
                    submitBT.alpha = 0.5f
                }
            }

            submitBT.setOnClickListener {
                val feedbackString = feedbackET.text?.toString() ?: ""
                if (feedbackString.isNotEmpty()) {
                    listener?.onSubmitItemClick(feedbackString)
                    dismissMe()
                }
            }
            binding.tvBtNegative.setOnClickListener {
                dismissMe()
            }

            activity?.let {
                AppUtil.setEditTextFocus(it, feedbackET)
            }
        }
    }

    interface OnItemClickListener {
        fun onSubmitItemClick(feedback: String)
    }

    companion object {
        fun getInstance(listener: OnItemClickListener): FeedbackDialog{
            return FeedbackDialog(listener)
        }
    }
}