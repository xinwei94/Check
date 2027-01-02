package com.zn.check.person.rivetest

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.person.databinding.PersonFragmentRiveTestBinding
import com.zn.libpet.controller.PetController
import com.zn.libpet.view.PetView

class RiveTestFragment : BindingFragment<PersonFragmentRiveTestBinding>() {

    private lateinit var petView: PetView

    private lateinit var petController: PetController

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = PersonFragmentRiveTestBinding.inflate(inflater, container, false)

    override fun initView() {
        super.initView()

        initPet()
        initListener()
    }

    private fun initPet() {
        petView = PetView(requireContext())
        binding.riveContainer.addView(
            petView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        petController = PetController(petView)
    }

    private fun initListener() {
        binding.btnPause.setOnClickListener {
            petController.pause()
        }
        binding.btnReplay.setOnClickListener {
            petController.replay()
        }
    }

    override fun onStart() {
        super.onStart()
        if (::petController.isInitialized) {
            petController.play()
        }
    }

    override fun onStop() {
        if (::petController.isInitialized) {
            petController.pause()
        }
        super.onStop()
    }

    override fun onDestroy() {
        if (::petController.isInitialized) {
            petController.stop()
        }
        super.onDestroy()
    }
}