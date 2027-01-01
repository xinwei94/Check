package com.zn.check.target.add.create

import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.zn.check.target.add.create.vm.TargetCreateViewModel
import com.zn.check.target.databinding.TargetDialogCreateButtonsBinding
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.toast
import com.zn.libcommont.log.Logging

/**
 * 目标任务创建弹窗
 */
class TargetCreateDialog : BaseTargetTaskDialog() {

    private val viewModel by viewModels<TargetCreateViewModel>()

    private var buttonsBinding: TargetDialogCreateButtonsBinding? = null

    private var isCloseState: Boolean? = null

    private var hasShowOtherItems = false

    override fun getTargetTaskViewModel() = viewModel

    override fun initButtonsView() {
        val buttonsBinding = TargetDialogCreateButtonsBinding.inflate(
            layoutInflater,
            binding.containerButtons,
            false
        )
        binding.containerButtons.addView(buttonsBinding.root)

        buttonsBinding.btnCloseOrAdd.click {
            handleCloseOrAdd()
        }
        updateCloseOrAddBtnStateWithAnim(binding.etName.text.isNullOrBlank())

        this.buttonsBinding = buttonsBinding
    }

    override fun initView() {
        super.initView()
        requestNameEditTextFocus()
    }

    override fun initData() {
        super.initData()

        viewModel.addResult.observe(this) {
            Logging.i { "addResult: $it" }
            if (it) {
                com.zn.check.base.R.string.base_toast_success.toast()
                dismiss()
            } else {
                com.zn.check.base.R.string.base_toast_failed.toast()
            }
        }

        viewModel.initData()
    }

    override fun onAfterTextChanged(text: String) {
        val hasText = text.isNotBlank()
        updateCloseOrAddBtnStateWithAnim(hasText.not())
        if (hasText) {
            showOtherItems()
        }
    }

    private fun handleCloseOrAdd() {
        if (isCloseState == false) {
            viewModel.addTargetTask(
                name = binding.etName.text.toString(),
                iconItem = getSelectedIcon(),
                colorItem = getSelectedColor(),
                type = getSelectedType(),
                times = getSelectedTimes())
            return
        }

        dismiss()
    }

    private fun showOtherItems() {
        if (hasShowOtherItems) return
        hasShowOtherItems = true
        binding.layoutTypeItem.root.animateAlphaVisible {
            binding.layoutStartTimeItem.root.animateAlphaVisible()
        }
    }

    private fun updateCloseOrAddBtnStateWithAnim(isClose: Boolean) {
        if (isCloseState == isClose) return
        val button = buttonsBinding?.btnCloseOrAdd ?: return
        button.animate().cancel()
        button.animate()
            .rotation(if (isClose) 0f else 45f)
            .setDuration(220L)
            .start()
        updateCloseOrAddBtnState(isClose)
    }

    private fun updateCloseOrAddBtnState(isClose: Boolean) {
        val context = context ?: return
        buttonsBinding?.btnCloseOrAdd?.setCardBackgroundColor(
            if (isClose) com.zn.check.base.R.color.base_color_white_85.color()
            else getSelectColorResId().color()
        )
        buttonsBinding?.ivCloseOrAdd?.imageTintList = ContextCompat.getColorStateList(context,
            if (isClose) com.zn.check.base.R.color.base_color_text
            else com.zn.check.base.R.color.base_color_white)
        isCloseState = isClose
    }

    private fun getSelectColorResId(): Int {
        return getSelectedColor()?.resId ?: com.zn.check.base.R.color.base_color_main
    }
}

