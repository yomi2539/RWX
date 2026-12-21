package com.corrodinggames.rts.game.units.custom.condition.resources;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.LocaleString;
import com.corrodinggames.rts.game.units.custom.condition.DigitGroupingStyle;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.a.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/a/c.class */
public class CreditsResource extends AbstractResource {
    public CreditsResource() {
        this.builtIn = true;
        this.global = true;
        this.name = "credits";
        this.displayName = LocaleString.fromRawText("$");
        this.displayRoundedDown = true;
        this.displayDigitGrouping = DigitGroupingStyle.space;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public double getAmount(BaseUnit baseUnit) {
        return baseUnit.team.credits;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public void setAmount(BaseUnit baseUnit, double d) {
        baseUnit.team.credits = d;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: b */
    public void addAmount(BaseUnit baseUnit, double d) {
        baseUnit.team.credits += d;
    }

    @Override // com.corrodinggames.rts.game.units.custom.resources.Resource
    /* JADX INFO: renamed from: a */
    public String getPrefix(boolean z) {
        return "$";
    }
}
