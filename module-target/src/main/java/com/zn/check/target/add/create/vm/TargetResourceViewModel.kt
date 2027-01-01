package com.zn.check.target.add.create.vm

import androidx.lifecycle.MutableLiveData
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.add.create.bean.TargetResourceItem
import com.zn.libcommont.log.Logging
import kotlin.random.Random

class TargetResourceViewModel : BaseViewModel() {

//    val colorList by lazy {
//        MutableLiveData(createColorResList())
//    }

    val colorList = MutableLiveData(
        TargetResourceFactory.createColorResList()
    )

    val colorSelect = MutableLiveData<TargetResourceItem.ColorResItem>()

    val iconList = MutableLiveData(
        TargetResourceFactory.createIconResList()
    )

    val iconSelect = MutableLiveData<TargetResourceItem.IconResItem>()

    fun loadData() {
        Logging.i { "loadData" }
        val colors = colorList.value
        val colorSelectId = Random.nextInt(1, 11) * 10 + Random.nextInt(1, 7) //排除过淡的颜色
        val colorSelect = colors?.findLast { it.id == colorSelectId } ?: colors?.firstOrNull()
        colorSelect?.let {
            setSelectColor(it)
        }

        val icons = iconList.value
        val iconSelect = icons?.getOrNull(Random.nextInt(0, icons.size)) ?: icons?.firstOrNull()
        iconSelect?.let {
            setSelectIcon(it)
        }
    }

    fun setSelected(colorSelectId: Int, iconSelectId: Int) {
        val colors = colorList.value
        val colorSelect = colors?.findLast { it.id == colorSelectId } ?: colors?.firstOrNull()
        colorSelect?.let {
            setSelectColor(it)
        }

        val icons = iconList.value
        val iconSelect = icons?.findLast { it.id == iconSelectId } ?: icons?.firstOrNull()
        iconSelect?.let {
            setSelectIcon(it)
        }
    }

    fun loadIcon() {
        Logging.i { "loadIcon" }
        iconList.postValue(iconList.value)
    }

    fun loadColor() {
        Logging.i { "loadColor" }
        colorList.postValue(colorList.value)
    }

    fun setSelectColor(selected: TargetResourceItem.ColorResItem) {
        colorSelect.postValue(selected)
        colorList.value = colorList.value.orEmpty().map { item ->
            when {
                item.id == selected.id && !item.isSelect -> item.copy(isSelect = true)
                item.id != selected.id && item.isSelect -> item.copy(isSelect = false)
                else -> item
            }
        }
    }

    fun setSelectIcon(selected: TargetResourceItem.IconResItem) {
        iconSelect.postValue(selected)
        iconList.value = iconList.value.orEmpty().map { item ->
            when {
                item.id == selected.id && !item.isSelect -> item.copy(isSelect = true)
                item.id != selected.id && item.isSelect -> item.copy(isSelect = false)
                else -> item
            }
        }
    }

}




