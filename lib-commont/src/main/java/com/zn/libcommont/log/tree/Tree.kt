package com.zn.libcommont.log.tree

abstract class Tree {

    abstract fun log(
        priority: Int,
        tag: String,
        message: String,
        throwable: Throwable?
    )
}