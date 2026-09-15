package com.zn.check.base.activity

import android.os.Bundle
import com.zn.check.base.R
import com.zn.check.base.databinding.BaseActivityFragmentBinding
import com.zn.check.base.fragment.BaseFragment

abstract class BaseFragmentActivity : BaseActivity() {

    private lateinit var binding: BaseActivityFragmentBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = BaseActivityFragmentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 添加 Fragment
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, createFragment())
            .commit()
    }

    abstract fun createFragment(): BaseFragment
}