package com.corrodinggames.rts.game.units;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.ak */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/ak.class */
public interface TransportUnitInterface {
    /* JADX INFO: renamed from: bB */
    int getTransportedUnitCount();

    /* JADX INFO: renamed from: bA */
    boolean isTransportUnloadingActive();

    /* JADX INFO: renamed from: f */
    boolean canUnloadTransportedUnits();

    /* JADX INFO: renamed from: j */
    boolean isUnloadActionEnabled();

    /* JADX INFO: renamed from: e */
    void removeTransportedUnit(BaseUnit baseUnit);
}
