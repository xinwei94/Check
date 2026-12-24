package com.zn.check.target

import com.zn.check.base.fragment.BaseFragment
import com.zn.check.base.service.ITargetService
import com.zn.check.target.main.TargetFragmentV2
import com.zn.libcommont.log.Logging

class TargetService: ITargetService {

    override fun getTargetFragment(): BaseFragment {
        Logging.d { "${this@TargetService}" }
        return TargetFragmentV2()
    }
}