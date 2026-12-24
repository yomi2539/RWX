package io.github.rwx.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.rwx.session.GameMapPreview

@Composable
internal fun GameMapPreviewImage(preview: GameMapPreview, description: String, modifier: Modifier = Modifier) {
    val bitmap = remember(preview) {
        ImageBitmap(preview.width, preview.height).also { image ->
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image),
                Size(preview.width.toFloat(), preview.height.toFloat())) {
                for (y in 0 until preview.height) {
                    for (x in 0 until preview.width) {
                        drawRect(Color(preview.argbPixels[y * preview.width + x]), Offset(x.toFloat(), y.toFloat()), Size(1f, 1f))
                    }
                }
            }
        }
    }
    Image(bitmap, description, modifier.fillMaxSize().testTag("current-game-preview"), contentScale = ContentScale.Fit)
}
