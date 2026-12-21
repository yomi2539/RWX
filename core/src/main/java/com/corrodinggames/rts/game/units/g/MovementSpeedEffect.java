package com.corrodinggames.rts.game.units.g;

import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.g.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/g/d.class */
public class MovementSpeedEffect extends AirUnitEffect {

    /* JADX INFO: renamed from: b */
    float speedMultiplier;

    @Override // com.corrodinggames.rts.game.units.g.AirUnitEffect
    /* JADX INFO: renamed from: b */
    public AirUnitEffectType getType() {
        return AirUnitEffectType.movementSpeed;
    }

    @Override // com.corrodinggames.rts.game.units.g.AirUnitEffect
    /* JADX INFO: renamed from: a */
    public void writeState(OrderableUnit orderableUnit, GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeFloat(this.speedMultiplier);
        super.writeState(orderableUnit, gameOutputStream);
    }

    @Override // com.corrodinggames.rts.game.units.g.AirUnitEffect
    /* JADX INFO: renamed from: a */
    public void readState(OrderableUnit orderableUnit, GameInputStream gameInputStream) throws IOException {
        this.speedMultiplier = gameInputStream.readFloat();
        super.readState(orderableUnit, gameInputStream);
    }
}
