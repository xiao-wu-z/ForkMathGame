package com.example.forkmathgame.utils

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.text.style.DynamicDrawableSpan
import android.text.style.ImageSpan
import java.lang.ref.WeakReference
import androidx.core.graphics.withSave


class WrongAnswerImageSpan(drawable: Drawable) : ImageSpan(drawable) {

    private var mDrawableRef: WeakReference<Drawable>? = null

    override fun draw(canvas: Canvas, text: CharSequence?, start: Int, end: Int, x: Float, top: Int, y: Int, bottom: Int, paint: Paint) {
        val b: Drawable = getCachedDrawable() ?: return
        canvas.withSave {

            var transY = bottom - b.bounds.bottom
            if (mVerticalAlignment == DynamicDrawableSpan.ALIGN_BASELINE) {
                transY -= paint.fontMetricsInt.descent
            } else if (mVerticalAlignment == DynamicDrawableSpan.ALIGN_CENTER) {
                transY = (bottom - top) / 2 - b.bounds.height() / 2
            } else {
                transY = 0
            }

            translate(x, transY.toFloat())
            b.draw(this)
        }
    }

    private fun getCachedDrawable(): Drawable? {
        val wr: WeakReference<Drawable>? = mDrawableRef
        var d: Drawable? = null
        if (wr != null) {
            d = wr.get()
        }
        if (d == null) {
            d = drawable
            mDrawableRef = WeakReference(d)
        }
        return d
    }
}