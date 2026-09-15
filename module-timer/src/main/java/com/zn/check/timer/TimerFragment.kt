package com.zn.check.timer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.timer.add.TimerAddLauncher
import com.zn.check.timer.bean.CountdownItemDiffCallback
import com.zn.check.timer.bean.CountdownItem
import com.zn.check.timer.binder.CountdownLargeBinder
import com.zn.check.timer.binder.CountdownMiddleBinder
import com.zn.check.timer.binder.CountdownNormalBinder
import com.zn.check.timer.databinding.TimerFragmentMainBinding
import com.zn.check.timer.vm.TimerViewModel
import com.zn.check.timer.widget.GridSpacingItemDecoration
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.dp
import com.zn.libcommont.log.Logging

class TimerFragment: BindingFragment<TimerFragmentMainBinding>() {

    private val viewModel by viewModels<TimerViewModel>()

    private val listAdapter = DiffMultiTypeAdapter(CountdownItemDiffCallback())

    private val launcher = registerForActivityResult(TimerAddLauncher.Contract()) { result ->
        result ?: return@registerForActivityResult
        // 处理返回结果
        Logging.i { "registerForActivityResult $result" }
        viewModel.addCountdownInfo(result.info)
    }

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): TimerFragmentMainBinding {
        return TimerFragmentMainBinding.inflate(inflater, container, false)
    }

    override fun initView() {
        super.initView()
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(context, 3).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(
                        position: Int
                    ): Int {
                        return (listAdapter.items[position] as? CountdownItem)?.spanSize ?: 1
                    }
                }
            }
            adapter = listAdapter.apply {
                register(CountdownLargeBinder())
                register(CountdownMiddleBinder())
                register(CountdownNormalBinder())
            }

            addItemDecoration(
                GridSpacingItemDecoration(spacing = 8.dp)
            )
        }

        binding.btnAdd.click {
            startAddTimer()
        }
    }

    override fun initData() {
        super.initData()
        viewModel.countdownList.observe(this) {
            listAdapter.submitList(it)
        }
        viewModel.loadData()
    }

    private fun startAddTimer() {
        launcher.launch(TimerAddLauncher.Args())
    }
}