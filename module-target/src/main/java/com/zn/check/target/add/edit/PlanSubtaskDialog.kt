package com.zn.check.target.add.edit

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.zn.check.base.dialog.BaseBottomSheetDialogFragment
import com.zn.check.target.R
import com.zn.check.target.add.create.vm.TargetResourceFactory
import com.zn.check.target.databinding.TargetDialogPlanSubtaskBinding
import com.zn.check.target.databinding.TargetItemAddSubtaskBinding
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.setMaxLength
import com.zn.libcommont.ext.setTextCursor

/**
 * 添加子任务
 */
class PlanSubtaskDialog : BaseBottomSheetDialogFragment<TargetDialogPlanSubtaskBinding>() {

    companion object {
        private const val MAX_SUB_ITEM_COUNT = 12
        private const val MAX_SUB_TASK_TEXT_COUNT= 20 //最大字数限制

        const val REQUEST_KEY = "subtask_dialog_request"
        const val RESULT_KEY_SUBTASK_LIST = "result_subtask_list"

        const val KEY_COLOR_ID = "key_color_id"
        const val KEY_ITEM_LIST = "key_item_list"

        fun newInstance(
            colorId: Int?,
            items: List<String>? = null
        ) = PlanSubtaskDialog().apply {
            arguments = bundleOf(
                KEY_COLOR_ID to colorId,
                KEY_ITEM_LIST to items
            )
        }
    }

    private val itemColorResId by lazy {
        val colorId = requireArguments().getInt(KEY_COLOR_ID)
        TargetResourceFactory.getColorResId(colorId)
    }

    private val itemList by lazy {
        requireArguments().getStringArrayList(KEY_ITEM_LIST)
    }

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = TargetDialogPlanSubtaskBinding.inflate(inflater, container, false)

    override fun draggable() = true

    override fun heightRatio() = 0.5f

    override fun initView() {
        super.initView()
        initSubLayout()
        initButton()
    }

    private fun initButton() {
        binding.btnSave.setTextColor(itemColorResId.color())
        binding.btnSave.click {
            setEditResult(getSubItemContents())
            dismiss()
        }
        binding.btnCancel.click {
            dismiss()
        }
    }

    private fun setEditResult(
        result: List<String>
    ) {
        parentFragmentManager.setFragmentResult(
            REQUEST_KEY,
            bundleOf(
                RESULT_KEY_SUBTASK_LIST to result
            )
        )
    }

    private fun initSubLayout() {
        binding.btnAdd.click {
            addSubItem()
        }
        updateAddButtonVisibility()

        //dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        val list = itemList
        if (list.isNullOrEmpty()) {
            addSubItem()
        } else {
            addSubItems(list)
        }
    }

    /**
     * 创建子任务 View
     */
    private fun createSubItemBinding(content: String = ""): TargetItemAddSubtaskBinding {
        val itemBinding = TargetItemAddSubtaskBinding.inflate(
            LayoutInflater.from(requireContext()),
            binding.layoutSub,
            false
        )
        val etContent = itemBinding.etContent
        val btnDelete = itemBinding.btnDelete
        val btnUp = itemBinding.btnUp

        with(etContent) {
            setText(content)
            background = DrawableBuilder()
                .stroke(1.dp, com.zn.check.base.R.color.base_progress_gray_10.color())
                .cornerRadius(13.dpf)
                .build()
            setTextCursor(itemColorResId.color())
            setMaxLength(MAX_SUB_TASK_TEXT_COUNT)
        }

        // 删除
        btnDelete.click {
            removeSubItem(itemBinding.root, etContent)
        }

        // 向上移动
        btnUp.click {
            moveSubItemUp(itemBinding.root)
        }

        // 监听文本变化，更新向上按钮状态
        etContent.doAfterTextChanged {
            updateSubItemButtons()
        }

        return itemBinding
    }

    /**
     * 插入子任务 View
     */
    private fun insertSubItem(itemView: View) {
        val layoutSub = binding.layoutSub
        val index = layoutSub.indexOfChild(binding.btnAdd)

        layoutSub.addView(itemView, index)
        updateSubItemButtons()
    }

    /**
     * 添加单条子任务
     */
    private fun addSubItem() {
        if (getSubItemCount() >= MAX_SUB_ITEM_COUNT) return

        val itemBinding = createSubItemBinding()
        insertSubItem(itemBinding.root)
        updateAddButtonVisibility()

        // 获取焦点并弹出输入法
        val etContent = itemBinding.etContent
        etContent.requestFocus()
        etContent.post {
            val imm = requireContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

            imm.showSoftInput(etContent, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    /**
     * 批量添加子任务
     */
    private fun addSubItems(contents: List<String>) {
        val remainingCount = MAX_SUB_ITEM_COUNT - getSubItemCount()
        if (remainingCount <= 0) return

        contents.take(remainingCount).forEach { content ->
            insertSubItem(createSubItemBinding(content).root)
        }

        updateAddButtonVisibility()
    }

    /**
     * 删除子任务
     */
    private fun removeSubItem(
        itemView: View,
        editText: EditText
    ) {
        // 如果当前输入框正在编辑，先隐藏输入法
        if (editText.hasFocus()) {
            val imm = requireContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

            imm.hideSoftInputFromWindow(editText.windowToken, 0)
            editText.clearFocus()
        }
        binding.layoutSub.removeView(itemView)
        updateSubItemButtons()
        updateAddButtonVisibility()
    }

    /**
     * 当前子任务与上一个子任务交换文本
     */
    private fun moveSubItemUp(itemView: View) {
        val layoutSub = binding.layoutSub
        val index = layoutSub.indexOfChild(itemView)
        // 第一个子任务不能上移
        if (index <= 0) return

        val currentEditText = itemView.findViewById<EditText>(R.id.et_content)
        val previousItem = layoutSub.getChildAt(index - 1)
        val previousEditText = previousItem.findViewById<EditText>(R.id.et_content)

        val currentText = currentEditText.text.toString()
        val previousText = previousEditText.text.toString()

        currentEditText.setText(previousText)
        previousEditText.setText(currentText)

        // 调整输入框的焦点，并将光标移到末尾
        previousEditText.requestFocus()
        previousEditText.setSelection(previousEditText.text.length)

        updateSubItemButtons()
    }

    /**
     * 更新添加按钮显示状态
     */
    private fun updateAddButtonVisibility() {
        val count = binding.layoutSub.childCount - 1
        binding.btnAdd.isVisible = (count < MAX_SUB_ITEM_COUNT)
    }

    /**
     * 更新所有子任务的向上按钮状态
     */
    private fun updateSubItemButtons() {
        val layoutSub = binding.layoutSub
        for (i in 0 until layoutSub.childCount - 1) {
            val itemView = layoutSub.getChildAt(i)
            val etContent = itemView.findViewById<EditText>(R.id.et_content)
            val btnUp = itemView.findViewById<ImageView>(R.id.btn_up)

            // 第一个不可上移；当前内容为空也不可上移
            val canMoveUp = i > 0 && etContent.text.isNotBlank()
            btnUp.isEnabled = canMoveUp
            btnUp.imageTintList = ContextCompat.getColorStateList(
                btnUp.context,
                if (canMoveUp) itemColorResId
                else com.zn.check.base.R.color.base_color_gray,
            )
        }
    }

    /**
     * 获取子任务数量
     */
    private fun getSubItemCount(): Int {
        return binding.layoutSub.childCount - 1
    }

    /**
     * 按顺序获取所有子任务文本，跳过空内容
     */
    private fun getSubItemContents(): List<String> {
        val layoutSub = binding.layoutSub
        return (0 until layoutSub.childCount - 1)
            .mapNotNull { index ->
                val editText = layoutSub.getChildAt(index)
                    .findViewById<EditText>(R.id.et_content)
                editText.text.toString().takeIf { it.isNotBlank() }
            }
    }

}