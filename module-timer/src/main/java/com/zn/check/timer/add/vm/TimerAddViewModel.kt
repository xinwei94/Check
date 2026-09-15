package com.zn.check.timer.add.vm

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.timer.bean.CountdownInfo
import com.zn.check.timer.bean.toCountdownInfo
import com.zn.check.timer.bean.toCountdownInfoEntity
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import kotlinx.coroutines.launch

class TimerAddViewModel : BaseViewModel() {

    companion object {
        const val RESULT_SUCCESS = 0
        const val RESULT_ERROR_EXISTS = 1
        const val RESULT_ERROR_OTHER = 2
    }

    val countdownInfo = MutableLiveData<CountdownInfo?>()

    val selectStyle = MutableLiveData<Int?>()

    val deadline = MutableLiveData<Long>()

    val saveEnabled = MediatorLiveData<Boolean>()

    val saveResult = MutableLiveData<Pair<Int, CountdownInfo?>>()

    private val repository =
        RepositoryProvider.countdownInfoRepository

    init {
        saveEnabled.addSource(countdownInfo) {
            val isSelectStyle = (selectStyle.value != null)
            saveEnabled.value = isSelectStyle && it?.text.isNullOrBlank().not()

        }
        saveEnabled.addSource(selectStyle) {
            val isInfoNull = countdownInfo.value?.text.isNullOrBlank()
            saveEnabled.value = (it != null) && isInfoNull.not()
        }
    }

    fun setCountdownText(text: String?) {
        val info =
            if (text.isNullOrBlank()) null
            else CountdownInfo(text = text, createTime = 0L, deadline = 0L)
        countdownInfo.postValue(info)
    }

    fun setSelectStyle(style: Int) {
        selectStyle.postValue(style)
    }

    fun setDeadline(time: Long) {
        deadline.postValue(time)
    }

    fun saveCountdownInfo() {
        viewModelScope.launch {
            val text = countdownInfo.value?.text ?: ""
            if (repository.exists(text) > 0) {
                saveResult.postValue(RESULT_ERROR_EXISTS to null)
                return@launch
            }

            val style = selectStyle.value
            val deadline = deadline.value
            if (style == null || deadline == null) {
                saveResult.postValue(RESULT_ERROR_OTHER to null)
                return@launch
            }

            val info = CountdownInfo(
                text = text,
                createTime = System.currentTimeMillis(),
                deadline = deadline,
                style = style
            )

            val result = repository.insert(info.toCountdownInfoEntity())
            Logging.i { "result:$result" }
            val newInfo = repository.queryByText(text).getOrNull(0)?.toCountdownInfo()
            Logging.i { "newInfo:$newInfo" }

            saveResult.postValue(RESULT_SUCCESS to newInfo)
        }
    }
}