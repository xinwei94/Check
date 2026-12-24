package com.zn.check.base.dialog

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zn.check.base.R

abstract class BaseBottomSheetDialogFragment<VB : ViewBinding>
    : BottomSheetDialogFragment() {

    private var _binding: VB? = null

    protected val binding: VB
        get() = _binding!!

    abstract fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): VB

    open fun initView() {}

    open fun initData() {}

    /**
     * 是否允许拖拽关闭
     */
    open fun draggable(): Boolean = true

    /**
     * 默认全展开
     */
    open fun expanded(): Boolean = true

    /**
     * 是否跳过折叠状态
     */
    open fun skipCollapsed(): Boolean = true

    /**
     * 按屏幕高度比例显示
     */
    open fun heightRatio(): Float? = null

    override fun onCreateDialog(
        savedInstanceState: Bundle?
    ): Dialog {

        return BottomSheetDialog(
            requireContext(),
            theme
        ).apply {

            setOnShowListener {

                val bottomSheet = findViewById<View>(
                    com.google.android.material.R.id.design_bottom_sheet
                ) ?: return@setOnShowListener
                bottomSheet.setBackgroundColor(Color.TRANSPARENT)

                val behavior =
                    BottomSheetBehavior.from(bottomSheet)

                behavior.isDraggable = draggable()

                behavior.skipCollapsed = skipCollapsed()

                if (expanded()) {
                    behavior.state =
                        BottomSheetBehavior.STATE_EXPANDED
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = createBinding(
            inflater,
            container
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        initView()
        initData()
    }

    override fun onStart() {
        super.onStart()
        val ratio = heightRatio() ?: return
        val bottomSheet = dialog
            ?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?: return
        val screenHeight = resources.displayMetrics.heightPixels
        bottomSheet.layoutParams = bottomSheet.layoutParams.apply {
            height = (screenHeight * ratio).toInt()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun getTheme() = R.style.BaseBottomSheetDialog
}