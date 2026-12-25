package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.as */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/as.class */
public class UnitStats implements Cloneable {
    /* JADX INFO: renamed from: a */
    public boolean isShared;

    /* JADX INFO: renamed from: b */
    public float mass;

    /* JADX INFO: renamed from: c */
    public int maxHp;

    /* JADX INFO: renamed from: d */
    public float maxEnergy;

    /* JADX INFO: renamed from: e */
    public float shootDelayMultiplier = 1.0f;

    /* JADX INFO: renamed from: f */
    public float shootDamageMultiplier = 1.0f;

    /* JADX INFO: renamed from: g */
    public int maxShield;

    /* JADX INFO: renamed from: h */
    public float shieldRegen;

    /* JADX INFO: renamed from: i */
    public float maxAttackRange;

    /* JADX INFO: renamed from: j */
    public float moveSpeed;

    /* JADX INFO: renamed from: k */
    public float maxTurnSpeed;

    /* JADX INFO: renamed from: l */
    public float armour;
    public boolean isVisibleToEnemies;

    /* JADX INFO: renamed from: n */
    public int fogOfWarSightRange;

    /* JADX INFO: renamed from: o */
    public int nanoRange;

    /* JADX INFO: renamed from: p */
    public float selfRegenRate;

    /* JADX INFO: renamed from: q */
    public float targetHeight;

    /* JADX INFO: renamed from: r */
    public float nanoFactorySpeed;
    /* JADX INFO: renamed from: s */
    static LinkedHashMap<String, CustomUnitDataField> fieldsByName = new LinkedHashMap();
    /* JADX INFO: renamed from: t */
    static LinkedHashMap<String, CustomUnitDataField> statsFieldsByName;

    public UnitStats(boolean z) {
        this.isShared = z;
    }

    /* JADX INFO: renamed from: a */
    public static VariableScope.CachedWriter createWriter(String str, CustomUnitConfig customUnitConfig, String str2, String str3) {
        try {
            return VariableScope.CachedWriter.create(str, new CustomDataWriterFactory(customUnitConfig));
        } catch (ConfigParseException e) {
            throw new RuntimeException("[" + str2 + "]" + str3 + ": " + e.getMessage(), e);
        }
    }

    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public UnitStats clone() {
        try {
            UnitStats unitStats = (UnitStats) super.clone();
            unitStats.isShared = false;
            return unitStats;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    /* JADX INFO: renamed from: a */
    static void registerField(LinkedHashMap linkedHashMap, CustomUnitDataField customUnitDataField) {
        linkedHashMap.put(customUnitDataField.b, customUnitDataField);
    }

    static {
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "mass") { // from class: com.corrodinggames.rts.game.units.custom.as.1
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.mass;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.mass = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "maxenergy") { // from class: com.corrodinggames.rts.game.units.custom.as.12
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.maxEnergy;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.maxEnergy = (float) d;
            }
        });
        registerField(fieldsByName, new UnitDataField(fieldsByName.size(), "energy") { // from class: com.corrodinggames.rts.game.units.custom.as.13
            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            /* JADX INFO: renamed from: a */
            public double getValue(CustomUnit customUnit) {
                return customUnit.currentEnergy;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            /* JADX INFO: renamed from: b */
            public void setCustomUnitValue(CustomUnit customUnit, double d) {
                customUnit.currentEnergy = (float) d;
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.UnitDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            /* JADX INFO: renamed from: a */
            public void setValue(CustomUnit customUnit, double d) {
                super.setValue(customUnit, d);
                customUnit.currentEnergy = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "maxhp") { // from class: com.corrodinggames.rts.game.units.custom.as.14
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.maxHp;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.maxHp = (int) d;
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.UnitStatsDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            /* JADX INFO: renamed from: a */
            public void setValue(CustomUnit customUnit, double d) {
                super.setValue(customUnit, d);
                customUnit.maxHealth = (float) d;
            }
        });
        registerField(fieldsByName, new UnitDataField(fieldsByName.size(), "hp") { // from class: com.corrodinggames.rts.game.units.custom.as.15
            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            /* JADX INFO: renamed from: a */
            public double getValue(CustomUnit customUnit) {
                return customUnit.currentHealth;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            /* JADX INFO: renamed from: b */
            public void setCustomUnitValue(CustomUnit customUnit, double d) {
                customUnit.currentHealth = (float) d;
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.UnitDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            /* JADX INFO: renamed from: a */
            public void setValue(CustomUnit customUnit, double d) {
                super.setValue(customUnit, d);
                customUnit.setHealth((float) d);
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "maxshield") { // from class: com.corrodinggames.rts.game.units.custom.as.16
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.maxShield;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.maxShield = (int) d;
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.UnitStatsDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            /* JADX INFO: renamed from: a */
            public void setValue(CustomUnit customUnit, double d) {
                super.setValue(customUnit, d);
                customUnit.unitEnergyMax = (float) d;
            }
        });
        registerField(fieldsByName, new UnitDataField(fieldsByName.size(), "shield") { // from class: com.corrodinggames.rts.game.units.custom.as.17
            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            /* JADX INFO: renamed from: a */
            public double getValue(CustomUnit customUnit) {
                return customUnit.shield;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitDataField
            /* JADX INFO: renamed from: b */
            public void setCustomUnitValue(CustomUnit customUnit, double d) {
                customUnit.shield = (float) d;
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.UnitDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            /* JADX INFO: renamed from: a */
            public void setValue(CustomUnit customUnit, double d) {
                super.setValue(customUnit, d);
                customUnit.shield = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "shieldregen") { // from class: com.corrodinggames.rts.game.units.custom.as.18
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.shieldRegen;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.shieldRegen = (float) d;
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.UnitStatsDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            /* JADX INFO: renamed from: a */
            public void setValue(CustomUnit customUnit, double d) {
                super.setValue(customUnit, d);
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "armour") { // from class: com.corrodinggames.rts.game.units.custom.as.19
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.armour;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.armour = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "maxattackrange") { // from class: com.corrodinggames.rts.game.units.custom.as.2
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.maxAttackRange;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.maxAttackRange = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "shootdelaymultiplier") { // from class: com.corrodinggames.rts.game.units.custom.as.3
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.shootDelayMultiplier;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.shootDelayMultiplier = (float) d;
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.UnitStatsDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            /* JADX INFO: renamed from: a */
            public void setValue(CustomUnit customUnit, double d) {
                super.setValue(customUnit, d);
                customUnit.clampMovementLevelRotations();
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "shootdamagemultiplier") { // from class: com.corrodinggames.rts.game.units.custom.as.4
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.shootDamageMultiplier;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.shootDamageMultiplier = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "movespeed") { // from class: com.corrodinggames.rts.game.units.custom.as.5
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.moveSpeed;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.moveSpeed = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "maxturnspeed") { // from class: com.corrodinggames.rts.game.units.custom.as.6
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.maxTurnSpeed;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.maxTurnSpeed = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "fogofwarsightrange") { // from class: com.corrodinggames.rts.game.units.custom.as.7
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.fogOfWarSightRange;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.fogOfWarSightRange = (int) d;
            }

            @Override
            // com.corrodinggames.rts.game.units.custom.UnitStatsDataField, com.corrodinggames.rts.game.units.custom.CustomUnitDataField
            /* JADX INFO: renamed from: a */
            public void setValue(CustomUnit customUnit, double d) {
                int iS = customUnit.getFogOfWarSightRange();
                super.setValue(customUnit, d);
                if (customUnit.getFogOfWarSightRange() > iS && !customUnit.needsRecalculation) {
                    customUnit.updateFogVisibility(false);
                }
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "nanorange") { // from class: com.corrodinggames.rts.game.units.custom.as.8
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.nanoRange;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.nanoRange = (int) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "selfregenrate") { // from class: com.corrodinggames.rts.game.units.custom.as.9
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.selfRegenRate;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.selfRegenRate = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "targetHeight") { // from class: com.corrodinggames.rts.game.units.custom.as.10
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.targetHeight;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.targetHeight = (float) d;
            }
        });
        registerField(fieldsByName, new UnitStatsDataField(fieldsByName.size(), "nanoFactorySpeed") { // from class: com.corrodinggames.rts.game.units.custom.as.11
            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public double getValue(UnitStats unitStats) {
                return unitStats.nanoFactorySpeed;
            }

            @Override // com.corrodinggames.rts.game.units.custom.UnitStatsDataField
            /* JADX INFO: renamed from: a */
            public void setValue(UnitStats unitStats, double d) {
                unitStats.nanoFactorySpeed = (float) d;
            }
        });
        statsFieldsByName = new LinkedHashMap();
        for (String str : fieldsByName.keySet()) {
            if (!str.equals(str.toLowerCase(Locale.ROOT))) {
                throw new RuntimeException(str);
            }
            CustomUnitDataField customUnitDataField = (CustomUnitDataField) fieldsByName.get(str);
            if (!customUnitDataField.isStoredOnCustomUnit()) {
                statsFieldsByName.put(str, customUnitDataField);
            }
        }
    }

    /* JADX INFO: renamed from: b */
    public UnitStats copy() {
        UnitStats unitStatsClone = clone();
        unitStatsClone.isShared = false;
        return unitStatsClone;
    }

    /* JADX INFO: renamed from: a */
    public static CustomUnitDataField getFieldByIndex(int i) {
        for (CustomUnitDataField customUnitDataField : fieldsByName.values()) {
            if (i == customUnitDataField.a) {
                return customUnitDataField;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public static void syncFields(CustomUnit customUnit, UnitStats unitStats, CustomUnitDataField[] customUnitDataFieldArr) {
        for (CustomUnitDataField customUnitDataField : customUnitDataFieldArr) {
            double dA = customUnitDataField.getValue(customUnit, customUnit.y);
            double dA2 = customUnitDataField.getValue(customUnit, unitStats);
            if (dA != dA2) {
                customUnit.ensureOwnUnitStats();
                customUnitDataField.setValue(customUnit, dA2);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static void syncStatsFieldsFromConfig(CustomUnit customUnit, UnitStats unitStats, CustomUnitConfig customUnitConfig) {
        if (!(unitStats != customUnitConfig.unitStats)) {
            return;
        }
        Iterator it = statsFieldsByName.keySet().iterator();
        while (it.hasNext()) {
            CustomUnitDataField customUnitDataField = (CustomUnitDataField) statsFieldsByName.get((String) it.next());
            double dA = customUnitDataField.getValue(customUnit, customUnitConfig.unitStats);
            double dA2 = customUnitDataField.getValue(customUnit, unitStats);
            if (dA != dA2) {
                customUnit.ensureOwnUnitStats();
                customUnitDataField.setValue(customUnit, dA2);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static void saveToStream(UnitStats unitStats, CustomUnit customUnit, GameOutputStream gameOutputStream) throws IOException {
        CustomUnitConfig customUnitConfig = customUnit.unitConfig;
        if (!(unitStats != customUnitConfig.unitStats)) {
            gameOutputStream.writeBoolean(true);
            return;
        }
        gameOutputStream.writeBoolean(false);
        short s2 = 0;
        Iterator it = statsFieldsByName.keySet().iterator();
        while (it.hasNext()) {
            CustomUnitDataField customUnitDataField = (CustomUnitDataField) statsFieldsByName.get((String) it.next());
            if (customUnitDataField.getValue(customUnit, customUnitConfig.unitStats) != customUnitDataField.getValue(customUnit, unitStats)) {
                s2 = (short) (s2 + 1);
            }
        }
        gameOutputStream.writeShort(s2);
        int i = 0;
        Iterator it2 = statsFieldsByName.keySet().iterator();
        while (it2.hasNext()) {
            CustomUnitDataField customUnitDataField2 = (CustomUnitDataField) statsFieldsByName.get((String) it2.next());
            double dA = customUnitDataField2.getValue(customUnit, customUnitConfig.unitStats);
            double dA2 = customUnitDataField2.getValue(customUnit, unitStats);
            if (dA != dA2) {
                i++;
                if (s2 < i) {
                    throw new IOException("numberOfChangedFields>fieldsWritten: " + ((int) s2) + ">" + i);
                }
                gameOutputStream.writeShort((short) customUnitDataField2.a);
                gameOutputStream.writeDouble(dA2);
                gameOutputStream.writeDouble(dA);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static void loadFromStream(CustomUnit customUnit, GameInputStream gameInputStream, int i) throws IOException {
        CustomUnitConfig customUnitConfig = customUnit.unitConfig;
        if (gameInputStream.readBoolean()) {
            return;
        }
        short shortValue = gameInputStream.readShortValue();
        for (int i2 = 0; i2 < shortValue; i2++) {
            short shortValue2 = gameInputStream.readShortValue();
            double d = gameInputStream.readDouble();
            gameInputStream.readDouble();
            CustomUnitDataField customUnitDataFieldA = getFieldByIndex(shortValue2);
            if (customUnitDataFieldA == null) {
                throw new IOException("Field " + ((int) shortValue2) + " doesn't exist");
            }
            customUnit.ensureOwnUnitStats();
            customUnitDataFieldA.setValue(customUnit, d);
        }
    }

    /* JADX INFO: renamed from: a */
    public static CustomUnitDataField[] parseFields(IniFile iniFile, String str, String str2, CustomUnitDataField[] customUnitDataFieldArr) {
        try {
            return parseFields(iniFile.getString(str, str2, (String) null), customUnitDataFieldArr);
        } catch (RuntimeException e) {
            throw new RuntimeException("[" + str + "]" + str2 + ": " + e.getMessage(), e);
        }
    }

    /* JADX INFO: renamed from: a */
    public static CustomUnitDataField[] parseFields(String str, CustomUnitDataField[] customUnitDataFieldArr) {
        if (str == null) {
            return customUnitDataFieldArr;
        }
        ArrayList arrayList = new ArrayList();
        for (String str2 : Utility.splitByChar(str, ',')) {
            String lowerCase = str2.trim().toLowerCase(Locale.ROOT);
            CustomUnitDataField customUnitDataField = (CustomUnitDataField) statsFieldsByName.get(lowerCase);
            if (arrayList.contains(customUnitDataField)) {
                throw new RuntimeException("Value: " + lowerCase + " is repeated");
            }
            if (customUnitDataField == null) {
                String str3 = VariableScope.nullOrMissingString;
                for (String str4 : statsFieldsByName.keySet()) {
                    if (!str3.equals(VariableScope.nullOrMissingString)) {
                        str3 = str3 + ", ";
                    }
                    str3 = str3 + str4;
                }
                throw new RuntimeException("Unknown value: " + lowerCase + " (Expected: " + Utility.truncateWithEllipsis(str3, 100) + ")");
            }
            arrayList.add(customUnitDataField);
        }
        return (CustomUnitDataField[]) arrayList.toArray(new CustomUnitDataField[0]);
    }
}
