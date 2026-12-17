package com.awd.teledrive.ui.livebg

import androidx.annotation.StringRes
import com.awd.teledrive.R

enum class LiveTheme(val id: String, @StringRes val labelRes: Int) {
    CLOUDS("clouds", R.string.theme_clouds),
    AURORA("aurora", R.string.theme_aurora),
    STARS("starry_night", R.string.theme_starry_night),
    WAVES("waves", R.string.theme_waves),
    MINIMAL("minimal", R.string.theme_minimal);

    companion object {
        fun fromId(id: String?) = values().firstOrNull { it.id == id } ?: CLOUDS
    }
}

/** Per-theme peak opacity (see design notes). */
internal fun LiveTheme.opacity(dark: Boolean): Float {
    val base = when (this) {
        LiveTheme.CLOUDS -> 0.14f
        LiveTheme.AURORA -> 0.16f
        LiveTheme.STARS -> 0.20f
        LiveTheme.WAVES -> 0.13f
        LiveTheme.MINIMAL -> 0f
    }
    return if (dark) base else base * 0.75f
}
