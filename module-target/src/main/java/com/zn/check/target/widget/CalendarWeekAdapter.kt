package com.zn.check.target.widget

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.zn.check.target.R
import com.zn.check.target.databinding.TargetItemCalendarDayBinding
import com.zn.check.target.main.bean.CalendarItem
import com.zn.check.target.utils.bindDataFromAdd
import com.zn.libcommont.ext.click
import com.zn.libcommont.log.Logging
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class CalendarWeekAdapter(
    private val dayItem: (LocalDate) -> CalendarItem.DayItem,
    private val onSelected: (LocalDate) -> Unit
) : RecyclerView.Adapter<CalendarWeekAdapter.WeekHolder>() {

    private val today = LocalDate.now()
    private val baseWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) //获取当前日期所在星期的周一日期（如果今天就是周一，则返回今天）
    val initialPage = 0

    override fun getItemCount() = Int.MAX_VALUE

    //在baseWeek的基础上增加n周，返回一个新的LocalDate，原来的baseWeek不变 (如：(2026/12/13 周日) + 1周 = (2026/12/20 周日) )
    fun weekStart(position: Int) = baseWeek.plusWeeks((position - initialPage).toLong())

    fun pageFor(date: LocalDate): Int {
        //计算date所在的星期，是从baseWeek开始的第几周（从0开始计数）
        val offsetWeek = ((date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay() - baseWeek.toEpochDay()) / 7).toInt()
        return initialPage + offsetWeek
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeekHolder {
        val row = LayoutInflater.from(parent.context).inflate(
            R.layout.target_item_week_page,
            parent,
            false
        ) as LinearLayout
        return WeekHolder(row)
    }

    override fun onBindViewHolder(holder: WeekHolder, position: Int) =
        holder.bind(weekStart(position), dayItem, onSelected)

    inner class WeekHolder(
        private val row: LinearLayout
    ) : RecyclerView.ViewHolder(row) {

        fun bind(start: LocalDate, createDayItem: (LocalDate) -> CalendarItem.DayItem, onSelected: (LocalDate) -> Unit) {
            row.removeAllViews()
            (0..6).forEach { offset ->
                val date = start.plusDays(offset.toLong())
                row.addView(
                    dateCell(row, date, createDayItem, onSelected),
                    LinearLayout.LayoutParams(0, -1, 1f)
                )
            }
        }

        private fun dateCell(
            parent: ViewGroup,
            date: LocalDate,
            dayItem: (LocalDate) -> CalendarItem.DayItem,
            onSelected: (LocalDate) -> Unit
        ): View {
            val binding = TargetItemCalendarDayBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            binding.bindDataFromAdd(dayItem(date))
            binding.root.click {
                Logging.d { "onSelected" }
                onSelected(date)
            }
            return binding.root
        }
    }
}