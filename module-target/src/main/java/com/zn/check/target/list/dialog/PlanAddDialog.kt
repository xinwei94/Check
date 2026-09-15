package com.zn.check.target.list.dialog

import android.content.DialogInterface
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.zn.check.base.dialog.BaseBottomSheetDialogFragment
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.target.R
import com.zn.check.target.bean.PlanInfo
import com.zn.check.target.databinding.TargetDialogAddPlanBinding
import com.zn.check.target.edit.TargetEditActivity
import com.zn.check.target.edit.TargetEditLauncher
import com.zn.check.target.list.base.TargetInfoDiffCallback
import com.zn.check.target.list.vm.PlanAddViewModel
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.parcelable
import com.zn.libcommont.ext.startActivity
import com.zn.libcommont.log.Logging

class PlanAddDialog : BaseBottomSheetDialogFragment<TargetDialogAddPlanBinding>() {

    companion object {
        const val KEY_TARGET_INFO = "key_plan_info"

        fun newInstance(info: PlanInfo) = PlanAddDialog().apply {
            arguments = bundleOf(
                KEY_TARGET_INFO to info
            )
        }
    }

    private val planInfo by lazy {
        requireArguments().parcelable<PlanInfo>(KEY_TARGET_INFO)
    }

    private val planListAdapter = DiffMultiTypeAdapter(TargetInfoDiffCallback())

    private val chooseListAdapter = DiffMultiTypeAdapter(TargetInfoDiffCallback())

    private val viewModel by activityViewModels<PlanAddViewModel>()

    private val launcher = registerForActivityResult(TargetEditLauncher.Contract()) { result ->
        result ?: return@registerForActivityResult
        // 处理返回结果
        Logging.i { "registerForActivityResult $result" }
        viewModel.addPlanTargetList(result.targetList)
    }

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): TargetDialogAddPlanBinding {
        return TargetDialogAddPlanBinding.inflate(
            inflater,
            container,
            false
        )
    }

    override fun initView() {
        super.initView()

        binding.btnClose.click {
            dismiss()
        }
        binding.btnAdd.click {
            startCreateTarget()
        }

        binding.layoutPlan.background = DrawableBuilder()
            .solidColor(Color.TRANSPARENT)
            .stroke(
                width = 1.dp,
                color = com.zn.check.base.R.color.base_color_gray.color()
            )
            .cornerRadius(16.dpf)
            .build()

        binding.rvPlan.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = planListAdapter.apply {
                register(PlanAddTargetBinder(
                    onDeleteClick = { targetInfo ->
                        viewModel.removePlanTarget(targetInfo)
                    }
                ))
            }
        }

        binding.rvChoose.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = chooseListAdapter.apply {
                register(PlanAddTargetBinder(
                    onAddClick = { targetInfo ->
                        viewModel.addPlanTarget(targetInfo)
                    }
                ))
            }
        }
    }

    override fun initData() {
        super.initData()
        viewModel.planTargetList.observe(this) { targetList ->
            planListAdapter.submitList(targetList) {
                val hasData = targetList.isNotEmpty()
                binding.rvPlan.isVisible = hasData
                binding.tvPlanEmpty.isVisible = hasData.not()
                if (hasData) {
                    binding.rvPlan.smoothScrollToPositionSafe(planListAdapter.itemCount - 1)
                }
            }
        }

        viewModel.chooseTargetList.observe(this) { targetList ->
            chooseListAdapter.submitList(targetList) {
                val hasData = targetList.isNotEmpty()
                binding.rvChoose.isVisible = hasData
                binding.tvChooseEmpty.isVisible = hasData.not()
            }
        }

        viewModel.setPlanInfo(planInfo)
        viewModel.loadTarget()
    }

    override fun draggable() = false

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        viewModel.updatePlanInfo()
    }

    private fun startCreateTarget() {
        launcher.launch(TargetEditLauncher.Args(listOf()))
    }

    private fun RecyclerView.smoothScrollToPositionSafe(position: Int) {
        try {
            smoothScrollToPosition(position)
        } catch (e: Exception) {
            Logging.e(e) { "smoothScrollToPositionSafe Exception" }
        }
    }
}