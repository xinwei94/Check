package com.zn.check.target.edit

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.zn.check.base.dialog.registerConfirmResult
import com.zn.check.base.dialog.show
import com.zn.check.base.dialog.showConfirmDialog
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.target.R
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.list.base.TargetInfoDiffCallback
import com.zn.check.target.databinding.TargetFragmentEditBinding
import com.zn.check.target.edit.binder.TargetEditBinder
import com.zn.check.target.edit.dialog.TargetAddDialog
import com.zn.check.target.edit.dialog.TargetEditDialog
import com.zn.check.target.edit.vm.TargetAddViewModel
import com.zn.check.target.edit.vm.TargetEditViewModel
import com.zn.check.target.edit.vm.TargetUpdateViewModel
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.string
import com.zn.libcommont.log.Logging

class TargetEditFragment : BindingFragment<TargetFragmentEditBinding>() {

    companion object {
        const val REQUEST_KEY_DELETE = "delete_target"
        const val KEY_TARGET_ID = "target_id"
    }

    private val listAdapter = DiffMultiTypeAdapter(TargetInfoDiffCallback())

    private val viewModel by viewModels<TargetEditViewModel>()

    private val addViewModel by activityViewModels<TargetAddViewModel>()

    private val updateViewModel by activityViewModels<TargetUpdateViewModel>()

    private val args: TargetEditLauncher.Args?
        get() = (requireActivity() as? TargetEditActivity)?.args

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): TargetFragmentEditBinding {
        return TargetFragmentEditBinding.inflate(inflater, container, false)
    }

    override fun initView() {
        super.initView()
        binding.tvTitle.text = resources.getString(R.string.target_edit_title)
        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressed()
        }

        binding.etInput.addTextChangedListener(
            afterTextChanged = {
                val text = it.toString()
                binding.btnAdd.isVisible = (text.isNotBlank())
                if (text.isBlank()) {
                    viewModel.refreshTargetList()
                } else {
                    viewModel.searchByName(text)
                }
            }
        )
        binding.btnAdd.click {
            val text = binding.etInput.text.toString()
            if (text.isBlank()) {
                return@click
            }
            addViewModel.setTargetName(text)
            TargetAddDialog().show(childFragmentManager)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = listAdapter.apply {
                register(TargetEditBinder(
                    onClickEdit = {
                        TargetEditDialog.newInstance(it).show(childFragmentManager)
                    },
                    onClickDelete = {
                        showDeleteConfirmDialog(it)
                    }
                ))
            }
        }

        registerConfirmResult(REQUEST_KEY_DELETE) {
            val id = it.getLong(KEY_TARGET_ID, -1L)
            viewModel.deleteTarget(id)
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            finishResult()
        }
    }

    override fun initData() {
        super.initData()
        viewModel.itemList.observe(this) {
            listAdapter.submitList(it)
        }
        viewModel.refreshTargetList()

        addViewModel.addResult.observe(this) {
            if (it) {
                binding.etInput.setText("")
                viewModel.refreshTargetList()
            }
        }

        updateViewModel.updateResult.observe(this) { (isSuccess, info) ->
            if (isSuccess && info != null) {
                viewModel.updateTarget(info)
            }
        }
    }

    private fun showDeleteConfirmDialog(info: TargetInfo) {
        showConfirmDialog(
            title = R.string.target_dialog_delete_title.string(),
            message = R.string.target_dialog_delete_msg.string(info.name),
            requestKey = REQUEST_KEY_DELETE,
            data = bundleOf(
                KEY_TARGET_ID to info.id
            ))
    }

    private fun finishResult() {
        Logging.i { "finishResult" }
        val addCache = addViewModel.addTargetCache
        val list = viewModel.itemList.value?.filter {
            addCache[it.name] != null
        }?.map {
            it.copy()
        } ?: listOf()
        (requireActivity() as? TargetEditActivity)?.finishResult(TargetEditLauncher.Result(list))
    }
}