package com.example.forkmathgame.page.home

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.fragment.app.FragmentTransaction
import com.example.forkmathgame.R
import com.example.forkmathgame.base.BaseActivity
import com.example.forkmathgame.data.enumrate.AgeType
import com.example.forkmathgame.data.repo.UserDataRepository
import com.example.forkmathgame.databinding.ActivityHomeLayoutBinding
import com.example.forkmathgame.page.SplashActivity
import simplemath.math.games.subtractiongames.mathgames.page.home.dialog.SelectAgeBottomDialog

class HomeActivity: BaseActivity() {

    private lateinit var binding: ActivityHomeLayoutBinding

    private lateinit var tabHomeLayout: ViewGroup
    private lateinit var tabTargetLayout: ViewGroup
    private lateinit var tabSettingLayout: ViewGroup

    private lateinit var tabHomeIconIV: AppCompatImageView
    private lateinit var tabTargetIconIV: AppCompatImageView
    private lateinit var tabSettingIconIV: AppCompatImageView

    private var progressFragment: ProgressFragment? = null
    private var achieveFragment: AchieveFragment? = null
    private var settingFragment: SettingFragment? = null

    private var currentTabType = BottomTabType.PROGRESS

    override fun initData() {
    }

    override fun initView() {
        tabHomeLayout = binding.flHomeTab
        tabTargetLayout = binding.flTargetTab
        tabSettingLayout = binding.flSettingTab

        tabHomeIconIV = binding.icTabHome
        tabTargetIconIV = binding.icTabTarget
        tabSettingIconIV = binding.icTabSetting

        selectedBottomTab(currentTabType, true)

        tabHomeLayout.setOnClickListener {
            selectedBottomTab(BottomTabType.PROGRESS, false)
        }

        tabTargetLayout.setOnClickListener {
            selectedBottomTab(BottomTabType.ACHIEVE, false)
        }

        tabSettingLayout.setOnClickListener {
            selectedBottomTab(BottomTabType.SETTING, false)
        }

        if (UserDataRepository.getInstance(this).ageType == null) {
            mayNeedShowSelectAgeDialog()
        }
    }

    private fun mayNeedShowSelectAgeDialog(): Boolean {
        if (UserDataRepository.getInstance(this).ageType == null) {
            SelectAgeBottomDialog.getInstance(this, object : SelectAgeBottomDialog.OnAgeSelectedListener {
                override fun onAgeSelected(ageType: AgeType) {
                    UserDataRepository.getInstance(this@HomeActivity).setAgeType(this@HomeActivity, ageType)
                }
            }).show()
            return true
        }
        return false
    }

    private fun selectedBottomTab(
        bottomTabItemType: BottomTabType,
        isInit: Boolean = false
    ) {
        if (currentTabType == bottomTabItemType && !isInit) {
            return
        }
        switchFragment(bottomTabItemType)
        when (bottomTabItemType) {
            BottomTabType.PROGRESS -> {
                tabHomeIconIV.setImageResource(R.drawable.vector_ic_tab_home_open)
                tabTargetIconIV.setImageResource(R.drawable.vector_ic_tab_target_off)
                tabSettingIconIV.setImageResource(R.drawable.vector_ic_tab_setting_off)
            }

            BottomTabType.ACHIEVE -> {
                tabHomeIconIV.setImageResource(R.drawable.vector_ic_tab_home_off)
                tabTargetIconIV.setImageResource(R.drawable.vector_ic_tab_target_open)
                tabSettingIconIV.setImageResource(R.drawable.vector_ic_tab_setting_off)
            }

            BottomTabType.SETTING -> {
                tabHomeIconIV.setImageResource(R.drawable.vector_ic_tab_home_off)
                tabTargetIconIV.setImageResource(R.drawable.vector_ic_tab_target_off)
                tabSettingIconIV.setImageResource(R.drawable.vector_ic_tab_setting_open)
            }
        }
    }

    private fun switchFragment(bottomTabItemType: BottomTabType) {
        currentTabType = bottomTabItemType
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        try {
            if (progressFragment == null) {
                var maybeExistsFragment = supportFragmentManager.findFragmentByTag(BottomTabType.PROGRESS.name)
                if (maybeExistsFragment is ProgressFragment) {
                    progressFragment = maybeExistsFragment
                }
            }
            if (achieveFragment == null) {
                var maybeExistsFragment = supportFragmentManager.findFragmentByTag(BottomTabType.ACHIEVE.name)
                if (maybeExistsFragment is AchieveFragment) {
                    achieveFragment = maybeExistsFragment
                }
            }
            if (settingFragment == null) {
                var maybeExistsFragment = supportFragmentManager.findFragmentByTag(BottomTabType.SETTING.name)
                if (maybeExistsFragment is SettingFragment) {
                    settingFragment = maybeExistsFragment
                }
            }

            progressFragment?.let {
                fragmentTransaction.hide(it)
            }
            achieveFragment?.let {
                fragmentTransaction.hide(it)
            }
            settingFragment?.let {
                fragmentTransaction.hide(it)
            }

            when (bottomTabItemType) {
                BottomTabType.PROGRESS -> {
                    if (progressFragment == null) {
                        progressFragment = ProgressFragment()
                        progressFragment?.let {
                            fragmentTransaction.add(binding.flContainer.id, it, BottomTabType.PROGRESS.name)
                        }
                    } else {
                        progressFragment?.let {
                            fragmentTransaction.show(it)
                        }
                    }
                }

                BottomTabType.ACHIEVE -> {
                    if (achieveFragment == null) {
                        achieveFragment = AchieveFragment()
                        achieveFragment?.let {
                            fragmentTransaction.add(binding.flContainer.id, it, BottomTabType.ACHIEVE.name)
                        }
                    } else {
                        achieveFragment?.let {
                            fragmentTransaction.show(it)
                        }
                    }
                }

                BottomTabType.SETTING -> {
                    if (settingFragment == null) {
                        settingFragment = SettingFragment()
                        settingFragment?.let {
                            fragmentTransaction.add(binding.flContainer.id, it, BottomTabType.SETTING.name)
                        }
                    } else {
                        settingFragment?.let {
                            fragmentTransaction.show(it)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            fragmentTransaction.commit()
        }
    }

    override fun getLayoutRes(): View {
        binding = ActivityHomeLayoutBinding.inflate(layoutInflater)
        return binding.root
    }

    companion object {
        private const val MSG_CODE_START_APP = 1

        fun actionStart(context: Context) {
            val intent = Intent(context, HomeActivity::class.java)
            context.startActivity(intent)
        }
    }
}

enum class BottomTabType {
    PROGRESS, ACHIEVE, SETTING
}