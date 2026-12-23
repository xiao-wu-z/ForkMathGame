package com.example.forkmathgame.page.home


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.example.forkmathgame.R
import com.example.forkmathgame.data.repo.AchieveRepository
import com.example.forkmathgame.data.repo.MathDataRepository
import com.example.forkmathgame.data.utils.AchieveDataUtil
import com.example.forkmathgame.databinding.ItemRcvAchieveBinding
import com.example.forkmathgame.databinding.ItemRcvTargetCompleteDaysBinding
import com.example.forkmathgame.page.achieve.AchieveActivity
import com.example.forkmathgame.page.achieve.CalendarActivity
import com.example.forkmathgame.utils.TimeStringUtil
import com.example.forkmathgame.utils.TimeUtil
import com.example.forkmathgame.view.ProgressView
import java.util.Calendar

class AchieveRCVAdapter(val context: Context): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val achieveModeList = AchieveRepository.getInstance(context).achieveModelList

    private val layoutInflater: LayoutInflater = LayoutInflater.from(context)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        if (viewType == ITEM_TYPE_TOP_VIEW) {
            return CompleteDayViewHolder(ItemRcvTargetCompleteDaysBinding.inflate( layoutInflater,parent, false))
        }
        return ItemViewHolder(ItemRcvAchieveBinding.inflate(layoutInflater, parent, false))
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        if (holder is CompleteDayViewHolder) {
            val completeDays = AchieveRepository.getInstance(context).todayCompleteDays
            if (completeDays == 0) {
                holder.completeDaysIV.setImageResource(R.drawable.vector_ic_target_complete_0)
            } else {
                holder.completeDaysIV.setImageResource(R.drawable.pic_ic_target_complete_1)
            }
            holder.completeDaysNumTV.text = completeDays.toString()
            if (completeDays == 1) {
                holder.completeDaysTV.text = context.getString(R.string.one_day_streak, completeDays.toString())
            } else {
                holder.completeDaysTV.text = context.getString(R.string.x_day_streak, completeDays.toString())
            }

            holder.completeDaysContentTV.text = when(completeDays) {
                0 -> context.getString(R.string.complete_0_days_hint)
                1 -> context.getString(R.string.started_your_streak)
                3 -> context.getString(R.string.formed_good_habit)
                6 -> context.getString(R.string.one_day_away)
                else -> context.getString(R.string.complete_a_lesson_every_day_to_build_your_streak)
            }
            val calendar = Calendar.getInstance()
            val dayStringList = TimeStringUtil.getWeekAbbrList(context)
            for (i in 0..6) {
                if (AchieveRepository.getInstance(context).isThisDayComplete(TimeUtil.getYearMonthDayFormatInt(calendar.timeInMillis))) {
                    holder.weekList[i].setBackgroundResource(R.drawable.pic_ic_target_star)
                    holder.weekList[i].text = ""
                } else {
                    if (i == 0) {
                        holder.weekList[i].setBackgroundResource(R.drawable.shape_target_week_today)
                    } else {
                        holder.weekList[i].setBackgroundResource(R.drawable.shape_target_week_day_normal)
                    }
                    holder.weekList[i].text = calendar.get(Calendar.DAY_OF_MONTH).toString()
                }

                if (i == 0) {
                    holder.weekNameList[i].text = context.getString(R.string.today)
                } else {
                    holder.weekNameList[i].text = dayStringList[calendar.get(Calendar.DAY_OF_WEEK) - 1]
                }
                calendar.add(Calendar.DAY_OF_YEAR, -1)
                holder.moreTV.visibility = View.VISIBLE
                holder.moreTV.setOnClickListener {
                    CalendarActivity.actionStart(context)
                }
            }
        } else if (holder is ItemViewHolder) {
            val achieveModel = achieveModeList[position - 1]
            holder.targetIV.setImageResource(AchieveDataUtil.getAchieveIconResId(achieveModel))
            holder.titleTV.text = context.getString(AchieveDataUtil.getAchieveTitleResId(achieveModel))
            holder.levelTV.text = context.getString(R.string.level_x, achieveModel.level.toString())

            val hintText = AchieveDataUtil.getAchieveHintText(context, achieveModel)
            if (hintText.isEmpty()) {
                holder.contentTV.visibility = View.GONE
            } else {
                holder.contentTV.visibility = View.VISIBLE
                holder.contentTV.text = hintText
            }

            holder.progressView.setProgress(achieveModel.progress)

            holder.itemView.setOnClickListener {
                AchieveActivity.actionStart(context, achieveModel, AchieveActivity.FROM_ACHIEVEMENT)
            }

            holder.itemView.isClickable = achieveModel.level > 1
        }
    }

    override fun getItemCount(): Int {
        return achieveModeList.size + 1
    }

    override fun getItemViewType(position: Int): Int {
        if (position == 0) {
            return ITEM_TYPE_TOP_VIEW
        }
        return ITEM_TYPE_ITEM_VIEW
    }

    class ItemViewHolder(
    val binding: ItemRcvAchieveBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        val targetIV: AppCompatImageView = binding.ivTarget
        val levelTV: AppCompatTextView = binding.tvSetIndex
        val titleTV: AppCompatTextView = binding.tvTitle
        val contentTV: AppCompatTextView = binding.tvContent
        val progressView: ProgressView = binding.viewProgress
    }

    class CompleteDayViewHolder(
        val binding: ItemRcvTargetCompleteDaysBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        val completeDaysIV: AppCompatImageView = binding.ivCompleteDays
        val completeDaysNumTV: AppCompatTextView = binding.tvCompleteDaysNum
        val  completeDaysContentTV: AppCompatTextView = binding.tvCompleteDaysContent
        val moreTV = binding.tvMore
        val completeDaysTV: AppCompatTextView = binding.tvCompleteDays

        val weekList = listOf(
            binding.tvWeek7,
            binding.tvWeek6,
            binding.tvWeek5,
            binding.tvWeek4,
            binding.tvWeek3,
            binding.tvWeek2,
            binding.tvWeek1
        )

        val weekNameList = listOf(
            binding.tvWeekName7,
            binding.tvWeekName6,
            binding.tvWeekName5,
            binding.tvWeekName4,
            binding.tvWeekName3,
            binding.tvWeekName2,
            binding.tvWeekName1
        )
    }

    companion object {
        private const val ITEM_TYPE_TOP_VIEW = 1
        private const val ITEM_TYPE_ITEM_VIEW = 2
    }
}