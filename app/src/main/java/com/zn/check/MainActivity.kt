package com.zn.check

import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.zn.check.base.activity.BaseActivity
import com.zn.check.base.fragment.BaseFragment
import com.zn.check.base.service.CheckServiceLoader
import com.zn.check.base.service.IPersonService
import com.zn.check.base.service.ITargetService
import com.zn.check.base.service.ITimerService
import com.zn.libcommont.log.Logging
import com.zn.check.databinding.ActivityMainBinding
import com.zn.check.databinding.LayoutMainTabItemBinding
import com.zn.libcommont.ext.color

class MainActivity : BaseActivity() {

    companion object {
        const val TAG = "MainActivity"

        const val TAB_INDEX_TARGET = 0
        const val TAB_INDEX_CHECK = 1
        const val TAB_INDEX_TIMER = 2
        const val TAB_INDEX_ME = 3
    }

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initFragment()

        Logging.d { "" }
        Logging.tag("MainActivity_TAG").d { "test" }
    }

    override fun isStatusBarDark() = false

    override fun getStatusBarColorRes(): Int {
        return com.zn.check.base.R.color.base_color_main
    }

    private fun initView() = with(binding) {
        tabTarget.setRes(TabItem(TAB_INDEX_TARGET, R.string.app_target, com.zn.check.base.R.drawable.base_svg_ui_target, com.zn.check.base.R.drawable.base_svg_ui_target_check))
        tabCheck.setRes(TabItem(TAB_INDEX_CHECK, R.string.app_check, com.zn.check.base.R.drawable.base_svg_ui_list_alt, com.zn.check.base.R.drawable.base_svg_ui_list_alt_check))
        tabTimer.setRes(TabItem(TAB_INDEX_TIMER, R.string.app_timer, com.zn.check.base.R.drawable.base_svg_ui_alarm, com.zn.check.base.R.drawable.base_svg_ui_alarm_on))
        tabMe.setRes(TabItem(TAB_INDEX_ME, R.string.app_me, com.zn.check.base.R.drawable.base_svg_ui_person, com.zn.check.base.R.drawable.base_svg_ui_manage_accounts))
        updateTabSelect(TAB_INDEX_TARGET)
    }

    private fun initFragment() {
        val fragments = mutableListOf<BaseFragment>()
        val targetService = CheckServiceLoader.load(ITargetService::class.java)
        val timerService = CheckServiceLoader.load(ITimerService::class.java)
        val personService = CheckServiceLoader.load(IPersonService::class.java)
        fragments.add(targetService?.getTargetFragment() ?: BaseFragment())
        fragments.add(BaseFragment())
        fragments.add(timerService?.getTimerFragment() ?: BaseFragment())
        fragments.add(personService?.getPersonFragment() ?: BaseFragment())

        binding.viewPager.adapter = MainPagerAdapter(this, fragments)
        //binding.viewPager.offscreenPageLimit = 2
        binding.viewPager.isUserInputEnabled = false // 禁用滑动
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                Logging.d { "position:$position" }
            }
        })
    }

    private fun updateTabSelect(index: Int) = with(binding) {
        tabTarget.setSelect(index == TAB_INDEX_TARGET)
        tabCheck.setSelect(index == TAB_INDEX_CHECK)
        tabTimer.setSelect(index == TAB_INDEX_TIMER)
        tabMe.setSelect(index == TAB_INDEX_ME)
        viewPager.currentItem = index

        //修改状态栏颜色
        updateStatusBarColor(
            when (index) {
                TAB_INDEX_TARGET -> com.zn.check.base.R.color.base_target_bg
                TAB_INDEX_ME -> com.zn.check.base.R.color.base_color_white
                else -> com.zn.check.base.R.color.base_color_main
            }.color(),
            index == TAB_INDEX_TARGET || index == TAB_INDEX_ME)
    }

    private fun LayoutMainTabItemBinding.setRes(item: TabItem) {
        ivIcon.setImageResource(item.iconResId)
        tvName.setText(item.nameResId)
        root.setOnClickListener {
            updateTabSelect(item.index)
        }
        root.tag = item
    }

    private fun LayoutMainTabItemBinding.setSelect(isSelect: Boolean) {
        val colorRes =
            if (isSelect) com.zn.check.base.R.color.base_color_main
            else com.zn.check.base.R.color.base_color_text
        val item = (root.tag as? TabItem)
        if (item?.selectIconResId != null) {
            ivIcon.setImageResource(if (isSelect) item.selectIconResId else item.iconResId)
        }
        ivIcon.imageTintList = ContextCompat.getColorStateList(this@MainActivity, colorRes)
        tvName.setTextColor(getColor(colorRes))
        layoutSelected.isSelected = isSelect
    }

    class MainPagerAdapter(
        fragmentActivity: FragmentActivity,
        private val fragments: List<BaseFragment>
    ): FragmentStateAdapter(fragmentActivity) {

        override fun getItemCount() = fragments.size

        override fun createFragment(position: Int): Fragment = fragments[position]
    }

    data class TabItem(
        val index: Int,
        val nameResId: Int,
        val iconResId: Int,
        val selectIconResId: Int? = null
    )
}