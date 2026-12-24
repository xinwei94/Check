package com.zn.check.person

import com.zn.check.base.fragment.BaseFragment
import com.zn.check.base.service.IPersonService
import com.zn.libcommont.log.Logging

class PersonService: IPersonService {

    override fun getPersonFragment(): BaseFragment {
        Logging.d { "${this@PersonService}" }
        return PersonFragment()
    }

}