package com.zn.check.target.edit.dialog

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.google.android.flexbox.FlexboxLayout
import com.zn.check.base.dialog.BaseBottomSheetDialogFragment
import com.zn.check.target.bean.TargetTypeIds
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.databinding.TargetDialogEditBinding
import com.zn.check.target.edit.TargetTypeHelper
import com.zn.check.target.edit.vm.TargetTypeViewModel
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.dp

abstract class BaseTargetEditDialog : BaseBottomSheetDialogFragment<TargetDialogEditBinding>() {

    private val typeViewModel by viewModels<TargetTypeViewModel>()

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): TargetDialogEditBinding {
        return TargetDialogEditBinding.inflate(
            inflater,
            container,
            false
        )
    }

    override fun initView() {
        super.initView()
        initTab()
    }

    override fun initData() {
        super.initData()
        typeViewModel.infoList.observe(this) {
            binding.tagLayout.submitList(it)
            setTabSelected(getDefaultTypeId())
        }
        typeViewModel.queryTypes()
    }

    private fun initTab() = with(binding.tagLayout) {
        setSingleSelect()

        setTagFactory<TargetTypeInfo> { info, selected ->
            TextView(requireContext()).apply {
                this.text = info.name
                setPadding(32, 16, 32, 16)

                background = if (selected) {
                    DrawableBuilder()
                        .solidColor(Color.parseColor("#E3F2FD"))
                        .stroke(1.dp, Color.parseColor("#2196F3"))
                } else {
                    DrawableBuilder()
                        .solidColor(Color.parseColor("#F5F5F5"))
                }.cornerRadius(16.dp.toFloat()).build()

//                setTextColor(
//                    if (selected)
//                        Color.WHITE
//                    else
//                        Color.BLACK
//                )

                val lp = FlexboxLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                lp.marginEnd = 8.dp
                lp.bottomMargin = 8.dp
                layoutParams = lp
            }
        }

        setOnSelectionChangedListener<TargetTypeInfo> { indexes, items ->
            onTabSelectionChanged(indexes, items)
        }
    }

    fun setTabSelected(id: Long) {
//        val data = TargetTypeHelper.getDataList()
//        val name = TargetTypeHelper.getTypeName(type)
//        val selectIndex = TargetTypeHelper.getTypeId(name)
//
//        binding.tagLayout.submitList(
//            data,
//            defaultSelected = listOf(selectIndex)
//        )
        val index = typeViewModel.getTypeIndex(id)
        binding.tagLayout.setSelected(index)
    }

    open fun getDefaultTypeId() = TargetTypeIds.TODO

    abstract fun onTabSelectionChanged(indexes: List<Int>, items: List<TargetTypeInfo>)
}