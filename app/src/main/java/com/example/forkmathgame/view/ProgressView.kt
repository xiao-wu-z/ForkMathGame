package com.example.forkmathgame.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.example.forkmathgame.utils.LanguageUtil
import com.example.forkmathgame.utils.common.DimensionUtil


class ProgressView : View {
    private val paint = Paint()
    private var progressPercent = 0f
    private var isRTL = false

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        isRTL = LanguageUtil.isRtlUser(context)
    }

    fun setProgress(percent: Float) {
        progressPercent = when {
            percent < 0 -> 0f
            percent > 1 -> 1f
            else -> percent
        }
        invalidate()
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint.style = Paint.Style.FILL

        paint.color = COLOR_BACKGROUND
        val bgRectF = RectF(0f, 0f, width.toFloat(), height.toFloat())
        canvas.drawRoundRect(bgRectF, height / 2.0f, height / 2.0f, paint)

        if (isRTL) {
            paint.color = COLOR_PROGRESS
            val progressViewWidth = width * progressPercent
            val progressRectF = RectF(width - progressViewWidth, 0f, width.toFloat(), height.toFloat())
            canvas.drawRoundRect(progressRectF, height / 2.0f, height / 2.0f, paint)

            if (progressViewWidth > DimensionUtil.dpTopx(context, 36f)) {
                paint.color = COLOR_PROGRESS_SHADOW
                val shadowViewWidth = progressViewWidth - DimensionUtil.dpTopx(context, 13f).toFloat()
                val shadowRectF = RectF(width - shadowViewWidth, height * 0.2f, width - DimensionUtil.dpTopx(context, 13f).toFloat(), height * 0.7f)
                canvas.drawRoundRect(shadowRectF, height / 2.0f, height / 2.0f, paint)
            }
        } else {
            paint.color = COLOR_PROGRESS
            val progressViewWidth = width * progressPercent
            val progressRectF = RectF(0f, 0f, progressViewWidth, height.toFloat())
            canvas.drawRoundRect(progressRectF, height / 2.0f, height / 2.0f, paint)

            if (progressViewWidth > DimensionUtil.dpTopx(context, 36f)) {
                paint.color = COLOR_PROGRESS_SHADOW
                val shadowViewWidth = progressViewWidth - DimensionUtil.dpTopx(context, 13f).toFloat()
                val shadowRectF = RectF(DimensionUtil.dpTopx(context, 13f).toFloat(), height * 0.2f, shadowViewWidth, height * 0.7f)
                canvas.drawRoundRect(shadowRectF, height / 2.0f, height / 2.0f, paint)
            }
        }
    }

    companion object {
        private val COLOR_BACKGROUND = Color.parseColor("#E0E4EB")
        private val COLOR_PROGRESS = Color.parseColor("#4ED27C")
        private val COLOR_PROGRESS_SHADOW = Color.parseColor("#33FFFFFF")
    }
}