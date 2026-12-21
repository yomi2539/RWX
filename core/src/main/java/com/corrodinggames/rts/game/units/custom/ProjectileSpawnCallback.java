package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.bj */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/bj.class */
public class ProjectileSpawnCallback extends FilteredUnitCallback {
    /* JADX INFO: renamed from: a */
    Projectile spawnedProjectile;
    /* JADX INFO: renamed from: b */
    UnitSpawnEntry spawnEntry;
    /* JADX INFO: renamed from: c */
    BaseUnit spawnerUnit;
    /* JADX INFO: renamed from: d */
    Projectile sourceProjectile;
    /* JADX INFO: renamed from: e */
    BaseUnit sourceUnit;

    @Override // com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback
    public void setup(OrderableUnit orderableUnit, float f) {
    }

    @Override // com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback
    public int excludeTeam(OrderableUnit orderableUnit) {
        return -2;
    }

    @Override // com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback
    public PlayerTeam onlyEnemiesOfTeam(OrderableUnit orderableUnit) {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback
    public PlayerTeam onlyTeam(OrderableUnit orderableUnit) {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.spatial.UnitSpatialCallback
    public void callback(OrderableUnit orderableUnit, float f, BaseUnit baseUnit) {
    }
}
