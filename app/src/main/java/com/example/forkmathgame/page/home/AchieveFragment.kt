package com.example.forkmathgame.page.home

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.forkmathgame.R
import com.example.forkmathgame.base.BaseFragment
import com.example.forkmathgame.databinding.FragmentAchieveBinding


class AchieveFragment : BaseFragment() {
    private val binding get() = _binding!!

    var _binding: FragmentAchieveBinding? = null

    private lateinit var achieveRCV: RecyclerView

    private var achieveRCVAdapter: AchieveRCVAdapter? = null


    override fun initData() {
    }

    override fun initView() {
        achieveRCV = binding.rcvAchieve
        activity?.let {
            achieveRCVAdapter = AchieveRCVAdapter(it)
            achieveRCV.adapter = achieveRCVAdapter
            achieveRCV.layoutManager = LinearLayoutManager(it)
            achieveRCV.addItemDecoration(ItemDecoration())
        }
    }

    override fun getLayoutRes(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToParent: Boolean
    ): View {
        _binding = FragmentAchieveBinding.inflate(inflater, container, attachToParent)
        return binding.root
    }

    inner class ItemDecoration: RecyclerView.ItemDecoration() {
        private var itemSpace = 0

        init {
            activity?.let {
                itemSpace = it.resources.getDimension(R.dimen.dp_10).toInt()
            }
        }

        override fun getItemOffsets(
            outRect: Rect,
            view: View,
            parent: RecyclerView,
            state: RecyclerView.State
        ) {
            outRect.bottom = itemSpace
        }
    }
}