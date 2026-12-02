package com.zn.check.timer.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.timer.R
import com.zn.check.timer.bean.CountdownInfo
import com.zn.check.timer.bean.CountdownItem
import com.zn.check.timer.bean.CountdownStyle
import com.zn.check.timer.bean.toCountdownInfo
import com.zn.check.timer.bean.toCountdownItem
import com.zn.libcommont.ext.string
import com.zn.libdatabase.RepositoryProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TimerViewModel : BaseViewModel() {

    private var timerJob: Job? = null

    private val countdownRepository =
        RepositoryProvider.countdownInfoRepository

    val countdownList = MutableLiveData<List<CountdownItem>>()

    fun loadData() {
        viewModelScope.launch {
            val list = countdownRepository.queryAll().map {
                it.toCountdownInfo()
            }.map {
                it.toCountdownItem()
            }

            countdownList.postValue(list)
        }
        //startTimer()
    }

    fun addCountdownInfo(info: CountdownInfo) {
        val itemList = countdownList.value?.toMutableList() ?: mutableListOf()
        itemList.add(info.toCountdownItem())
        countdownList.postValue(itemList)
    }

    fun updateCountdownInfo(info: CountdownInfo) {
        val result = countdownList.value?.map { item ->
            if (item.info.id == info.id) {
                when (info.style) {
                    CountdownStyle.NORMAL -> CountdownItem.Normal(info = info)
                    CountdownStyle.MIDDLE -> CountdownItem.Middle(info = info)
                    CountdownStyle.LARGE -> CountdownItem.Large(info = info)
                    else -> CountdownItem.Normal(info = info)
                }
            } else {
                item
            }
        } ?: return
        countdownList.postValue(result)
    }

    fun deleteCountdownInfo(info: CountdownInfo?) {
        val result = countdownList.value?.filterNot {
            it.info.id == info?.id
        } ?: return
        countdownList.postValue(result)
    }

//    fun startTimer() {
//        if (timerJob?.isActive == true) return
//
//        timerJob = viewModelScope.launch {
//            while (isActive) {
//                doTask()
//                delay(200)
//            }
//        }
//    }
//
//
//    fun stopTimer() {
//        timerJob?.cancel()
//    }


//    private fun doTask() {
//        // 每秒执行的任务
//        val result = countdownList.value?.map { item ->
//            if (item is CountdownItem.Middle) {
//                item.copy(info = item.info.copy(progress = (item.info.progress - 1).coerceIn(0, 100)))
//            } else {
//                item
//            }
//        } ?: return
//        countdownList.postValue(result)
//    }

//    private fun getTestData(): List<CountdownItem> {
//        return buildList {
//            add(CountdownItem.Large(CountdownInfo(1L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Normal(CountdownInfo(2L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Normal(CountdownInfo(3L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Normal(CountdownInfo(4L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Normal(CountdownInfo(5L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Middle(CountdownInfo(6L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Normal(CountdownInfo(7L, R.string.timer_countdown_text.string("10", "test testtesttesttesttesttesttesttesttesttesttest"))))
//            add(CountdownItem.Normal(CountdownInfo(8L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Normal(CountdownInfo(9L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Normal(CountdownInfo(10L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Large(CountdownInfo(11L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Middle(CountdownInfo(12L, R.string.timer_countdown_text.string("10", "test"))))
//            add(CountdownItem.Normal(CountdownInfo(13L, R.string.timer_countdown_text.string("10", "test testtesttesttesttesttesttesttesttesttesttest"))))
//            add(CountdownItem.Normal(CountdownInfo(14L, R.string.timer_countdown_text.string("10", "test"))))
//
//        }
//    }
}