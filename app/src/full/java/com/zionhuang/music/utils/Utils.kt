package com.zionhuang.music.utils

import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase

fun reportException(throwable: Throwable) {
    // Firebase puede no estar inicializado (google-services.json de relleno y
    // auto-inicio desactivado en el manifiesto): nunca debe tumbar la app.
    runCatching { Firebase.crashlytics.recordException(throwable) }
    throwable.printStackTrace()
}
