package com.zn.check.target.edit.dialog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import com.zn.check.target.R
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.bean.TargetTypeIds
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.databinding.TargetDialogEditBinding
import com.zn.check.target.edit.vm.TargetUpdateViewModel
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.parcelable
import com.zn.libcommont.ext.toast

class TargetEditDialog : BaseTargetEditDialog() {

    companion object {

        const val KEY_TARGET_INFO = "key_target_info"

        fun newInstance(info: TargetInfo) = TargetEditDialog().apply {
            arguments = bundleOf(
                KEY_TARGET_INFO to info
            )
        }
    }

    private val viewModel by activityViewModels<TargetUpdateViewModel>()

    private val targetInfo by lazy {
        requireArguments().parcelable<TargetInfo>(KEY_TARGET_INFO)
    }

    private var hasClickConfirm = false


    override fun initView() {
        super.initView()

        binding.btnConfirm.click {
            val name = binding.etName.text.toString().trim()
            if (name.isBlank()) {
                R.string.target_toast_failed.toast()
                return@click
            }
            hasClickConfirm = true
            viewModel.updateTargetInfo(name)
        }
    }

    override fun initData() {
        super.initData()
        viewModel.targetInfo.observe(this) {
            binding.etName.setText(it.name)
        }
        viewModel.updateResult.observe(this) { (isSuccess, info) ->
            if (isSuccess) {
                R.string.target_toast_success
            } else {
                R.string.target_toast_failed
            }.toast()

            if (isSuccess && hasClickConfirm) {
                dismiss()
            }
        }
        viewModel.hasEdit.observe(this) {
            binding.btnConfirm.isClickable = it
        }

        val info = targetInfo ?: return
        viewModel.setTargetInfo(info)
    }

    override fun getDefaultTypeId(): Long {
        return targetInfo?.typeInfo?.id ?: TargetTypeIds.TODO
    }

    override fun onTabSelectionChanged(indexes: List<Int>, items: List<TargetTypeInfo>) {
        viewModel.updateTargetType(items.getOrNull(0))
    }
}