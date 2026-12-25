package com.corrodinggames.rts.game.units.custom.price;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.condition.StoredResourceEntry;
import com.corrodinggames.rts.game.units.custom.condition.StoredResources;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.ui.LagHidingManager;
import com.corrodinggames.rts.gameFramework.ui.TextRenderQueue;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import io.github.rwx.render.canvas.ArgbColor;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.d.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/d/b.class */
public class UnitPrice extends PriceCondition implements Comparable<UnitPrice> {
    /* JADX INFO: renamed from: b */
    public int credits;
    /* JADX INFO: renamed from: c */
    public float energy;
    /* JADX INFO: renamed from: d */
    public float hp;
    /* JADX INFO: renamed from: e */
    public float shield;
    /* JADX INFO: renamed from: f */
    public int ammo;
    /* JADX INFO: renamed from: g */
    public int setFlags;
    /* JADX INFO: renamed from: h */
    public int unsetFlags;
    /* JADX INFO: renamed from: i */
    public int requiredFlags;
    /* JADX INFO: renamed from: j */
    public int forbiddenFlags;
    /* JADX INFO: renamed from: k */
    public StoredResources resources = EMPTY_RESOURCES;
    /* JADX INFO: renamed from: m */
    private static final StoredResources EMPTY_RESOURCES = new StoredResources().lock();
    /* JADX INFO: renamed from: a */
    public static final UnitPrice ZERO = fromCredits(0);
    /* JADX INFO: renamed from: l */
    static final int AFFORDABLE_COLOR = ArgbColor.a(255, 0, 100, 0);

    /* JADX INFO: renamed from: a */
    public int getCredits() {
        return this.credits;
    }

    /* JADX INFO: renamed from: b */
    public int getTotalCredits() {
        if (this.resources == EMPTY_RESOURCES) {
            return this.credits;
        }
        int i = this.credits;
        int i2 = this.resources.entries.size;
        Object[] objArrA = this.resources.entries.getElements();
        for (int i3 = 0; i3 < i2; i3++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i3];
            if (storedResourceEntry.amount > 0.0d) {
                float fB = storedResourceEntry.resource.getValueInStats();
                if (fB != 0.0f) {
                    i += (int) (((double) fB) * storedResourceEntry.amount);
                }
            }
        }
        return i;
    }

    /* JADX INFO: renamed from: a */
    public static UnitPrice add(UnitPrice unitPrice, UnitPrice unitPrice2) {
        UnitPrice unitPrice3 = new UnitPrice();
        unitPrice3.credits = unitPrice.credits + unitPrice2.credits;
        unitPrice3.energy = unitPrice.energy + unitPrice2.energy;
        unitPrice3.hp = unitPrice.hp + unitPrice2.hp;
        unitPrice3.shield = unitPrice.shield + unitPrice2.shield;
        unitPrice3.ammo = unitPrice.ammo + unitPrice2.ammo;
        if (!unitPrice.resources.isEmpty() || !unitPrice2.resources.isEmpty()) {
            unitPrice3.resources = StoredResources.combine(unitPrice.resources, unitPrice2.resources);
        }
        return unitPrice3;
    }

    /* JADX INFO: renamed from: a */
    public static UnitPrice multiply(UnitPrice unitPrice, float f) {
        UnitPrice unitPrice2 = new UnitPrice();
        unitPrice2.credits = (int) (unitPrice.credits * f);
        unitPrice2.energy = unitPrice.energy * f;
        unitPrice2.hp = unitPrice.hp * f;
        unitPrice2.shield = unitPrice.shield * f;
        unitPrice2.ammo = (int) (unitPrice.ammo * f);
        if (!unitPrice.resources.isEmpty()) {
            unitPrice2.resources = StoredResources.multiply(unitPrice.resources, f);
        }
        return unitPrice2;
    }

    /* JADX INFO: renamed from: a */
    public static UnitPrice fromCredits(int i) {
        UnitPrice unitPrice = new UnitPrice();
        unitPrice.credits = i;
        return unitPrice;
    }

    /* JADX INFO: renamed from: a */
    public static UnitPrice load(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2, boolean z) throws ConfigParseException {
        String string = iniFile.getString(str, str2, (String) null);
        if (string == null && !z) {
            throw new RuntimeException("Could not find " + str2 + " in configuration file under:" + str);
        }
        try {
            return parse(customUnitConfig, string);
        } catch (ConfigParseException e) {
            throw new ConfigParseException("[" + str + "]" + str2 + ": " + e.getMessage());
        }
    }

    /* JADX INFO: renamed from: a */
    public static UnitPrice load(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2, UnitPrice unitPrice) throws ConfigParseException {
        String string = iniFile.getString(str, str2, (String) null);
        if (string == null) {
            return unitPrice;
        }
        try {
            return parse(customUnitConfig, string);
        } catch (ConfigParseException e) {
            throw new ConfigParseException("[" + str + "]" + str2 + ": " + e.getMessage());
        }
    }

    /* JADX INFO: renamed from: b */
    public static UnitPrice loadStreaming(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2, UnitPrice unitPrice) throws ConfigParseException {
        String string = iniFile.getString(str, str2, (String) null);
        if (string == null) {
            return unitPrice;
        }
        try {
            return parseStreaming(customUnitConfig, string);
        } catch (ConfigParseException e) {
            throw new ConfigParseException("[" + str + "]" + str2 + ": " + e.getMessage());
        }
    }

    /* JADX INFO: renamed from: b */
    public static void validateFlagId(int i) throws ConfigParseException {
        if (i < 0 || i > 31) {
            throw new ConfigParseException("Flag id must be between 0-31 (is:" + i + ")");
        }
    }

    /* JADX INFO: renamed from: a */
    public static int parseFlagMask(int i, String str) throws ConfigParseException {
        if (str.contains("-")) {
            String[] strArrSplitByChar = Utility.splitByChar(str, '-');
            if (strArrSplitByChar.length != 2) {
                throw new ConfigParseException("Unexpected flag id: " + str);
            }
            int i2 = Integer.parseInt(strArrSplitByChar[0]);
            int i3 = Integer.parseInt(strArrSplitByChar[1]);
            validateFlagId(i2);
            validateFlagId(i3);
            if (i3 < i2) {
                throw new ConfigParseException("end<start in flag id: " + str);
            }
            for (int i4 = i2; i4 <= i3; i4++) {
                i |= 1 << i4;
            }
            return i;
        }
        int i5 = Integer.parseInt(str);
        validateFlagId(i5);
        return i | (1 << i5);
    }

    /* JADX INFO: renamed from: a */
    public static UnitPrice parseStreaming(CustomUnitConfig customUnitConfig, String str) throws ConfigParseException {
        UnitPrice unitPriceB = parse(customUnitConfig, str);
        if (unitPriceB != null && unitPriceB.ammo != 0) {
            throw new ConfigParseException("Ammo not supported on streaming price:" + str);
        }
        return unitPriceB;
    }

    /* JADX INFO: renamed from: b */
    public static UnitPrice parse(CustomUnitConfig customUnitConfig, String str) throws ConfigParseException {
        String strTrim;
        String strTrim2;
        if (str == null) {
            return ZERO;
        }
        UnitPrice unitPrice = new UnitPrice();
        for (String str2 : str.split(",|\\|")) {
            String strTrim3 = str2.trim();
            if (!strTrim3.equals(VariableScope.nullOrMissingString)) {
                String[] strArrSplit = strTrim3.split("=|:");
                if (strArrSplit.length == 1) {
                    strTrim = "credits";
                    strTrim2 = strArrSplit[0];
                } else if (strArrSplit.length == 2) {
                    strTrim = strArrSplit[0].trim();
                    strTrim2 = strArrSplit[1].trim();
                } else {
                    throw new ConfigParseException("Unknown price format:" + str);
                }
                try {
                    if (strTrim.equals("credits")) {
                        unitPrice.credits = Integer.parseInt(strTrim2);
                    } else if (strTrim.equals("energy")) {
                        unitPrice.energy = Float.parseFloat(strTrim2);
                    } else if (strTrim.equals("hp")) {
                        unitPrice.hp = Float.parseFloat(strTrim2);
                    } else if (strTrim.equals("shield")) {
                        unitPrice.shield = Float.parseFloat(strTrim2);
                    } else if (strTrim.equals("ammo")) {
                        unitPrice.ammo = Integer.parseInt(strTrim2);
                    } else if (strTrim.equals("hasFlag")) {
                        unitPrice.requiredFlags = parseFlagMask(unitPrice.requiredFlags, strTrim2);
                    } else if (strTrim.equals("hasMissingFlag")) {
                        unitPrice.forbiddenFlags = parseFlagMask(unitPrice.forbiddenFlags, strTrim2);
                    } else if (strTrim.equals("setFlag")) {
                        unitPrice.setFlags = parseFlagMask(unitPrice.setFlags, strTrim2);
                    } else if (strTrim.equals("unsetFlag")) {
                        unitPrice.unsetFlags = parseFlagMask(unitPrice.unsetFlags, strTrim2);
                    } else {
                        Resource resourceFindCustomResourceInList = customUnitConfig.findCustomResourceInList(strTrim);
                        if (resourceFindCustomResourceInList != null) {
                            float f = Float.parseFloat(strTrim2);
                            if (unitPrice.resources == EMPTY_RESOURCES) {
                                unitPrice.resources = new StoredResources();
                            }
                            unitPrice.resources.setAmount(resourceFindCustomResourceInList, f);
                        } else {
                            throw new ConfigParseException("Unknown price type:" + strTrim);
                        }
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                    String str3 = "Bad price number:" + strTrim2 + " in " + str;
                    if (0 != 0) {
                        str3 = str3 + " (Hint: A whole number was expected)";
                    }
                    throw new ConfigParseException(str3);
                }
            }
        }
        if (unitPrice.resources != EMPTY_RESOURCES) {
            unitPrice.resources.lock();
        }
        if (!unitPrice.hasAnyValue()) {
            return ZERO;
        }
        return unitPrice;
    }

    /* JADX INFO: renamed from: a */
    public int getAffordableCount(BaseUnit baseUnit, boolean z) {
        int iMin = 9999;
        if (!z && this.credits > 0) {
            iMin = Utility.min(9999, (int) (baseUnit.team.credits / ((double) this.credits)));
        }
        if (this.energy > 0.0f) {
            iMin = Utility.min(iMin, (int) (baseUnit.currentEnergy / this.energy));
        }
        if (this.hp > 0.0f) {
            iMin = Utility.min(iMin, (int) (baseUnit.currentHealth / this.hp));
        }
        if (this.shield > 0.0f) {
            iMin = Utility.min(iMin, (int) (baseUnit.shield / this.shield));
        }
        if (this.ammo > 0) {
            iMin = Utility.min(iMin, baseUnit.ammo / this.ammo);
        }
        if (!this.resources.isEmpty()) {
            iMin = Utility.min(iMin, StoredResources.getAffordableCount(this.resources, baseUnit));
        }
        if (!areFlagConditionsMet(baseUnit)) {
            iMin = 0;
        }
        return iMin;
    }

    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    /* JADX INFO: renamed from: b */
    public boolean canAffordScaled(BaseUnit baseUnit, double d) {
        if (this.credits > 0 && !baseUnit.team.hasCredits(((double) this.credits) * d)) {
            return false;
        }
        if (this.energy > 0.0f && baseUnit.currentEnergy < ((double) this.energy) * d) {
            return false;
        }
        if (this.hp > 0.0f && baseUnit.currentHealth < ((double) this.hp) * d) {
            return false;
        }
        if (this.shield > 0.0f && baseUnit.shield < ((double) this.shield) * d) {
            return false;
        }
        if ((this.ammo > 0 && baseUnit.ammo < ((double) this.ammo) * d) || !areFlagConditionsMet(baseUnit)) {
            return false;
        }
        if (!this.resources.isEmpty() && !StoredResources.canAffordScaled(this.resources, baseUnit, d)) {
            return false;
        }
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    /* JADX INFO: renamed from: b */
    public boolean canAfford(BaseUnit baseUnit) {
        if (this.credits > 0 && !baseUnit.team.hasCredits(this.credits)) {
            return false;
        }
        if (this.energy > 0.0f && baseUnit.currentEnergy < this.energy) {
            return false;
        }
        if (this.hp > 0.0f && baseUnit.currentHealth < this.hp) {
            return false;
        }
        if (this.shield > 0.0f && baseUnit.shield < this.shield) {
            return false;
        }
        if ((this.ammo > 0 && baseUnit.ammo < this.ammo) || !areFlagConditionsMet(baseUnit)) {
            return false;
        }
        if (!this.resources.isEmpty() && !StoredResources.canAfford(this.resources, baseUnit)) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: a */
    public boolean transferResources(BaseUnit baseUnit, BaseUnit baseUnit2) {
        boolean z = false;
        if (!this.resources.isEmpty() && StoredResources.transferResources(this.resources, baseUnit, baseUnit2)) {
            z = true;
        }
        return z;
    }

    /* JADX INFO: renamed from: d */
    public static void clampResources(BaseUnit baseUnit) {
        if (baseUnit.currentEnergy < 0.0f) {
            baseUnit.currentEnergy = 0.0f;
        }
        if (baseUnit.currentEnergy > baseUnit.getMaxEnergy()) {
            baseUnit.currentEnergy = baseUnit.getMaxEnergy();
        }
        if (baseUnit.shield < 0.0f) {
            baseUnit.shield = 0.0f;
        }
        if (baseUnit.shield > baseUnit.unitEnergyMax) {
            baseUnit.shield = baseUnit.unitEnergyMax;
        }
        if (baseUnit.currentHealth > baseUnit.maxHealth) {
            baseUnit.currentHealth = baseUnit.maxHealth;
        }
        if (baseUnit.ammo < 0) {
            baseUnit.ammo = 0;
        }
    }

    /* JADX INFO: renamed from: e */
    public void applyUnitFlags(BaseUnit baseUnit) {
        if (this.unsetFlags != 0) {
            baseUnit.unitFlags &= this.unsetFlags ^ (-1);
        }
        if (this.setFlags != 0) {
            baseUnit.unitFlags |= this.setFlags;
        }
    }

    /* JADX INFO: renamed from: c */
    public int modifyFlags(int i) {
        if (this.unsetFlags != 0) {
            i &= this.unsetFlags ^ (-1);
        }
        if (this.setFlags != 0) {
            i |= this.setFlags;
        }
        return i;
    }

    /* JADX INFO: renamed from: a */
    public static boolean isFlagSetAt(int i, int i2) {
        return (i & (1 << i2)) != 0;
    }

    /* JADX INFO: renamed from: f */
    public boolean areFlagConditionsMet(BaseUnit baseUnit) {
        if (this.requiredFlags != 0 && !containsAllFlags(baseUnit.unitFlags, this.requiredFlags)) {
            return false;
        }
        if (this.forbiddenFlags != 0 && hasAnyFlag(baseUnit.unitFlags, this.forbiddenFlags)) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: b */
    public static boolean containsAllFlags(int i, int i2) {
        return (i2 & i) == i2;
    }

    /* JADX INFO: renamed from: c */
    public static boolean hasAnyFlag(int i, int i2) {
        return (i2 & i) != 0;
    }

    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    /* JADX INFO: renamed from: a */
    public void pay(BaseUnit baseUnit) {
        baseUnit.team.credits -= (double) this.credits;
        baseUnit.currentEnergy -= this.energy;
        baseUnit.currentHealth -= this.hp;
        baseUnit.shield -= this.shield;
        baseUnit.ammo -= this.ammo;
        applyUnitFlags(baseUnit);
        if (!this.resources.isEmpty()) {
            StoredResources.payFromUnit(this.resources, baseUnit);
        }
        clampResources(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.custom.price.PriceCondition
    /* JADX INFO: renamed from: a */
    public void payScaled(BaseUnit baseUnit, double d) {
        baseUnit.team.credits -= ((double) this.credits) * d;
        baseUnit.currentEnergy = (float) (((double) baseUnit.currentEnergy) - (((double) this.energy) * d));
        baseUnit.currentHealth = (float) (((double) baseUnit.currentHealth) - (((double) this.hp) * d));
        baseUnit.shield = (float) (((double) baseUnit.shield) - (((double) this.shield) * d));
        baseUnit.ammo = (int) (((double) baseUnit.ammo) - (((double) this.ammo) * d));
        applyUnitFlags(baseUnit);
        if (!this.resources.isEmpty()) {
            StoredResources.payScaledFromUnit(this.resources, baseUnit, d);
        }
        clampResources(baseUnit);
    }

    /* JADX INFO: renamed from: g */
    public void refund(BaseUnit baseUnit) {
        if (this.credits > 0) {
            baseUnit.team.addIncome(this.credits);
        } else {
            baseUnit.team.credits += (double) this.credits;
        }
        baseUnit.currentEnergy += this.energy;
        baseUnit.currentHealth += this.hp;
        baseUnit.shield += this.shield;
        baseUnit.ammo += this.ammo;
        applyUnitFlags(baseUnit);
        if (!this.resources.isEmpty()) {
            StoredResources.addToUnit(this.resources, baseUnit);
        }
        clampResources(baseUnit);
    }

    /* JADX INFO: renamed from: h */
    public void addResources(BaseUnit baseUnit) {
        baseUnit.team.credits += (double) this.credits;
        baseUnit.currentEnergy += this.energy;
        baseUnit.currentHealth += this.hp;
        baseUnit.shield += this.shield;
        baseUnit.ammo += this.ammo;
        applyUnitFlags(baseUnit);
        if (!this.resources.isEmpty()) {
            StoredResources.addToUnit(this.resources, baseUnit);
        }
        clampResources(baseUnit);
    }

    /* JADX INFO: renamed from: a */
    public void addResourcesScaled(BaseUnit baseUnit, double d, boolean z) {
        if (z) {
            baseUnit.team.credits += ((double) this.credits) * d;
        }
        baseUnit.currentEnergy = (float) (((double) baseUnit.currentEnergy) + (((double) this.energy) * d));
        baseUnit.currentHealth = (float) (((double) baseUnit.currentHealth) + (((double) this.hp) * d));
        baseUnit.shield = (float) (((double) baseUnit.shield) + (((double) this.shield) * d));
        baseUnit.ammo = (int) (((double) baseUnit.ammo) + (((double) this.ammo) * d));
        applyUnitFlags(baseUnit);
        if (!this.resources.isEmpty()) {
            StoredResources.addScaledToUnit(this.resources, baseUnit, d);
        }
        clampResources(baseUnit);
    }

    /* JADX INFO: renamed from: c */
    public boolean isZero() {
        if (this == ZERO) {
            return true;
        }
        if (this.credits != 0 || this.energy != 0.0f || this.hp != 0.0f || this.shield != 0.0f || this.ammo != 0 || !this.resources.isEmpty()) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: d */
    public boolean hasAnyValue() {
        if (this == ZERO) {
            return false;
        }
        if (this.credits != 0 || this.energy != 0.0f || this.hp != 0.0f || this.shield != 0.0f || this.ammo != 0 || this.setFlags != 0 || this.unsetFlags != 0 || this.requiredFlags != 0 || this.forbiddenFlags != 0 || !this.resources.isEmpty()) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: e */
    public boolean hasDirectCost() {
        if (this == ZERO) {
            return false;
        }
        if (this.credits != 0 || this.energy != 0.0f || this.hp != 0.0f || this.shield != 0.0f || this.ammo != 0 || this.setFlags != 0 || this.unsetFlags != 0) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public String format(boolean z, boolean z2, int i, boolean z3) {
        TextRenderQueue textRenderQueue = new TextRenderQueue();
        format(textRenderQueue, z, z2, i, z3);
        return textRenderQueue.getText();
    }

    /* JADX INFO: renamed from: a */
    public void format(TextRenderQueue textRenderQueue, boolean z, boolean z2, int i, boolean z3, BaseUnit baseUnit, int i2) {
        formatInternal(textRenderQueue, z, z2, i, z3, baseUnit, i2);
    }

    /* JADX INFO: renamed from: a */
    private void format(TextRenderQueue textRenderQueue, boolean z, boolean z2, int i, boolean z3) {
        formatInternal(textRenderQueue, z, z2, i, z3, null, 0);
    }

    /* JADX INFO: renamed from: b */
    private void formatInternal(TextRenderQueue textRenderQueue, boolean z, boolean z2, int i, boolean z3, BaseUnit baseUnit, int i2) {
        String str;
        if (z) {
            str = "\n";
        } else {
            str = " | ";
        }
        int i3 = 0;
        if (this.credits > 0 && 0 < i) {
            int i4 = AFFORDABLE_COLOR;
            if (baseUnit != null && baseUnit.team.credits < this.credits) {
                i4 = i2;
            }
            textRenderQueue.addColoredTextWithColor("$" + this.credits + str, i4);
            i3 = 0 + 1;
        }
        if (z2) {
            if (this.energy > 0.0f && i3 < i) {
                textRenderQueue.addText(Utility.padString(this.energy) + " energy" + str);
                i3++;
            }
            if (this.hp > 0.0f && i3 < i) {
                textRenderQueue.addText(Utility.padString(this.hp) + " hp" + str);
                i3++;
            }
            if (this.shield > 0.0f && i3 < i) {
                textRenderQueue.addText(Utility.padString(this.shield) + " shield" + str);
                i3++;
            }
            if (this.ammo > 0 && i3 < i) {
                textRenderQueue.addText(Utility.padString(this.ammo) + " ammo" + str);
                i3++;
            }
        }
        if (!this.resources.isEmpty()) {
            this.resources.format(textRenderQueue, z, z2, i - i3, z3, false, baseUnit, i2);
        }
        textRenderQueue.trimLastTextSuffix(str);
    }

    /* JADX INFO: renamed from: i */
    public UnitPrice getMissingCost(BaseUnit baseUnit) {
        UnitPrice unitPrice = new UnitPrice();
        if (this.credits > 0 && baseUnit.team.credits < this.credits) {
            unitPrice.credits = this.credits - ((int) baseUnit.team.credits);
        }
        if (!this.resources.isEmpty()) {
            unitPrice.resources = this.resources.getMissingResources(baseUnit);
        }
        return unitPrice;
    }

    /* JADX INFO: renamed from: a */
    public String getMissingResources(BaseUnit baseUnit, int i, boolean z) {
        String strA;
        String str = null;
        if (this.credits > 0 && 0 < i && baseUnit.team.credits < this.credits) {
            if (0 == 0) {
                str = VariableScope.nullOrMissingString;
            }
            str = str + "credits, ";
            int i2 = 0 + 1;
        }
        if (!this.resources.isEmpty() && (strA = this.resources.getMissingResourceNames(baseUnit, ", ", i, z)) != null) {
            if (str == null) {
                str = VariableScope.nullOrMissingString;
            }
            str = str + strA;
        }
        if (str != null) {
            return Utility.removeSuffix(str, ", ");
        }
        return null;
    }

    @Override // java.lang.Comparable
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compareTo(UnitPrice unitPrice) {
        return this.credits - unitPrice.credits;
    }

    /* JADX INFO: renamed from: a */
    public static void writeNullable(GameOutputStream gameOutputStream, UnitPrice unitPrice) throws IOException {
        gameOutputStream.writeBoolean(unitPrice != null);
        if (unitPrice != null) {
            unitPrice.write(gameOutputStream);
        }
    }

    /* JADX INFO: renamed from: a */
    public void write(GameOutputStream gameOutputStream) throws IOException {
        boolean z = false;
        boolean z2 = false;
        if (this.energy != 0.0f || this.hp != 0.0f || this.shield != 0.0f || this.ammo != 0) {
            z = true;
        }
        if (this.setFlags != 0 || this.unsetFlags != 0 || this.requiredFlags != 0 || this.forbiddenFlags != 0) {
            z = true;
        }
        if (!this.resources.isEmpty()) {
            z2 = true;
        }
        byte b = 0;
        if (z) {
            b = (byte) (0 | 1);
        }
        if (z2) {
            b = (byte) (b | 2);
        }
        gameOutputStream.writeByte(b);
        gameOutputStream.writeInt(this.credits);
        if (z) {
            gameOutputStream.writeFloat(this.energy);
            gameOutputStream.writeFloat(this.hp);
            gameOutputStream.writeFloat(this.shield);
            gameOutputStream.writeInt(this.ammo);
            gameOutputStream.writeInt(this.setFlags);
            gameOutputStream.writeInt(this.unsetFlags);
            gameOutputStream.writeInt(this.requiredFlags);
            gameOutputStream.writeInt(this.forbiddenFlags);
        }
        if (z2) {
            this.resources.write(gameOutputStream);
        }
    }

    /* JADX INFO: renamed from: a */
    public static UnitPrice readNullable(GameInputStream gameInputStream) throws IOException {
        if (gameInputStream.readBoolean()) {
            return read(gameInputStream);
        }
        return null;
    }

    /* JADX INFO: renamed from: b */
    public static UnitPrice read(GameInputStream gameInputStream) throws IOException {
        UnitPrice unitPrice = new UnitPrice();
        byte b = gameInputStream.readByte();
        boolean zB = containsAllFlags(b, 1);
        boolean zB2 = containsAllFlags(b, 2);
        unitPrice.credits = gameInputStream.readInt();
        if (zB) {
            unitPrice.energy = gameInputStream.readFloat();
            unitPrice.hp = gameInputStream.readFloat();
            unitPrice.shield = gameInputStream.readFloat();
            unitPrice.ammo = gameInputStream.readInt();
            unitPrice.setFlags = gameInputStream.readInt();
            unitPrice.unsetFlags = gameInputStream.readInt();
            unitPrice.requiredFlags = gameInputStream.readInt();
            unitPrice.forbiddenFlags = gameInputStream.readInt();
        }
        if (zB2) {
            unitPrice.resources = new StoredResources();
            unitPrice.resources.read(gameInputStream);
        }
        return unitPrice;
    }

    /* JADX INFO: renamed from: b */
    public boolean tryPay(BaseUnit baseUnit, boolean z) {
        if (canAffordWithLag(baseUnit, z)) {
            payWithLag(baseUnit, z);
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: c */
    public boolean canAffordWithLag(BaseUnit baseUnit, boolean z) {
        if (this.credits > 0 && !baseUnit.team.hasCreditsIncludingAntiLagCredit(this.credits)) {
            return false;
        }
        if (z) {
            return LagHidingManager.canAffordWithSnapshots(baseUnit, this);
        }
        return canAfford(baseUnit);
    }

    /* JADX INFO: renamed from: d */
    public void payWithLag(BaseUnit baseUnit, boolean z) {
        baseUnit.team.energy -= (double) this.credits;
        baseUnit.team.teamUnitCount = 0;
        if (z) {
            LagHidingManager.addResourcesToSnapshot(baseUnit, this);
        }
    }

    /* JADX INFO: renamed from: e */
    public void refundWithLag(BaseUnit baseUnit, boolean z) {
        baseUnit.team.energy += (double) this.credits;
        baseUnit.team.teamUnitCount = 0;
        if (z) {
            LagHidingManager.removeResourcesFromSnapshot(baseUnit, this);
        }
    }

    /* JADX INFO: renamed from: b */
    public static boolean pricesEqual(UnitPrice unitPrice, UnitPrice unitPrice2) {
        if (unitPrice2 == unitPrice) {
            return true;
        }
        if (unitPrice2 == null || unitPrice == null) {
            return false;
        }
        return unitPrice2.equalsCost(unitPrice);
    }

    /* JADX INFO: renamed from: b */
    public boolean equalsCost(UnitPrice unitPrice) {
        if (this.credits != unitPrice.credits || this.hp != unitPrice.hp || this.shield != unitPrice.shield || this.ammo != unitPrice.ammo || this.resources.isEmpty() != unitPrice.resources.isEmpty()) {
            return false;
        }
        if (!this.resources.isEmpty() && !unitPrice.resources.isEmpty() && !this.resources.contentEquals(unitPrice.resources)) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: c */
    public boolean overlapsCost(UnitPrice unitPrice) {
        if (this.credits > 0 && unitPrice.credits > 0) {
            return true;
        }
        if (this.hp > 0.0f && unitPrice.hp > 0.0f) {
            return true;
        }
        if (this.shield > 0.0f && unitPrice.shield > 0.0f) {
            return true;
        }
        if (this.ammo > 0 && unitPrice.ammo > 0) {
            return true;
        }
        if (!this.resources.isEmpty() && !unitPrice.resources.isEmpty() && this.resources.overlaps(unitPrice.resources)) {
            return true;
        }
        return false;
    }
}
