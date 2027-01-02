package com.zn.check.person.setting

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.zn.check.base.dialog.show
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.person.backup.BackupDatabaseActivity
import com.zn.check.person.databinding.PersonFragmentSettingBinding
import com.zn.check.person.rivetest.RiveTestActivity
import com.zn.check.person.setting.bean.SettingItem
import com.zn.check.person.setting.bean.SettingItemDiffCallback
import com.zn.check.person.setting.binder.DividerSettingBinder
import com.zn.check.person.setting.binder.NormalSettingBinder
import com.zn.check.person.setting.vm.PersonSettingViewModel
import com.zn.check.person.setting.vm.PersonSettingViewModel.Companion.SETTING_ID_BACKUP
import com.zn.check.person.setting.vm.PersonSettingViewModel.Companion.SETTING_ID_RIVE_TEST
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.setHeight
import com.zn.libcommont.ext.startActivity

class PersonSettingFragment : BindingFragment<PersonFragmentSettingBinding>() {

    private val listAdapter = DiffMultiTypeAdapter(SettingItemDiffCallback())

    private val viewModel by viewModels<PersonSettingViewModel>()

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = PersonFragmentSettingBinding.inflate(inflater, container, false)

    override fun setPageMarginTop(statusBarHeight: Int) {
        binding.statusBar.setHeight(statusBarHeight)
    }

    override fun initView() {
        super.initView()
        initRecyclerView()

        binding.btnBack.click {
            requireActivity().onBackPressed()
        }
    }

    override fun initData() {
        super.initData()
        viewModel.settingItems.observe(this) { items ->
            listAdapter.submitList(items)
        }
        viewModel.loadData()
    }

    private fun initRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = listAdapter
        }

        listAdapter.apply {
            register(NormalSettingBinder { item ->
                handleClickItem(item)
            })
            register(DividerSettingBinder())
        }
    }

    private fun handleClickItem(item: SettingItem.NormalSettingItem) {
        when(item.id) {
            SETTING_ID_BACKUP -> startActivity<BackupDatabaseActivity>()
            SETTING_ID_RIVE_TEST -> startActivity<RiveTestActivity>()
        }
    }
}