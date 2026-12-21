package com.corrodinggames.rts.gameFramework.pathfinding;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.PositionData;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.k.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/k/c.class */
public abstract class PathPositionProvider {
    /* JADX INFO: renamed from: a */
    public abstract PositionData getCurrentPathPosition(BaseUnit baseUnit);

    /* JADX INFO: renamed from: b */
    public abstract PositionData getNextPathPosition(BaseUnit baseUnit);

    /* JADX INFO: renamed from: c */
    public abstract void advancePathPosition(BaseUnit baseUnit);

    /* JADX INFO: renamed from: d */
    public abstract void debugDraw(BaseUnit baseUnit);
}
