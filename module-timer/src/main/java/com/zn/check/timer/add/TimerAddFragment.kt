package com.zn.check.timer.add

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import com.google.android.material.datepicker.MaterialDatePicker
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.timer.R
import com.zn.check.timer.add.vm.TimerAddViewModel
import com.zn.check.timer.bean.CountdownInfo
import com.zn.check.timer.bean.CountdownStyle
import com.zn.check.timer.binder.setData
import com.zn.check.timer.binder.setSelected
import com.zn.check.timer.databinding.TimerFragmentAddBinding
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.daysLater
import com.zn.libcommont.ext.startMillis
import com.zn.libcommont.ext.string
import com.zn.libcommont.ext.toDateString
import com.zn.libcommont.ext.toast
import com.zn.libcommont.log.Logging
import com.zn.libcommont.utils.DatePickerDialog

class TimerAddFragment : BindingFragment<TimerFragmentAddBinding>() {

    private val viewModel by viewModels<TimerAddViewModel>()

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): TimerFragmentAddBinding {
        return TimerFragmentAddBinding.inflate(inflater, container, false)
    }

    override fun initView() {
        super.initView()
        binding.btnBack.click {
            requireActivity().onBackPressed()
        }
        binding.btnSave.click {
            viewModel.saveCountdownInfo()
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
    }

    override fun initData() {
        super.initData()
        viewModel.saveEnabled.observe(this) {
            with(binding.btnSave) {
                imageTintList = ContextCompat.getColorStateList(
                    requireContext(),
                    if (it) com.zn.check.base.R.color.base_color_main else com.zn.check.base.R.color.base_color_gray
                )
                isClickable = it
            }
        }

        viewModel.countdownInfo.observe(this) { info ->
            with(binding) {
                val isVisible = (info != null)
                layoutCountdownLarge.root.isVisible = isVisible
                layoutCountdownMiddle.root.isVisible = isVisible
                layoutCountdownNormal.root.isVisible = isVisible

                if (info != null) {
                    val progress = 75
                    layoutCountdownLarge.setData(info)
                    layoutCountdownMiddle.setData(info)
                    layoutCountdownNormal.setData(info)
                }
            }
        }

        viewModel.deadline.observe(this) { time ->
            binding.tvDeadline.text = time.toDateString()
        }

        viewModel.selectStyle.observe(this) { style ->
            with(binding) {
                layoutCountdownLarge.setSelected(style == CountdownStyle.LARGE)
                layoutCountdownMiddle.setSelected(style == CountdownStyle.MIDDLE)
                layoutCountdownNormal.setSelected(style == CountdownStyle.NORMAL)
            }
        }

        viewModel.saveResult.observe(this) { (code, info) ->
            when(code) {
                TimerAddViewModel.RESULT_SUCCESS -> {
                    com.zn.check.base.R.string.base_toast_success.toast()
                    finishResult(info)
                }
                TimerAddViewModel.RESULT_ERROR_EXISTS -> {
                    R.string.timer_add_exists.toast()
                }
                else -> {
                    com.zn.check.base.R.string.base_toast_failed.toast()
                }
            }
        }

        with(viewModel) {
            setCountdownText(null)
            setSelectStyle(CountdownStyle.LARGE)
            setDeadline(10.daysLater().startMillis())
        }
    }

    private fun showDatePicker() {
        DatePickerDialog.showDatePicker(
            fragmentManager = parentFragmentManager,
            title = R.string.timer_add_selected_date.string(),
            defaultDate = viewModel.deadline.value,
            minDate = System.currentTimeMillis(), //限制只能选择未来日期
            onDateSelected = { timestamp ->
                Logging.d { "timestamp = $timestamp" }
                viewModel.setDeadline(timestamp)
            }
        )
    }

    private fun finishResult(info: CountdownInfo?) {
        info?.let {
            (requireActivity() as? TimerAddActivity)?.finishResult(TimerAddLauncher.Result(it))
        }
        requireActivity().onBackPressed()
    }
}