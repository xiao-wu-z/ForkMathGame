package com.example.forkmathgame.data.utils

import android.content.Context
import android.text.Spanned
import android.text.SpannedString
import com.example.forkmathgame.R
import com.example.forkmathgame.data.enumrate.AchieveType
import com.example.forkmathgame.data.model.AchieveModel
import com.example.forkmathgame.data.repo.AchieveRepository
import com.example.forkmathgame.utils.MathStringUtil

object AchieveDataUtil {
    private val mathSupermanBetterThenStringList = arrayListOf("", "12.1%", "46.3%", "58.9%", "69.7%", "76.5%", "81.3%", "88.2%", "93.2%", "99.1%")

    fun getAchieveIconResId(achieveModel: AchieveModel) = when(achieveModel.achieveType) {
        AchieveType.MATH_SUPERMAN -> R.drawable.pic_ic_achieve_math_superman
        AchieveType.GOAL_ACHIEVED -> R.drawable.pic_ic_achieve_goal
        AchieveType.BIG_WINNER -> R.drawable.pic_ic_achieve_big_winner
        AchieveType.TICK_TOCK -> R.drawable.pic_ic_achieve_tick_tock
    }

    fun getAchieveTitleResId(achieveModel: AchieveModel) = when(achieveModel.achieveType) {
        AchieveType.MATH_SUPERMAN -> R.string.math_superman
        AchieveType.GOAL_ACHIEVED -> R.string.badge_goal_achieved
        AchieveType.BIG_WINNER -> R.string.big_winner
        AchieveType.TICK_TOCK -> R.string.tick_tock
    }

    fun getFromAchievementAchievePageHintText(context: Context, achieveModel: AchieveModel): Spanned {
        when (achieveModel.achieveType) {
            AchieveType.MATH_SUPERMAN -> {
                val betterString = if (achieveModel.level in mathSupermanBetterThenStringList.indices) {
                    mathSupermanBetterThenStringList[achieveModel.level]
                } else {
                    ""
                }
                return when {
                    achieveModel.level <= 3 -> {
                        val encourageString = context.getString(R.string.good_motivate)
                        val wholeString = context.getString(R.string.you_have_reached_level_x_long, encourageString, achieveModel.level.toString(), betterString)
                        MathStringUtil.getMathSupperManBetterThanTextSpanned(wholeString, betterString)
                    }
                    achieveModel.level <= 5 -> {
                        val encourageString = context.getString(R.string.great)
                        val wholeString = context.getString(R.string.you_have_reached_level_x_long, encourageString, achieveModel.level.toString(), betterString)
                        MathStringUtil.getMathSupperManBetterThanTextSpanned(wholeString, betterString)
                    }
                    achieveModel.level <= 8 -> {
                        val encourageString = context.getString(R.string.excellent)
                        val wholeString = context.getString(R.string.you_have_reached_level_x_long, encourageString, achieveModel.level.toString(), betterString)
                        MathStringUtil.getMathSupperManBetterThanTextSpanned(wholeString, betterString)
                    }
                    achieveModel.level <= 9 -> SpannedString(context.getString(R.string.you_have_reached_highest_level_x, context.getString(R.string.unbelievable)))
                    else -> SpannedString("")
                }
            }
            AchieveType.TICK_TOCK, AchieveType.GOAL_ACHIEVED ->
                return when {
                    achieveModel.level <= 3 -> SpannedString(context.getString(R.string.you_have_reached_level_x, context.getString(R.string.good_motivate), achieveModel.level.toString()))
                    achieveModel.level <= 5 -> SpannedString(context.getString(R.string.you_have_reached_level_x, context.getString(R.string.great), achieveModel.level.toString()))
                    achieveModel.level <= 8 -> SpannedString(context.getString(R.string.you_have_reached_level_x, context.getString(R.string.excellent), achieveModel.level.toString()))
                    achieveModel.level <= 9 -> SpannedString(context.getString(R.string.you_have_reached_highest_level_x, context.getString(R.string.unbelievable)))
                    else -> SpannedString("")
                }
            AchieveType.BIG_WINNER -> return when {
                achieveModel.level <= 5 -> SpannedString(context.getString(R.string.you_have_unlocked, context.getString(R.string.good_motivate), achieveModel.level.toString()))
                achieveModel.level <= 10 -> SpannedString(context.getString(R.string.you_have_unlocked, context.getString(R.string.great), achieveModel.level.toString()))
                achieveModel.level <= 15 -> SpannedString(context.getString(R.string.you_have_unlocked, context.getString(R.string.excellent), achieveModel.level.toString()))
                achieveModel.level <= 16 -> SpannedString(context.getString(R.string.you_are_the_best, context.getString(R.string.unbelievable)))
                else -> SpannedString("")
            }
        }
    }

    fun getFromAnswerAchievePageHintText(context: Context, achieveModel: AchieveModel): Spanned {
        when (achieveModel.achieveType) {
            AchieveType.MATH_SUPERMAN -> {
                val betterString = if (achieveModel.level in mathSupermanBetterThenStringList.indices) {
                    mathSupermanBetterThenStringList[achieveModel.level]
                } else {
                    ""
                }
                return when {
                    achieveModel.level <= 3 -> {
                        val encourageString = context.getString(R.string.good_motivate)
                        val wholeString = context.getString(R.string.you_have_earned_x_crowns, encourageString, achieveModel.value.toString(), betterString)
                        MathStringUtil.getMathSupperManBetterThanTextSpanned(wholeString, betterString)
                    }
                    achieveModel.level <= 5 -> {
                        val encourageString = context.getString(R.string.great)
                        val wholeString = context.getString(R.string.you_have_earned_x_crowns, encourageString, achieveModel.value.toString(), betterString)
                        MathStringUtil.getMathSupperManBetterThanTextSpanned(wholeString, betterString)
                    }
                    achieveModel.level <= 8 -> {
                        val encourageString = context.getString(R.string.excellent)
                        val wholeString = context.getString(R.string.you_have_earned_x_crowns, encourageString, achieveModel.value.toString(), betterString)
                        MathStringUtil.getMathSupperManBetterThanTextSpanned(wholeString, betterString)
                    }
                    else -> {
                        val encourageString = context.getString(R.string.unbelievable)
                        val wholeString = context.getString(R.string.you_have_earned_x_crowns, encourageString, achieveModel.value.toString(), betterString)
                        MathStringUtil.getMathSupperManBetterThanTextSpanned(wholeString, betterString)
                    }
                }
            }
            AchieveType.TICK_TOCK -> {
                return when {
                    achieveModel.level <= 3 -> SpannedString(context.getString(R.string.you_have_learned_math_minutes, context.getString(R.string.good_motivate), achieveModel.value.toString()))
                    achieveModel.level <= 5 -> {
                        val hour = achieveModel.value / 60
                        if (hour == 1) {
                            SpannedString(context.getString(R.string.you_have_learned_math_hour, context.getString(R.string.great), "1"))
                        } else {
                            SpannedString(context.getString(R.string.you_have_learned_math_hours, context.getString(R.string.great), hour.toString()))
                        }
                    }
                    achieveModel.level <= 8 -> SpannedString(context.getString(R.string.you_have_learned_math_hours, context.getString(R.string.excellent), (achieveModel.value / 60).toString()))
                    achieveModel.level <= 9 -> SpannedString(context.getString(R.string.you_have_learned_math_hours, context.getString(R.string.unbelievable), (achieveModel.value / 60).toString()))
                    else -> SpannedString("")
                }
            }
            AchieveType.BIG_WINNER ->
                return when {
                    achieveModel.level <= 5 -> SpannedString(context.getString(R.string.you_have_unlocked_long, context.getString(R.string.good_motivate), achieveModel.value.toString()))
                    achieveModel.level <= 10 -> SpannedString(context.getString(R.string.you_have_unlocked_long, context.getString(R.string.great), achieveModel.value.toString()))
                    achieveModel.level <= 15 -> SpannedString(context.getString(R.string.you_have_unlocked_long, context.getString(R.string.excellent), achieveModel.value.toString()))
                    achieveModel.level <= 16 -> SpannedString(context.getString(R.string.you_have_unlocked_highest_long, context.getString(R.string.unbelievable), achieveModel.value.toString()))
                    else -> SpannedString("")
                }
            AchieveType.GOAL_ACHIEVED -> return when {
                achieveModel.level <= 3 -> {
                    if (achieveModel.value == 1) {
                        SpannedString(context.getString(R.string.goal_achieved_des_1_day, context.getString(R.string.good_motivate), achieveModel.value.toString()))
                    } else {
                        SpannedString(context.getString(R.string.goal_achieved_des, context.getString(R.string.good_motivate), achieveModel.value.toString()))
                    }
                }
                achieveModel.level <= 5 -> SpannedString(context.getString(R.string.goal_achieved_des, context.getString(R.string.great), achieveModel.value.toString()))
                achieveModel.level <= 8 -> SpannedString(context.getString(R.string.goal_achieved_des, context.getString(R.string.excellent), achieveModel.value.toString()))
                achieveModel.level <= 9 -> SpannedString(context.getString(R.string.goal_achieved_des, context.getString(R.string.unbelievable), achieveModel.value.toString()))
                else -> SpannedString("")
            }
        }
    }

    fun getAchieveHintText(context: Context, achieveModel: AchieveModel): String {
        val highestLevel = when (achieveModel.achieveType) {
            AchieveType.MATH_SUPERMAN -> AchieveRepository.ACHIEVE_MATH_SUPERMAN_LEVEL_ARRAY.size
            AchieveType.TICK_TOCK -> AchieveRepository.ACHIEVE_TICK_TOCK_LEVEL_ARRAY.size
            AchieveType.BIG_WINNER -> AchieveRepository.ACHIEVE_BIG_WINNER_LEVEL_ARRAY.size
            AchieveType.GOAL_ACHIEVED -> AchieveRepository.ACHIEVE_GOAL_ACHIEVED_LEVEL_ARRAY.size
        }
        if (achieveModel.level == highestLevel) {
            return if (achieveModel.achieveType == AchieveType.BIG_WINNER) {
                ""
            } else {
                context.getString(R.string.reached_highest_level)
            }
        }
        return when (achieveModel.achieveType) {
            AchieveType.MATH_SUPERMAN -> context.getString(R.string.less_x_crowns, achieveModel.nextLevelNeed.toString())
            AchieveType.TICK_TOCK -> {
                when {
                    achieveModel.nextLevelNeed < 60 -> context.getString(R.string.less_x_minutes, achieveModel.nextLevelNeed.toString())
                    achieveModel.nextLevelNeed == 60 -> context.getString(R.string.less_1_hours, "1")
                    else -> {
                        val hour = achieveModel.nextLevelNeed / 60
                        context.getString(R.string.less_x_hours, hour.toString())
                    }
                }
            }
            AchieveType.BIG_WINNER -> context.getString(R.string.less_x_levels, (achieveModel.nextLevelNeed + 1).toString())
            AchieveType.GOAL_ACHIEVED -> {
                if (achieveModel.nextLevelNeed == 1) {
                    context.getString(R.string.less_1_day, achieveModel.nextLevelNeed.toString())
                } else {
                    context.getString(R.string.less_x_days, achieveModel.nextLevelNeed.toString())
                }
            }
        }
    }

    fun getAchieveLevelString(context: Context, achieveModel: AchieveModel): String {
        return context.getString(R.string.level_x, (achieveModel.level).toString())
    }

}