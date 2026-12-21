package com.corrodinggames.rts.game.units.custom.price;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBooleanLoader;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import com.corrodinggames.rts.gameFramework.utility.StringUtils;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.d.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/d/c.class */
public class DynamicResourcePrice extends PriceCondition {
    /* JADX INFO: renamed from: a */
    public final FastArrayList entries = new FastArrayList();
    /* JADX INFO: renamed from: b */
    boolean hasDynamicAmount;
    /* JADX INFO: renamed from: c */
    public int setFlags;
    /* JADX INFO: renamed from: d */
    public int unsetFlags;
    /* JADX INFO: renamed from: e */
    public int requiredFlags;
    /* JADX INFO: renamed from: f */
    public int forbiddenFlags;

    /* JADX INFO: renamed from: a */
    public static DynamicResourcePrice load(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2, DynamicResourcePrice dynamicResourcePrice) throws ConfigParseException {
        String string = iniFile.getString(str, str2, (String) null);
        if (string == null) {
            return dynamicResourcePrice;
        }
        try {
            return parse(customUnitConfig, string);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new ConfigParseException("[" + str + "]" + str2 + ": " + e.getMessage());
        }
    }

    /* JADX INFO: renamed from: a */
    public static DynamicResourcePrice parse(CustomUnitConfig customUnitConfig, String str) throws ConfigParseException {
        return parse(customUnitConfig, str, false);
    }

    /* JADX INFO: renamed from: a */
    public static DynamicResourcePrice parse(CustomUnitConfig customUnitConfig, String str, boolean z) throws ConfigParseException {
        String strTrim;
        String strSubstring;
        DynamicResourcePrice dynamicResourcePrice = new DynamicResourcePrice();
        for (String str2 : StringUtils.splitByEitherOutsideParens(str, ",", "|", false)) {
            int iA = StringUtils.indexOfEither(str2, "=", ":");
            if (iA == -1) {
                if (!z) {
                    throw new ConfigParseException("Unknown price format:" + str);
                }
                strTrim = "credits";
                strSubstring = str2;
            } else {
                strTrim = str2.substring(0, iA).trim();
                strSubstring = str2.substring(iA + 1);
            }
            if (strTrim.equals("hasFlag")) {
                dynamicResourcePrice.requiredFlags = UnitPrice.parseFlagMask(dynamicResourcePrice.requiredFlags, strSubstring);
            } else if (strTrim.equals("hasMissingFlag")) {
                dynamicResourcePrice.forbiddenFlags = UnitPrice.parseFlagMask(dynamicResourcePrice.forbiddenFlags, strSubstring);
            } else if (strTrim.equals("setFlag")) {
                dynamicResourcePrice.setFlags = UnitPrice.parseFlagMask(dynamicResourcePrice.setFlags, strSubstring);
            } else if (strTrim.equals("unsetFlag")) {
                dynamicResourcePrice.unsetFlags = UnitPrice.parseFlagMask(dynamicResourcePrice.unsetFlags, strSubstring);
            } else {
                Resource resourceFindOrCreateCustomResource = customUnitConfig.findOrCreateCustomResource(strTrim);
                if (resourceFindOrCreateCustomResource == null) {
                    throw new ConfigParseException("Could not find resource type:" + strTrim + " from [" + str + "]");
                }
                LogicBoolean numberBlock = LogicBooleanLoader.parseNumberBlock(customUnitConfig, strSubstring);
                if (numberBlock == null) {
                    throw new ConfigParseException("Value missing for:" + strTrim + " from [" + str + "]");
                }
                if (!(numberBlock instanceof LogicBoolean.StaticValueBoolean)) {
                    dynamicResourcePrice.hasDynamicAmount = true;
                }
                dynamicResourcePrice.entries.add(new ResourceConditionEntry(resourceFindOrCreateCustomResource, numberBlock));
            }
        }
        return dynamicResourcePrice;
    }

    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    /* JADX INFO: renamed from: b */
    public boolean canAfford(BaseUnit baseUnit) {
        return canAffordScaled(baseUnit, 1.0d);
    }

    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    /* JADX INFO: renamed from: b */
    public boolean canAffordScaled(BaseUnit baseUnit, double d) {
        double number;
        if (!(baseUnit instanceof OrderableUnit)) {
            return false;
        }
        OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            ResourceConditionEntry resourceConditionEntry = (ResourceConditionEntry) objArrA[i2];
            if (resourceConditionEntry.amountLogic != null) {
                number = ((double) resourceConditionEntry.amountLogic.readNumber(orderableUnit)) * d;
            } else {
                number = resourceConditionEntry.amount * d;
            }
            if (number > 0.0d && resourceConditionEntry.resource.getAmount(orderableUnit) < number) {
                return false;
            }
        }
        if (!areFlagConditionsMet(orderableUnit)) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: d */
    public void setResources(BaseUnit baseUnit) {
        double number;
        if (!(baseUnit instanceof OrderableUnit)) {
            GameEngine.reportProblem("DynamicResourcePrice doesn't work on: " + baseUnit.getUnitShortName());
            return;
        }
        OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            ResourceConditionEntry resourceConditionEntry = (ResourceConditionEntry) objArrA[i2];
            if (resourceConditionEntry.amountLogic != null) {
                number = resourceConditionEntry.amountLogic.readNumber(orderableUnit);
            } else {
                number = resourceConditionEntry.amount;
            }
            resourceConditionEntry.resource.setAmount(orderableUnit, number);
        }
        applyFlags(orderableUnit);
        UnitPrice.clampResources(orderableUnit);
    }

    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    /* JADX INFO: renamed from: a */
    public void pay(BaseUnit baseUnit) {
        payScaled(baseUnit, 1.0d);
    }

    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    /* JADX INFO: renamed from: a */
    public void payScaled(BaseUnit baseUnit, double d) {
        double number;
        if (!(baseUnit instanceof OrderableUnit)) {
            GameEngine.reportProblem("DynamicResourcePrice doesn't work on: " + baseUnit.getUnitShortName());
            return;
        }
        OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            ResourceConditionEntry resourceConditionEntry = (ResourceConditionEntry) objArrA[i2];
            if (resourceConditionEntry.amountLogic != null) {
                number = resourceConditionEntry.amountLogic.readNumber(orderableUnit);
            } else {
                number = resourceConditionEntry.amount;
            }
            resourceConditionEntry.resource.addAmount(orderableUnit, (-number) * d);
        }
        applyFlags(orderableUnit);
        UnitPrice.clampResources(orderableUnit);
    }

    /* JADX INFO: renamed from: e */
    public void addResources(BaseUnit baseUnit) {
        double number;
        if (!(baseUnit instanceof OrderableUnit)) {
            GameEngine.reportProblem("DynamicResourcePrice doesn't work on: " + baseUnit.getUnitShortName());
            return;
        }
        OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            ResourceConditionEntry resourceConditionEntry = (ResourceConditionEntry) objArrA[i2];
            if (resourceConditionEntry.amountLogic != null) {
                number = resourceConditionEntry.amountLogic.readNumber(orderableUnit);
            } else {
                number = resourceConditionEntry.amount;
            }
            resourceConditionEntry.resource.addAmount(orderableUnit, number);
        }
        applyFlags(orderableUnit);
        UnitPrice.clampResources(orderableUnit);
    }

    /* JADX INFO: renamed from: f */
    public void applyFlags(BaseUnit baseUnit) {
        if (this.unsetFlags != 0) {
            baseUnit.unitFlags &= this.unsetFlags ^ (-1);
        }
        if (this.setFlags != 0) {
            baseUnit.unitFlags |= this.setFlags;
        }
    }

    /* JADX INFO: renamed from: g */
    public boolean areFlagConditionsMet(BaseUnit baseUnit) {
        if (this.requiredFlags != 0 && !containsAllFlags(baseUnit.unitFlags, this.requiredFlags)) {
            return false;
        }
        if (this.forbiddenFlags != 0 && hasAnyFlag(baseUnit.unitFlags, this.forbiddenFlags)) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: a */
    public static boolean containsAllFlags(int i, int i2) {
        return (i2 & i) == i2;
    }

    /* JADX INFO: renamed from: b */
    public static boolean hasAnyFlag(int i, int i2) {
        return (i2 & i) != 0;
    }
}
