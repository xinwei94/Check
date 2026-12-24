package com.zn.check.person

import android.view.LayoutInflater
import android.view.ViewGroup
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.person.backup.BackupDatabaseActivity
import com.zn.check.person.databinding.PersonFragmentMainBinding
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.startActivity

class PersonFragment: BindingFragment<PersonFragmentMainBinding>() {

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = PersonFragmentMainBinding.inflate(inflater, container, false)

    override fun initView() {
        super.initView()
        binding.btnSet.click {
            startActivity<BackupDatabaseActivity>()
        }
    }
}