package com.zn.check.target.edit.dialog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.zn.check.target.R
import com.zn.check.target.bean.TargetTypeIds
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.databinding.TargetDialogEditBinding
import com.zn.check.target.edit.vm.TargetAddViewModel
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.toast

class TargetAddDialog : BaseTargetEditDialog() {

    private val viewModel by activityViewModels<TargetAddViewModel>()

    private var hasClickConfirm = false

    override fun initView() {
        super.initView()

        binding.btnConfirm.click {
            hasClickConfirm = true
            viewModel.addTargetInfo()
        }
    }

    override fun initData() {
        super.initData()
        viewModel.targetName.observe(this) {
            binding.etName.setText(it)
        }
        viewModel.addResult.observe(this) {
            if (it) {
                R.string.target_toast_success
            } else {
                R.string.target_toast_failed
            }.toast()

            if (it && hasClickConfirm) {
                dismiss()
            }
        }
    }

    override fun getDefaultTypeId(): Long {
        val defaultType = TargetTypeIds.TODO
        viewModel.setTargetType(defaultType)
        return defaultType
    }

    override fun onTabSelectionChanged(indexes: List<Int>, items: List<TargetTypeInfo>) {
        viewModel.setTargetType(items.getOrNull(0)?.id)
    }
}