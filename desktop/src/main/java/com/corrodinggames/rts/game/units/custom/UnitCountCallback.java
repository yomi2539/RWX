package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.spatial.FilteredUnitCallback;
import com.corrodinggames.rts.gameFramework.Utility;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.bf */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/bf.class */
public class UnitCountCallback extends FilteredUnitCallback {
    /* JADX INFO: renamed from: a */
    public float searchX;
    /* JADX INFO: renamed from: b */
    public float searchY;
    /* JADX INFO: renamed from: c */
    public UnitSearchRule rule;
    /* JADX INFO: renamed from: d */
    public int count;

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
        if (orderableUnit == baseUnit) {
            return;
        }
        AnimationSet unitCombatAnimation = baseUnit.getTags();
        AnimationSet animationSet = this.rule.searchTags;
        if ((animationSet == null || (unitCombatAnimation != null && AnimationTag.intersects(animationSet, unitCombatAnimation))) && Utility.distanceSq(this.searchX, this.searchY, baseUnit.posX, baseUnit.posY) < this.rule.searchDistanceSq) {
            if (baseUnit.buildProgress < 1.0f && this.rule.excludeIncompleteBuildings) {
                return;
            }
            if (this.rule.excludeNonBuildings && !baseUnit.isBuildingUnit()) {
                return;
            }
            if (this.rule.searchTeam != null && !orderableUnit.team.matchesTeamRelation(this.rule.searchTeam, baseUnit.team)) {
                return;
            }
            this.count++;
        }
    }
}
