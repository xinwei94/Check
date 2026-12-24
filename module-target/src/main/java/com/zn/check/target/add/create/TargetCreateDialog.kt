package com.zn.check.target.add.create

import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.zn.check.base.dialog.BaseBottomSheetDialogFragment
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.target.R
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.check.target.add.create.bean.TargetResourceItemDiffCallback
import com.zn.check.target.add.create.binder.TargetResColorBinder
import com.zn.check.target.add.create.binder.TargetResIconBinder
import com.zn.check.target.add.create.vm.TargetCreateViewModel
import com.zn.check.target.add.create.vm.TargetResourceViewModel
import com.zn.check.target.add.create.vm.TargetTypeViewModel
import com.zn.check.target.databinding.TargetDialogCreateBinding
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.setHeight
import com.zn.libcommont.ext.string
import com.zn.libcommont.ext.toast
import com.zn.libcommont.log.Logging
import com.zn.libcommont.utils.ScreenUtils

/** 目标创建弹窗 */
class TargetCreateDialog : BaseBottomSheetDialogFragment<TargetDialogCreateBinding>() {

    private val listAdapter = DiffMultiTypeAdapter(TargetResourceItemDiffCallback())

    private var selectIcon = true


    private val viewModel by viewModels<TargetCreateViewModel>()
    private val resViewModel by viewModels<TargetResourceViewModel>()
    private val typeViewModel by viewModels<TargetTypeViewModel>()

    private var isCloseState: Boolean? = null

    private var hasShowPickerType = false

    override fun createBinding(inflater: LayoutInflater, container: ViewGroup?) =
        TargetDialogCreateBinding.inflate(inflater, container, false)

    override fun draggable() = true

    override fun skipCollapsed() = false

    override fun heightRatio() = 0.85f

    override fun initView() {
        binding.layoutCreate.apply {
            alpha = 0f
            translationY = 180f
            post {
                animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(700L)
                    .setInterpolator(OvershootInterpolator(1.8f))
                    .withEndAction { toggleResourceList() }
                    .start()
            }
        }
//        binding.ivIcon.click {
//            toggleResourceList()
//        }
        initEditText()
        initTabBtn()
        initRecyclerView()
        initPickerType()
        initPickerTimes()
        initCloseOrAddBtn()
    }

    override fun initData() {
        super.initData()
        resViewModel.apply {
            colorList.observe(this@TargetCreateDialog) {
                Logging.i { "colorList size: ${it.size}" }
                listAdapter.submitList(it)
            }
            colorSelect.observe(this@TargetCreateDialog) {
                Logging.i { "colorSelect id: ${it.id}" }
                binding.layoutCreate.setCardBackgroundColor(it.resId.color())
                updateCloseOrAddBtnState(isCloseState ?: true)
            }
            iconList.observe(this@TargetCreateDialog) {
                Logging.i { "iconList size: ${it.size}" }
                listAdapter.submitList(it)
            }
            iconSelect.observe(this@TargetCreateDialog) {
                Logging.i { "iconSelect id: ${it.id}" }
                binding.ivIcon.setImageResource(it.resId)
            }
            loadData()
        }

        typeViewModel.apply {
            infoList.observe(this@TargetCreateDialog) { types ->
                binding.pickerType.submitCategories(types, typeViewModel.getSelectedTypeId())
            }
            selectedType.observe(this@TargetCreateDialog) { selected ->
                setPickerTimesVisible(selected != TargetTaskType.ONCE)
            }
            queryTypes()
        }

        viewModel.addResult.observe(this) {
            Logging.i { "addResult: $it" }
            if (it) {
                com.zn.check.base.R.string.base_toast_success.toast()
                dismiss()
            } else {
                com.zn.check.base.R.string.base_toast_failed.toast()
            }
        }
    }

    private fun initEditText() {
        binding.etName.requestFocus()
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        binding.etName.post {
            requireContext().getSystemService<InputMethodManager>()
                ?.showSoftInput(binding.etName, InputMethodManager.SHOW_IMPLICIT)
        }

        binding.etName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val hasText = s.isNullOrBlank().not()
                updateCloseOrAddBtnStateWithAnim(hasText.not())
                if (hasText) {
                    showPickerType()
                }
                binding.btnClean.isVisible = hasText
            }
        })

        binding.btnClean.apply {
            background = DrawableBuilder()
                .solidColor(com.zn.check.base.R.color.base_color_white_30.color())
                .cornerRadius(10.dpf)
                .build()
            isVisible = (binding.etName.text.isNullOrBlank().not())
            click {
                binding.etName.setText("")
            }
        }
    }

    private fun initPickerType() {
        binding.pickerType.setOnCategorySelectedListener { selected ->
            // 供后续创建目标时读取当前类别。
            Logging.i { "$selected" }
            typeViewModel.setSelectedType(selected)
        }
        binding.pickerType.isVisible = false
    }

    private fun initPickerTimes() {
        binding.pickerTimes.apply {
            setRange(TargetTypeViewModel.TIMES_RANGE_MIN, TargetTypeViewModel.TIMES_RANGE_MAX)
            setValue(TargetTypeViewModel.TIMES_DEFAULT)
            typeViewModel.setTimes(TargetTypeViewModel.TIMES_DEFAULT)
            onValueChanged = { value ->
                Logging.i { "times: $value" }
                R.string.target_create_type_times.string(value, typeViewModel.getSelectedTypeName()).toast()
                typeViewModel.setTimes(value)
            }
        }
    }

    private fun setPickerTimesVisible(visible: Boolean) {
        val picker = binding.pickerTimes
        if (picker.isVisible == visible) return
        picker.animate().cancel()
        if (visible) {
            picker.isVisible = true
            picker.alpha = 0f
            picker.animate()
                .alpha(1f)
                .setDuration(220L)
                .start()
        } else if (picker.isVisible) {
            picker.animate()
                .alpha(0f)
                .setDuration(180L)
                .withEndAction {
                    picker.isVisible = false
                    picker.alpha = 1f
                }
                .start()
        }
    }

    private fun showPickerType() {
        if (hasShowPickerType) return
        hasShowPickerType = true
        binding.pickerType.isVisible = true
    }

    private fun initRecyclerView() {
        val spanCount = 8
        val context = context ?: return
        val itemWidth = (ScreenUtils.widthPx(context) - 32.dp * 2) / spanCount

        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(context, spanCount)
            adapter = listAdapter
        }
        listAdapter.apply {
            register(TargetResColorBinder(itemWidth, resViewModel::setSelectColor))
            register(TargetResIconBinder({ getSelectColorResId() }, resViewModel::setSelectIcon))
        }

        binding.recyclerView.setHeight(itemWidth * 4)
    }

    private fun initTabBtn() {
        binding.tabIcon.setTabSelect(selectIcon)
        binding.tabColor.setTabSelect(selectIcon.not())

        binding.tabIcon.click {
            selectIcon = true
            binding.tabIcon.setTabSelect(selectIcon)
            binding.tabColor.setTabSelect(selectIcon.not())
            resViewModel.loadIcon()
        }

        binding.tabColor.click {
            selectIcon = false
            binding.tabIcon.setTabSelect(selectIcon)
            binding.tabColor.setTabSelect(selectIcon.not())
            resViewModel.loadColor()
        }
    }

    private fun TextView.setTabSelect(isSelect: Boolean) {
        background = DrawableBuilder()
            .solidColor(
                if (isSelect) com.zn.check.base.R.color.base_target_bg.color()
                else com.zn.check.base.R.color.base_color_transparent.color())
            .cornerRadii(0f, 0f, 20.dpf, 20.dpf)
            .build()
        setTextColor(
            if (isSelect) com.zn.check.base.R.color.base_color_text.color()
            else com.zn.check.base.R.color.base_color_text_gray2.color())
    }

    private fun initCloseOrAddBtn() {
        binding.btnCloseOrAdd.click {
            if (isCloseState == false) {
                viewModel.addTargetTask(
                    name = binding.etName.text.toString(),
                    iconItem = resViewModel.iconSelect.value,
                    colorItem = resViewModel.colorSelect.value,
                    type = typeViewModel.selectedType.value,
                    times = typeViewModel.times.value)
            } else {
                dismiss()
            }
        }
        updateCloseOrAddBtnStateWithAnim(binding.etName.text.isNullOrBlank())
    }

    private fun updateCloseOrAddBtnStateWithAnim(isClose: Boolean) {
        if (isCloseState == isClose) return
        val button = binding.btnCloseOrAdd
        button.animate().cancel()
        button.animate()
            .rotation(if (isClose) 0f else 45f)
            .setDuration(220L)
            .start()
        updateCloseOrAddBtnState(isClose)
    }

    private fun updateCloseOrAddBtnState(isClose: Boolean) {
        val context = context ?: return
        binding.btnCloseOrAdd.setCardBackgroundColor(
            if (isClose) com.zn.check.base.R.color.base_color_white_85.color()
            else getSelectColorResId().color()
        )
        binding.ivCloseOrAdd.imageTintList = ContextCompat.getColorStateList(context,
            if (isClose) com.zn.check.base.R.color.base_color_text
            else com.zn.check.base.R.color.base_color_white)
        isCloseState = isClose
    }

    private fun toggleResourceList() {
        val list = binding.layoutList
        list.animate().setListener(null).cancel()
        if (!list.isVisible) {
            list.isVisible = true
            list.pivotY = 0f
            list.scaleY = 0f
            list.alpha = 0f
            list.animate()
                .scaleY(1f)
                .alpha(1f)
                .setDuration(280L)
                .setInterpolator(OvershootInterpolator(1.1f))
                .start()
        } else {
            // 固定顶部边缘，底边向上收至顶部。
            list.pivotY = 0f
            list.animate()
                .scaleY(0f)
                .alpha(0f)
                .setDuration(220L)
                .withEndAction {
                    list.isVisible = false
                    list.scaleY = 1f
                    list.alpha = 1f
                }
                .start()
        }
    }

    private fun getSelectColorResId(): Int {
        return resViewModel.colorSelect.value?.resId ?: com.zn.check.base.R.color.base_color_main
    }
}

