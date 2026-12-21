package com.corrodinggames.rts.game.units.custom;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.bk */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/bk.class */
public class UnitSpawnEntry {
    /* JADX INFO: renamed from: a */
    CustomUnitProjectileReference projectileRef;
    /* JADX INFO: renamed from: i */
    float xOffsetRelative;
    /* JADX INFO: renamed from: j */
    float yOffsetRelative;
    /* JADX INFO: renamed from: k */
    float offsetRandomX;
    /* JADX INFO: renamed from: l */
    float offsetRandomY;
    /* JADX INFO: renamed from: m */
    float offsetRandomDir;
    /* JADX INFO: renamed from: b */
    int count = 1;
    /* JADX INFO: renamed from: c */
    float spawnChance = 1.0f;
    /* JADX INFO: renamed from: d */
    int maxSpawnLimit = Integer.MAX_VALUE;
    /* JADX INFO: renamed from: e */
    float offsetX = 0.0f;
    /* JADX INFO: renamed from: f */
    float offsetY = 0.0f;
    /* JADX INFO: renamed from: g */
    float offsetHeight = 0.0f;
    /* JADX INFO: renamed from: h */
    float offsetDir = 0.0f;
    /* JADX INFO: renamed from: n */
    int recursionLimit = 3;

    public UnitSpawnEntry(CustomUnitProjectileReference customUnitProjectileReference) {
        this.projectileRef = customUnitProjectileReference;
    }
}
