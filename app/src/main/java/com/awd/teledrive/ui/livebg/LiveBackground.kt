package com.awd.teledrive.ui.livebg

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Put ONCE at the app root, around the NavHost.
 * Screens use transparent Scaffold containers so the background shows through.
 */
@Composable
fun LiveBackgroundHost(
    theme: LiveTheme,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val controller = rememberLiveBackgroundController()
    val bg = MaterialTheme.colorScheme.background
    val dark = bg.luminance() < 0.5f
    val drawn = theme != LiveTheme.MINIMAL && !controller.isSuppressed
    val time = rememberClock { drawn && controller.animationActive }

    // Pause while any child list scrolls; resume ~300 ms after the last
    // scroll event, so no screen needs its own list-state wiring.
    val scope = rememberCoroutineScope()
    val scrollConnection = remember(controller, scope) {
        object : NestedScrollConnection {
            private var resumeJob: Job? = null

            private fun onScrollEvent() {
                if (resumeJob == null) controller.activeScrollers++
                resumeJob?.cancel()
                resumeJob = scope.launch {
                    delay(300)
                    controller.activeScrollers--
                    resumeJob = null
                }
            }

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available != Offset.Zero) onScrollEvent()
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (consumed != Offset.Zero) onScrollEvent()
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                onScrollEvent()
                return Velocity.Zero
            }
        }
    }

    Box(modifier.fillMaxSize().background(bg).nestedScroll(scrollConnection)) {
        if (drawn) ThemeCanvas(theme, time, dark, Modifier.fillMaxSize())
        CompositionLocalProvider(LocalLiveBackground provides controller, content = content)
    }
}

/** Single draw node, shared by the real background and the settings previews. */
@Composable
internal fun ThemeCanvas(
    theme: LiveTheme,
    time: FloatState,
    dark: Boolean,
    modifier: Modifier = Modifier,
    opacity: Float = theme.opacity(dark)
) {
    Spacer(
        modifier.drawWithCache {
            val scene: Scene = when (theme) {
                LiveTheme.CLOUDS -> CloudsScene(dark, opacity)
                LiveTheme.AURORA -> AuroraScene(dark, opacity)
                LiveTheme.STARS -> StarsScene(size, density, dark, opacity)
                LiveTheme.WAVES -> WavesScene(size, density, dark, opacity)
                LiveTheme.MINIMAL -> NoScene
            }
            onDrawBehind { with(scene) { draw(time.floatValue) } } // state read = draw-only invalidation
        }
    )
}
