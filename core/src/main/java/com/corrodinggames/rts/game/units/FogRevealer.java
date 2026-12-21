package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.u */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/u.class */
public class FogRevealer extends DummyUnit {

    /* JADX INFO: renamed from: a */
    public int sightRange;

    /* JADX INFO: renamed from: b */
    public float lifeTimer;

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeByte(0);
        gameOutputStream.writeInt(this.sightRange);
        gameOutputStream.writeFloat(this.lifeTimer);
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        gameInputStream.readByte();
        this.sightRange = gameInputStream.readInt();
        this.lifeTimer = gameInputStream.readFloat();
        super.readFromInputStream(gameInputStream);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.fogRevealer;
    }

    /* JADX INFO: renamed from: f */
    public static void init() {
        GameEngine.getInstance();
    }

    public FogRevealer(boolean z) {
        super(z);
        this.sightRange = 14;
        this.lifeTimer = 60.0f;
    }

    @Override
    // com.corrodinggames.rts.game.units.DummyUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        super.update(f);
        this.lifeTimer -= f;
        if (this.lifeTimer < 0.0f) {
            removeFromGame();
        }
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: s */
    public int getFogOfWarSightRange() {
        return this.sightRange;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: t */
    public boolean isUnselectable() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.DummyUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: u */
    public boolean isExcludedFromUnitLogic() {
        return true;
    }
}
