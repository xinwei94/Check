package com.zn.check.target.edit.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.bean.TargetTypeIds
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import com.zn.libdatabase.entity.TargetInfoEntity
import com.zn.libdatabase.entity.TestEntity
import kotlinx.coroutines.launch

class TargetAddViewModel : BaseViewModel() {

    private val repository =
        RepositoryProvider.targetInfoRepository

    val targetName = MutableLiveData<String>()

    val targetType = MutableLiveData<Long>()

    val addResult = MutableLiveData<Boolean>()

    val addTargetCache = mutableMapOf<String, Long>()

    fun setTargetName(text: String?) {
        targetName.postValue(text ?: "")
    }

    fun setTargetType(typeId: Long?) {
        Logging.i { "typeId: $typeId" }
        targetType.postValue(typeId ?: TargetTypeIds.TODO)
    }

    fun addTargetInfo() {
        val name = targetName.value
        val type = targetType.value
        Logging.i { "name: $name, type: $type" }
        if (name.isNullOrBlank() || (type ?: -1) <= 0) {
            Logging.i { "name or type is null" }
            return
        }

        viewModelScope.launch {
            if (repository.exists(name) > 0) {
                addResult.postValue(false)
                return@launch
            }

            val result = repository.insert(
                TargetInfoEntity(
                    id = 0,
                    name = name,
                    desc = "",
                    updateTime = System.currentTimeMillis(),
                    typeId = type ?: TargetTypeIds.TODO
                )
            )
            Logging.i { "result:$result" }
            addResult.postValue(true)
            addTargetCache[name] = type ?: TargetTypeIds.TODO
        }
    }
}