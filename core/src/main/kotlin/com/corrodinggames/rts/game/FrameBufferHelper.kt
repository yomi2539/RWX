package com.corrodinggames.rts.game

import com.corrodinggames.rts.gameFramework.AssetType
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.graphics.*
import io.github.rwx.geometry.Rect
import io.github.rwx.render.canvas.DisplacementEffect
import io.github.rwx.render.canvas.Paint

class FrameBufferHelper() {
    private var graphicsBackend: GraphicsEngine? = null

    @JvmField
    var a: Texture? = null

    @JvmField
    var b: GraphicsEngine? = null

    @JvmField
    val c: GamePaint = GamePaint()

    @JvmField
    var d: DisplacementEffect? = null

    @JvmField
    var shaderProgram: ShaderProgram? = null

    @JvmField
    val e: Paint = Paint()

    @JvmField
    val f: Rect = Rect(-101, 0, -1, 100)

    @JvmField
    var g: Boolean = false

    constructor(shaderPath: String) : this() {
        shaderProgram = ShaderProgram(shaderPath)
        c.a(shaderProgram)
        if (shaderProgram?.programStatus != 0) {
            g = true
        }
    }

    fun a(): Boolean = g || (shaderProgram?.programStatus ?: 0) != 0

    fun a(graphicsEngine: GraphicsEngine) {
        a(graphicsEngine, graphicsEngine.m(), graphicsEngine.n(), 10)
    }

    fun a(graphicsEngine: GraphicsEngine, width: Int, height: Int, padding: Int) {
        if (g) {
            return
        }
        if (graphicsBackend !== graphicsEngine) {
            releaseTarget()
            graphicsBackend = graphicsEngine
        }
        if (a != null && (width > a!!.width() || height > a!!.height())) {
            releaseTarget()
        }
        if (a == null) {
            try {
                a = graphicsEngine.a(width + padding, height + padding, true)
                b = graphicsEngine.b(a, RenderTargetMode.DEFAULT)
            } catch (e: OutOfMemoryError) {
                g = true
                GameEngine.reportOOM(AssetType.gameImageCreate, e)
                return
            }
        }
        b!!.a(width, height)
    }

    private fun releaseTarget() {
        b?.q()
        b = null
        a?.releaseTexture()
        a = null
    }

    fun b() {
        val gameEngine = GameEngine.getInstance()
        val shader = shaderProgram
        val displacement = d
        if (shader != null && displacement?.screenBase != null) {
            shader.setUniformTexture("screenBase", displacement.screenBase)
            shader.setUniformTextureSize("screenBaseSize", displacement.screenBase)
            shader.setUniformFloat2("u_resolution", gameEngine.screenWidth, gameEngine.screenHeight)
            shader.setUniformFloat("u_offsetBy", displacement.offsetBy)
            shader.setUniformFloat("u_uiScaling", 1f)
        }
        gameEngine.renderGraphicsEngine.b(f, e)
        gameEngine.renderGraphicsEngine.b(a, 0f, 0f, c)
    }

    companion object {
        @JvmStatic
        fun postBase(): FrameBufferHelper = FrameBufferHelper("assets/shaders/post_base.frag")

        @JvmStatic
        fun postDisplacement(): FrameBufferHelper =
            FrameBufferHelper("assets/shaders/post_displacement.frag").apply {
                d = DisplacementEffect()
                c.a(d)
            }
    }
}
