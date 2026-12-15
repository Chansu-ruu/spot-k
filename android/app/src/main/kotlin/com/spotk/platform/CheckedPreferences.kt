package com.spotk.platform

import android.content.SharedPreferences
import android.annotation.SuppressLint

/** KTX edit(commit=true) returns Unit, hiding disk failures. Keep the checked result. */
@SuppressLint("UseKtx")
internal fun SharedPreferences.commitChecked(change: SharedPreferences.Editor.() -> Unit) {
    check(edit().apply(change).commit()) { "Could not save settings. Check device storage." }
}
