package com.zn.check.timer.edit.vm

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.timer.bean.CountdownInfo
import com.zn.check.timer.bean.toCountdownInfoEntity
import com.zn.check.timer.edit.TimerEditLauncher
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import kotlinx.coroutines.launch

class TimerEditViewModel : BaseViewModel() {

    val countdownInfo = MutableLiveData<CountdownInfo>()

    val selectStyle = MediatorLiveData<Int?>()

    val saveEnabled = MediatorLiveData<Boolean>()

    val editResult = MutableLiveData<TimerEditLauncher.Result>()

    private var initialInfo: CountdownInfo? = null

    private val repository =
        RepositoryProvider.countdownInfoRepository

    init {
        selectStyle.addSource(countdownInfo) {
            selectStyle.value = it.style
        }

        saveEnabled.addSource(countdownInfo) {
            saveEnabled.value = ((it.text != initialInfo?.text && it.text.isNotBlank())
                    || it.deadline != initialInfo?.deadline
                    || it.style != initialInfo?.style)

        }
    }

    fun setCountdownInfo(info: CountdownInfo) {
        Logging.i { "setCountdownInfo" }
        initialInfo = info
        countdownInfo.postValue(info)
    }

    fun setCountdownText(text: String?) {
        Logging.i { "setCountdownText $text" }
        if (text == countdownInfo.value?.text) {
            return
        }
        val info = countdownInfo.value?.copy(text = text ?: "") ?: return
        countdownInfo.postValue(info)
    }

    fun setDeadline(time: Long) {
        Logging.i { "setDeadline $time" }
        if (time == countdownInfo.value?.deadline) {
            return
        }
        val info = countdownInfo.value?.copy(deadline = time) ?: return
        countdownInfo.postValue(info)
    }

    fun setSelectStyle(style: Int) {
        Logging.i { "setSelectStyle $style" }
        if (style == countdownInfo.value?.style) {
            return
        }
        val info = countdownInfo.value?.copy(style = style) ?: return
        countdownInfo.postValue(info)
    }

    fun saveInfo() {
        viewModelScope.launch {
            Logging.i { "saveInfo" }
            val info = countdownInfo.value ?: return@launch
            repository.update(info.toCountdownInfoEntity())
            editResult.postValue(TimerEditLauncher.Result(isEdit = true, info = info))
        }
    }

    fun deleteInfo() {
        viewModelScope.launch {
            Logging.i { "deleteInfo" }
            val info = countdownInfo.value ?: return@launch
            repository.delete(info.toCountdownInfoEntity())
            editResult.postValue(TimerEditLauncher.Result(isDelete = true, info = info))
        }
    }
}