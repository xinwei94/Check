package com.zn.libcommont.utils

import androidx.fragment.app.FragmentManager
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.CompositeDateValidator
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker

/**
 * 日期选择器
 */
object DatePickerDialog {

    private const val TAG_DATE_PICKER = "DATE_PICKER"
    private const val TAG_DATE_RANGE_PICKER = "DATE_RANGE_PICKER"

    /**
     * 选择单个日期
     *
     * @param fragmentManager FragmentManager
     * @param title 标题
     * @param defaultDate 默认选中的日期
     * @param minDate 最小可选日期
     * @param maxDate 最大可选日期
     * @param onDateSelected 选择回调
     */
    fun showDatePicker(
        fragmentManager: FragmentManager,
        title: String = "",
        defaultDate: Long? = null,
        minDate: Long? = null,
        maxDate: Long? = null,
        onDateSelected: (Long) -> Unit
    ) {

        val constraints = createCalendarConstraints(
            minDate = minDate,
            maxDate = maxDate
        )

        val builder = MaterialDatePicker.Builder
            .datePicker()
            .setTitleText(title)
            .setCalendarConstraints(constraints)

        builder.setSelection(
            defaultDate ?: MaterialDatePicker.todayInUtcMilliseconds()
        )

        val datePicker = builder.build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            onDateSelected(selection)
        }

        datePicker.show(
            fragmentManager,
            TAG_DATE_PICKER
        )
    }

    /**
     * 选择日期范围
     */
    fun showDateRangePicker(
        fragmentManager: FragmentManager,
        title: String = "",
        startDate: Long? = null,
        endDate: Long? = null,
        minDate: Long? = null,
        maxDate: Long? = null,
        onDateSelected: (start: Long, end: Long) -> Unit
    ) {

        val constraints = createCalendarConstraints(
            minDate = minDate,
            maxDate = maxDate
        )

        val builder = MaterialDatePicker.Builder
            .dateRangePicker()
            .setTitleText(title)
            .setCalendarConstraints(constraints)

        if (startDate != null && endDate != null) {
            builder.setSelection(
                androidx.core.util.Pair(
                    startDate,
                    endDate
                )
            )
        }

        val datePicker = builder.build()

        datePicker.addOnPositiveButtonClickListener { selection ->

            val start = selection.first
            val end = selection.second

            if (start != null && end != null) {
                onDateSelected(start, end)
            }
        }

        datePicker.show(
            fragmentManager,
            TAG_DATE_RANGE_PICKER
        )
    }

    /**
     * 创建日期限制
     */
    private fun createCalendarConstraints(
        minDate: Long?,
        maxDate: Long?
    ): CalendarConstraints {

        val builder = CalendarConstraints.Builder()

        when {
            minDate != null && maxDate != null -> {
                builder.setStart(minDate)
                builder.setEnd(maxDate)
                builder.setValidator(
                    CompositeDateValidator.allOf(
                        listOf(
                            DateValidatorPointForward.from(minDate),
                            DateValidatorPointBackward.before(maxDate)
                        )
                    )
                )
            }

            minDate != null -> {
                builder.setValidator(
                    DateValidatorPointForward.from(minDate)
                )
            }

            maxDate != null -> {
                builder.setValidator(
                    DateValidatorPointBackward.before(maxDate)
                )
            }
        }

        return builder.build()
    }
}