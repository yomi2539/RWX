package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.av */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/av.class */
public class CustomDataWriterElement extends VariableScope.CachedWriter.WriterElement {
    /* JADX INFO: renamed from: a */
    public CustomUnitDataField field;
    /* JADX INFO: renamed from: b */
    public LogicBoolean value;
    /* JADX INFO: renamed from: c */
    public VariableScope.CachedWriter.Operator operator;

    @Override // com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope.CachedWriter.WriterElement
    public void writeToUnit(OrderableUnit orderableUnit) {
        if (!(orderableUnit instanceof CustomUnit)) {
            GameEngine.reportProblem("Cannot change data on non custom unit:" + BaseUnit.serialize(orderableUnit));
        } else {
            this.field.applyLogicOperation((CustomUnit) orderableUnit, this.value, this.operator);
        }
    }
}
