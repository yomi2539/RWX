package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import com.corrodinggames.rts.gameFramework.utility.StringUtils;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.bi */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/bi.class */
public class UnitSpawnList {
    /* JADX INFO: renamed from: a */
    FastArrayList<UnitSpawnEntry> entries;
    /* JADX INFO: renamed from: b */
    public static final ProjectileSpawnCallback spawnCallback = new ProjectileSpawnCallback();

    /* JADX INFO: renamed from: a */
    public static UnitSpawnList load(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2, UnitSpawnList unitSpawnList) throws ConfigParseException {
        String string = iniFile.getString(str, str2, null);
        if (string == null) {
            return unitSpawnList;
        }
        return load(customUnitConfig, string, str, str2, false);
    }

    /* JADX INFO: renamed from: a */
    public static UnitSpawnList load(CustomUnitConfig customUnitConfig, String str, String str2, String str3, boolean z) throws ConfigParseException {
        if (customUnitConfig == null) {
            throw new RuntimeException("meta==null");
        }
        return parse(customUnitConfig, str, str2, str3, z);
    }

    /* JADX INFO: renamed from: b */
    public static UnitSpawnList parse(CustomUnitConfig customUnitConfig, String str, String str2, String str3, boolean z) throws ConfigParseException {
        int iA;
        UnitSpawnList unitSpawnList = new UnitSpawnList();
        if (str == null || VariableScope.nullOrMissingString.equals(str) || "NONE".equalsIgnoreCase(str)) {
            return unitSpawnList;
        }
        if (customUnitConfig == null) {
            throw new ConfigParseException("meta required");
        }
        Iterator it = StringUtils.splitOutsideBrackets(str, ",", false).iterator();
        while (it.hasNext()) {
            String strTrim = ((String) it.next()).trim();
            if (!VariableScope.nullOrMissingString.equals(strTrim)) {
                String strTrim2 = null;
                if (strTrim.contains("(") && strTrim.contains(")")) {
                    String[] strArrSplit = strTrim.split("\\(");
                    if (strArrSplit.length != 2) {
                        throw new ConfigParseException("[" + str2 + "]" + str3 + " UnitList: Unexpected format for '" + strTrim + "' of " + str);
                    }
                    strTrim = strArrSplit[0];
                    strTrim2 = strArrSplit[1].trim();
                }
                String[] strArrSplit2 = strTrim.split("\\*");
                String str4 = strArrSplit2[0];
                int i = 1;
                if (strArrSplit2.length >= 2) {
                    i = Integer.parseInt(strArrSplit2[1]);
                }
                UnitSpawnEntry unitSpawnEntry = new UnitSpawnEntry(customUnitConfig.createProjectileReference(str4, str3, str2));
                if (unitSpawnList.entries == null) {
                    unitSpawnList.entries = new FastArrayList();
                }
                unitSpawnEntry.count = i;
                if (strTrim2 != null) {
                    if (!strTrim2.endsWith(")")) {
                        throw new ConfigParseException("[" + str2 + "]" + str3 + " UnitList: Expected ')' in '" + strTrim + "' of " + str);
                    }
                    for (String str5 : strTrim2.substring(0, strTrim2.length() - 1).split("\\,")) {
                        if (!str5.trim().equals(VariableScope.nullOrMissingString)) {
                            String[] strArrSplit3 = str5.split("\\=");
                            if (strArrSplit3.length != 2) {
                                throw new RuntimeException("[" + str2 + "]" + str3 + " UnitList: Unexpected key format for '" + strTrim + "' of " + str);
                            }
                            String strTrim3 = strArrSplit3[0].trim();
                            String strTrim4 = strArrSplit3[1].trim();
                            if (strTrim3.equalsIgnoreCase("spawnChance")) {
                                unitSpawnEntry.spawnChance = IniFile.parseFloat(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("maxSpawnLimit")) {
                                unitSpawnEntry.maxSpawnLimit = IniFile.parseInt(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("recursionLimit")) {
                                unitSpawnEntry.recursionLimit = IniFile.parseInt(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("offsetX") || strTrim3.equalsIgnoreCase("xOffsetAbsolute")) {
                                unitSpawnEntry.offsetX = IniFile.parseFloat(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("offsetY") || strTrim3.equalsIgnoreCase("yOffsetAbsolute")) {
                                unitSpawnEntry.offsetY = IniFile.parseFloat(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("xOffsetRelative")) {
                                unitSpawnEntry.xOffsetRelative = IniFile.parseFloat(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("yOffsetRelative")) {
                                unitSpawnEntry.yOffsetRelative = IniFile.parseFloat(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("offsetRandomXY")) {
                                float f = IniFile.parseFloat(str2, str3, strTrim4);
                                unitSpawnEntry.offsetRandomX = f;
                                unitSpawnEntry.offsetRandomY = f;
                            } else if (strTrim3.equalsIgnoreCase("offsetRandomX")) {
                                unitSpawnEntry.offsetRandomX = IniFile.parseFloat(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("offsetRandomY")) {
                                unitSpawnEntry.offsetRandomY = IniFile.parseFloat(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("offsetHeight")) {
                                unitSpawnEntry.offsetHeight = IniFile.parseFloat(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("offsetRandomDir")) {
                                unitSpawnEntry.offsetRandomDir = IniFile.parseFloat(str2, str3, strTrim4);
                            } else if (strTrim3.equalsIgnoreCase("offsetDir")) {
                                unitSpawnEntry.offsetDir = IniFile.parseFloat(str2, str3, strTrim4);
                            } else {
                                throw new ConfigParseException("[" + str2 + "]" + str3 + " ProjectileList: Unknown parameter '" + strTrim3 + "' for '" + strTrim + "' of " + str);
                            }
                        }
                    }
                }
                unitSpawnList.entries.add(unitSpawnEntry);
            }
        }
        if (z && (iA = unitSpawnList.getTotalCount()) > 1) {
            throw new ConfigParseException("[" + str2 + "]" + str3 + " Too many units: " + iA + ", only single unit is allowed here");
        }
        return unitSpawnList;
    }

    /* JADX INFO: renamed from: a */
    public int getTotalCount() {
        if (this.entries == null || this.entries.size() == 0) {
            return 0;
        }
        int i = 0;
        Iterator it = this.entries.iterator();
        while (it.hasNext()) {
            i += ((UnitSpawnEntry) it.next()).count;
        }
        return i;
    }

    /* JADX INFO: renamed from: a */
    public void spawn(float f, float f2, float f3, float f4, BaseUnit baseUnit, FastArrayList fastArrayList, boolean z, int i, Projectile projectile, BaseUnit baseUnit2) {
        if (this.entries == null || this.entries.size() == 0) {
            return;
        }
        int i2 = 0;
        int i3 = 0;
        if (baseUnit == null) {
            GameEngine.log("projectile spawn At: Skipping, source unit required");
            return;
        }
        for (UnitSpawnEntry unitSpawnEntry : this.entries) {
            CustomProjectileTemplate customProjectileTemplateF = unitSpawnEntry.projectileRef.getProjectile();
            if (customProjectileTemplateF == null) {
                GameEngine.log("projectile spawn At: Skipping, projectileType==null");
            } else {
                for (int i4 = 0; i4 < unitSpawnEntry.count; i4++) {
                    i3++;
                    if ((unitSpawnEntry.spawnChance >= 1.0f || Utility.getDeterministicRandomFloat(baseUnit, 0.0f, 1.0f, i3) <= unitSpawnEntry.spawnChance) && i2 < unitSpawnEntry.maxSpawnLimit && i <= unitSpawnEntry.recursionLimit) {
                        float fCopyStream = f + unitSpawnEntry.offsetX;
                        float fCopyStream2 = f2 + unitSpawnEntry.offsetY;
                        float f5 = f3 + unitSpawnEntry.offsetHeight;
                        float fCopyStream3 = f4 + unitSpawnEntry.offsetDir;
                        if (unitSpawnEntry.offsetRandomDir != 0.0f) {
                            fCopyStream3 += Utility.getDeterministicRandomFloat(baseUnit, -unitSpawnEntry.offsetRandomDir, unitSpawnEntry.offsetRandomDir, (i3 * 4) + 3);
                        }
                        if (unitSpawnEntry.offsetRandomX != 0.0f) {
                            fCopyStream += Utility.getDeterministicRandomFloat(baseUnit, -unitSpawnEntry.offsetRandomX, unitSpawnEntry.offsetRandomX, (i3 * 2) + 1);
                        }
                        if (unitSpawnEntry.offsetRandomY != 0.0f) {
                            fCopyStream2 += Utility.getDeterministicRandomFloat(baseUnit, -unitSpawnEntry.offsetRandomY, unitSpawnEntry.offsetRandomY, (i3 * 3) + 2);
                        }
                        if (unitSpawnEntry.xOffsetRelative != 0.0f || unitSpawnEntry.yOffsetRelative != 0.0f) {
                            float fFastCos = Utility.fastCos(f4);
                            float fFastSin = Utility.fastSin(f4);
                            float f6 = unitSpawnEntry.xOffsetRelative;
                            float f7 = unitSpawnEntry.yOffsetRelative;
                            fCopyStream += (fFastCos * f7) - (fFastSin * f6);
                            fCopyStream2 += (fFastSin * f7) + (fFastCos * f6);
                        }
                        Projectile projectileA = CustomUnit.createProjectile(baseUnit, -1, customProjectileTemplateF, fCopyStream, fCopyStream2, f5, fCopyStream3);
                        projectileA.depth = i;
                        if (projectile != null && baseUnit != null) {
                            customProjectileTemplateF.setupTarget(baseUnit, projectileA, projectile.targetUnit, projectile.targetX, projectile.targetY, -1.0f);
                        }
                        notifySpawn(projectileA, unitSpawnEntry, baseUnit, projectile, baseUnit2);
                        i2++;
                        if (fastArrayList != null) {
                            fastArrayList.add(projectileA);
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void notifySpawn(Projectile projectile, UnitSpawnEntry unitSpawnEntry, BaseUnit baseUnit, Projectile projectile2, BaseUnit baseUnit2) {
        GameEngine gameEngine = GameEngine.getInstance();
        spawnCallback.spawnedProjectile = projectile;
        spawnCallback.spawnEntry = unitSpawnEntry;
        spawnCallback.spawnerUnit = baseUnit;
        spawnCallback.sourceProjectile = projectile2;
        spawnCallback.sourceUnit = baseUnit2;
        gameEngine.unitSpatialIndex.queryCircleWithFilter(projectile.posX, projectile.posY, 100.0f, null, 0.0f, spawnCallback);
    }
}
