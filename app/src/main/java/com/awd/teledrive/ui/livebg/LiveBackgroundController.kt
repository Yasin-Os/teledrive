package com.awd.teledrive.ui.livebg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner // older versions: androidx.compose.ui.platform.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Stable
class LiveBackgroundController {
    internal var foreground by mutableStateOf(true)      // app visible
    internal var motionAllowed by mutableStateOf(true)   // not Battery Saver / animations not disabled
    internal var scrollPaused by mutableStateOf(false)   // debounced
    internal var activeScrollers by mutableIntStateOf(0)
    internal var suppressors by mutableIntStateOf(0)     // player / PIN screens

    val isSuppressed: Boolean get() = suppressors > 0
    val animationActive: Boolean get() = foreground && motionAllowed && !scrollPaused
}

val LocalLiveBackground = staticCompositionLocalOf { LiveBackgroundController() }

@Composable
fun rememberLiveBackgroundController(): LiveBackgroundController {
    val c = remember { LiveBackgroundController() }
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current

    DisposableEffect(owner, context) {
        val pm = context.getSystemService(PowerManager::class.java)
        fun refresh() {
            c.foreground = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            val scale = Settings.Global.getFloat(
                context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f
            )
            c.motionAllowed = scale > 0f && !pm.isPowerSaveMode
        }
        refresh()

        val observer = LifecycleEventObserver { _, _ -> refresh() }
        owner.lifecycle.addObserver(observer)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) = refresh()
        }
        ContextCompat.registerReceiver(
            context, receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose {
            owner.lifecycle.removeObserver(observer)
            context.unregisterReceiver(receiver)
        }
    }

    // Pause immediately on scroll; resume 250 ms after the last scroll stops.
    LaunchedEffect(c) {
        snapshotFlow { c.activeScrollers > 0 }.collectLatest { scrolling ->
            if (scrolling) c.scrollPaused = true
            else { delay(250); c.scrollPaused = false }
        }
    }
    return c
}

/** Call next to every scrolling list: PauseLiveBackgroundWhileScrolling(listState) */
@Composable
fun PauseLiveBackgroundWhileScrolling(state: ScrollableState) {
    val c = LocalLiveBackground.current
    LaunchedEffect(state, c) {
        var counted = false

        try {
            snapshotFlow { state.isScrollInProgress }.collect { scrolling ->
                if (scrolling != counted) {
                    c.activeScrollers += if (scrolling) 1 else -1
                    counted = scrolling
                }
            }
        } finally {
            if (counted) c.activeScrollers--
        }
    }
}

/** Call at the top of the video/audio player and Safe Folder PIN screens. */
@Composable
fun SuppressLiveBackground() {
    val c = LocalLiveBackground.current
    DisposableEffect(c) {
        c.suppressors++
        onDispose { c.suppressors-- }
    }
}

private const val FRAME_GAP_MS = 22L // wakes roughly every 33 ms, about 30 fps

/**
 * Own animation clock (seconds). Frozen, and the frame loop fully stopped, while
 * isRunning() is false, so resuming never jumps. The value is read only in draw
 * phases, so there are zero recompositions per frame.
 */
@Composable
fun rememberClock(isRunning: () -> Boolean): FloatState {
    val time = remember { mutableFloatStateOf(0f) }
    val check by rememberUpdatedState(isRunning)
    LaunchedEffect(Unit) {
        snapshotFlow { check() }.collectLatest { run ->
            if (run) {
                var last = withFrameNanos { it }
                while (true) {
                    delay(FRAME_GAP_MS)
                    val now = withFrameNanos { it }
                    time.floatValue += ((now - last) / 1_000_000_000f).coerceAtMost(0.1f)
                    last = now
                }
            }
        }
    }
    return time
}
