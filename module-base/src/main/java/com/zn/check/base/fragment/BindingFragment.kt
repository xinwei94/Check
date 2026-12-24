package com.zn.check.base.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding

abstract class BindingFragment<T : ViewBinding> : BaseFragment() {

    protected lateinit var binding: T

    abstract fun createBinding(inflater: LayoutInflater, container: ViewGroup?): T

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = createBinding(inflater, container)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initData()
    }

    open fun initView() {
        setPageMarginTop(getStatusBarHeight())
    }

    open fun initData() {

    }

    open fun setPageMarginTop(statusBarHeight: Int) {

    }

    override fun onDestroyView() {
        super.onDestroyView()
        //binding = null
    }
}