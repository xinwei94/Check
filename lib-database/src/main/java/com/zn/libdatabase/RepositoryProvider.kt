package com.zn.libdatabase

import com.zn.libdatabase.repository.CountdownInfoRepository
import com.zn.libdatabase.repository.PlanDayRepository
import com.zn.libdatabase.repository.PlanInfoRepository
import com.zn.libdatabase.repository.TargetInfoRepository
import com.zn.libdatabase.repository.TargetTaskRepository
import com.zn.libdatabase.repository.TargetTypeRepository
import com.zn.libdatabase.repository.TestRepository

/**
 * 给业务模块暴露 Repository
 *
 * 如果多个业务模块都要用
 */
object RepositoryProvider {

    val testRepository by lazy {
        TestRepository()
    }

    val targetTypeRepository by lazy {
        TargetTypeRepository()
    }

    val targetInfoRepository by lazy {
        TargetInfoRepository()
    }

    val planInfoRepository by lazy {
        PlanInfoRepository()
    }

    val planDayRepository by lazy {
        PlanDayRepository()
    }

    val targetTaskRepository by lazy {
        TargetTaskRepository()
    }

    val countdownInfoRepository by lazy {
        CountdownInfoRepository()
    }
}