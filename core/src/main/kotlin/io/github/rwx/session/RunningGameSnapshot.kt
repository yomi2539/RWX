package io.github.rwx.session

data class GameMapPreview(val width: Int, val height: Int, val argbPixels: IntArray)

data class RunningGameSnapshot(
    val mapPath: String?,
    val mapName: String,
    val elapsedSeconds: Int,
    val preview: GameMapPreview? = null,
)
