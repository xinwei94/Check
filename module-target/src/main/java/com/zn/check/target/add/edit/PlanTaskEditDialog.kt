package com.zn.check.target.add.edit

import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import com.zn.check.base.dialog.BaseBottomSheetDialogFragment
import com.zn.check.base.dialog.show
import com.zn.check.target.R
import com.zn.check.target.add.bean.PlanAddItem
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.create.vm.TargetResourceFactory
import com.zn.check.target.databinding.TargetDialogPlanTaskEditBinding
import com.zn.check.target.utils.longToTime
import com.zn.check.target.utils.longToTimeStr
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.parcelable
import com.zn.libcommont.ext.setMaxLength
import com.zn.libcommont.ext.setTextCursor
import com.zn.libcommont.ext.string
import com.zn.libcommont.log.Logging
import kotlin.time.toDuration

class PlanTaskEditDialog : BaseBottomSheetDialogFragment<TargetDialogPlanTaskEditBinding>() {

    companion object {

        const val REQUEST_KEY = "task_edit_dialog_request"
        const val RESULT_KEY_START_TIME = "result_start_time"
        const val RESULT_KEY_TASK_ID = "result_task_id"
        const val RESULT_KEY_IS_EDIT = "result_is_edit"
        const val RESULT_KEY_IS_DELETE = "result_is_delete"
        const val RESULT_KEY_NEW_START_TIME = "result_new_start_time"
        const val RESULT_KEY_NEW_DURATION = "result_new_duration"
        const val RESULT_KEY_NEW_DESC = "result_new_desc"
        const val RESULT_KEY_NEW_SUBTASKS = "result_new_subtasks"

        const val KEY_START_TIME = "key_start_time"
        const val KEY_START_DURATION = "key_start_duration"
        const val KEY_START_DESC = "key_start_description"
        const val KEY_TASK_DATA = "key_task_data"
        const val KEY_SUBTASKS = "key_subtasks"

        const val MAX_DESC_COUNT= 50 //描述最大字数限制

        fun newInstance(item: PlanAddItem.NormalPlanItem): PlanTaskEditDialog {
            return newInstance(item.startTime, item.duration, item.desc, item.data, item.subtasks?.map { it.content })
        }

        fun newInstance(
            startTime: Long,
            duration: Long,
            description: String?,
            taskData: TargetTaskData,
            subtasks: List<String>?
        ) = PlanTaskEditDialog().apply {
            arguments = bundleOf(
                KEY_START_TIME to startTime,
                KEY_START_DURATION to duration,
                KEY_START_DESC to description,
                KEY_TASK_DATA to taskData,
                KEY_SUBTASKS to subtasks
            )
        }
    }

    private val startTime by lazy {
        requireArguments().getLong(KEY_START_TIME)
    }

    private val duration by lazy {
        requireArguments().getLong(KEY_START_DURATION)
    }

    private val description by lazy {
        requireArguments().getString(KEY_START_DESC) ?: ""
    }

    private val targetTaskData by lazy {
        requireArguments().parcelable<TargetTaskData>(KEY_TASK_DATA)
    }

    private val subtask by lazy {
        requireArguments().getStringArrayList(KEY_SUBTASKS)
    }

    private val itemColor by lazy {
        val colorId = targetTaskData?.colorId
        if (colorId == null) {
            com.zn.check.base.R.color.base_color_main.color()
        } else {
            TargetResourceFactory.getColorResId(colorId).color()
        }
    }

    private val viewModel by viewModels<PlanTaskEditViewModel>()

    override fun createBinding(inflater: LayoutInflater, container: ViewGroup?) =
        TargetDialogPlanTaskEditBinding.inflate(inflater, container, false)

    override fun draggable() = true

    override fun heightRatio() = 0.85f

    override fun initView() {
        super.initView()
        initPickerTime()
        initDurationView()
        initSubtask()
        initDescription()
        initButton()

        animateLayoutTask()
    }

    override fun initData() {
        super.initData()
        viewModel.taskData.observe(this) { data ->
            with(binding) {
                ivTaskIcon.setImageResource(TargetResourceFactory.getIconResId(data.iconId))
                ivTaskIcon.imageTintList = ContextCompat.getColorStateList(
                    requireContext(),
                    com.zn.check.base.R.color.base_color_white
                )
                tvTaskName.text = data.name
                layoutTask.setCardBackgroundColor(itemColor)
            }
        }

        viewModel.startTime.observe(this) {
            Logging.i { "startTime: $it" }
            updateStartTime(it)
        }
        viewModel.updateStartTime.observe(this) {
            Logging.i { "updateStartTime: $it" }
            updateStartTime(it)
        }

        viewModel.duration.observe(this) {
            val durationHour = duration.toDouble() / (60 * 60 * 1000L)
            Logging.i { "duration: $duration, durationHour: $durationHour" }
            binding.rulerView.setValue(durationHour)
        }
        viewModel.updateDuration.observe(this) {
            Logging.i { "updateDuration: $it" }
            binding.tvTaskDuration.isVisible = (it > 0.0)
            binding.tvTaskDuration.text = R.string.target_plan_task_edit_hour.string(it.toString())
            binding.tvTaskDuration.scaleAnimation(
                startColor = com.zn.check.base.R.color.base_color_white.color(),
                endColor = com.zn.check.base.R.color.base_color_white_75.color()
            )
        }
        viewModel.durationRange.observe(this) {
            Logging.i { "durationRange: $it" }
            binding.rulerView.setRange(0.0, it)
        }

        viewModel.description.observe(this) {
            Logging.i { "description: $it" }
            binding.etDesc.setText(it)
        }

        viewModel.subtasks.observe(this) {
            Logging.i { "description: $it" }
            updateSubtasksText(it)
        }
        viewModel.updateSubtasks.observe(this) {
            Logging.i { "updateSubtasks: $it" }
            updateSubtasksText(it)
        }

        viewModel.saveEnabled.observe(this) {
            Logging.i { "saveEnabled: $it" }
            binding.btnSave.isVisible = it
            binding.viewLineSave.isVisible = it
        }

        val data = targetTaskData ?: return
        viewModel.initData(startTime, duration, subtask, description, data)

        addDialogResultListener()
    }

    private fun initPickerTime() {
        with(binding.pickerHour) {
            setRange(0, 23)
            onValueChanged = { value ->
                Logging.i { "hour: $value" }
                viewModel.updateStartTimeHour(value)
            }
        }

        with(binding.pickerMinute) {
            setRange(0, 59)
            onValueChanged = { value ->
                Logging.i { "minute: $value" }
                viewModel.updateStartTimeMinute(value)
            }
        }
    }

    private fun initDurationView() {
        binding.rulerView.apply {
            // 透明度渐变
            enableGradient = true
            gradientRange = 0.45f
            minAlpha = 25
            maxAlpha = 255

            // 高度渐变
            enableHeightGradient = true
            centerTickHeight = 28.dpf
            sideTickHeight = 6.dpf
            heightGradientRange = 0.45f

            // 中间指示线颜色
            indicatorColor = itemColor
            valueTextColor = itemColor
            decimalPlaces = 1

            // 刻度
            tickColor = com.zn.check.base.R.color.base_progress_gray_40.color()
            majorTickColor = com.zn.check.base.R.color.base_progress_gray_70.color()
            textColor = majorTickColor
            stepValue = 0.1 //刻度显示一位小数

            // 震动
            enableHapticFeedback = true
            // 每个刻度都可以触发震动
            hapticMajorOnly = false

            onValueChanged = {
                Logging.i { "duration: $it" }
                viewModel.updateDuration(it)
            }
        }
    }

    private fun initSubtask() = with(binding) {
        tvSubtask.background = DrawableBuilder()
            .stroke(1.dp, com.zn.check.base.R.color.base_progress_gray_10.color())
            .cornerRadius(13.dpf)
            .build()
        tvSubtask.click {
            PlanSubtaskDialog.newInstance(
                colorId = targetTaskData?.colorId,
                items = viewModel.subtasks.value.takeIf { it.isNullOrEmpty().not() } ?: viewModel.updateSubtasks.value
            ).show(childFragmentManager)
        }
    }

    private fun initDescription() = with(binding.etDesc) {
        background = DrawableBuilder()
            .stroke(1.dp, com.zn.check.base.R.color.base_progress_gray_10.color())
            .cornerRadius(13.dpf)
            .build()
        setTextCursor(itemColor)
        setMaxLength(MAX_DESC_COUNT)
        doAfterTextChanged { editable ->
            val text = editable?.toString().orEmpty().trim()
            viewModel.updateDescription(text)
        }
    }

    private fun initButton() = with(binding) {
        btnCancel.click {
            dismiss()
        }
        btnDelete.click {
            handleDeleteTask()
        }
        btnSave.click {
            handleSaveTask()
        }

        btnSave.setTextColor(itemColor)
    }

    private fun updateStartTime(startTime: Long) {
        Logging.i { "startTime: $startTime" }
        val (hour, minute) = longToTime(startTime)
        binding.pickerHour.setValue(hour)
        binding.pickerMinute.setValue(minute)

        binding.tvTime.text = longToTimeStr(startTime)
        binding.tvTime.scaleAnimation(
            startColor = com.zn.check.base.R.color.base_color_text_gray.color(),
            endColor = com.zn.check.base.R.color.base_color_text_gray2.color()
        )
    }

    private fun updateSubtasksText(subtasks: List<String>?) {
        Logging.i { "subtasks size: ${subtasks?.size}" }
        val subtaskStr = subtasks?.toBulletString()
        with(binding.tvSubtask) {
            if (subtaskStr.isNullOrBlank()) {
                text = R.string.target_plan_task_edit_add_subtask.string()
                gravity = Gravity.CENTER
            } else {
                text = subtaskStr
                gravity = (Gravity.START or Gravity.CENTER_VERTICAL)
            }
        }
    }

    private fun handleSaveTask() {
        val result = viewModel.getChangeData() ?: return
        setEditResult(isEdit = true, result = result)
        dismiss()
    }

    private fun handleDeleteTask() {
        setEditResult(isDelete = true)
        dismiss()
    }

    private fun setEditResult(
        isEdit: Boolean? = null,
        isDelete: Boolean? = null,
        result: TaskEditResult? = null
    ) {
        Logging.i { "isEdit: $isEdit, isDelete: $isDelete, result: $result" }
        parentFragmentManager.setFragmentResult(
            REQUEST_KEY,
            bundleOf().apply {
                putLong(RESULT_KEY_START_TIME, startTime)
                putLong(RESULT_KEY_TASK_ID, targetTaskData?.id ?: 0L)
                isEdit?.let {
                    putBoolean(RESULT_KEY_IS_EDIT, it)
                }
                isDelete?.let {
                    putBoolean(RESULT_KEY_IS_DELETE, it)
                }
                result?.startTime?.let {
                    putLong(RESULT_KEY_NEW_START_TIME, it)
                }
                result?.duration?.let {
                    putLong(RESULT_KEY_NEW_DURATION, it)
                }
                result?.description?.let {
                    putString(RESULT_KEY_NEW_DESC, it)
                }
                result?.subtasks?.let {
                    putStringArrayList(RESULT_KEY_NEW_SUBTASKS, ArrayList(it))
                }
            }
//            bundleOf(
//                RESULT_KEY_START_TIME to startTime,
//                RESULT_KEY_TASK_ID to targetTaskData?.id,
//                RESULT_KEY_IS_EDIT to isEdit,
//                RESULT_KEY_IS_DELETE to isDelete,
//                RESULT_KEY_NEW_START_TIME to (newStartTime.takeIf { it != null } ?: -1L),
//                RESULT_KEY_NEW_DURATION to (newDuration.takeIf { it != null } ?: -1L),
//                RESULT_KEY_NEW_DESC to (newDesc ?: ""),
//            )
        )
    }

    private fun addDialogResultListener() {
        childFragmentManager.setFragmentResultListener(
            PlanSubtaskDialog.REQUEST_KEY,
            this
        ) { _, bundle ->
            val subtaskList = bundle.getStringArrayList(PlanSubtaskDialog.RESULT_KEY_SUBTASK_LIST)
            viewModel.updateSubtasks(subtaskList)
        }
    }

    private fun List<String>.toBulletString(): String {
        return joinToString(separator = "\n") { "· $it" }
    }

    private fun animateLayoutTask() {
        binding.layoutTask.apply {
            alpha = 0f
            translationY = 60.dpf
            post {
                animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(800L)
                    .setInterpolator(OvershootInterpolator(1.8f))
                    .start()
            }
        }
    }

    private fun TextView.scaleAnimation(
        scale: Float = 1.3f,
        duration: Long = 300L,
        startColor: Int,
        endColor: Int
    ) {
        animate().cancel()

        scaleX = 1f
        scaleY = 1f
        animate()
            .scaleX(scale)
            .scaleY(scale)
            .setDuration(duration)
            .withStartAction {
                setTextColor(startColor)
            }
            .withEndAction {
                animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(duration)
                    .withEndAction {
                        setTextColor(endColor)
                    }
                    .start()
            }
            .start()
    }
}