package com.zn.check.target

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.zn.check.base.fragment.BaseFragment
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.target.databinding.TargetFragmentMainBinding
import com.zn.check.target.databinding.TargetItemMainTabBinding
import com.zn.check.target.edit.TargetEditActivity
import com.zn.check.target.list.DayTargetListFragment
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.startActivity

class TargetFragment: BindingFragment<TargetFragmentMainBinding>() {

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): TargetFragmentMainBinding {
        return TargetFragmentMainBinding.inflate(inflater, container, false)
    }

    override fun initView() {
        super.initView()
        initFragment()
        initTabLayout()

        binding.btnEdit.background = DrawableBuilder()
            .gradient(
                com.zn.check.base.R.color.base_color_main.color(),
                com.zn.check.base.R.color.base_color_sub.color())
            .orientation(GradientDrawable.Orientation.LEFT_RIGHT)
            .cornerRadius(24.dpf)
            .build()
        binding.btnEdit.click {
            startActivity<TargetEditActivity>() {
                putExtra("name", "Tom")
            }
        }
    }

    private fun initFragment() {
        val fragments = listOf(
            DayTargetListFragment(),
            BaseFragment(),
            BaseFragment(),
            BaseFragment()
        )
        binding.viewPager.adapter = TargetPagerAdapter(this, fragments)
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
            }
        })
        binding.viewPager.currentItem = 0
    }

    private fun initTabLayout() {
        //绑定 TabLayout
        val titles = listOf(
            resources.getString(R.string.target_tab_day),
            resources.getString(R.string.target_tab_week),
            resources.getString(R.string.target_tab_month),
            resources.getString(R.string.target_tab_year),
        )
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            val tabBinding =TargetItemMainTabBinding.inflate(layoutInflater)
            tabBinding.tvTab.text = titles[position]
            tab.customView = tabBinding.root
        }.attach()

        val tabStrip = binding.tabLayout.getChildAt(0) as ViewGroup
        for (i in 0 until tabStrip.childCount) {
            val tabView = tabStrip.getChildAt(i)
            tabView.setPadding(
                5.dp,
                0,
                0,
                0
            )
        }

        initTabState()
    }

    private fun initTabState() {
        // 默认第一个选中
        updateTabState(binding.tabLayout.getTabAt(0), true)

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab) {
                    updateTabState(tab, true)
                }

                override fun onTabUnselected(tab: TabLayout.Tab) {
                    updateTabState(tab, false)
                }

                override fun onTabReselected(tab: TabLayout.Tab) {

                }
            }
        )
    }

    private fun updateTabState(
        tab: TabLayout.Tab?,
        selected: Boolean
    ) {

        val tv = tab?.customView
            ?.findViewById<TextView>(R.id.tv_tab)
            ?: return

        tv.isSelected = selected

        tv.paint.isFakeBoldText = selected

//        if (selected) {
//            tv.scaleX = 1.1f
//            tv.scaleY = 1.1f
//        } else {
//            tv.scaleX = 1f
//            tv.scaleY = 1f
//        }
    }

    class TargetPagerAdapter(
        fragment: Fragment,
        private val fragments: List<BaseFragment>
    ): FragmentStateAdapter(fragment) {

        override fun getItemCount() = fragments.size

        override fun createFragment(position: Int): Fragment = fragments[position]
    }
}