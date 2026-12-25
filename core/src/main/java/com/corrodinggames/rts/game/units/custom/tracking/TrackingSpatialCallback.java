package com.corrodinggames.rts.game.units.custom.tracking;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback;
import com.corrodinggames.rts.gameFramework.Utility;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.c.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/c/f.class */
public class TrackingSpatialCallback extends FilteredUnitCallback {
    /* JADX INFO: renamed from: a */
    public AnimationTrackingManager trackingManager;
    /* JADX INFO: renamed from: b */
    public AnimationTrackingEntry trackingEntry;
    /* JADX INFO: renamed from: c */
    public BaseUnit nearestUnit;
    /* JADX INFO: renamed from: d */
    public float nearestDistanceSq;

    @Override // com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback
    public void setup(OrderableUnit orderableUnit, float f) {
    }

    @Override // com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback
    public int excludeTeam(OrderableUnit orderableUnit) {
        return -3;
    }

    @Override // com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback
    public PlayerTeam onlyEnemiesOfTeam(OrderableUnit orderableUnit) {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback
    public PlayerTeam onlyTeam(OrderableUnit orderableUnit) {
        return orderableUnit.team;
    }

    @Override // com.corrodinggames.rts.game.units.spatial.UnitSpatialCallback
    public void callback(OrderableUnit orderableUnit, float f, BaseUnit baseUnit) {
        AnimationSet unitAICombatTimer;
        if (orderableUnit != baseUnit && (unitAICombatTimer = baseUnit.getTrackingTags()) != null && AnimationTag.intersects(this.trackingEntry.animationSet, unitAICombatTimer)) {
            if (orderableUnit.team != baseUnit.team) {
                if (orderableUnit.team.isAlliedTeam(baseUnit.team)) {
                    if (!this.trackingEntry.trackAllies) {
                        return;
                    }
                } else if (!orderableUnit.team.isEnemyTeam(baseUnit.team) || !this.trackingEntry.trackEnemies) {
                    return;
                }
            }
            float fDistanceSq = Utility.distanceSq(orderableUnit.posX, orderableUnit.posY, baseUnit.posX, baseUnit.posY);
            if (fDistanceSq < this.nearestDistanceSq) {
                TrackingGroup trackingGroupA = this.trackingManager.getOrCreateGroup(this.trackingEntry, false);
                if (trackingGroupA == null || trackingGroupA.findByUnit(baseUnit) == null) {
                    this.nearestUnit = baseUnit;
                    this.nearestDistanceSq = fDistanceSq;
                }
            }
        }
    }
}
