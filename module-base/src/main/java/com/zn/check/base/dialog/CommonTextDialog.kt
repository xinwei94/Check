package com.zn.check.base.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.zn.check.base.databinding.BaseDialogCommonTextBinding
import com.zn.libcommont.ext.argument
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.showIfText

class CommonTextDialog : BaseBottomSheetDialogFragment<BaseDialogCommonTextBinding>() {

    companion object {
        const val KEY_TITLE = "key_title"
        const val KEY_MESSAGE = "key_message"
        const val KEY_CANCEL_BTN = "key_cancel_btn"
        const val KEY_CONFIRM_BTN = "key_confirm_btn"
        const val KEY_WARING_BTN = "key_waring_btn"
        const val KEY_REQUEST_KEY = "key_request_key"
    }

    private val requestKey: String? by argument(KEY_REQUEST_KEY)

    private val title: String? by argument(KEY_TITLE)

    private val message: String? by argument(KEY_MESSAGE)

    private val cancelBtnText: String? by argument(KEY_CANCEL_BTN)

    private val confirmBtnText: String? by argument(KEY_CONFIRM_BTN)

    private val waringBtnText: String? by argument(KEY_WARING_BTN)

    //private val user: User by lazy {
    //    requireArguments().parcelable(KEY_USER)
    //}

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): BaseDialogCommonTextBinding {
        return BaseDialogCommonTextBinding.inflate(
            inflater,
            container,
            false
        )
    }

    override fun initView() {
        with (binding) {
            tvTitle.showIfText(title)
            tvContent.showIfText(message)

            btnCancel.showIfText(cancelBtnText)
            btnConfirm.showIfText(confirmBtnText)
            btnWaring.showIfText(waringBtnText)

            btnCancel.click {
                dismiss()
            }
            btnConfirm.click {
                handleConfirmed()
                dismiss()
            }
            btnWaring.click {
                handleConfirmed()
                dismiss()
            }

        }
    }

    private fun handleConfirmed() {
        val requestKey = requestKey ?: return
        parentFragmentManager.setFragmentResult(
            requestKey,
            Bundle(requireArguments()).apply {
                putBoolean(KEY_CONFIRMED, true)
            }
        )
    }

    class Builder {
        private val bundle = Bundle()

        fun title(value: String) = apply {
            bundle.putString(KEY_TITLE, value)
        }

        fun message(value: String) = apply {
            bundle.putString(KEY_MESSAGE, value)
        }

        fun cancelBtn(value: String) = apply {
            bundle.putString(KEY_CANCEL_BTN, value)
        }

        fun confirmBtn(value: String) = apply {
            bundle.putString(KEY_CONFIRM_BTN, value)
        }

        fun waringBtn(value: String) = apply {
            bundle.putString(KEY_WARING_BTN, value)
        }

        fun requestKey(value: String) = apply {
            bundle.putString(KEY_REQUEST_KEY, value)
        }

        fun putAll(value: Bundle) = apply {
            bundle.putAll(value)
        }

        fun build() = CommonTextDialog().apply {
            arguments = bundle
        }

        fun show(fm: FragmentManager) {
            build().show(fm, "CommonTextDialog")
        }
    }
}
