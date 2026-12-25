package com.corrodinggames.rts.game.units.buildings;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.actions.ActionDisplayType;
import com.corrodinggames.rts.game.units.actions.PopupQueueAction;
import com.corrodinggames.rts.gameFramework.local.Locale;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.d.u */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/d/u.class */
class SeaFactoryT2Upgrade extends PopupQueueAction {
    public SeaFactoryT2Upgrade() {
        super(SeaFactory.upgradeActionId.getId());
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: g */
    public boolean isHighPriority() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: a */
    public String getDescription() {
        return "-Allows factory to build Tech 2 units";
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: b */
    public String getDisplayName() {
        return Locale.get("gui.actions.upgradeT2", new Object[0]);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: c */
    public int getCostAmount() {
        return UnitTypeEnum.seaFactory.getUpgradeCost(2);
    }

    @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
    /* JADX INFO: renamed from: K */
    public float getProgressPerTick() {
        return 4.0E-4f;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: a */
    public boolean canAfford(BaseUnit baseUnit, boolean z) {
        SeaFactory seaFactory = (SeaFactory) baseUnit;
        if (seaFactory.buildingAnimationState != 1 || seaFactory.getQueuedActionCount(getActionId(), z) > 0) {
            return false;
        }
        return super.canAfford(baseUnit, z);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: b */
    public boolean isEnabled(BaseUnit baseUnit) {
        if (((SeaFactory) baseUnit).buildingAnimationState != 1) {
            return false;
        }
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: L, reason: merged with bridge method [inline-methods] */
    public UnitTypeEnum getUnitType() {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: f */
    public ActionDisplayType getActionDisplayType() {
        return ActionDisplayType.upgrade;
    }
}
