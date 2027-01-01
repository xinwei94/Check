package com.zn.check.target.manage

import android.graphics.Paint
import android.text.TextPaint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.zn.check.base.dialog.show
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.target.R
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.create.TargetCreateDialog
import com.zn.check.target.databinding.TargetFragmentTaskManageBinding
import com.zn.check.target.manage.bean.TaskManageItem
import com.zn.check.target.manage.bean.TaskManageItemDiffCallback
import com.zn.check.target.manage.binder.TaskManageLargeBinder
import com.zn.check.target.manage.binder.TaskManageSmallBinder
import com.zn.check.target.manage.vm.TaskManageViewModel
import com.zn.check.target.utils.bindEmptyData
import com.zn.check.target.utils.startBreathingAnim
import com.zn.check.target.utils.stopBreathingAnim
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.setHeight
import com.zn.libcommont.ext.spToPx
import com.zn.libcommont.ext.string
import com.zn.libcommont.utils.ScreenUtils

class TargetTaskManageFragment : BindingFragment<TargetFragmentTaskManageBinding>() {

    private val taskItemTextPaint by lazy {
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 14f.spToPx(requireContext())
        }
    }

    private val listAdapter = DiffMultiTypeAdapter(TaskManageItemDiffCallback())

    private val viewModel by viewModels<TaskManageViewModel>()

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = TargetFragmentTaskManageBinding.inflate(inflater, container, false)

    override fun setPageMarginTop(statusBarHeight: Int) {
        binding.statusBar.setHeight(statusBarHeight)
    }

    override fun initView() {
        super.initView()
        initRecyclerView()

        binding.btnBack.click {
            requireActivity().onBackPressed()
        }
        binding.btnAdd.click {
            TargetCreateDialog().show(childFragmentManager)
        }
    }

    override fun initData() {
        super.initData()

        val smallItemTextWith = (ScreenUtils.widthPx(requireContext()) / 3) - (16 * 2 + 24 + 8).dp
        viewModel.checkTaskItemStyle { text ->
            val textWidth = measureTargetItemTextWidth(text)
            textWidth > smallItemTextWith * 2
        }

        viewModel.taskItems.observe(this) { items ->
            listAdapter.submitList(items)
            showEmpty(items.isEmpty())
        }

        viewModel.loadTasks()
    }

    private fun initRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(context, 3).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int = when (
                        listAdapter.currentList.getOrNull(position)
                    ) {
                        is TaskManageItem.TaskSmallItem -> 1
                        is TaskManageItem.TaskLargeItem -> 3
                        else -> 1
                    }
                }
            }
            adapter = listAdapter
        }

        listAdapter.apply {
            register(TaskManageSmallBinder {
                showEditDialog(it)
            })
            register(TaskManageLargeBinder {
                showEditDialog(it)
            })
        }
    }

    private fun showEmpty(isEmpty: Boolean) = with(binding.layoutEmpty) {
        root.isVisible = isEmpty
        bindEmptyData(desc = R.string.target_task_manage_empty.string())
        if (isEmpty) {
            binding.btnAdd.startBreathingAnim(maxScale = 1.3f)
        }
    }

    override fun onPause() {
        binding.btnAdd.stopBreathingAnim()
        super.onPause()
    }

    private fun showEditDialog(data: TargetTaskData) {
        TargetEditDialog.newInstance(data).show(childFragmentManager)
    }

    private fun measureTargetItemTextWidth(text: String): Float {
        return taskItemTextPaint.measureText(text)
    }
}