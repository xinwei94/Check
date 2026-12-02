package com.zn.check.timer.edit

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import com.zn.check.base.dialog.registerConfirmResult
import com.zn.check.base.dialog.showConfirmDialog
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.timer.R
import com.zn.check.timer.bean.CountdownInfo
import com.zn.check.timer.bean.CountdownStyle
import com.zn.check.timer.binder.setData
import com.zn.check.timer.binder.setSelected
import com.zn.check.timer.databinding.TimerFragmentEditBinding
import com.zn.check.timer.edit.vm.TimerEditViewModel
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.string
import com.zn.libcommont.ext.toDateString
import com.zn.libcommont.ext.toast
import com.zn.libcommont.log.Logging
import com.zn.libcommont.utils.DatePickerDialog

class TimerEditFragment : BindingFragment<TimerFragmentEditBinding>() {

    companion object {
        const val REQUEST_KEY_DELETE = "delete_target"
        const val KEY_COUNTDOWN_INFO = "countdown_info"
    }

    private val args: TimerEditLauncher.Args?
        get() = (requireActivity() as? TimerEditActivity)?.args

    private val viewModel by viewModels<TimerEditViewModel>()

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): TimerFragmentEditBinding {
        return TimerFragmentEditBinding.inflate(inflater, container, false)
    }

    override fun initView() {
        super.initView()
        binding.btnBack.click {
            requireActivity().onBackPressed()
        }

        binding.etInput.addTextChangedListener(
            afterTextChanged = {
                val text = it.toString()
                viewModel.setCountdownText(text)
            }
        )

        binding.tvDeadline.click {
            binding.tvDeadlineName.performClick()
        }
        binding.tvDeadlineName.click {
            showDatePicker()
        }

        binding.layoutCountdownLarge.apply {
            setSelected(false)
            root.click {
                viewModel.setSelectStyle(CountdownStyle.LARGE)
            }
        }
        binding.layoutCountdownMiddle.apply {
            setSelected(false)
            root.click {
                viewModel.setSelectStyle(CountdownStyle.MIDDLE)
            }
        }
        binding.layoutCountdownNormal.apply {
            setSelected(false)
            root.click {
                viewModel.setSelectStyle(CountdownStyle.NORMAL)
            }
        }

        binding.btnSave.click {
            viewModel.saveInfo()
        }
        binding.btnDelete.click {
            viewModel.countdownInfo.value?.let {
                showDeleteConfirmDialog(it)
            }
        }
    }

    override fun initData() {
        super.initData()
        viewModel.countdownInfo.observe(this) { info ->
            info ?: return@observe
            Logging.i { "countdownInfo: $info" }
            with(binding) {
                etInput.setText(info.text)
                tvDeadline.text = info.deadline.toDateString()
                layoutCountdownLarge.setData(info)
                layoutCountdownMiddle.setData(info)
                layoutCountdownNormal.setData(info)
            }
        }

        viewModel.selectStyle.observe(this) { style ->
            Logging.i { "selectStyle: $style" }
            with(binding) {
                layoutCountdownLarge.setSelected(style == CountdownStyle.LARGE)
                layoutCountdownMiddle.setSelected(style == CountdownStyle.MIDDLE)
                layoutCountdownNormal.setSelected(style == CountdownStyle.NORMAL)
            }
        }

        viewModel.saveEnabled.observe(this) { enabled ->
            Logging.i { "saveEnabled: $enabled" }
            binding.btnSave.isVisible = enabled
        }

        viewModel.editResult.observe(this) { result ->
            Logging.i { "editResult: $result" }
            com.zn.check.base.R.string.base_toast_success.toast()
            (requireActivity() as? TimerEditActivity)?.finishResult(result)
        }

        val info = args?.info
        if (null == info) {
            requireActivity().onBackPressed()
            Logging.e { "args info is null" }
            return
        }
        viewModel.setCountdownInfo(info)

        registerConfirmResult(REQUEST_KEY_DELETE) {
            val info = it.getParcelable<CountdownInfo>(KEY_COUNTDOWN_INFO)
            viewModel.deleteInfo()
        }
    }

    private fun showDatePicker() {
        DatePickerDialog.showDatePicker(
            fragmentManager = parentFragmentManager,
            title = R.string.timer_add_selected_date.string(),
            defaultDate = viewModel.countdownInfo.value?.deadline,
            minDate = System.currentTimeMillis(), //限制只能选择未来日期
            onDateSelected = { timestamp ->
                Logging.d { "timestamp = $timestamp" }
                viewModel.setDeadline(timestamp)
            }
        )
    }

    private fun showDeleteConfirmDialog(info: CountdownInfo) {
        showConfirmDialog(
            title = R.string.timer_edit_dialog_delete_title.string(),
            message = R.string.timer_edit_dialog_delete_msg.string(info.text),
            requestKey = REQUEST_KEY_DELETE,
            data = bundleOf(
                KEY_COUNTDOWN_INFO to info
            )
        )
    }
}