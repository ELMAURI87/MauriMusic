package com.zionhuang.music.utils

fun reportException(throwable: Throwable) {
    // Sin Firebase (mauri.6): solo registro local, nunca rompe la app.
    throwable.printStackTrace()
}
