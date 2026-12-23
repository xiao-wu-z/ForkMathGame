package com.example.forkmathgame.page.setting

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.appcompat.widget.AppCompatCheckBox
import com.example.forkmathgame.base.BaseDialogFragment
import com.example.forkmathgame.data.repo.UserDataRepository
import com.example.forkmathgame.databinding.LayoutDialogSelectReminderDaysBinding

class SelectReminderDialog(): BaseDialogFragment() {
    private var listener: OnButtonClickListener? = null

    private val checkBoxList = ArrayList<AppCompatCheckBox>(7)
    private val checkBoxLayoutList = ArrayList<View>(7)

    private val binding get() = _binding!!

    var _binding: LayoutDialogSelectReminderDaysBinding? = null

    constructor(listener: OnButtonClickListener?): this() {
        this.listener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = LayoutDialogSelectReminderDaysBinding.inflate(inflater, container, false)
        val root = binding.root
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        isCancelable = true
        initView(root)
        return root
    }

    private fun initView(root: View) {
        root?.let {
            checkBoxList.add(binding.cb0)
            checkBoxList.add(binding.cb1)
            checkBoxList.add(binding.cb2)
            checkBoxList.add(binding.cb3)
            checkBoxList.add(binding.cb4)
            checkBoxList.add(binding.cb5)
            checkBoxList.add(binding.cb6)

            checkBoxLayoutList.add(binding.clDay0)
            checkBoxLayoutList.add(binding.clDay1)
            checkBoxLayoutList.add(binding.clDay2)
            checkBoxLayoutList.add(binding.clDay3)
            checkBoxLayoutList.add(binding.clDay4)
            checkBoxLayoutList.add(binding.clDay5)
            checkBoxLayoutList.add(binding.clDay6)

            for (i in checkBoxLayoutList.indices) {
                checkBoxLayoutList[i].setOnClickListener {
                    checkBoxList[i].isChecked = !checkBoxList[i].isChecked
                }
            }

            activity?.let {
                for (i in 0..6) {
                    checkBoxList[i].isChecked = UserDataRepository.getInstance(it).reminderRepeatDaysString.contains(i.toString())
                }
            }

            binding.tvBtPositive.setOnClickListener {
                activity?.let {
                    val daysList = ArrayList<Int>()
                    for (i in checkBoxList.indices) {
                        if (checkBoxList[i].isChecked) {
                            daysList.add(i)
                        }
                    }
                    listener?.onPositiveBTClick(daysList)
                }
                dismissMe()
            }

            binding.tvBtNegative.setOnClickListener {
                dismissMe()
            }
        }
    }

    interface OnButtonClickListener {
        fun onPositiveBTClick(daysList: List<Int>)
    }

    companion object {
        fun getInstance(listener: OnButtonClickListener): SelectReminderDialog{
            return SelectReminderDialog(listener)
        }
    }
}