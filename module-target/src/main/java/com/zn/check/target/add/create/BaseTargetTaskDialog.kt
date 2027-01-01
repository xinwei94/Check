package com.zn.check.target.add.create

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.core.content.getSystemService
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.zn.check.base.dialog.BaseBottomSheetDialogFragment
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.target.R
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.check.target.add.create.bean.TargetResourceItemDiffCallback
import com.zn.check.target.add.create.binder.TargetResColorBinder
import com.zn.check.target.add.create.binder.TargetResIconBinder
import com.zn.check.target.add.create.vm.BaseTargetTaskViewModel
import com.zn.check.target.add.create.vm.TargetResourceViewModel
import com.zn.check.target.add.create.vm.TargetTypeViewModel
import com.zn.check.target.databinding.TargetDialogCreateBinding
import com.zn.check.target.databinding.TargetLayoutTaskEditItemBinding
import com.zn.check.target.utils.longToTime
import com.zn.check.target.utils.longToTimeStr
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.setHeight
import com.zn.libcommont.ext.string
import com.zn.libcommont.ext.toast
import com.zn.libcommont.log.Logging
import com.zn.libcommont.utils.ScreenUtils

/**
 * 目标任务编辑基类弹窗
 */
abstract class BaseTargetTaskDialog : BaseBottomSheetDialogFragment<TargetDialogCreateBinding>() {

    private val listAdapter = DiffMultiTypeAdapter(TargetResourceItemDiffCallback())

    protected val resViewModel by viewModels<TargetResourceViewModel>()
    private val typeViewModel by viewModels<TargetTypeViewModel>()

    private var selectIcon = true

    override fun createBinding(inflater: LayoutInflater, container: ViewGroup?) =
        TargetDialogCreateBinding.inflate(inflater, container, false)

    override fun draggable() = true

    override fun skipCollapsed() = false

    override fun heightRatio() = 0.85f

    open fun onAnimateTopEnd() {}

    open fun onAfterTextChanged(text: String) {}

    open fun onSelectedColor(resId: Int) {}

    open fun onSelectedIcon(resId: Int) {}

    open fun onSelectedType(type: TargetTaskType) {}

    open fun isSupportEditName() = true

    protected abstract fun getTargetTaskViewModel(): BaseTargetTaskViewModel

    /**
     * 初始化子类底部按钮区域
     */
    protected abstract fun initButtonsView()

    override fun initView() {
        super.initView()
        initEditText()
        initTabBtn()
        initRecyclerView()

        initTypePart()
        initStartTimePart()

        initButtonsView()

        animateTop()
    }

    override fun initData() {
        super.initData()
        resViewModel.apply {
            colorList.observe(this@BaseTargetTaskDialog) {
                Logging.i { "colorList size: ${it.size}" }
                listAdapter.submitList(it)
            }
            colorSelect.observe(this@BaseTargetTaskDialog) {
                Logging.i { "colorSelect id: ${it.id}" }
                binding.layoutCreate.setCardBackgroundColor(it.resId.color())
                onSelectedColor(it.resId)
            }
            iconList.observe(this@BaseTargetTaskDialog) {
                Logging.i { "iconList size: ${it.size}" }
                listAdapter.submitList(it)
            }
            iconSelect.observe(this@BaseTargetTaskDialog) {
                Logging.i { "iconSelect id: ${it.id}" }
                binding.ivIcon.setImageResource(it.resId)
                onSelectedIcon(it.resId)
            }
            loadData()
        }

        typeViewModel.apply {
            infoList.observe(this@BaseTargetTaskDialog) { types ->
                binding.pickerType.submitCategories(types, typeViewModel.getSelectedTypeId())
            }
            selectedType.observe(this@BaseTargetTaskDialog) { selected ->
                updateTypeAndTimes(taskType = selected)
                setPickerTimesVisible(selected != TargetTaskType.ONCE)
                onSelectedType(selected)
            }
            times.observe(this@BaseTargetTaskDialog) { times ->
                updateTypeAndTimes(taskTimes = times)
            }
            queryTypes()
        }

        getTargetTaskViewModel().startTime.observe(this) {
            updateStartTime(it)
        }
    }

    private fun initEditText() {
        binding.etName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val hasText = s.isNullOrBlank().not()
                binding.btnClean.isVisible = hasText && isSupportEditName()
                onAfterTextChanged(s.toString())
            }
        })

        binding.btnClean.apply {
            background = DrawableBuilder()
                .solidColor(com.zn.check.base.R.color.base_color_white_30.color())
                .cornerRadius(10.dpf)
                .build()
            isVisible = (binding.etName.text.isNullOrBlank().not())
            click {
                binding.etName.setText("")
            }
        }
    }

    private fun initTabBtn() {
        binding.tabIcon.setTabSelect(selectIcon)
        binding.tabColor.setTabSelect(selectIcon.not())

        binding.tabIcon.click {
            selectIcon = true
            binding.tabIcon.setTabSelect(selectIcon)
            binding.tabColor.setTabSelect(selectIcon.not())
            resViewModel.loadIcon()
        }

        binding.tabColor.click {
            selectIcon = false
            binding.tabIcon.setTabSelect(selectIcon)
            binding.tabColor.setTabSelect(selectIcon.not())
            resViewModel.loadColor()
        }
    }

    private fun initRecyclerView() {
        val spanCount = 8
        val context = context ?: return
        val itemWidth = (ScreenUtils.widthPx(context) - 32.dp * 2) / spanCount

        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(context, spanCount)
            adapter = listAdapter
        }
        listAdapter.apply {
            register(TargetResColorBinder(itemWidth, resViewModel::setSelectColor))
            register(TargetResIconBinder({ getSelectColorResId() }, resViewModel::setSelectIcon))
        }

        binding.recyclerView.setHeight(itemWidth * 4)
    }

    private fun initTypePart() {
        binding.layoutTypeItem.root.isVisible = false
        binding.layoutTypeItem.initView(R.string.target_create_type_item.string()) { isExpand ->
            binding.layoutTypeChoose.isVisible = isExpand
            binding.layoutTypeItem.tvData.isVisible = isExpand.not()
        }

        binding.pickerType.setOnCategorySelectedListener { selected ->
            // 供后续创建目标时读取当前类别。
            Logging.i { "$selected" }
            typeViewModel.setSelectedType(selected)
        }

        binding.pickerTypeTimes.apply {
            setRange(TargetTypeViewModel.TIMES_RANGE_MIN, TargetTypeViewModel.TIMES_RANGE_MAX)
            onValueChanged = { value ->
                Logging.i { "times: $value" }
                R.string.target_create_type_times_toast.string(value, typeViewModel.getSelectedTypeName()).toast()
                typeViewModel.setTimes(value)
            }
        }
    }

    private fun initStartTimePart() {
        binding.layoutStartTimeItem.root.isVisible = false
        binding.layoutStartTimeItem.initView(R.string.target_create_start_time_item.string()) { isExpand ->
            binding.layoutStartTimeChoose.isVisible = isExpand
            binding.layoutStartTimeItem.tvData.isVisible = isExpand.not()
        }

        with(binding.pickerHour) {
            setRange(0, 23)
            onValueChanged = { value ->
                Logging.i { "hour: $value" }
                getTargetTaskViewModel().updateStartTimeHour(value)
            }
        }

        with(binding.pickerMinute) {
            setRange(0, 59)
            onValueChanged = { value ->
                Logging.i { "minute: $value" }
                getTargetTaskViewModel().updateStartTimeMinute(value)
            }
        }
    }

    protected fun requestNameEditTextFocus() {
        binding.etName.requestFocus()
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        binding.etName.post {
            requireContext().getSystemService<InputMethodManager>()
                ?.showSoftInput(binding.etName, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun TextView.setTabSelect(isSelect: Boolean) {
        background = DrawableBuilder()
            .solidColor(
                if (isSelect) com.zn.check.base.R.color.base_target_bg.color()
                else com.zn.check.base.R.color.base_color_transparent.color())
            .cornerRadii(0f, 0f, 20.dpf, 20.dpf)
            .build()
        setTextColor(
            if (isSelect) com.zn.check.base.R.color.base_color_text.color()
            else com.zn.check.base.R.color.base_color_text_gray2.color())
    }

    private fun TargetLayoutTaskEditItemBinding.initView(
        name: String,
        isExpand: Boolean = false,
        onStatus: (Boolean) -> Unit
    ) {
        val rotationExpand = 0f     // 展开状态
        val rotationCollapse = 90f  // 收起状态
        tvName.text = name
        ivArrowRight.rotation = if (isExpand) rotationExpand else rotationCollapse
        viewLine.isVisible = isExpand.not()
        onStatus(isExpand)

        root.click {
            val newExpandStatus = (ivArrowRight.rotation == rotationCollapse)
            ivArrowRight.rotation = if (newExpandStatus) rotationExpand else rotationCollapse
            viewLine.isVisible = newExpandStatus.not()
            onStatus(newExpandStatus)
        }
    }

    private fun updateStartTime(startTime: Long) {
        Logging.i { "startTime: $startTime" }
        val (hour, minute) = longToTime(startTime)
        binding.pickerHour.setValue(hour)
        binding.pickerMinute.setValue(minute)
        binding.layoutStartTimeItem.tvData.text = longToTimeStr(startTime)
    }

    private fun updateTypeAndTimes(taskType: TargetTaskType? = null, taskTimes: Int? = null) {
        Logging.i { "taskType: $taskType, taskTimes: $taskTimes" }
        val type = taskType ?: typeViewModel.getSelectedType()
        val times = taskTimes ?: typeViewModel.getSelectedTimes()
        binding.layoutTypeItem.tvData.text = when (type) {
            TargetTaskType.ONCE -> TargetTaskType.getTypeStr(type)
            else -> {
                R.string.target_create_type_times.string(times, TargetTaskType.getTypeStr(type))
            }
        }
    }

    private fun getSelectColorResId(): Int {
        return resViewModel.colorSelect.value?.resId ?: com.zn.check.base.R.color.base_color_main
    }

    private fun animateTop() {
        binding.layoutCreate.apply {
            alpha = 0f
            translationY = 180f
            post {
                animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(700L)
                    .setInterpolator(OvershootInterpolator(1.8f))
                    .withEndAction {
                        toggleResourceList()
                        onAnimateTopEnd()
                    }
                    .start()
            }
        }
    }

    private fun toggleResourceList() {
        val list = binding.layoutList
        list.animate().setListener(null).cancel()
        if (!list.isVisible) {
            list.isVisible = true
            list.pivotY = 0f
            list.scaleY = 0f
            list.alpha = 0f
            list.animate()
                .scaleY(1f)
                .alpha(1f)
                .setDuration(280L)
                .setInterpolator(OvershootInterpolator(1.1f))
                .start()
        } else {
            // 固定顶部边缘，底边向上收至顶部。
            list.pivotY = 0f
            list.animate()
                .scaleY(0f)
                .alpha(0f)
                .setDuration(220L)
                .withEndAction {
                    list.isVisible = false
                    list.scaleY = 1f
                    list.alpha = 1f
                }
                .start()
        }
    }

    protected fun View.animateAlphaVisible(onEnd: (() -> Unit)? = null) {
        animate().cancel()
        isVisible = true
        alpha = 0f
        animate()
            .alpha(1f)
            .setDuration(220L)
            .withEndAction {
                onEnd?.invoke()
            }
            .start()
    }

    private fun setPickerTimesVisible(visible: Boolean) {
        val picker = binding.pickerTypeTimes
        if (picker.isVisible == visible) return
        picker.animate().cancel()
        if (visible) {
            picker.isVisible = true
            picker.alpha = 0f
            picker.animate()
                .alpha(1f)
                .setDuration(220L)
                .start()
        } else if (picker.isVisible) {
            picker.animate()
                .alpha(0f)
                .setDuration(180L)
                .withEndAction {
                    picker.isVisible = false
                    picker.alpha = 1f
                }
                .start()
        }
    }


    protected fun getSelectedIcon() = resViewModel.iconSelect.value

    protected fun getSelectedColor() = resViewModel.colorSelect.value

    protected fun getSelectedType() = typeViewModel.getSelectedType()

    protected fun getSelectedTimes() = typeViewModel.getSelectedTimes()

    protected fun getSelectedStartTime() = getTargetTaskViewModel().startTime.value
}