package com.zn.check.timer

import com.zn.check.base.fragment.BaseFragment
import com.zn.check.base.service.ITimerService
import com.zn.libcommont.log.Logging

class TimerService: ITimerService {

    override fun getTimerFragment(): BaseFragment {
        Logging.d { "${this@TimerService}" }
        return TimerFragment()
    }
}