package com.zn.check.target.add

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.animation.ValueAnimator
import android.graphics.Paint
import android.text.TextPaint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import androidx.core.view.isVisible
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.zn.check.base.dialog.BaseBottomSheetDialogFragment
import com.zn.check.base.dialog.show
import com.zn.check.base.widget.DragDiffMultiTypeAdapter
import com.zn.check.target.R
import com.zn.check.target.add.bean.PlanAddItem
import com.zn.check.target.add.bean.PlanAddItemDiffCallback
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.binder.PlanAddNewBinder
import com.zn.check.target.add.binder.PlanNormalBinder
import com.zn.check.target.add.binder.PlanPlaceholderBinder
import com.zn.check.target.add.binder.PlanRecommendBinder
import com.zn.check.target.add.binder.PlanTargetLargeBinder
import com.zn.check.target.add.binder.PlanTargetSmallBinder
import com.zn.check.target.add.binder.PlanTargetCreateBinder
import com.zn.check.target.add.create.TargetCreateDialog
import com.zn.check.target.add.edit.PlanTaskEditDialog
import com.zn.check.target.add.search.TargetSearchDialog
import com.zn.check.target.add.vm.PlanAddViewModelV2
import com.zn.check.target.databinding.TargetDialogAddPlanV2Binding
import com.zn.check.target.widget.CalendarWeekAdapter
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.getOrNull
import com.zn.libcommont.ext.isToday
import com.zn.libcommont.ext.spToPx
import com.zn.libcommont.ext.string
import com.zn.libcommont.ext.toBundleValue
import com.zn.libcommont.ext.toLocalDateForBundle
import com.zn.libcommont.ext.toast
import com.zn.libcommont.log.Logging
import com.zn.libcommont.utils.ScreenUtils
import java.time.LocalDate

/**
 * 添加计划
 */
class PlanAddDialogV2 : BaseBottomSheetDialogFragment<TargetDialogAddPlanV2Binding>() {

    private data class DragFinishUpdates(
        val movedFrom: Int? = null,
        val movedTo: Int? = null,
        val removedPosition: Int? = null,
        val removedSlotPosition: Int? = null,
        val convertedPosition: Int? = null,
        val insertedPosition: Int? = null
    )

    companion object {
        const val KEY_DATE = "key_date"
        fun newInstance(info: LocalDate) = PlanAddDialogV2().apply {
            arguments = bundleOf(
                KEY_DATE to info.toBundleValue()
            )
        }

        /**
         * 保存按钮的显示状态
         */
        const val SAVE_BTN_STATUS_GONE = 0      // 隐藏
        const val SAVE_BTN_STATUS_ROUND = 1     // 圆形按钮
        const val SAVE_BTN_STATUS_EXPAND = 2    // 展开的方形按钮
    }

    private val date by lazy {
        requireArguments().getLong(KEY_DATE).toLocalDateForBundle()
    }

    private val targetItemTextPaint by lazy {
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 14f.spToPx(requireContext())
        }
    }

    private lateinit var weekAdapter: CalendarWeekAdapter

    private val listAdapter = DragDiffMultiTypeAdapter(PlanAddItemDiffCallback())

    private val viewModel by viewModels<PlanAddViewModelV2>()

    private var activeDragPosition = RecyclerView.NO_POSITION
    private var dragStartPosition = RecyclerView.NO_POSITION

    private var isSearchBtnVisible = false
    private var isSaveBtnAnimPlaying = false
    private var saveBtnStatus = SAVE_BTN_STATUS_GONE
    private var saveBtnWidthAnimator: ValueAnimator? = null

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = TargetDialogAddPlanV2Binding.inflate(
        inflater,
        container,
        false
    )

    override fun draggable() = false

    override fun heightRatio() = 0.9f

    override fun initView() {
        super.initView()
        initPageBtn()
        initCalendars()
        initRecyclerView()
        initBottomBg()
    }

    override fun initData() {
        super.initData()
        viewModel.selectedDate.observe(this) { date ->
            updateHeader(date)
            updateWeekViewPager(date)
        }
        viewModel.updateStatistics.observe(this) { _ ->
            updateStatistics()
        }
        viewModel.itemList.observe(this) { items ->
            listAdapter.submitList(items)
            binding.recyclerView.post { updateSearchButtonVisibility() }
        }
        viewModel.canSave.observe(this) { showSave ->
            updateSaveButtonVisibility(showSave)
        }
        viewModel.saveResult.observe(this) {
            if (it.not()) {
                com.zn.check.base.R.string.base_toast_failed.toast()
                return@observe
            }
            com.zn.check.base.R.string.base_toast_success.toast()
            dismiss()
        }

        val smallItemTextWith = (ScreenUtils.widthPx(requireContext()) / 3) - (3 + 6).dp * 2
        viewModel.checkTargetItemStyle { text ->
            val textWidth = measureTargetItemTextWidth(text)
            textWidth > smallItemTextWith * 2
        }

        viewModel.setSelectedDate(date, isFirst = true)

        // dialog回传数据
        addDialogResultListener()
    }

    private fun initRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(context, 3).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int = when (
                        listAdapter.currentList.getOrNull(position)
                    ) {
                        is PlanAddItem.TargetLargeItem -> if ((listAdapter.currentList.getOrNull(
                                position
                            ) as? PlanAddItem.TargetLargeItem)?.isInPlanArea == true
                        ) 3 else 2

                        is PlanAddItem.TargetSmallItem -> if ((listAdapter.currentList.getOrNull(
                                position
                            ) as? PlanAddItem.TargetSmallItem)?.isInPlanArea == true
                        ) 3 else 1

                        else -> 3
                    }
                }
            }
            adapter = listAdapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    updateSearchButtonVisibility()
                }
            })
        }

        listAdapter.apply {
            register(PlanAddNewBinder {})
            register(
                PlanNormalBinder(
                    onEditClick = { item ->
                        PlanTaskEditDialog.newInstance(item).show(childFragmentManager)
                    },
                    onDurationChangeFinished = { item, duration ->
//                        val position = listAdapter.currentList.indexOf(item)
//                        if (position >= 0) {
//                            listAdapter.updateItem(position, item.copy(duration = duration))
//                        }
                        viewModel.handleDurationChangeFinished(item, duration)
                    })
            )
            register(PlanRecommendBinder(
                onAddClick = { item ->
                    viewModel.handleAddRecommendItem(item)
                },
                onRemoveClick = { item ->
                    viewModel.handleRemoveRecommendItem(item)
                }
            ))
            register(PlanPlaceholderBinder())
            register(PlanTargetCreateBinder {
                TargetCreateDialog().show(childFragmentManager)
            })
            register(PlanTargetLargeBinder { item -> addNormalPlanAfterAddNew(item.data) })
            register(PlanTargetSmallBinder { item -> addNormalPlanAfterAddNew(item.data) })
        }

        val itemAnimator = binding.recyclerView.itemAnimator
        // 统一管理各类条目的拖动起点限制、移动过程状态更新和松手后的收尾。
        ItemTouchHelper(object : ItemTouchHelper.Callback() {
            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                // 只允许可拖动条目启动拖动；AddNewItem 只能从两个 Placeholder 之间启动。
                val position = viewHolder.bindingAdapterPosition

                val items = listAdapter.currentList
                val item = items.getOrNull(position)
                val firstPlaceholder = items.indexOfFirst { it is PlanAddItem.PlaceholderItem }
                val lastPlaceholder = items.indexOfLast { it is PlanAddItem.PlaceholderItem }
                val canDragAddNew = firstPlaceholder in 0..<lastPlaceholder
                        && position > firstPlaceholder
                        && position < lastPlaceholder
                val canStartDrag = item?.isDraggable == true
                        && (item !is PlanAddItem.AddNewItem || canDragAddNew)

                val dragFlags = if (canStartDrag) {
                    ItemTouchHelper.UP or ItemTouchHelper.DOWN
                } else {
                    0
                }
                return makeMovementFlags(dragFlags, 0)
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                val fromItem = listAdapter.currentList.getOrNull(from)
                if (fromItem?.isDraggable != true || to == RecyclerView.NO_POSITION) {
                    return false
                }
                // AddNewItem 只能在首尾 Placeholder 之间移动，避免离开计划时间区域。
                if (fromItem is PlanAddItem.AddNewItem) {
                    val items = listAdapter.currentList
                    val firstPlaceholder = items.indexOfFirst { it is PlanAddItem.PlaceholderItem }
                    val lastPlaceholder = items.indexOfLast { it is PlanAddItem.PlaceholderItem }
                    if (firstPlaceholder < 0 || lastPlaceholder <= firstPlaceholder
                        || to <= firstPlaceholder || to >= lastPlaceholder
                    ) return false
                }
                // Target 项不能移动到第一个 Placeholder 之前。
                if (fromItem is PlanAddItem.TargetLargeItem
                    || fromItem is PlanAddItem.TargetSmallItem
                ) {
                    val firstPlaceholder = listAdapter.currentList.indexOfFirst {
                        it is PlanAddItem.PlaceholderItem
                    }
                    if (firstPlaceholder >= 0 && to < firstPlaceholder) return false
                }

                listAdapter.moveItemDuringDrag(from, to)
                activeDragPosition = to
                // 每次换位后，根据新位置刷新目标项的计划区域和对应时间。
                val items = listAdapter.currentList
                val firstPlaceholder = items.indexOfFirst { it is PlanAddItem.PlaceholderItem }
                val lastPlaceholder = items.indexOfLast { it is PlanAddItem.PlaceholderItem }
                val inPlanArea = firstPlaceholder >= 0 && to in firstPlaceholder..lastPlaceholder
                // 拖动过程中预览的slotTime
//                val slotTime = (items.getOrNull(to) as? PlanAddItem.PlaceholderItem)?.startTime
//                    ?: items.take(to + 1).filterIsInstance<PlanAddItem.PlaceholderItem>()
//                        .lastOrNull()?.startTime
//                    ?: 0L
                val slotTime = items.getOrNull(to - 1)?.startTime ?: 0L

                when (val movedItem = items.getOrNull(to)) {
                    is PlanAddItem.TargetLargeItem -> {
//                        Logging.i { "onMove slotTime: ${longToTimeStr(slotTime)}, position: $to" }
                        listAdapter.updateItemDuringDrag(
                            to,
                            movedItem.copy(isInPlanArea = inPlanArea, planTime = slotTime)
                        )
                    }

                    is PlanAddItem.TargetSmallItem -> {
//                        Logging.i { "onMove slotTime: ${longToTimeStr(slotTime)}, position: $to" }
                        listAdapter.updateItemDuringDrag(
                            to,
                            movedItem.copy(isInPlanArea = inPlanArea, planTime = slotTime)
                        )
                    }

                    else -> Unit
                }
                val movedItem = listAdapter.currentList.getOrNull(to)
                if (movedItem is PlanAddItem.AddNewItem) {
                    // AddNewItem 的时间跟随前一条 Placeholder 或 NormalPlanItem。
                    val previousTime = items.take(to)
                        .asReversed()
                        .firstNotNullOfOrNull { item ->
                            when (item) {
                                is PlanAddItem.PlaceholderItem -> item.startTime
                                is PlanAddItem.NormalPlanItem -> item.startTime
                                else -> null
                            }
                        }
                    if (previousTime != null && movedItem.startTime != previousTime) {
                        listAdapter.updateItemDuringDrag(
                            to,
                            movedItem.copy(startTime = previousTime)
                        )
                    }
                } else if (movedItem is PlanAddItem.NormalPlanItem) {
                    // NormalPlanItem 的时间跟随前一条有效时间项；超出 Placeholder 范围时显示删除提示。
                    val isRemove = firstPlaceholder >= 0
                            && (to < firstPlaceholder || to > lastPlaceholder)
                    val previousTime = items.take(to)
                        .asReversed()
                        .firstNotNullOfOrNull { item ->
                            when (item) {
                                is PlanAddItem.PlaceholderItem -> item.startTime
                                is PlanAddItem.AddNewItem -> item.startTime
                                is PlanAddItem.NormalPlanItem -> item.startTime
                                else -> null
                            }
                        }
                    listAdapter.updateItemDuringDrag(
                        to,
                        movedItem.copy(
                            startTime = previousTime ?: movedItem.startTime,
                            isRemove = isRemove
                        )
                    )
                }
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) = Unit

            // 拖动开始时切换到同步列表并记录起始位置，给拖动状态样式和越界回退使用。
            override fun onSelectedChanged(
                viewHolder: RecyclerView.ViewHolder?,
                actionState: Int
            ) {
                super.onSelectedChanged(viewHolder, actionState)
                if (actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
                    // 拖动过程中改用同步列表，避免 AsyncListDiffer 重绑导致拖动中断。
                    binding.recyclerView.itemAnimator = null
                    viewHolder?.bindingAdapterPosition
                        ?.takeIf { it != RecyclerView.NO_POSITION }
                        ?.let { position ->
                            listAdapter.beginDrag()
                            activeDragPosition = position
                            dragStartPosition = position
                            when (val item = listAdapter.currentList.getOrNull(position)) {
                                is PlanAddItem.AddNewItem -> listAdapter.updateItemDuringDrag(
                                    position, item.copy(isDragging = true)
                                )

                                is PlanAddItem.NormalPlanItem -> listAdapter.updateItemDuringDrag(
                                    position, item.copy(isDragging = true)
                                )

                                is PlanAddItem.TargetLargeItem -> listAdapter.updateItemDuringDrag(
                                    position, item.copy(isDragging = true)
                                )

                                is PlanAddItem.TargetSmallItem -> listAdapter.updateItemDuringDrag(
                                    position, item.copy(isDragging = true)
                                )

                                else -> Unit
                            }
                        }
                }
            }

            override fun clearView(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ) {
                // 拖动结束后恢复动画器，按条目类型完成删除、回退或 Target 转换，再提交最终列表。
                super.clearView(recyclerView, viewHolder)
                recyclerView.itemAnimator = itemAnimator

                // 用 onMove 记录的目标位置，避免清理时 ViewHolder position 已失效。
                val position = activeDragPosition.takeIf { it != RecyclerView.NO_POSITION }
                    ?: viewHolder.bindingAdapterPosition
                val current = listAdapter.currentList.toMutableList()
                val updates = when (current.getOrNull(position)) {
                    is PlanAddItem.NormalPlanItem -> finishNormalPlanDrag(current, position)
                    is PlanAddItem.TargetLargeItem,
                    is PlanAddItem.TargetSmallItem -> finishTargetDrag(current, position)

                    else -> {
                        resetDraggingState(current, position)
                        DragFinishUpdates()
                    }
                }

                listAdapter.replaceDragItems(current)
                updates.movedFrom?.let {
                    listAdapter.notifyItemMovedDuringDrag(
                        it,
                        updates.movedTo!!
                    )
                }
                updates.removedPosition?.let { listAdapter.notifyItemRemovedDuringDrag(it) }
                updates.removedSlotPosition?.let { listAdapter.notifyItemRemovedDuringDrag(it) }
                updates.convertedPosition?.let { listAdapter.notifyItemChanged(it) }
                updates.insertedPosition?.let { listAdapter.notifyItemInserted(it) }
                val finalItems = listAdapter.finishDrag()
                viewModel.replaceItems(finalItems)
                activeDragPosition = RecyclerView.NO_POSITION
                dragStartPosition = RecyclerView.NO_POSITION

                // 手动复位悬浮 ViewHolder，避免拖动动画状态残留。
                viewHolder.itemView.animate().cancel()
                viewHolder.itemView.tag = false
                viewHolder.itemView.scaleX = 1f
                viewHolder.itemView.scaleY = 1f
                androidx.core.view.ViewCompat.setElevation(viewHolder.itemView, 0f)


            }
        }).attachToRecyclerView(binding.recyclerView)
    }

    private fun addNormalPlanAfterAddNew(data: TargetTaskData) {
        Logging.i { "data: $data" }
        val items = listAdapter.currentList.toMutableList()
        val addNewIndex = items.indexOfFirst { it is PlanAddItem.AddNewItem }
        if (addNewIndex == RecyclerView.NO_POSITION) return
        val addNew = items[addNewIndex] as PlanAddItem.AddNewItem
        items.add(
            addNewIndex + 1,
            PlanAddItem.NormalPlanItem(
                data = data,
                startTime = addNew.startTime,
                desc = data.desc,
                subtasks = null,
            )
        )
        viewModel.replaceItems(items)

        R.string.target_dialog_plan_add_tips.string(data.name).toast()
        //平滑滚动
        binding.recyclerView.postDelayed( {
            binding.recyclerView.smoothScrollToPosition(addNewIndex)
        }, 300L)
    }

    private fun finishNormalPlanDrag(
        items: MutableList<PlanAddItem>,
        position: Int
    ): DragFinishUpdates {
        val item = items[position] as PlanAddItem.NormalPlanItem
        if (item.isRemove) {
            items.removeAt(position)
            return DragFinishUpdates(removedPosition = position)
        }
        items[position] = item.copy(isDragging = false, isRemove = false)
        return DragFinishUpdates()
    }

    private fun finishTargetDrag(
        items: MutableList<PlanAddItem>,
        initialPosition: Int
    ): DragFinishUpdates {
        var position = initialPosition
        var movedFrom: Int? = null
        var movedTo: Int? = null
        val firstPlaceholder = items.indexOfFirst { it is PlanAddItem.PlaceholderItem }
        if (firstPlaceholder >= 0 && position < firstPlaceholder && dragStartPosition in items.indices) {
            val item = items.removeAt(position)
            val returnPosition = dragStartPosition.coerceIn(0, items.size)
            items.add(returnPosition, item)
            movedFrom = position
            movedTo = returnPosition
            position = returnPosition
        }

        resetDraggingState(items, position)
        val first = items.indexOfFirst { it is PlanAddItem.PlaceholderItem }
        val last = items.indexOfLast { it is PlanAddItem.PlaceholderItem }
        if (first < 0 || last <= first || position !in first until last) {
            return DragFinishUpdates(movedFrom = movedFrom, movedTo = movedTo)
        }

        val taskData = when (val target = items[position]) {
            is PlanAddItem.TargetLargeItem -> if (target.isInPlanArea) target.data else null
            is PlanAddItem.TargetSmallItem -> if (target.isInPlanArea) target.data else null
            else -> null
        } ?: return DragFinishUpdates(movedFrom = movedFrom, movedTo = movedTo)
        val targetCopy = when (val target = items[position]) {
            is PlanAddItem.TargetLargeItem -> target.copy(
                isDragging = false,
                isInPlanArea = false,
                planTime = 0L
            )

            is PlanAddItem.TargetSmallItem -> target.copy(
                isDragging = false,
                isInPlanArea = false,
                planTime = 0L
            )

            else -> null
        } ?: return DragFinishUpdates(movedFrom = movedFrom, movedTo = movedTo)

        // 拖动结束后，把TargetItem替换成NormalPlanItem
//        val slot = items.subList(position + 1, last + 1)
//            .filterIsInstance<PlanAddItem.PlaceholderItem>()
//            .firstOrNull() ?: items[last] as PlanAddItem.PlaceholderItem
        val slotTime = items.getOrNull(position - 1)?.startTime ?: 0L
//        Logging.tag("weixin")
//            .i { "finishTargetDrag startTime: ${longToTimeStr(slotTime)}, position: $position" }
        items[position] = PlanAddItem.NormalPlanItem(
            data = taskData,
            startTime = slotTime,
            desc = taskData.desc,
            subtasks = null,
        )
        // TargetLargeItem和TargetSmallItem在拖动插入后，在列表后再插入一条内容相同的TargetLargeItem或TargetSmallItem
        val lastTargetIndex = items.indexOfLast {
            it is PlanAddItem.TargetLargeItem || it is PlanAddItem.TargetSmallItem
        }
        val insertedPosition = if (lastTargetIndex >= 0) lastTargetIndex + 1 else items.size
        items.add(insertedPosition, targetCopy)
        return DragFinishUpdates(
            movedFrom = movedFrom,
            movedTo = movedTo,
            convertedPosition = position,
            insertedPosition = insertedPosition
        )
    }

    private fun resetDraggingState(items: MutableList<PlanAddItem>, position: Int) {
        if (position !in items.indices) return
        items[position] = when (val item = items[position]) {
            is PlanAddItem.AddNewItem -> item.copy(isDragging = false)
            is PlanAddItem.NormalPlanItem -> item.copy(isDragging = false, isRemove = false)
            is PlanAddItem.TargetLargeItem -> item.copy(isDragging = false)
            is PlanAddItem.TargetSmallItem -> item.copy(isDragging = false)
            else -> item
        }
    }

    private fun initPageBtn() {
        binding.btnToday.click {
            viewModel.setSelectedDate(LocalDate.now())
        }
        binding.btnSave.click {
            viewModel.savePlan()
        }
        binding.btnClose.apply {
            // 先设初始角度，等布局完成后播放入场动画
            rotation = -45f
            post {
                animate()
                    .rotation(0f)
                    .setStartDelay(200L)
                    .setDuration(280L)
                    .start()
            }
            click {
                dismiss()
            }
        }
        binding.btnSearch.apply {
            scaleX = 1f
            scaleY = 1f
            alpha = 1f
            translationY = height.toFloat()
            isVisible = false
            click {
                TargetSearchDialog().show(childFragmentManager)
            }
        }
    }

    private fun initCalendars() {
        resources.getStringArray(R.array.target_weekdays).forEach { label ->
            binding.layoutWeekdays.addView(TextView(requireContext()).apply {
                text = label
                textSize = 12f
                setTextColor(com.zn.check.base.R.color.base_color_text_gray.color())
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
            })
        }

        weekAdapter = CalendarWeekAdapter(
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
                    // 切换周的时候，不能默认选中今天之前的日期
                    val today = LocalDate.now()
                    selectDate(weekStart.takeIf { it >= today } ?: today)
                }
            }
        })
    }

    private fun updateWeekViewPager(date: LocalDate) {
        Logging.i { "data: $date" }
        weekAdapter.notifyDataSetChanged()
        val targetPage = weekAdapter.pageFor(date)
        if (binding.viewPagerWeek.currentItem != targetPage) binding.viewPagerWeek.setCurrentItem(
            targetPage,
            false
        )
    }

    private fun updateStatistics() {
        Logging.i { "updateStatistics" }
        binding.viewPagerWeek.postDelayed({
            weekAdapter.notifyDataSetChanged()
        }, 500L) //直接刷新时某些情况统计数据没有在view上显示，加个延时
    }

    private fun selectDate(date: LocalDate) {
        Logging.i { "date: $date" }
        viewModel.setSelectedDate(date)
    }

    private fun getSelectedDate(): LocalDate {
        return viewModel.selectedDate.value ?: LocalDate.now()
    }

    private fun measureTargetItemTextWidth(text: String): Float {
        return targetItemTextPaint.measureText(text)
    }

    private fun updateHeader(date: LocalDate) {
        val isShowTodayBtn = date.isToday().not()
        binding.btnToday.isVisible = isShowTodayBtn
        binding.tvToday.isVisible = isShowTodayBtn
        binding.tvToday.text = LocalDate.now().dayOfMonth.toString()

        binding.tvTitle.text =
            R.string.target_dialog_plan_add_title.string(date.year, date.monthValue)
    }

    /**
     * 更新搜索按钮可见状态
     */
    private fun updateSearchButtonVisibility() {
        val recyclerView = binding.recyclerView
        val targetPosition = listAdapter.currentList.indexOfFirst {
            it is PlanAddItem.TargetLargeItem || it is PlanAddItem.TargetSmallItem
        }
        val targetView = if (targetPosition == RecyclerView.NO_POSITION) null
        else recyclerView.findViewHolderForAdapterPosition(targetPosition)?.itemView
        val firstVisiblePosition = (recyclerView.layoutManager as? GridLayoutManager)
            ?.findFirstVisibleItemPosition() ?: RecyclerView.NO_POSITION
        val threshold = recyclerView.top + recyclerView.height / 3
        val shouldShow = when {
            targetView != null -> targetView.bottom <= threshold
            targetPosition == RecyclerView.NO_POSITION -> false
            firstVisiblePosition != RecyclerView.NO_POSITION -> targetPosition < firstVisiblePosition
            else -> false
        }

        if (binding.btnSearch.isVisible == shouldShow) return
        if (isSearchBtnVisible == shouldShow) return
        isSearchBtnVisible = shouldShow

        if (binding.btnSave.isVisible) {
            // 与保存按钮动画联动
            animateSaveButtonWidth(shouldShow.not()) {
                animateSearchButton(shouldShow)
                updateSaveBtnStatus(
                    newStatus = if (shouldShow) SAVE_BTN_STATUS_ROUND else SAVE_BTN_STATUS_EXPAND,
                    showSave = true,
                    tag = if (shouldShow) "showSave(expand->round, from search btn visible)" else "showSave(round->expand, from search btn gone)"
                )
            }
        } else {
            animateSearchButton(shouldShow)
        }
    }

    /**
     * 搜索按钮动画
     */
    private fun animateSearchButton(shouldShow: Boolean) {
        val button = binding.btnSearch
        button.animate().setListener(null).withEndAction(null).cancel()
        if (shouldShow) {
            val wasHidden = !button.isVisible
            button.isVisible = true
            val btnHeight = button.height
                .takeIf { it > 0 }
                ?.toFloat()
                ?: resources.getDimension(com.zn.check.base.R.dimen.base_main_tab_height)
            if (wasHidden) button.translationY = btnHeight
            button.animate()
                .translationY(0f)
                .setDuration(420L)
                .setInterpolator(OvershootInterpolator(1.15f))
                .start()
        } else {
            button.animate()
                .translationY(button.height.toFloat())
                .setDuration(220L)
                .withEndAction {
                    if (!isSearchBtnVisible) button.isVisible = false
                }
                .start()
        }
    }

    /**
     * 更新保存按钮可见状态
     */
    private fun updateSaveButtonVisibility(showSave: Boolean) {
        val isSearchBtnShow = binding.btnSearch.isVisible
        Logging.i { "showSave: $showSave, saveBtnStatus: $saveBtnStatus, isSearchBtnShow: $isSearchBtnShow" }
        if (isSaveBtnAnimPlaying) {
            Logging.i { "anim is playing, return" }
            return
        }
        isSaveBtnAnimPlaying = true

        if (showSave) {
            when (saveBtnStatus) {
                SAVE_BTN_STATUS_GONE -> {
                    if (isSearchBtnShow) {
                        animateSaveButtonScale(true) {
                            updateSaveBtnStatus(
                                SAVE_BTN_STATUS_ROUND,
                                true,
                                "showSave(gone->round)"
                            )
                        }
                    } else {
                        animateSaveButtonScale(true) {
                            animateSaveButtonWidth(true) {
                                updateSaveBtnStatus(
                                    SAVE_BTN_STATUS_EXPAND,
                                    true,
                                    "showSave(gone->round->expand)"
                                )
                            }
                        }
                    }
                }

                SAVE_BTN_STATUS_ROUND -> {
                    if (isSearchBtnShow) {
                        // nothing
                        updateSaveBtnStatus(SAVE_BTN_STATUS_ROUND, true, "showSave(not change)")
                    } else {
                        animateSaveButtonWidth(true) {
                            updateSaveBtnStatus(
                                SAVE_BTN_STATUS_EXPAND,
                                true,
                                "showSave(round->expand)"
                            )
                        }
                    }
                }

                SAVE_BTN_STATUS_EXPAND -> {
                    if (isSearchBtnShow) {
                        animateSaveButtonWidth(false) {
                            updateSaveBtnStatus(
                                SAVE_BTN_STATUS_ROUND,
                                true,
                                "showSave(expand->round)"
                            )
                        }
                    } else {
                        // nothing
                        updateSaveBtnStatus(SAVE_BTN_STATUS_EXPAND, true, "showSave(not change)")
                    }
                }

                else -> {
                    updateSaveBtnStatus(saveBtnStatus, true, "showSave(not change)")
                }
            }

        } else {
            when (saveBtnStatus) {
                SAVE_BTN_STATUS_GONE -> {
                    // nothing
                    updateSaveBtnStatus(SAVE_BTN_STATUS_GONE, false, "hideSave(not change)")
                }

                SAVE_BTN_STATUS_ROUND -> {
                    animateSaveButtonScale(false) {
                        updateSaveBtnStatus(SAVE_BTN_STATUS_GONE, false, "hideSave(round->gone)")
                    }
                }

                SAVE_BTN_STATUS_EXPAND -> {
                    animateSaveButtonWidth(false) {
                        animateSaveButtonScale(false) {
                            updateSaveBtnStatus(
                                SAVE_BTN_STATUS_GONE,
                                false,
                                "hideSave(expand->round->gone)"
                            )
                        }
                    }
                }

                else -> {
                    updateSaveBtnStatus(saveBtnStatus, false, "showSave(not change)")
                }
            }
        }
    }

    private fun updateSaveBtnStatus(newStatus: Int, showSave: Boolean, tag: String) {
        Logging.i { "newStatus: $newStatus, tag: $tag" }
        saveBtnStatus = newStatus
        isSaveBtnAnimPlaying = false

        // 检查最新的显示状态，不一致则重新更新
        val canSave = viewModel.canSave.value
        if (isDetached.not() && canSave != null && showSave != canSave) {
            Logging.i { "showSave: $showSave, canSave: $canSave, need updateSearchButtonVisibility" }
            updateSaveButtonVisibility(canSave)
        }
    }

    /**
     * 保存按钮缩放动画
     */
    private fun animateSaveButtonScale(visible: Boolean, onEnd: (() -> Unit)? = null) {
        Logging.i { "visible: $visible" }
        val button = binding.btnSave
        button.animate().cancel()
        val defaultSize = resources.getDimension(com.zn.check.base.R.dimen.base_main_tab_height)
        val buttonWidth = button.width.toFloat().takeIf { it > 0f } ?: defaultSize
        val buttonHeight = button.height.toFloat().takeIf { it > 0f } ?: defaultSize
        button.pivotX = buttonWidth / 2f
        button.pivotY = buttonHeight / 2f
        if (visible) {
            button.isVisible = true
            button.scaleX = 0f
            button.scaleY = 0f
            button.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(320L)
                .setInterpolator(OvershootInterpolator(1.1f))
                .withEndAction {
                    onEnd?.invoke()
                }
                .start()
        } else {
            button.animate()
                .scaleX(0f)
                .scaleY(0f)
                .setDuration(320L)
                .withEndAction {
                    button.isVisible = false
                    button.scaleX = 1f
                    button.scaleY = 1f
                    onEnd?.invoke()
                }
                .start()
        }
    }

    /**
     * 保存按钮展开宽度并切换图标与文字动画
     */
    private fun animateSaveButtonWidth(expanded: Boolean, onEnd: (() -> Unit)? = null) {
        Logging.i { "expanded: $expanded" }
        val button = binding.btnSave
        saveBtnWidthAnimator?.cancel()
        button.animate().cancel()

        val closeBtnMargin =
            resources.getDimensionPixelSize(com.zn.check.base.R.dimen.base_main_tab_margin_start)
        val minWidth =
            resources.getDimensionPixelSize(com.zn.check.base.R.dimen.base_main_tab_height)
        val maxWidth =
            ScreenUtils.widthPx(requireContext()) - (minWidth + closeBtnMargin + 16.dp) * 2
        val targetWidth = if (expanded) maxWidth else minWidth

        if (expanded) {
            button.layoutParams = button.layoutParams.apply { width = minWidth }
            binding.ivBtnSave.isVisible = false
            binding.tvBtnSave.isVisible = true
            button.isVisible = true
        } else {
            binding.ivBtnSave.isVisible = true
            binding.tvBtnSave.isVisible = false
        }

        val startWidth = button.width.takeIf { it > 0 } ?: minWidth
        saveBtnWidthAnimator = ValueAnimator.ofInt(startWidth, targetWidth).apply {
            duration = 260L
            interpolator =
                if (expanded) OvershootInterpolator(1.1f) else android.view.animation.AccelerateDecelerateInterpolator()
            addUpdateListener { animator ->
                button.layoutParams = button.layoutParams.apply {
                    width = animator.animatedValue as Int
                }
            }
            var wasCancelled = false
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationCancel(animation: android.animation.Animator) {
                    wasCancelled = true
                    onEnd?.invoke()
                }

                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (!wasCancelled) onEnd?.invoke()
                }
            })
            start()
        }
    }

    private fun initBottomBg() {
        binding.viewBgBottom.background = DrawableBuilder()
            .gradient(
                ColorUtils.setAlphaComponent(Color.WHITE, (255 * 0f).toInt()),
                ColorUtils.setAlphaComponent(Color.WHITE, (255 * 1.0f).toInt())
            )
            .orientation(GradientDrawable.Orientation.TOP_BOTTOM)
            .build()
    }

    private fun addDialogResultListener() {
        childFragmentManager.setFragmentResultListener(
            PlanTaskEditDialog.REQUEST_KEY,
            this
        ) { _, bundle ->
            val isEdit = bundle.getBoolean(PlanTaskEditDialog.RESULT_KEY_IS_EDIT)
            val isDelete = bundle.getBoolean(PlanTaskEditDialog.RESULT_KEY_IS_DELETE)
            val startTime = bundle.getLong(PlanTaskEditDialog.RESULT_KEY_START_TIME)
            val taskId = bundle.getLong(PlanTaskEditDialog.RESULT_KEY_TASK_ID)
            Logging.i { "isEdit: $isEdit, isDelete: $isDelete, startTime: $startTime, taskId: $taskId" }
            when {
                isEdit -> {
                    val newStartTime = bundle.getOrNull(PlanTaskEditDialog.RESULT_KEY_NEW_START_TIME) { getLong(it) }
                    val newDuration = bundle.getOrNull(PlanTaskEditDialog.RESULT_KEY_NEW_DURATION) { getLong(it) }
                    val newDesc = bundle.getOrNull(PlanTaskEditDialog.RESULT_KEY_NEW_DESC) { getString(it) ?: "" }
                    val newSubtasks = bundle.getOrNull(PlanTaskEditDialog.RESULT_KEY_NEW_SUBTASKS) { getStringArrayList(it) ?: emptyList() }
                    viewModel.handleEditPlanTaskItem(startTime, taskId, newStartTime, newDuration, newDesc, newSubtasks)
                }

                isDelete -> {
                    viewModel.handleDeletePlanTaskItem(startTime, taskId)
                }
            }

        }
    }
}
