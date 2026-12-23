package com.example.forkmathgame.view.achieve

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.forkmathgame.R
import com.example.forkmathgame.data.repo.AchieveRepository
import com.example.forkmathgame.databinding.ItemRcvCalendarDaysBinding
import com.example.forkmathgame.utils.TimeUtil
import java.util.Calendar
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.GridLayoutManager
import com.example.forkmathgame.utils.TimeStringUtil

class AchieveCalendarView: ConstraintLayout {
    private val viewCalendar = Calendar.getInstance()

    private val thisMonthZeroDayFormatInt: Int
    private var viewMonthZeroDayFormatInt: Int
    private var toPreIV: AppCompatImageView? = null
    private var toNextIV: AppCompatImageView? = null
    private var monthNameTV: AppCompatTextView? = null
    private var calendarRCVAdapter: CalendarRCVAdapter? = null

    init {
        viewCalendar.set(Calendar.DAY_OF_MONTH, 1)
        thisMonthZeroDayFormatInt = TimeUtil.getYearMonthDayFormatInt(viewCalendar.timeInMillis)
        viewMonthZeroDayFormatInt = thisMonthZeroDayFormatInt
    }

    constructor(context: Context): this(context, null)
    constructor(context: Context, attrs: AttributeSet?): this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int): super(context, attrs, defStyleAttr) {
        initView(context)
    }

    private fun initView(context: Context) {
        val rootView = LayoutInflater.from(context).inflate(R.layout.layout_view_achieve_calendar, this, true)
        val daysRCV = rootView.findViewById<RecyclerView>(R.id.rcv_days)
        toPreIV = rootView.findViewById(R.id.iv_pre)
        toNextIV = rootView.findViewById(R.id.iv_next)
        monthNameTV = rootView.findViewById(R.id.tv_month_name)
        calendarRCVAdapter = CalendarRCVAdapter(context)
        val layoutManager = GridLayoutManager(context, 7)
        daysRCV.layoutManager = layoutManager
        daysRCV.adapter = calendarRCVAdapter
        daysRCV.addItemDecoration(ItemDecoration())

        toPreIV?.setOnClickListener {
            if (viewMonthZeroDayFormatInt <= 0) {
                return@setOnClickListener
            }
            viewCalendar.add(Calendar.MONTH, -1)
            viewMonthZeroDayFormatInt = TimeUtil.getYearMonthDayFormatInt(viewCalendar.timeInMillis)
            calendarRCVAdapter?.toPre()
            updatePreAndNextView()
        }
        toNextIV?.setOnClickListener {
            if (viewMonthZeroDayFormatInt >= thisMonthZeroDayFormatInt) {
                return@setOnClickListener
            }
            viewCalendar.add(Calendar.MONTH, 1)
            viewMonthZeroDayFormatInt = TimeUtil.getYearMonthDayFormatInt(viewCalendar.timeInMillis)
            calendarRCVAdapter?.toNext()
            updatePreAndNextView()
        }

        updatePreAndNextView()
    }

    private fun updatePreAndNextView() {
        when (viewMonthZeroDayFormatInt) {
            thisMonthZeroDayFormatInt -> {
                toPreIV?.setImageResource(R.drawable.vector_ic_to_pre_on)
                toNextIV?.setImageResource(R.drawable.vector_ic_to_next_off)
            }
            0 -> {
                toPreIV?.setImageResource(R.drawable.vector_ic_to_pre_off)
                toNextIV?.setImageResource(R.drawable.vector_ic_to_next_on)
            }
            else -> {
                toPreIV?.setImageResource(R.drawable.vector_ic_to_pre_on)
                toNextIV?.setImageResource(R.drawable.vector_ic_to_next_on)
            }
        }
        toPreIV?.isClickable = viewMonthZeroDayFormatInt > 0
        toNextIV?.isClickable = viewMonthZeroDayFormatInt < thisMonthZeroDayFormatInt
        monthNameTV?.text = TimeStringUtil.getCalendarTitleMonthString(context, viewCalendar.timeInMillis)
    }

    inner class ItemDecoration : RecyclerView.ItemDecoration() {
        private var itemLeftSpace = 0
        private var itemTopSpace = 0

        init {
            itemLeftSpace = resources.getDimension(R.dimen.dp_4).toInt()
            itemTopSpace = resources.getDimension(R.dimen.dp_12).toInt()
        }

        override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
            outRect.left = itemLeftSpace
            outRect.right = itemLeftSpace
            outRect.top = itemTopSpace
        }
    }
}

class CalendarRCVAdapter(val context: Context): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val layoutInflater: LayoutInflater = LayoutInflater.from(context)

    private val beginCalendar = Calendar.getInstance()

    private val viewMonthCalendar = Calendar.getInstance()

    private val todayFormatInt = TimeUtil.getYearMonthDayFormatInt()

    private var viewDayCount = 0

    init {
        viewMonthCalendar.set(Calendar.DAY_OF_MONTH, 1)
        updateData()
    }

    fun toPre() {
        viewMonthCalendar.add(Calendar.MONTH, -1)
        updateData()
        notifyDataSetChanged()
    }

    fun toNext() {
        viewMonthCalendar.add(Calendar.MONTH, 1)
        updateData()
        notifyDataSetChanged()
    }
    private fun updateData() {
        beginCalendar.timeInMillis = viewMonthCalendar.timeInMillis
        beginCalendar.set(Calendar.DAY_OF_MONTH, 1)
        viewDayCount = viewMonthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        while (beginCalendar.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
            beginCalendar.add(Calendar.DAY_OF_WEEK, -1)
            viewDayCount++
        }

        val newCalendar = Calendar.getInstance()
        newCalendar.timeInMillis = viewMonthCalendar.timeInMillis
        newCalendar.set(Calendar.DAY_OF_MONTH, newCalendar.getActualMaximum(Calendar.DAY_OF_MONTH))

        while (newCalendar.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY) {
            newCalendar.add(Calendar.DAY_OF_WEEK, 1)
            viewDayCount++
        }
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        return ItemViewHolder(ItemRcvCalendarDaysBinding.inflate(layoutInflater, parent, false))
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        if (holder is ItemViewHolder) {
            val thisCalendar = Calendar.getInstance()
            thisCalendar.timeInMillis = beginCalendar.timeInMillis
            thisCalendar.add(Calendar.DAY_OF_MONTH, position)
            val thisDayFormatInt = TimeUtil.getYearMonthDayFormatInt(thisCalendar.timeInMillis)
            if (thisCalendar.get(Calendar.MONTH) != viewMonthCalendar.get(Calendar.MONTH)) {
                holder.dayTV.visibility = View.GONE
            } else {
                holder.dayTV.visibility = View.VISIBLE
                if (AchieveRepository.getInstance(context).isThisDayComplete(thisDayFormatInt)) {
                    holder.dayTV.text = ""
                    holder.dayTV.setBackgroundResource(R.drawable.pic_ic_target_star)
                    holder.dayTV.alpha = 1.0f
                } else {
                    holder.dayTV.text = thisCalendar.get(Calendar.DAY_OF_MONTH).toString()
                    when {
                        thisDayFormatInt > todayFormatInt -> {
                            holder.dayTV.setBackgroundResource(R.drawable.shape_target_week_day_normal)
                            holder.dayTV.setTextColor("#B2B9C2".toColorInt())
                        }
                        thisDayFormatInt == todayFormatInt -> {
                            holder.dayTV.setBackgroundResource(R.drawable.shape_target_week_today)
                            holder.dayTV.setTextColor("#344356".toColorInt())
                        }
                        else -> {
                            holder.dayTV.setBackgroundResource(R.drawable.shape_target_week_day_normal)
                            holder.dayTV.setTextColor("#344356".toColorInt())
                        }
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return viewDayCount
    }

    inner class ItemViewHolder(binding: ItemRcvCalendarDaysBinding): RecyclerView.ViewHolder(binding.root) {
        val dayTV = binding.tvDay
    }
}