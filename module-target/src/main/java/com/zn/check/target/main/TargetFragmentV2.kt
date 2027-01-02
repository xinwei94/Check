package com.zn.check.target.main

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.zn.check.base.dialog.show
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.target.R
import com.zn.check.target.add.PlanAddDialogV2
import com.zn.check.target.bean.PlanInfo
import com.zn.check.target.bean.PlanType
import com.zn.check.target.databinding.TargetFragmentMainV2Binding
import com.zn.check.target.databinding.TargetItemCalendarDayBinding
import com.zn.check.target.main.bean.CalendarItem
import com.zn.check.target.main.bean.CalendarItemDiffCallback
import com.zn.check.target.main.bean.TargetMainPlanItem
import com.zn.check.target.main.bean.TargetMainPlanItemDiffCallback
import com.zn.check.target.main.binder.CalendarDayBinder
import com.zn.check.target.main.binder.TargetMainPlanTaskBinder
import com.zn.check.target.main.dialog.TaskCompletedDialog
import com.zn.check.target.main.vm.TargetMainViewModel
import com.zn.check.target.main.vm.TimerViewModel
import com.zn.check.target.manage.TargetTaskManageActivity
import com.zn.check.target.utils.bindData
import com.zn.check.target.utils.bindEmptyData
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dayOffset
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.getStatusBarHeight
import com.zn.libcommont.ext.isBeforeToday
import com.zn.libcommont.ext.isToday
import com.zn.libcommont.ext.moveLeftRotate
import com.zn.libcommont.ext.moveRightRotate
import com.zn.libcommont.ext.padding
import com.zn.libcommont.ext.startActivity
import com.zn.libcommont.ext.string
import com.zn.libcommont.ext.toDateString
import com.zn.libcommont.log.Logging
import com.zn.libcommont.utils.ScreenUtils
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs

/**
 * 独立的周历 + 月历联动 BottomSheet
 * */
class TargetFragmentV2 : BindingFragment<TargetFragmentMainV2Binding>() {

    private lateinit var weekAdapter: WeekAdapter

    private lateinit var sheetBehavior: BottomSheetBehavior<ConstraintLayout>

    private val monthCalendarAdapter = DiffMultiTypeAdapter(CalendarItemDiffCallback())

    private val planListAdapter = DiffMultiTypeAdapter(TargetMainPlanItemDiffCallback())

    private val viewModel by viewModels<TargetMainViewModel>()

    private val timerViewModel by viewModels<TimerViewModel>()

    private var isHideAddBtn = false
    private var isAddBtnAnimPlaying = false

    override fun createBinding(inflater: LayoutInflater, container: ViewGroup?) =
        TargetFragmentMainV2Binding.inflate(inflater, container, false)

    override fun initView() {
        super.initView()
        initHeader()
        initWeekdays()
        initCalendars()
        initRecyclerView()
        initSheet()
        initAddBtn()
    }

    override fun initData() {
        super.initData()
        viewLifecycleOwner.lifecycleScope.launch {

            launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.selectedDate.collect { date ->
                        // date 发生变化时回调
                        date ?: return@collect

                        binding.tvMonth.text = "${date.monthValue}"
                        binding.tvYear.text = R.string.target_main_year_title.string(date.year)
                        binding.tvSelectedDate.text = date.toDateOffsetString()
                        animateAddBtn(date.isBeforeToday()) // 添加按钮显隐动画
                        showTodayBtn(date.isToday().not())
                    }
                }
            }

            launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    timerViewModel.onPageVisible()
                    try {
                        timerViewModel.remainingSeconds.collect { seconds -> //collect是一个持续运行的挂起操作，生命周期变化时会被取消，随后执行finally
                            Logging.i { "remainingSeconds: $seconds" }
                            if (seconds <= 0) {
                                viewModel.handleUpdateProgressFromTimer()
                            }
                        }
                    } finally {
                        timerViewModel.onPageHidden()
                    }
                }
            }
        }

        viewModel.planTasks.observe(this) { items ->
            planListAdapter.submitList(items)

            val isEmptyList = items.isEmpty()
            binding.tvProgress.apply {
                text = R.string.target_main_plan_progress.string(
                    items.count { it is TargetMainPlanItem.NormalPlanTaskItem && it.data.isCompleted },
                    items.count { it is TargetMainPlanItem.NormalPlanTaskItem })
                isVisible = isEmptyList.not()
            }
            showEmpty(isEmptyList)
        }

        viewModel.monthCalendarItemList.observe(this) { items ->
            monthCalendarAdapter.submitList(items)
            updateWeekViewPager(getSelectedDate())
            updateSheetBehaviorHalfExpandedRatio(items.size)
        }

        viewModel.updateTimer.observe(this) { seconds ->
            if (null == seconds) {
                timerViewModel.stop()
            } else {
                timerViewModel.setDeadlineAfter(seconds)
                timerViewModel.start()
            }
        }

        viewModel.setSelectedDate(LocalDate.now())
    }

    override fun setPageMarginTop(statusBarHeight: Int) {
        binding.calendarHeader.padding(top = statusBarHeight)
    }

    private fun initHeader() {
        binding.btnToday.click {
            viewModel.setSelectedDate(LocalDate.now())
        }
        binding.btnMore.click {
            startActivity<TargetTaskManageActivity>()
        }
    }

    private fun initWeekdays() {
        resources.getStringArray(R.array.target_weekdays).forEach { label ->
            binding.layoutWeekdays.addView(TextView(requireContext()).apply {
                text = label
                textSize = 12f
                setTextColor(com.zn.check.base.R.color.base_color_text_gray.color())
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
            })
        }
    }

    private fun initCalendars() {
        // 周历
        weekAdapter = WeekAdapter(
            dayItem = { viewModel.createWeekCalendarDayItem(it) },
            onSelected = ::selectDate
        )
        binding.viewPagerWeek.adapter = weekAdapter
        binding.viewPagerWeek.setCurrentItem(weekAdapter.initialPage, false)
        binding.viewPagerWeek.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                Logging.i { "position: $position" }
                val weekStart = weekAdapter.weekStart(position)
                val current = getSelectedDate()
                if (current < weekStart || current >= weekStart.plusDays(7)) {
                    Logging.i { "onPageSelected selectDate" }
                    selectDate(weekStart)
                }
            }
        })

        // 月历
        binding.recyclerViewMonth.apply {
            layoutManager = GridLayoutManager(requireContext(), 7)
            adapter = monthCalendarAdapter
        }
        monthCalendarAdapter.apply {
            register(CalendarDayBinder { item ->
                item.date?.let {
                    selectDate(it)
                }
            })
        }
    }

    private fun initRecyclerView() {
        binding.taskList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = planListAdapter
        }

        planListAdapter.apply {
            register(TargetMainPlanTaskBinder(
                onItemClick = { item ->
                    handleClickPlanTaskItem(item)
                },
                onSubtaskClick = { item, subtask ->
                    viewModel.handleSubtaskClick(item, subtask)
                }
            ))
        }
    }

    private fun handleClickPlanTaskItem(item: TargetMainPlanItem.NormalPlanTaskItem) {
        if (item.data.subtasks.isNullOrEmpty()) {
            TaskCompletedDialog.newInstance(item.date, item.data.task, item.data.isCompleted).apply {
                setClickCallback {
                    viewModel.handlePlanTaskClick(item)
                }
            }.show(childFragmentManager)
        } else {
            viewModel.handlePlanTaskClick(item)
        }
    }

    private fun initSheet() {
        val halfExpandedRatioValue = getHalfExpandedRatioValue()
        Logging.i { "halfExpandedRatioValue: $halfExpandedRatioValue" }
        sheetBehavior = BottomSheetBehavior.from(binding.planSheet).apply {
            isFitToContents = false

            peekHeight = 80.dp          // 收起：面板露出的高度
            halfExpandedRatio = halfExpandedRatioValue   // 半展开：0.58->半展开时占父容器高度的58%
            expandedOffset = getExpandedOffsetValue() // 展开：面板顶部到父容器的距离

            isHideable = false
            state = BottomSheetBehavior.STATE_EXPANDED //默认展开
            addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    Logging.i { "newState: $newState" }
                    /**
                     * STATE_DRAGGING	1	正在被手指拖动
                     * STATE_SETTLING	2	正在自动调整位置（动画过程中）
                     * STATE_EXPANDED	3	完全展开
                     * STATE_COLLAPSED	4	折叠状态，只显示 Peek Height
                     * STATE_HIDDEN	    5   完全隐藏
                     * STATE_HALF_EXPANDED	6	半展开状态
                     */
                    if (newState == BottomSheetBehavior.STATE_EXPANDED
                        || newState == BottomSheetBehavior.STATE_HALF_EXPANDED) {
                        showMonth(newState == BottomSheetBehavior.STATE_HALF_EXPANDED)
                    }

                    //收起态立即弹回半展开
                    if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                        sheetBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
                    }
                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {
                    //Logging.i { "onSlide slideOffset:$slideOffset" }
                    // 拖动过程中按位置连续切换，避免等松手后才展开日历。
                    showMonth(slideOffset < 0.98f)
                }
            })
        }
    }

    // 根据月历数据显示的行数，调整半展开状态的高度
    private fun updateSheetBehaviorHalfExpandedRatio(monthItemSize: Int) {
        // 计算月历行数
        val rows = monthItemSize / 7 + if (monthItemSize % 7 == 0) 0 else 1
        val ratio = getHalfExpandedRatioValue(rows)
        Logging.i { "monthItemSize: $monthItemSize, rows: $rows, ratio: $ratio" }
        if (sheetBehavior.halfExpandedRatio == ratio) {
            return
        }
        Logging.i { "set halfExpandedRatio" }
        sheetBehavior.halfExpandedRatio = ratio
    }

    private fun getExpandedOffsetValue(): Int {
        return 76.dp + 38.dp + getStatusBarHeight()
    }

    private fun getHalfExpandedRatioValue(rows: Int = 5): Float {
        val ratio = 1 - (getExpandedOffsetValue() + (rows - 1) * 38.dp) / ScreenUtils.heightPx(requireContext()).toFloat()
        Logging.i { "ratio: $ratio" }
        return ratio.coerceIn(0.3f, 0.9f)
    }

    private fun initAddBtn() {
        binding.btnAdd.isClickable = true
        binding.btnAdd.isFocusable = true
        binding.btnAdd.click {
            val date = getSelectedDate()
            if (date.isBeforeToday()) {
                Logging.i { "btnAdd click: isBeforeToday" }
                return@click
            }
            PlanAddDialogV2.newInstance(date).show(childFragmentManager)
        }
    }

    private fun showMonth(show: Boolean) {
        if (show && binding.recyclerViewMonth.isVisible) {
            //Logging.i { "showMonth show, return" }
            return
        }
        if (show.not() && binding.viewPagerWeek.isVisible) {
            //Logging.i { "showMonth hide, return" }
            return
        }
        Logging.i { "showMonth show:$show" }
        binding.recyclerViewMonth.isVisible = show
        binding.viewPagerWeek.isVisible = show.not()
//        val monthHeight = if (show) 240.dp else 48.dp
//        binding.monthGrid.layoutParams =
//            binding.monthGrid.layoutParams.apply { height = monthHeight }
    }

    private fun selectDate(date: LocalDate) {
        Logging.i { "date: $date" }
        viewModel.setSelectedDate(date)
        //updateWeekViewPager(date)
    }

    private fun updateWeekViewPager(date: LocalDate) {
        weekAdapter.notifyDataSetChanged()
        val targetPage = weekAdapter.pageFor(date)
        if (binding.viewPagerWeek.currentItem != targetPage) binding.viewPagerWeek.setCurrentItem(
            targetPage,
            false
        )
    }

    private fun getSelectedDate(): LocalDate {
        return viewModel.selectedDate.value ?: LocalDate.now()
    }

    private fun showEmpty(isEmpty: Boolean) = with(binding.layoutEmpty) {
        root.isVisible = isEmpty
        bindEmptyData(desc = R.string.target_main_plan_empty.string())
    }

    private fun showTodayBtn(show: Boolean) {
        binding.btnToday.isVisible = show
        binding.tvToday.isVisible = show
        binding.tvToday.text = LocalDate.now().dayOfMonth.toString()
    }

    private fun LocalDate.toDateOffsetString(): String {
        return when (val offset = dayOffset()) {
            -2L -> R.string.target_day_before_yesterday.string()
            -1L -> R.string.target_day_yesterday.string()
            0L -> R.string.target_day_today.string()
            1L -> R.string.target_day_tomorrow.string()
            2L -> R.string.target_day_after_tomorrow.string()
            else -> {
                if (offset > 0) {
                    R.string.target_main_days_after
                } else {
                    R.string.target_main_days_ago
                }.string(abs(offset))
            }
        }
    }

    private fun animateAddBtn(isHide: Boolean, force: Boolean = false) {
        if (isHideAddBtn == isHide && force.not()) {
            Logging.d { "isHide not change, return" }
            return
        }
        isHideAddBtn = isHide
        Logging.d { "isHide: $isHide, force: $force" }
        if (isAddBtnAnimPlaying) {
            Logging.d { "anim is playing, return" }
            return
        }
        Logging.d { "isHide: $isHide, start" }
        isAddBtnAnimPlaying = true
        val distance = 64.dpf
        val degrees = 90f
        val duration = 800L
        if (isHide) {
            binding.btnAdd.moveLeftRotate(
                distance = distance,
                degrees = degrees,
                duration = duration,
                tension = 1.4f) {
                isAddBtnAnimPlaying = false
                if (isHideAddBtn.not()) {
                    animateAddBtn(isHide = false, force = true)
                }
            }
        } else {
            binding.btnAdd.moveRightRotate(
                distance = distance,
                degrees = degrees,
                duration = duration,
                tension = 1.2f) {
                isAddBtnAnimPlaying = false
                if (isHideAddBtn) {
                    animateAddBtn(isHide = true, force = true)
                }
            }
        }
    }

    private inner class WeekAdapter(
        private val dayItem: (LocalDate) -> CalendarItem.DayItem,
        private val onSelected: (LocalDate) -> Unit
    ) : RecyclerView.Adapter<WeekHolder>() {

        private val today = LocalDate.now()
        private val baseWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) //获取当前日期所在星期的周一日期（如果今天就是周日，则返回今天）
        val initialPage = Int.MAX_VALUE / 2

        override fun getItemCount() = Int.MAX_VALUE

        //在baseWeek的基础上增加n周，返回一个新的LocalDate，原来的baseWeek不变 (如：(2026/12/13 周日) + 1周 = (2026/12/20 周日) )
        fun weekStart(position: Int) = baseWeek.plusWeeks((position - initialPage).toLong())

        fun pageFor(date: LocalDate): Int {
            //计算date所在的星期，是从baseWeek开始的第几周（从0开始计数）
            val offsetWeek = ((date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay() - baseWeek.toEpochDay()) / 7).toInt()
            return initialPage + offsetWeek
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeekHolder {
            val row = LayoutInflater.from(parent.context).inflate(
                R.layout.target_item_week_page,
                parent,
                false
            ) as LinearLayout
            return WeekHolder(row)
        }

        override fun onBindViewHolder(holder: WeekHolder, position: Int) =
            holder.bind(weekStart(position), dayItem, onSelected)
    }

    private inner class WeekHolder(
        private val row: LinearLayout
    ) : RecyclerView.ViewHolder(row) {

        fun bind(start: LocalDate, createDayItem: (LocalDate) -> CalendarItem.DayItem, onSelected: (LocalDate) -> Unit) {
            row.removeAllViews()
            (0..6).forEach { offset ->
                val date = start.plusDays(offset.toLong())
                row.addView(
                    dateCell(date, createDayItem, onSelected),
                    LinearLayout.LayoutParams(0, -1, 1f)
                )
            }
        }
    }

    private fun dateCell(
        date: LocalDate,
        dayItem: (LocalDate) -> CalendarItem.DayItem,
        onSelected: (LocalDate) -> Unit
    ): View {
        val binding = TargetItemCalendarDayBinding.inflate(
            LayoutInflater.from(requireContext()),
            binding.viewPagerWeek,
            false
        )
        binding.bindData(dayItem(date))
        binding.root.click {
            Logging.d { "onSelected" }
            onSelected(date)
        }
        return binding.root
    }
}
