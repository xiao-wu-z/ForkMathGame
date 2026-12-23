package com.example.forkmathgame.base

import android.content.DialogInterface
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.example.forkmathgame.utils.common.DimensionUtil

abstract class BaseDialogFragment : DialogFragment() {
    private var isIgnoreThisDismiss = false
    protected var screenPercent = 0.83f

    fun show(fragmentManager: FragmentManager) {//OnActivityResult中show会抛异常
        try {
            fragmentManager.beginTransaction().remove(this).commitAllowingStateLoss()
            show(fragmentManager, this.javaClass.simpleName)
        } catch (e: Exception) {
            e.printStackTrace()
            try {
                val ft = fragmentManager.beginTransaction()
                ft.add(this, this.javaClass.simpleName)
                ft.commitAllowingStateLoss()
            } catch (e1: Exception) {
                e1.printStackTrace()
            }
        }
    }

    override fun onStart() {
        try {
            super.onStart()
            val dialog = dialog
            if (dialog != null) {
                activity?.let { activity ->
                    var widthDP = DimensionUtil.screenWidthDps(activity) * screenPercent
                    if (widthDP > 400) {
                        widthDP = 400f
                    }
                    dialog.window?.let {
                        it.setLayout(DimensionUtil.dpTopx(activity, widthDP), ViewGroup.LayoutParams.WRAP_CONTENT)
                        it.setBackgroundDrawableResource(android.R.color.transparent)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun dismissMe() {
        try {
            dismissAllowingStateLoss()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setIgnoreThisDismiss() {
        isIgnoreThisDismiss = true
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        if (!isIgnoreThisDismiss) {
            iAmDismissed()
        }
    }

    open fun iAmDismissed() {
        isIgnoreThisDismiss = false
    }
}