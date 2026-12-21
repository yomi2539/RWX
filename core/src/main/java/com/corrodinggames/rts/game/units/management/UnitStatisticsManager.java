package com.corrodinggames.rts.game.units.management;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.BaseUnit;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.f.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/f/a.class */
public class UnitStatisticsManager {
    public final UnitList a = new UnitList();
    public final UnitList[] b = new UnitList[PlayerTeam.TEAM_ALLIES];
    public final UnitList c = new UnitList();
    public final UnitList d = new UnitList();
    /* JADX INFO: renamed from: e */
    float maxUnitRadius;

    public UnitStatisticsManager() {
        for (int i = 0; i < this.b.length; i++) {
            this.b[i] = new UnitList();
        }
    }

    /* JADX INFO: renamed from: a */
    public void addUnit(BaseUnit baseUnit) {
        this.a.add(baseUnit);
        int i = baseUnit.spatialIndexTeamId;
        if (i >= 0) {
            this.b[i].add(baseUnit);
        } else if (i == -1) {
            this.d.add(baseUnit);
        } else if (i == -2) {
            this.c.add(baseUnit);
        }
        if (baseUnit.radius > this.maxUnitRadius) {
            this.maxUnitRadius = baseUnit.radius;
        }
    }

    /* JADX INFO: renamed from: b */
    public void removeUnit(BaseUnit baseUnit) {
        this.a.remove(baseUnit);
        int i = baseUnit.spatialIndexTeamId;
        if (i >= 0) {
            this.b[i].remove(baseUnit);
        } else if (i == -1) {
            this.d.remove(baseUnit);
        } else if (i == -2) {
            this.c.remove(baseUnit);
        }
        if (this.a.size == 0) {
            this.maxUnitRadius = 0.0f;
        }
    }
}
