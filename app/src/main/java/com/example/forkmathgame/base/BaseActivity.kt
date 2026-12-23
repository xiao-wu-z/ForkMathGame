package com.example.forkmathgame.base


import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.PersistableBundle
import android.view.View
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import com.example.forkmathgame.utils.LanguageUtil

abstract class BaseActivity: AppCompatActivity(){
    open var isForeground = false
    open var isStop = true

    abstract fun initData()

    abstract fun initView()

    abstract fun getLayoutRes(): View

    open fun isSetOrientation() = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(getLayoutRes())
        if (isSetOrientation()) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        initData()
        initView()
    }

    override fun attachBaseContext(newBase: Context){
        super.attachBaseContext(LanguageUtil.changeLanguageWithContext(newBase, LanguageUtil.getLanguageIndex(newBase)))
    }

    override fun onStart() {
        isStop = false
        super.onStart()
    }

    override fun onResume() {
        isForeground = true
        super.onResume()
    }

    override fun onPause() {
        isForeground = false
        super.onPause()
    }

    override fun onStop() {
        isStop = true
        super.onStop()
    }

    protected fun getContext() = this

}