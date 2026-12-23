package com.example.forkmathgame.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.forkmathgame.page.home.AchieveRCVAdapter

abstract class BaseFragment: Fragment() {

    open var isShow = false

    private var isHiddenFlag = false

    abstract fun initData()

    abstract fun initView()

    abstract fun getLayoutRes(inflater: LayoutInflater, container: ViewGroup?, attachToParent: Boolean): View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = getLayoutRes(inflater, container, false)
        initData()
        initView()
        return rootView
    }

    override fun onResume() {
        if (!isHidden) {
            onShowingStateChanged(true)
        }
        super.onResume()
    }

    override fun onPause() {
        if (!isHidden) {
            onShowingStateChanged(false)
        }
        super.onPause()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        isHiddenFlag = hidden
        if (isHiddenFlag) {
            onShowingStateChanged(false)
        } else {
            onShowingStateChanged(true)
        }
        super.onHiddenChanged(hidden)
    }

    fun onShowingStateChanged(isShowing: Boolean) {
        this.isShow = isShowing
        if (isShow) {
            iAmShow()
        } else {
            iAmHidden()
        }
    }

    open fun iAmShow() {}

    open fun iAmHidden() {}

}