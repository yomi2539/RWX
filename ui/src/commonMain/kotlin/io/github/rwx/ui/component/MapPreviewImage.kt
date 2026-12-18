package io.github.rwx.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import com.corrodinggames.rts.gameFramework.file.FileHelper
import io.github.rwx.LegacyAssetBridge
import io.github.rwx.i18n.I18n
import io.github.rwx.ui.theme.LocalColorScheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap

typealias MapPreviewLoader = suspend (String) -> ImageBitmap?


internal val defaultMapPreviewLoader: MapPreviewLoader = { path ->
    withContext(Dispatchers.IO) {
        readMapPreviewBytes(path)?.decodeToImageBitmap()
    }
}

private fun readMapPreviewBytes(path: String): ByteArray? {
    runCatching { LegacyAssetBridge.openAsset(path)?.use { it.readBytes() } }
        .getOrElse { if (it is CancellationException) throw it; null }
        ?.let { return it }
    if (!isCustomMapPreviewPath(path)) return null
    val resolvedPath = if (path.contains("MOD|")) FileHelper.convertAbstractPath(path) else path
    return runCatching { FileHelper.openFileByPath(resolvedPath)?.use { it.readBytes() } }
        .getOrElse { if (it is CancellationException) throw it; null }
}

private fun isCustomMapPreviewPath(path: String): Boolean {
    if (path.startsWith("/SD/") || path.startsWith("\\SD\\")) return true
    if (path.startsWith("/")) return true
    if (path.contains(".[saflink]")) return true
    if (path.contains("[EXTERNAL-PATH]") || path.contains("[INTERNAL-PATH]")) return true
    if (path.contains("rustedWarfare/maps", ignoreCase = true)) return true
    if (path.contains("rusted_warfare_maps", ignoreCase = true)) return true
    return false
}

@Composable
internal fun MapPreviewImage(
    path: String?,
    revision: Long,
    modifier: Modifier = Modifier,
    loader: MapPreviewLoader = defaultMapPreviewLoader,
    mapPath: String? = null,
) {
    val palette = LocalColorScheme.current.palette
    // A reload may reuse the same path with different bytes. Reset the composition (and cancel
    // its load) for either a new path or a new map-list revision; never reuse an old preview.
    key(path, mapPath, revision, loader) {
        val image by produceState<ImageBitmap?>(null) {
            val direct = if (path == null) null else try {
                loader(path)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
            value = direct ?: if (mapPath == null) null else try {
                generateMapPreview(mapPath, revision)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
        Box(modifier.background(palette.surfaceBase), contentAlignment = Alignment.Center) {
            val bitmap = image
            if (bitmap == null) {
                Text(I18n.common.noPreview(), color = palette.textDisabled, modifier = Modifier.testTag("preview-unavailable"))
            } else {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().testTag("preview-image:${path ?: mapPath ?: ""}"),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}
