package com.zn.check.target.add.search

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import androidx.core.content.getSystemService
import androidx.core.os.bundleOf
import androidx.fragment.app.FragmentManager
import com.zn.check.base.dialog.BaseBottomSheetDialogFragment
import com.zn.check.target.add.PlanAddDialogV2
import com.zn.check.target.bean.PlanInfo
import com.zn.check.target.databinding.TargetDialogSearchBinding
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf

/** 目标搜索弹窗 */
class TargetSearchDialog : BaseBottomSheetDialogFragment<TargetDialogSearchBinding>() {

    companion object {

        fun newInstance() = TargetSearchDialog().apply {
//            arguments = bundleOf(
//                KEY_TARGET_INFO to info
//            )
        }
    }

    override fun createBinding(inflater: LayoutInflater, container: ViewGroup?) =
        TargetDialogSearchBinding.inflate(inflater, container, false)

    override fun draggable() = true

    override fun heightRatio() = 0.85f

    override fun initView() {
        binding.layoutSearch.apply {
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
        binding.etSearch.requestFocus()
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        binding.etSearch.post {
            requireContext().getSystemService<InputMethodManager>()
                ?.showSoftInput(binding.etSearch, InputMethodManager.SHOW_IMPLICIT)
        }
    }
}
