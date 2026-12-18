package io.github.rwx

import java.awt.Cursor
import java.awt.Point
import java.awt.Toolkit
import javax.imageio.ImageIO

internal fun createDesktopPointerCursor(storage: PlatformStorage): Cursor = runCatching {
    val bytes = storage.readAssetBytes("drawable/pointer.png") ?: error("Game pointer image is missing")
    val image = bytes.inputStream().use(ImageIO::read) ?: error("Game pointer image could not be decoded")
    Toolkit.getDefaultToolkit().createCustomCursor(image, Point(), "game-pointer")
}.onFailure { error ->
    logger.warn(error) { "Unable to apply the game pointer image" }
}.getOrElse { Cursor.getDefaultCursor() }
