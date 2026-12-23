package com.example.forkmathgame.page



import android.content.Context
import android.content.Intent
import android.os.Handler
import android.view.View
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import com.airbnb.lottie.LottieAnimationView
import com.example.forkmathgame.R
import com.example.forkmathgame.base.BaseActivity
import com.example.forkmathgame.data.repo.UserDataRepository
import com.example.forkmathgame.databinding.ActivitySplashLayoutBinding
import com.example.forkmathgame.page.home.HomeActivity
import com.example.forkmathgame.view.AnimImageView


class SplashActivity : BaseActivity() {
    private lateinit var startBT: AppCompatTextView

    private lateinit var animDogView: AnimImageView

    private lateinit var loadingLAV: LottieAnimationView

    private lateinit var binding: ActivitySplashLayoutBinding

    private val handler = Handler {
        when (it.what) {
            MSG_CODE_START_APP -> startApp()
        }
        true
    }

    fun startApp() {
        HomeActivity.actionStart(this)
        finish()
    }

    override fun initData() {
    }

    override fun initView() {
        startBT = binding.tvBtButton
        animDogView = binding.aivAnimDog
        loadingLAV = binding.lavLoading
        if (UserDataRepository.getInstance(this).appOpenTimes == 0) {
            animDogView.setAnimResources(
                arrayListOf(R.drawable.pic_anim_splash_dog_open_eyes, R.drawable.pic_anim_splash_dog_close_eyes),
                arrayListOf(2000, 200),
                AnimImageView.REPEAT_MODE_FOREVER
            )
            loadingLAV.visibility = View.GONE
            startBT.visibility = View.VISIBLE
            addOpenTimes(this)
        } else {
            animDogView.setAnimResources(
                arrayListOf(R.drawable.pic_anim_splash_dog_open_eyes, R.drawable.pic_anim_splash_dog_close_eyes, R.drawable.pic_anim_splash_dog_open_eyes),
                arrayListOf(1100, 200, 1100),
                AnimImageView.REPEAT_MODE_ONE_SHOT
            )
            loadingLAV.visibility = View.VISIBLE
            startBT.visibility = View.GONE
            addOpenTimes(this)
            handler.sendEmptyMessageDelayed(MSG_CODE_START_APP, DURATION_LOADING)
        }

        startBT.setOnClickListener {
            handler.sendEmptyMessage(MSG_CODE_START_APP)
        }
    }

    override fun getLayoutRes(): View {
        binding = ActivitySplashLayoutBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onDestroy() {
        super.onDestroy()
        animDogView.destroy()
    }

    private fun addOpenTimes(context: Context) {
        UserDataRepository.getInstance(context).addAppOpenTimes(context)
    }

    companion object {
        private const val MSG_CODE_START_APP = 1

        private val DURATION_LOADING = 1500L

        fun actionStart(context: Context) {
            val intent = Intent(context, SplashActivity::class.java)
            context.startActivity(intent)
        }
    }
}