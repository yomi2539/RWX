package com.corrodinggames.rts.game

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.GameEngineFactory
import com.corrodinggames.rts.gameFramework.GameMode
import com.corrodinggames.rts.gameFramework.effects.MapAtmosphereRenderer
import io.github.rwx.session.loadWithLocalBattleRoomRules

internal class AtmosphereGameLogic : GameLogic() {
    private val atmosphere = MapAtmosphereRenderer()

    override fun loadLevel(startGame: Boolean, fromSave: Boolean, mode: GameMode) {
        loadWithLocalBattleRoomRules(startGame, fromSave, mode) { start, gameMode ->
            super.loadLevel(start, fromSave, gameMode)
        }
        if (hasLoadedLevel && !isHeadlessMode) atmosphere.setMap(tileMap)
    }

    override fun resetGame(fromSave: Boolean) {
        atmosphere.reset()
        super.resetGame(fromSave)
    }

    override fun update(deltaSpeed: Float) {
        super.update(deltaSpeed)
        atmosphere.update(this, lastDelta)
    }

    override fun drawGame(deltaSpeed: Float) {
        super.drawGame(deltaSpeed)
        atmosphere.draw(this)
    }

    object Factory : GameEngineFactory() {
        override fun createGameEngine(): GameEngine = AtmosphereGameLogic()
    }
}
