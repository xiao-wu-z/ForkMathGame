package com.example.forkmathgame.page.achieve

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import com.example.forkmathgame.R
import com.example.forkmathgame.base.BaseActivity
import com.example.forkmathgame.data.enumrate.AchieveType
import com.example.forkmathgame.data.model.AchieveModel
import com.example.forkmathgame.data.repo.AchieveRepository
import com.example.forkmathgame.data.utils.AchieveDataUtil
import com.example.forkmathgame.databinding.ActivityAchieveLayoutBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.graphics.createBitmap
import com.example.forkmathgame.utils.common.APPFileProvider
import java.io.File
import java.io.FileOutputStream

class AchieveActivity: BaseActivity() {
    private lateinit var binding: ActivityAchieveLayoutBinding

    private lateinit var rootView: View

    private lateinit var continueTVBT: AppCompatTextView
    private lateinit var sharedTVBT: AppCompatTextView

    private lateinit var targetIV: AppCompatImageView
    private lateinit var levelTV: AppCompatTextView

    private lateinit var titleTV: AppCompatTextView
    private lateinit var contentTV: AppCompatTextView

    private lateinit var shareCL: ConstraintLayout

    private lateinit var iconIV: AppCompatImageView
    private lateinit var appNameTV: AppCompatTextView
    private lateinit var appHintTV: AppCompatTextView

    private var pageFrom = FROM_ACHIEVEMENT
    private var achieveModel: AchieveModel? = null


    override fun initData() {
        val achieveTypeString = intent.getStringExtra(EXTRA_ACHIEVE_TYPE)
        if (achieveTypeString != null && !TextUtils.isEmpty(achieveTypeString)) {
            val achieveType = AchieveType.valueOf(achieveTypeString)
            achieveModel = AchieveRepository.getInstance(this).getAchieveModelByType(achieveType)
        }

        pageFrom = intent.getIntExtra(EXTRA_FROM_TYPE, FROM_ACHIEVEMENT)
    }

    override fun initView() {
        rootView = binding.clRoot
        continueTVBT = binding.tvBtContinue
        sharedTVBT = binding.tvBtShare
        targetIV = binding.ivTarget
        levelTV = binding.tvLevel
        titleTV = binding.tvTitle
        contentTV = binding.tvContent
        shareCL = binding.clShare
        iconIV = binding.ivIcon
        appNameTV = binding.tvAppName
        appHintTV = binding.tvAppHint

        achieveModel?.let {
            targetIV.setImageResource(AchieveDataUtil.getAchieveIconResId(achieveModel!!))
            levelTV.text = this.getString(R.string.level_x, achieveModel?.level.toString())
            titleTV.text = this.getString(AchieveDataUtil.getAchieveTitleResId(achieveModel!!))
            if (pageFrom == FROM_ACHIEVEMENT) {
                contentTV.text = AchieveDataUtil.getFromAchievementAchievePageHintText(this, achieveModel!!)
            } else {
                contentTV.text = AchieveDataUtil.getFromAnswerAchievePageHintText(this, achieveModel!!)
            }
        }
        continueTVBT.setOnClickListener {
            finish()
        }
        sharedTVBT.setOnClickListener {
            startSharedFlow()
        }
    }

    override fun getLayoutRes(): View {
        binding = ActivityAchieveLayoutBinding.inflate(layoutInflater)
        return binding.root
    }

    private fun startSharedFlow() {
        prepareScreenShot()
        rootView.post{
            Toast.makeText(this, getString(R.string.taking_screenshot), Toast.LENGTH_SHORT).show()
            val sharedBitmap = try {
                val view = rootView
                if (view.width <= 0 || view.height <= 0) {
                    null
                } else {
                    createBitmap(view.width * 2, view.height * 2).also { bitmap ->
                        val canvas = Canvas(bitmap)
                        canvas.scale(2.0f, 2.0f)
                        view.draw(canvas)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }

            afterScreenShot()

            if (sharedBitmap == null) {
                sharedError()
                return@post
            }
            lifecycleScope.launch {
                val shared = try {
                    withContext(Dispatchers.IO) {
                        writeBitmapToCache(sharedBitmap)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    false
                } finally {
                    sharedBitmap.recycle()
                }
                if (shared) {
                    sharedImage()
                } else {
                    sharedError()
                }
            }
        }
    }

    private fun sharedImage() {
        try {
            val sharedImgFile = getShareImgFile()
            val sharedImgUri = APPFileProvider.getUriFromFile(this, sharedImgFile)

            val shareSubject = getString(R.string.share_with_your_friends)
            val shareText = MathConstants.SHARE_LINK

            val shareIntent = Intent()
            shareIntent.action = Intent.ACTION_SEND
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, shareSubject)
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText)
            shareIntent.putExtra(Intent.EXTRA_STREAM, sharedImgUri)
            shareIntent.type = "image/*"
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_with)))
        } catch (e: Exception) {
            e.printStackTrace()
            sharedError()
        }
    }

    private fun writeBitmapToCache(sharedBitmap: Bitmap): Boolean {
        try {
            val shareImgFile = getShareImgFile()
            if (shareImgFile.exists()) {
                shareImgFile.delete()
            }
            shareImgFile.createNewFile()
            FileOutputStream(shareImgFile).use { out ->
                return sharedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out).also {
                    out.flush()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    private fun getShareImgFile(): File {
        val cacheFileShareDir = File(APPFileProvider.getDeviceProtectedStorageContext(this).cacheDir.absolutePath + MathConstants.CACHE_FILE_SHARE_DIR)
        val cacheFileAchieveShareImgFile = File(cacheFileShareDir.absolutePath + MathConstants.CACHE_FILE_SHARE_ACHIEVE_SHARE_IMG_NAME)
        if (!cacheFileShareDir.exists()) {
            cacheFileShareDir.mkdir()
        }
        if (!cacheFileAchieveShareImgFile.exists()) {
            cacheFileAchieveShareImgFile.createNewFile()
        }
        return cacheFileAchieveShareImgFile
    }

    private fun sharedError() {
        Toast.makeText(this, getString(R.string.share_error), Toast.LENGTH_SHORT).show()
    }

    private fun afterScreenShot() {
        sharedTVBT.visibility = View.VISIBLE
        continueTVBT.visibility = View.VISIBLE
        shareCL.visibility = View.GONE
    }

    private fun prepareScreenShot() {
        sharedTVBT.visibility = View.GONE
        continueTVBT.visibility = View.GONE
        shareCL.visibility = View.VISIBLE
    }

    companion object {

        const val FROM_ANSWER = 1
        const val FROM_ACHIEVEMENT = 2

        private const val EXTRA_FROM_TYPE = "e_f"
        private const val EXTRA_ACHIEVE_TYPE = "e_t"

        fun actionStart(context: Context, achieveModel: AchieveModel, fromType: Int) {
            val intent = Intent(context, AchieveActivity::class.java)
            intent.putExtra(EXTRA_FROM_TYPE, fromType)
            intent.putExtra(EXTRA_ACHIEVE_TYPE, achieveModel.achieveType.name)
            context.startActivity(intent)
        }
    }
}