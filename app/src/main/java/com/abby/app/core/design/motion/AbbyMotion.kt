package com.abby.app.core.design.motion

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Motion tokens. When [reduced] is true (system "Remove animations" is on),
 * entrances become plain fades or appear instantly and ambient loops stop.
 */
@Immutable
data class AbbyMotion(
    val reduced: Boolean = false,
    val short: Int = 200,
    val medium: Int = 350,
    val long: Int = 600,
    /** Screen-to-screen crossfades and big reveals. */
    val scene: Int = 1100,
) {
    val standard = FastOutSlowInEasing
    val emphasized = EaseOutCubic
}

/** Reads — and keeps watching — the system animator duration scale. */
@Composable
internal fun rememberSystemReducedMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    fun read() = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    var reduced by remember { mutableStateOf(read()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { reduced = read() }
        }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer,
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return reduced
}

/**
 * An ambient (decorative, looping) value that freezes at [restValue] under
 * reduced motion.
 */
@Composable
fun InfiniteTransition.ambientFloat(
    from: Float,
    to: Float,
    spec: InfiniteRepeatableSpec<Float>,
    reduced: Boolean,
    restValue: Float = from,
    label: String,
): State<Float> {
    val live = animateFloat(from, to, spec, label)
    val still = remember(restValue) { mutableFloatStateOf(restValue) }
    return if (reduced) still else live
}
