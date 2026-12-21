package com.corrodinggames.rts.game.units.actions;

import com.corrodinggames.rts.game.units.AttackMode;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.gameFramework.Command;
import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.a.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/a/d.class */
public class AttackModeAction extends AbstractUnitAction {

    /* JADX INFO: renamed from: a */
    int selectionChangeCounter;

    /* JADX INFO: renamed from: b */
    AttackMode attackMode;

    public AttackModeAction() {
        super("c_7");
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: b */
    public int getActiveCount(BaseUnit baseUnit, boolean z) {
        return -1;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: c */
    public int getCostAmount() {
        return 0;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: n, reason: merged with bridge method [inline-methods] */
    public UnitTypeEnum getUnitType() {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    public ActionType getActionType() {
        return ActionType.directToAction;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: f */
    public ActionDisplayType getActionDisplayType() {
        return ActionDisplayType.none;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: g */
    public boolean isHighPriority() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: a */
    public String getDescription() {
        return "Attack Mode";
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: b */
    public String getDisplayName() {
        AttackMode attackModeQ = getCurrentAttackMode();
        if (attackModeQ != null) {
            return attackModeQ.name();
        }
        return "NA";
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: h_ */
    public boolean shouldShowDisplayText() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: c */
    public void onDirectAction(BaseUnit baseUnit) {
        GameEngine gameEngine = GameEngine.getInstance();
        AttackMode attackModeA = toggleAttackMode(resolveAttackMode());
        Command commandCreateCommandForTeam = gameEngine.commandController.createCommandForTeam(baseUnit.team);
        for (BaseUnit baseUnit2 : BaseUnit.bE) {
            if (baseUnit2 instanceof OrderableUnit) {
                OrderableUnit orderableUnit = (OrderableUnit) baseUnit2;
                if (orderableUnit.isSelected) {
                    commandCreateCommandForTeam.addUnitToCommand(orderableUnit);
                }
            }
        }
        commandCreateCommandForTeam.setAttackMode(attackModeA);
        this.selectionChangeCounter = gameEngine.gameUI.selectionChangeCounter;
        this.attackMode = attackModeA;
    }

    /* JADX INFO: renamed from: a */
    public AttackMode toggleAttackMode(AttackMode attackMode) {
        if (attackMode == AttackMode.onlyInRange) {
            return AttackMode.guardArea;
        }
        if (attackMode == AttackMode.onlyInRange) {
            return AttackMode.aggressive;
        }
        return AttackMode.onlyInRange;
    }

    /* JADX INFO: renamed from: q */
    public AttackMode getCurrentAttackMode() {
        GameEngine gameEngine = GameEngine.getInstance();
        AttackMode attackModeR = resolveAttackMode();
        this.selectionChangeCounter = gameEngine.gameUI.selectionChangeCounter;
        this.attackMode = attackModeR;
        return attackModeR;
    }

    /* JADX INFO: renamed from: r */
    public AttackMode resolveAttackMode() {
        if (this.selectionChangeCounter == GameEngine.getInstance().gameUI.selectionChangeCounter && this.attackMode != null) {
            return this.attackMode;
        }
        AttackMode attackMode = null;
        for (BaseUnit baseUnit : BaseUnit.bE) {
            if (baseUnit instanceof OrderableUnit) {
                OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
                if (orderableUnit.isSelected) {
                    if (attackMode == null || attackMode == orderableUnit.attackMode) {
                        attackMode = orderableUnit.attackMode;
                    } else {
                        attackMode = AttackMode.mixed;
                    }
                }
            }
        }
        return attackMode;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: b */
    public boolean isEnabled(BaseUnit baseUnit) {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: d */
    public String getSelectionDisplayText() {
        return getDisplayName();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: s */
    public boolean isWaitingForTarget() {
        return true;
    }
}
