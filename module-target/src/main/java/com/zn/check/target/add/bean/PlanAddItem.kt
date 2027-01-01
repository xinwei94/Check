package com.zn.check.target.add.bean

import java.util.Objects

sealed class PlanAddItem {

    /**
     * 时间戳
     */
    open val startTime: Long = 0L

    /**
     * 是否显示时间
     */
    open val isShowTime: Boolean = false

    /**
     * 是否可拖动
     */
    open val isDraggable: Boolean = false

    /**
     * 是否在正在拖动中
     */
    open val isDragging: Boolean = false

    /**
     * 添加新计划
     */
    data class AddNewItem(
        override val startTime: Long,
        override val isDragging: Boolean = false
    ) : PlanAddItem() {

        override val isShowTime = true

        override val isDraggable = true

        val diffHash: Int by lazy {
            Objects.hash(
                isDraggable,
                isDragging
            )
        }
    }

    /**
     * 计划占位条目，不可拖动
     */
    data class PlaceholderItem(
        override val startTime: Long,
        override val isShowTime: Boolean
    ) : PlanAddItem() {

        override val isDraggable = false

        val diffHash: Int by lazy {
            Objects.hash(
                startTime,
                isShowTime
            )
        }
    }

    /**
     * 推荐的未完成计划条目
     */
    data class RecommendPlanItem(
        val data: TargetTaskData,
        override val startTime: Long,
        override val isShowTime: Boolean = false,
        val completedCount: Int,    // 今天之前已经完成的次数
        val requiredCount: Int,     // 本周目标完成次数
        val futurePlannedCount: Int // 今天及以后已经规划的次数
    ) : PlanAddItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                data.diffHash,
                startTime,
                isShowTime,
                completedCount,
                requiredCount,
                futurePlannedCount
            )
        }
    }

    /**
     * 已添加的计划条目
     */
    data class NormalPlanItem(
        val data: TargetTaskData,
        override val startTime: Long,
        override val isShowTime: Boolean = false,
        override val isDragging: Boolean = false,
        val isRemove: Boolean = false,
        val duration: Long = 0, //耗时(ms)
        val desc: String?,
        val subtasks: List<SubtaskData>?,
    ) : PlanAddItem() {

        override val isDraggable = true

        val diffHash: Int by lazy {
            Objects.hash(
                data.diffHash,
                startTime,
                isShowTime,
                isDraggable,
                isDragging,
                isRemove,
                duration,
                desc,
                subtasks
            )
        }

        // 对比实际内容是否有变化
        val diffContentHash: Int by lazy {
            Objects.hash(
                data.diffHash,
                startTime,
                duration,
                desc,
                subtasks,
            )
        }
    }

    /**
     * 目标（计划来源），大样式
     */
    data class TargetLargeItem(
        val data: TargetTaskData,

        override val isDragging: Boolean = false,
        val isInPlanArea: Boolean = false,
        val planTime: Long = 0L
    ) : PlanAddItem() {

        override val isDraggable = true

        val diffHash: Int by lazy {
            Objects.hash(
                data.diffHash,
                isDragging,
                isInPlanArea,
                planTime
            )
        }
    }

    /**
     * 目标（计划来源），小样式
     */
    data class TargetSmallItem(
        val data: TargetTaskData,

        override val isDragging: Boolean = false,
        val isInPlanArea: Boolean = false,
        val planTime: Long = 0L
    ) : PlanAddItem() {

        override val isDraggable = true

        val diffHash: Int by lazy {
            Objects.hash(
                data.diffHash,
                isDragging,
                isInPlanArea,
                planTime
            )
        }
    }

    /**
     * 目标（计划来源），创建新目标
     */
    data object TargetCreateItem: PlanAddItem()
}
