package com.corrodinggames.rts.game.units.actions;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.gameFramework.ui.GameInterfaceRenderer;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.a.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/a/l.class */
public class QueueUnitAction extends PopupQueueAction {

    /* JADX INFO: renamed from: a */
    UnitType unitType;

    public QueueUnitAction(UnitType unitType) {
        this(unitType, -999.0f);
    }

    public QueueUnitAction(UnitType unitType, float f) {
        super("u_" + unitType.getUnitTypeId());
        UnitType unitTypeC = CustomUnitConfig.getUnitTypeOverride(unitType);
        if (unitTypeC != null) {
            unitType = unitTypeC;
            setActionId("u_" + unitType.getUnitTypeId());
        }
        this.sortOrder = f;
        this.unitType = unitType;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: a */
    public String getDescription() {
        return this.unitType.getUnitDescription() + "\n\n" + GameInterfaceRenderer.clearMessageIfSame(BaseUnit.getPrototypeForUnitType(this.unitType), false, false, true);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: b */
    public String getDisplayName() {
        return this.unitType.getUnitName();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: c */
    public int getCostAmount() {
        return getPrice().getCredits();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: B */
    public UnitPrice getPrice() {
        UnitPrice unitPriceA = this.unitAction.getBuildCost();
        if (unitPriceA != null) {
            return unitPriceA;
        }
        return this.unitType.getPrice();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: r_ */
    public UnitPrice getAdditionalCost() {
        UnitPrice unitPriceB = this.unitAction.getResourceCost();
        if (unitPriceB != null) {
            return unitPriceB;
        }
        return this.unitType.getStreamingCost();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: i */
    public UnitType getUnitType() {
        return this.unitType;
    }

    @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
    /* JADX INFO: renamed from: K */
    public float getProgressPerTick() {
        return this.unitType.getBuildSpeed();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: f */
    public ActionDisplayType getActionDisplayType() {
        return ActionDisplayType.queueUnit;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: n_ */
    public boolean isQueuable() {
        return !this.unitType.isAvailableInDemo();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: g */
    public boolean isNotAvailable(BaseUnit baseUnit) {
        if (getUnitType().isLocked()) {
            return true;
        }
        return super.isNotAvailable(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: g */
    public boolean isHighPriority() {
        return true;
    }
}
