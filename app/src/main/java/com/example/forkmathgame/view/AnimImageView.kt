package com.example.forkmathgame.view

import android.content.Context
import android.os.Handler
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView

class AnimImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    private var repeatMode = REPEAT_MODE_ONE_SHOT

    private var picResIdList: ArrayList<Int>? = null

    private var durationList: ArrayList<Long>? = null

    private var currentIndex = -1

    private val thisHandler = Handler {
        showNext()
        true
    }

    fun setAnimResources(picResIdList: ArrayList<Int>, durationList: ArrayList<Long>, repeatMode: Int = REPEAT_MODE_ONE_SHOT) {
        this.currentIndex = -1
        this.picResIdList = picResIdList
        this.durationList = durationList
        this.repeatMode = repeatMode

        thisHandler.sendEmptyMessage(MSG_SHOW_NEXT)
    }
    fun showNext() {
        if (picResIdList == null || durationList == null || picResIdList!!.size == 0 || durationList!!.size == 0 || durationList!!.size != picResIdList!!.size) {
            return
        }
        this.currentIndex++
        if (currentIndex >= picResIdList!!.size) {
            currentIndex = 0
            if (repeatMode == REPEAT_MODE_ONE_SHOT) {
                return
            }
        }
        setImageResource(picResIdList!![currentIndex])
        thisHandler.sendEmptyMessageDelayed(MSG_SHOW_NEXT, durationList!![currentIndex])
    }

    fun destroy() {
        thisHandler.removeMessages(MSG_SHOW_NEXT)
        this.picResIdList = null
        this.durationList = null
    }

    companion object{
        private const val MSG_SHOW_NEXT = 1

        const val REPEAT_MODE_ONE_SHOT = 1

        const val REPEAT_MODE_FOREVER = 2
    }
}