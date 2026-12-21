package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.units.custom.CustomUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/l.class */
public class RandomMovementHook extends CustomUnitRenderHook {
    /* JADX INFO: renamed from: a */
    LogicBoolean enabled;
    /* JADX INFO: renamed from: b */
    float speed;
    /* JADX INFO: renamed from: c */
    float maxSpeed;
    /* JADX INFO: renamed from: d */
    int edgeAvoidanceDistance;

    /* JADX INFO: renamed from: a */
    public static void load(CustomUnitConfig customUnitConfig, IniFile iniFile) {
        if (iniFile.isSectionNotEmpty("movement_random")) {
            RandomMovementHook randomMovementHook = new RandomMovementHook();
            randomMovementHook.parse(customUnitConfig, iniFile, "movement_random", "movement_random");
            if (!LogicBoolean.isStaticFalse(randomMovementHook.enabled)) {
                customUnitConfig.addOnCreateListener(randomMovementHook);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void parse(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2) {
        this.enabled = iniFile.getLogicBoolean(customUnitConfig, str, "enabled");
        this.speed = iniFile.getFloatStrictRaw(str, "speed");
        this.maxSpeed = iniFile.getFloat(str, "maxSpeed", Float.valueOf(5.0f)).floatValue();
        this.edgeAvoidanceDistance = iniFile.getInt(str, "awayFromEdge", (Integer) 75).intValue();
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: b */
    public void onUpdateActive(CustomUnit customUnit, float f) {
        if (!this.enabled.read(customUnit)) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        if (customUnit.isSlidingMovement()) {
            if (Utility.abs(customUnit.velocityX) < this.maxSpeed) {
                customUnit.velocityX += Utility.getDeterministicRandomFloatForUnit(customUnit, -this.speed, this.speed, 1);
            }
            if (Utility.abs(customUnit.velocityY) < this.maxSpeed) {
                customUnit.velocityY += Utility.getDeterministicRandomFloatForUnit(customUnit, -this.speed, this.speed, 2);
            }
        } else {
            if (Utility.abs(customUnit.rotation) < this.maxSpeed) {
                customUnit.rotation += Utility.getDeterministicRandomFloatForUnit(customUnit, -this.speed, this.speed, 1);
            }
            customUnit.rotationSpeed += Utility.getDeterministicRandomFloatForUnit(customUnit, -1.0f, 1.0f, 2);
        }
        if (this.edgeAvoidanceDistance > 0) {
            if (customUnit.posY > gameEngine.tileMap.getWorldHeight() - this.edgeAvoidanceDistance) {
                customUnit.velocityY -= Utility.getDeterministicRandomFloatForUnit(customUnit, 0.0f, this.speed * 0.25f, 10);
            }
            if (customUnit.posY < this.edgeAvoidanceDistance) {
                customUnit.velocityY += Utility.getDeterministicRandomFloatForUnit(customUnit, 0.0f, this.speed * 0.25f, 11);
            }
            if (customUnit.posX > gameEngine.tileMap.getWorldWidth() - this.edgeAvoidanceDistance) {
                customUnit.velocityX -= Utility.getDeterministicRandomFloatForUnit(customUnit, 0.0f, this.speed * 0.25f, 12);
            }
            if (customUnit.posX < this.edgeAvoidanceDistance) {
                customUnit.velocityX += Utility.getDeterministicRandomFloatForUnit(customUnit, 0.0f, this.speed * 0.25f, 13);
            }
        }
        customUnit.movementActiveThisFrame = true;
    }
}
