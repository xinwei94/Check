package com.zn.check.person.setting.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.person.R
import com.zn.check.person.setting.bean.SettingItem
import com.zn.libcommont.ext.string
import kotlinx.coroutines.launch

class PersonSettingViewModel : BaseViewModel() {

    companion object {

        const val SETTING_ID_BACKUP = 1
        const val SETTING_ID_RIVE_TEST = 2
    }

    val settingItems = MutableLiveData<List<SettingItem>>()

    fun loadData() = viewModelScope.launch {
        val list = listOf(
            SettingItem.DividerItem(),

            SettingItem.NormalSettingItem(
                id = SETTING_ID_BACKUP,
                name = R.string.person_setting_backup.string(),
                iconResId = com.zn.check.base.R.drawable.base_svg_ui_database_upload),
            SettingItem.NormalSettingItem(
                id = SETTING_ID_RIVE_TEST,
                name = R.string.person_setting_rive_test.string(),
                iconResId = com.zn.check.base.R.drawable.base_svg_ui_science,
                isLast = true),
        )

        settingItems.postValue(list)
    }
}