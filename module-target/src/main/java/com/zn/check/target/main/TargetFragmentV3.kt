package com.zn.check.target.main

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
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
import com.zn.check.target.main.bean.TargetMainPlanItem
import com.zn.check.target.main.bean.TargetMainPlanItemDiffCallback
import com.zn.check.target.main.binder.TargetMainPlanTaskBinder
import com.zn.check.target.main.vm.TargetMainViewModel
import com.zn.check.target.utils.bindEmptyData
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.string
import com.zn.libcommont.log.Logging
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

/**
 * 独立的周历 + 月历联动 BottomSheet
 * */
class TargetFragmentV3 : BindingFragment<TargetFragmentMainV2Binding>() {

    //private var selectedDate: LocalDate = LocalDate.now()
    private lateinit var weekAdapter: WeekAdapter
    private lateinit var monthAdapter: MonthAdapter
    private lateinit var sheetBehavior: BottomSheetBehavior<ConstraintLayout>

    private val planListAdapter = DiffMultiTypeAdapter(TargetMainPlanItemDiffCallback())

    private val viewModel by viewModels<TargetMainViewModel>()

    override fun createBinding(inflater: LayoutInflater, container: ViewGroup?) =
        TargetFragmentMainV2Binding.inflate(inflater, container, false)

    override fun initView() {
        super.initView()
        initWeekdays()
        initCalendars()
        initRecyclerView()
        initSheet()
        initAddBtn()
        renderSelectedDate()
    }

    override fun initData() {
        super.initData()
//        viewModel.selectedDate.observe(this) {
//            viewModel.loadTaskData(it)
//        }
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
        viewModel.setSelectedDate(LocalDate.now())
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
        weekAdapter = WeekAdapter(
            selected = { getSelectedDate() },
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

        monthAdapter = MonthAdapter(::selectDate)
        binding.recyclerViewMonth.layoutManager = GridLayoutManager(requireContext(), 7)
        binding.recyclerViewMonth.adapter = monthAdapter
    }

    private fun initRecyclerView() {
        binding.taskList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = planListAdapter
        }

        planListAdapter.apply {
            register(TargetMainPlanTaskBinder( onItemClick = {}, onSubtaskClick = {_, _ -> } ))
        }
    }

    private fun initSheet() {
        sheetBehavior = BottomSheetBehavior.from(binding.planSheet).apply {
            isFitToContents = false

            peekHeight = 80.dp    // 收起：面板露出的高度
            halfExpandedRatio = 0.58f      // 半展开：约 58%
            expandedOffset = 160.dp // 展开：面板顶部到父容器的距离

            isHideable = false
            state = BottomSheetBehavior.STATE_EXPANDED //默认展开
            addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    showMonth(newState == BottomSheetBehavior.STATE_HALF_EXPANDED)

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

    private fun initAddBtn() {
        binding.btnAdd.isClickable = true
        binding.btnAdd.isFocusable = true
        binding.btnAdd.click {
//            PlanAddDialogV2.newInstance(PlanInfo(0L, PlanType.DAY, 0L, 0L, listOf()))
//                .show(childFragmentManager)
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
        val monthHeight = if (show) 240.dp else 48.dp
        binding.recyclerViewMonth.layoutParams =
            binding.recyclerViewMonth.layoutParams.apply { height = monthHeight }
        binding.tvMonth.text = getSelectedDate().format(DateTimeFormatter.ofPattern("yyyy年 M月"))
        monthAdapter.submit(getSelectedDate())
    }

    private fun selectDate(date: LocalDate) {
        Logging.i { "date: $date" }
        //selectedDate = date
        viewModel.setSelectedDate(date)
        renderSelectedDate()
        weekAdapter.notifyDataSetChanged()
        monthAdapter.submit(date)
        val targetPage = weekAdapter.pageFor(date)
        if (binding.viewPagerWeek.currentItem != targetPage) binding.viewPagerWeek.setCurrentItem(
            targetPage,
            false
        )
    }

    private fun renderSelectedDate() {
        binding.tvMonth.text = getSelectedDate().format(DateTimeFormatter.ofPattern("yyyy年 M月"))
        binding.tvSelectedDate.text =
            getSelectedDate().format(DateTimeFormatter.ofPattern("M月d日，EEEE"))
                .replace("Monday", "星期一").replace("Tuesday", "星期二")
                .replace("Wednesday", "星期三").replace("Thursday", "星期四")
                .replace("Friday", "星期五").replace("Saturday", "星期六")
                .replace("Sunday", "星期日")
    }

    private fun getSelectedDate(): LocalDate {
        //return selectedDate
        return viewModel.selectedDate.value ?: LocalDate.now()
    }

    private fun showEmpty(isEmpty: Boolean) = with(binding.layoutEmpty) {
        root.isVisible = isEmpty
        bindEmptyData(desc = R.string.target_main_plan_empty.string())
    }

    private inner class WeekAdapter(
        private val selected: () -> LocalDate,
        private val onSelected: (LocalDate) -> Unit
    ) : RecyclerView.Adapter<WeekHolder>() {
        private val today = LocalDate.now()
        private val baseWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
        val initialPage = Int.MAX_VALUE / 2

        override fun getItemCount() = Int.MAX_VALUE

        fun weekStart(position: Int) = baseWeek.plusWeeks((position - initialPage).toLong())

        fun pageFor(date: LocalDate): Int = initialPage +
                ((date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
                    .toEpochDay() - baseWeek.toEpochDay()) / 7).toInt()

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeekHolder {
            val row = LayoutInflater.from(parent.context).inflate(
                R.layout.target_item_week_page,
                parent,
                false
            ) as LinearLayout
            return WeekHolder(row)
        }

        override fun onBindViewHolder(holder: WeekHolder, position: Int) =
            holder.bind(weekStart(position), selected(), onSelected)
    }

    private inner class WeekHolder(
        private val row: LinearLayout
    ) : RecyclerView.ViewHolder(row) {
        fun bind(start: LocalDate, selected: LocalDate, onSelected: (LocalDate) -> Unit) {
            row.removeAllViews()
            (0..6).forEach { offset ->
                val date = start.plusDays(offset.toLong())
                row.addView(
                    dateCell(date, selected, onSelected),
                    LinearLayout.LayoutParams(0, -1, 1f)
                )
            }
        }
    }

    private fun dateCell(
        date: LocalDate,
        selected: LocalDate,
        onSelected: (LocalDate) -> Unit
    ): View {
        val cell = LayoutInflater.from(requireContext())
            .inflate(R.layout.target_item_month_day, binding.viewPagerWeek, false)
        val tvDay = cell.findViewById<TextView>(R.id.tv_day)
        val viewStatus = cell.findViewById<View>(R.id.view_status)
        tvDay.text = date.dayOfMonth.toString()
        tvDay.background = getDayItemBackground(date == selected)
        tvDay.setTextColor(getDayItemTextColor(date == selected))
        viewStatus.isVisible = (date == selected).not()
        cell.click {
            Logging.d { "onSelected" }
            onSelected(date)
        }
        return cell
    }


    private inner class MonthAdapter(
        private val onSelected: (LocalDate) -> Unit
    ) : RecyclerView.Adapter<MonthHolder>() {

        private var dates = emptyList<LocalDate?>()
        private var selected = LocalDate.now()

        fun submit(date: LocalDate) {
            selected = date
            val month = YearMonth.from(date)
            val first = month.atDay(1)
            val offset = first.dayOfWeek.value % 7
            dates = List(offset) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
            notifyDataSetChanged()
        }

        override fun getItemCount() = dates.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonthHolder =
            MonthHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.target_item_month_day, parent, false)
            )

        override fun onBindViewHolder(holder: MonthHolder, position: Int) =
            holder.bind(dates[position], selected, onSelected)
    }

    private inner class MonthHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDay: TextView = itemView.findViewById(R.id.tv_day)
        private val viewStatus = itemView.findViewById<View>(R.id.view_status)

        fun bind(date: LocalDate?, selected: LocalDate, onSelected: (LocalDate) -> Unit) {
            tvDay.text = date?.dayOfMonth?.toString().orEmpty()
            tvDay.background = getDayItemBackground(date == selected)
            tvDay.setTextColor(getDayItemTextColor(date == selected))
            tvDay.click {
            Logging.d { "onSelected" }
                date?.let(onSelected)
            }
            viewStatus.isVisible = (date != null && date != selected)
        }
    }

    private fun getDayItemBackground(isSelected: Boolean): Drawable? {
        return if (isSelected) {
            DrawableBuilder()
                .solidColor(R.color.target_day_select_bg.color())
                .cornerRadius(15.dpf)
                .build()
        } else null
    }

    private fun getDayItemTextColor(isSelected: Boolean): Int {
        return if (isSelected) com.zn.check.base.R.color.base_color_white.color() else com.zn.check.base.R.color.base_color_text.color()
    }

    private fun getTaskIconBackground(color: Int): Drawable {
        return DrawableBuilder()
            .solidColor(color)
            .cornerRadius(27.dpf)
            .build()
    }

    private fun getTaskDoneBackground(isDone: Boolean): Drawable {
        return DrawableBuilder()
            .solidColor(if (isDone) R.color.target_day_select_bg.color() else com.zn.check.base.R.color.base_color_white.color())
            .cornerRadius(13.dpf)
            .build()
    }
}
