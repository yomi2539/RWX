package com.corrodinggames.rts.game.units.custom.logic;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitAction;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.a.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/a/b.class */
public class ActionWithCost extends UnitAction {

    /* JADX INFO: renamed from: b */
    public UnitAction wrappedAction;

    /* JADX INFO: renamed from: c */
    public UnitPrice buildCost;

    /* JADX INFO: renamed from: d */
    public UnitPrice resourceCost;

    public ActionWithCost(UnitAction unitAction) {
        this.wrappedAction = unitAction;
    }

    @Override // com.corrodinggames.rts.game.units.UnitAction
    /* JADX INFO: renamed from: b */
    public boolean isHighlighted(BaseUnit baseUnit) {
        return this.wrappedAction.isHighlighted(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.UnitAction
    /* JADX INFO: renamed from: c */
    public String getHighlightText(BaseUnit baseUnit) {
        return this.wrappedAction.getHighlightText(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.UnitAction
    /* JADX INFO: renamed from: a */
    public boolean isEnabled(BaseUnit baseUnit, boolean z) {
        return this.wrappedAction.isEnabled(baseUnit, z);
    }

    @Override // com.corrodinggames.rts.game.units.UnitAction
    /* JADX INFO: renamed from: d */
    public boolean isGuiBlinking(BaseUnit baseUnit) {
        return this.wrappedAction.isGuiBlinking(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.UnitAction
    /* JADX INFO: renamed from: a */
    public UnitPrice getBuildCost() {
        if (this.buildCost != null) {
            return this.buildCost;
        }
        return this.wrappedAction.getBuildCost();
    }

    @Override // com.corrodinggames.rts.game.units.UnitAction
    /* JADX INFO: renamed from: b */
    public UnitPrice getResourceCost() {
        if (this.resourceCost != null) {
            return this.resourceCost;
        }
        return this.wrappedAction.getResourceCost();
    }

    @Override // com.corrodinggames.rts.game.units.UnitAction
    /* JADX INFO: renamed from: a */
    public void applyCosts(BaseUnit baseUnit, BaseUnit baseUnit2) {
        this.wrappedAction.applyCosts(baseUnit, baseUnit2);
    }
}
