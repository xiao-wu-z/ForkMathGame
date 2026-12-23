package com.example.forkmathgame.base

import android.content.Context
import android.widget.FrameLayout
import com.example.forkmathgame.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

open class BaseBottomSheetDialog(context: Context) : BottomSheetDialog(context, R.style.BottomDialogStyle) {

    override fun show() {
        try {
            super.show()
            findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
            }
        } catch (e: Error) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun dismissMe() {
        try {
            this.dismiss()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}