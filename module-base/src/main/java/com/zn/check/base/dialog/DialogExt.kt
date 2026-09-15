package com.zn.check.base.dialog

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zn.check.base.R
import com.zn.libcommont.ext.string

const val KEY_CONFIRMED = "key_confirmed"

fun BottomSheetDialogFragment.show(
    manager: FragmentManager?
) {
    manager ?: return
    show(
        manager,
        this::class.java.simpleName
    )
}

inline fun Fragment.registerConfirmResult(
    requestKey: String,
    crossinline block: (Bundle) -> Unit
) {
    childFragmentManager.setFragmentResultListener(
        requestKey,
        viewLifecycleOwner
    ) { _, bundle ->
        if (bundle.getBoolean(KEY_CONFIRMED)) {
            block(bundle)
        }
    }
}

fun Fragment.showConfirmDialog(
    title: String,
    message: String,
    requestKey: String,
    data: Bundle = Bundle()
) {
    CommonTextDialog.Builder()
        .title(title)
        .message(message)
        .confirmBtn(R.string.base_confirm.string())
        .cancelBtn(R.string.base_cancel.string())
        .requestKey(requestKey)
        .putAll(data)
        .show(childFragmentManager)
}