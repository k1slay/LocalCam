package com.k2.localstream.utils

import android.content.Context
import android.util.Log

fun Context.info(message: String, notify: Boolean = false) {
    Log.i("LocalStreamer", message)
    if (notify) {
        toast(message)
    }
}