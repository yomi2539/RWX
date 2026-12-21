package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.game.units.custom.price.UnitPrice;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.a.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/a/a.class */
public class UnitAction {
    public static final UnitAction a = new UnitAction();

    /* JADX INFO: renamed from: a */
    public boolean isHiddenInBuildMenu(BaseUnit baseUnit) {
        return false;
    }

    /* JADX INFO: renamed from: b */
    public boolean isHighlighted(BaseUnit baseUnit) {
        return false;
    }

    /* JADX INFO: renamed from: c */
    public String getHighlightText(BaseUnit baseUnit) {
        return null;
    }

    /* JADX INFO: renamed from: a */
    public boolean isEnabled(BaseUnit baseUnit, boolean z) {
        return true;
    }

    /* JADX INFO: renamed from: d */
    public boolean isGuiBlinking(BaseUnit baseUnit) {
        return false;
    }

    /* JADX INFO: renamed from: a */
    public UnitPrice getBuildCost() {
        return null;
    }

    /* JADX INFO: renamed from: b */
    public UnitPrice getResourceCost() {
        return null;
    }

    /* JADX INFO: renamed from: a */
    public void applyCosts(BaseUnit baseUnit, BaseUnit baseUnit2) {
    }
}
