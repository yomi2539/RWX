package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.game.PlayerTeam;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.t */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/t.class */
public class DummyNonUnitWithTeam extends DummyUnit {
    /* JADX INFO: renamed from: a */
    public static DummyNonUnitWithTeam createForTeam(PlayerTeam playerTeam) {
        DummyNonUnitWithTeam dummyNonUnitWithTeam = new DummyNonUnitWithTeam(true);
        dummyNonUnitWithTeam.setUnitTeam(playerTeam);
        dummyNonUnitWithTeam.isDead = true;
        return dummyNonUnitWithTeam;
    }

    DummyNonUnitWithTeam(boolean z) {
        super(z);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public UnitType getUnitType() {
        return UnitTypeEnum.dummyNonUnitWithTeam;
    }

    /* JADX INFO: renamed from: b */
    public static void init() {
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: c */
    public String getUnitShortName() {
        String str = getUnitType().getUnitTypeDescriptionShort() + "(pos:" + ((int) this.posX) + "," + ((int) this.posY);
        if (this.team != null) {
            str = str + " t:" + this.team.teamId;
        }
        return str + ")";
    }
}
