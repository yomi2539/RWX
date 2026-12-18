package io.github.rwx

import io.github.rwx.geometry.Viewport

internal fun desktopGameScale(width: Int, height: Int, uiScale: Float): Float {
    val automatic = when {
        width > 3360 || height > 1890 -> 2f
        width > 2688 || height > 1512 -> 1.5f
        else -> 1f
    }
    val custom = uiScale.takeIf { it.isFinite() && it > 0f } ?: 1f
    return automatic * custom
}

internal fun scaledGameViewport(width: Int, height: Int, scale: Float): Viewport = Viewport(
    (width / scale).toInt().coerceAtLeast(1),
    (height / scale).toInt().coerceAtLeast(1),
)
