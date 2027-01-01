package com.zn.check.base.fragment

import androidx.fragment.app.Fragment
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.getStatusBarHeight

open class BaseFragment: Fragment() {

    open fun getStatusBarHeight(): Int {
        return activity?.getStatusBarHeight()?.takeIf { it > 0 } ?: 32.dp
    }
}