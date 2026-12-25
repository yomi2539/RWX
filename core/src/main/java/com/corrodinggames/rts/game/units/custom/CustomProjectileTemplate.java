package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.ProjectileTemplate;
import com.corrodinggames.rts.game.UnitFilter;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import io.github.rwx.geometry.PointF;
import io.github.rwx.render.canvas.ArgbColor;

import java.io.IOException;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.bh */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/bh.class */
public class CustomProjectileTemplate extends ProjectileTemplate {

    /* JADX INFO: renamed from: bh */
    public String projectileName;

    /* JADX INFO: renamed from: bi */
    public int projectileId;

    /* JADX INFO: renamed from: bj */
    public CustomUnitConfig customUnitConfig;

    public String renderExtensionId;
    public String renderExtensionVariant;
    public String projectileObserverId;
    public String projectileObserverVariant;
    public boolean reuseAcrossTurrets;

    /* JADX INFO: renamed from: a */
    public static void load(CustomProjectileTemplate customProjectileTemplate, CustomUnitConfig customUnitConfig, IniFile iniFile, String str) throws ConfigParseException {
        Integer logicBooleanUnit = iniFile.getInt(str, "directDamage", (Integer) null);
        Integer logicBooleanUnit2 = iniFile.getInt(str, "areaDamage", (Integer) null);
        if (logicBooleanUnit == null && logicBooleanUnit2 == null) {
            throw new RuntimeException("[" + str + "]: directDamage or areaDamage must be set");
        }
        customProjectileTemplate.targetGround = iniFile.getBoolean(str, "targetGround", Boolean.valueOf(customProjectileTemplate.targetGround)).booleanValue();
        customProjectileTemplate.targetGroundIncludeTargetHeight = iniFile.getBoolean(str, "targetGround_includeTargetHeight", Boolean.valueOf(customProjectileTemplate.targetGroundIncludeTargetHeight)).booleanValue();
        Integer logicBooleanUnit3 = iniFile.getInt(str, "areaRadius", (Integer) null);
        if (logicBooleanUnit3 != null) {
            customProjectileTemplate.areaRadius = logicBooleanUnit3.intValue();
        }
        customProjectileTemplate.directDamage = iniFile.getInt(str, "directDamage", Integer.valueOf(customProjectileTemplate.directDamage)).intValue();
        customProjectileTemplate.areaDamage = iniFile.getInt(str, "areaDamage", Integer.valueOf(customProjectileTemplate.areaDamage)).intValue();
        customProjectileTemplate.killParentOnHit = iniFile.getBoolean(str, "interceptProjectile_removeTargetLifeOnly", Boolean.valueOf(customProjectileTemplate.killParentOnHit)).booleanValue();
        customProjectileTemplate.fullSplashDamage = iniFile.getBoolean(str, "areaDamageNoFalloff", Boolean.valueOf(customProjectileTemplate.fullSplashDamage)).booleanValue();
        customProjectileTemplate.areaIgnoreUnitsCloserThan = iniFile.getFloat(str, "areaIgnoreUnitsCloserThan", Float.valueOf(customProjectileTemplate.areaIgnoreUnitsCloserThan)).floatValue();
        customProjectileTemplate.splashRadiusBonus = iniFile.getBoolean(str, "areaRadiusFromEdge", Boolean.valueOf(customProjectileTemplate.splashRadiusBonus)).booleanValue();
        if ("only-ignoreEnemy".equalsIgnoreCase(iniFile.getString(str, "friendlyFire", (String) null))) {
            customProjectileTemplate.friendlyFireOnlyIgnoreEnemy = true;
        } else {
            Boolean bool = iniFile.getBoolean(str, "friendlyFire", (Boolean) null);
            if (bool != null) {
                customProjectileTemplate.friendlyFireOnlyIgnoreEnemy = false;
                customProjectileTemplate.friendlyFire = bool.booleanValue();
            }
        }
        customProjectileTemplate.areaHitAirAndLandAtSameTime = iniFile.getBoolean(str, "areaHitAirAndLandAtSameTime", Boolean.valueOf(customProjectileTemplate.areaHitAirAndLandAtSameTime)).booleanValue();
        customProjectileTemplate.areaHitUnderwaterAlways = iniFile.getBoolean(str, "areaHitUnderwaterAlways", Boolean.valueOf(customProjectileTemplate.areaHitUnderwaterAlways)).booleanValue();
        customProjectileTemplate.deflectionPower = iniFile.getFloat(str, "deflectionPower", Float.valueOf(customProjectileTemplate.deflectionPower)).floatValue();
        customProjectileTemplate.nukeWeapon = iniFile.getBoolean(str, "nukeWeapon", Boolean.valueOf(customProjectileTemplate.nukeWeapon)).booleanValue();
        customProjectileTemplate.shouldRevealFog = iniFile.getBoolean(str, "shouldRevealFog", Boolean.valueOf(customProjectileTemplate.shouldRevealFog)).booleanValue();
        customProjectileTemplate.alwaysVisibleInFog = iniFile.getBoolean(str, "alwaysVisibleInFog", Boolean.valueOf(customProjectileTemplate.alwaysVisibleInFog)).booleanValue();
        customProjectileTemplate.life = iniFile.getFloatStrict(str, "life").floatValue();
        customProjectileTemplate.delayedStartTimer = iniFile.getTime(str, "delayedStartTimer", Float.valueOf(0.0f)).floatValue();
        customProjectileTemplate.speed = iniFile.getFloat(str, "speed", Float.valueOf(customProjectileTemplate.speed)).floatValue();
        customProjectileTemplate.frame = iniFile.getShort(str, "frame", Short.valueOf(customProjectileTemplate.frame)).shortValue();
        customProjectileTemplate.drawType = iniFile.getShort(str, "drawType", Short.valueOf(customProjectileTemplate.drawType)).shortValue();
        customProjectileTemplate.shadowFrame = iniFile.getShort(str, "shadowFrame", Short.valueOf(customProjectileTemplate.shadowFrame)).shortValue();
        Texture textureA = customUnitConfig.loadTexture(iniFile, str, "image");
        if (textureA != null) {
            customProjectileTemplate.image = textureA;
        }
        Texture textureA2 = customUnitConfig.loadTexture(iniFile, str, "shadowImage");
        if (textureA2 != null) {
            customProjectileTemplate.shadowImage = textureA2;
        }
        customProjectileTemplate.beamImageOffsetRate = iniFile.getFloat(str, "beamImageOffsetRate", Float.valueOf(customProjectileTemplate.beamImageOffsetRate)).floatValue();
        Texture textureA3 = customUnitConfig.loadTexture(iniFile, str, "beamImage");
        if (textureA3 != null) {
            customProjectileTemplate.beamImage = textureA3;
            customProjectileTemplate.hasBeamImage = true;
            if (textureA3.q < 20 && !GameEngine.isDedicatedServer()) {
                throw new RuntimeException("beamImage height must currently be 20 pixels or greater (performance when tiling)");
            }
        }
        Texture textureA4 = customUnitConfig.loadTexture(iniFile, str, "beamImageStart");
        if (textureA4 != null) {
            customProjectileTemplate.beamImageStart = textureA4;
            if (textureA3 == null) {
                throw new RuntimeException("beamImageStart requires beamImage to be set");
            }
        }
        customProjectileTemplate.beamImageStartRotated = iniFile.getBoolean(str, "beamImageStartRotated", (Boolean) false).booleanValue();
        Texture textureA5 = customUnitConfig.loadTexture(iniFile, str, "beamImageEnd");
        if (textureA5 != null) {
            customProjectileTemplate.beamImageEnd = textureA5;
            if (textureA3 == null) {
                throw new RuntimeException("beamImageEnd requires beamImage to be set");
            }
        }
        customProjectileTemplate.beamImageEndRotated = iniFile.getBoolean(str, "beamImageEndRotated", (Boolean) false).booleanValue();
        customProjectileTemplate.invisible = iniFile.getBoolean(str, "invisible", Boolean.valueOf(customProjectileTemplate.invisible)).booleanValue();
        customProjectileTemplate.initialUnguidedSpeedHeight = iniFile.getFloat(str, "initialUnguidedSpeedHeight", Float.valueOf(customProjectileTemplate.initialUnguidedSpeedHeight)).floatValue();
        customProjectileTemplate.initialUnguidedSpeedX = iniFile.getFloat(str, "initialUnguidedSpeedX", Float.valueOf(customProjectileTemplate.initialUnguidedSpeedX)).floatValue();
        customProjectileTemplate.initialUnguidedSpeedY = iniFile.getFloat(str, "initialUnguidedSpeedY", Float.valueOf(customProjectileTemplate.initialUnguidedSpeedY)).floatValue();
        customProjectileTemplate.gravity = iniFile.getFloat(str, "gravity", Float.valueOf(customProjectileTemplate.gravity)).floatValue();
        customProjectileTemplate.trueGravity = iniFile.getFloat(str, "trueGravity", Float.valueOf(customProjectileTemplate.trueGravity)).floatValue();
        customProjectileTemplate.instant = iniFile.getBoolean(str, "instant", Boolean.valueOf(customProjectileTemplate.instant)).booleanValue();
        customProjectileTemplate.instantReuseLast = iniFile.getBoolean(str, "instantReuseLast", Boolean.valueOf(customProjectileTemplate.instantReuseLast)).booleanValue();
        customProjectileTemplate.instantReuseLastAlsoChangeTurretAim = iniFile.getBoolean(str, "instantReuseLast_alsoChangeTurretAim", Boolean.valueOf(customProjectileTemplate.instantReuseLastAlsoChangeTurretAim)).booleanValue();
        customProjectileTemplate.reuseAcrossTurrets = iniFile.getBoolean(
                str,
                "instantReuseLast_acrossTurrets",
                Boolean.valueOf(customProjectileTemplate.reuseAcrossTurrets)
        ).booleanValue();
        if (customProjectileTemplate.instantReuseLastAlsoChangeTurretAim) {
            if (!customProjectileTemplate.instantReuseLast) {
                throw new RuntimeException("[" + str + "]instantReuseLast_alsoChangeTurretAim also requires instantReuseLast");
            }
            customUnitConfig.moveYAxisScaleInverted = true;
        }
        if (customProjectileTemplate.reuseAcrossTurrets && !customProjectileTemplate.instantReuseLast) {
            throw new RuntimeException("[" + str + "]instantReuseLast_acrossTurrets also requires instantReuseLast");
        }
        customProjectileTemplate.instantReuseLastKeepAreaDamageList = iniFile.getBoolean(str, "instantReuseLast_keepAreaDamageList", Boolean.valueOf(customProjectileTemplate.instantReuseLastKeepAreaDamageList)).booleanValue();
        customProjectileTemplate.moveWithParent = iniFile.getBoolean(str, "moveWithParent", Boolean.valueOf(customProjectileTemplate.moveWithParent)).booleanValue();
        customProjectileTemplate.disableLeadTargeting = iniFile.getBoolean(str, "disableLeadTargeting", Boolean.valueOf(customProjectileTemplate.disableLeadTargeting)).booleanValue();
        customProjectileTemplate.leadTargetingSpeedCalculation = iniFile.getFloat(str, "leadTargetingSpeedCalculation", Float.valueOf(customProjectileTemplate.leadTargetingSpeedCalculation)).floatValue();
        customProjectileTemplate.ballistic = iniFile.getBoolean(str, "ballistic", Boolean.valueOf(customProjectileTemplate.ballistic)).booleanValue();
        String string = iniFile.getString(str, "trailEffect", (String) null);
        if (string != null) {
            if (string.equalsIgnoreCase("true")) {
                customProjectileTemplate.hasTrail = true;
            } else if (string.equalsIgnoreCase("false")) {
                customProjectileTemplate.hasTrail = false;
            } else {
                customProjectileTemplate.hasTrail = false;
                customProjectileTemplate.trailEffect = customUnitConfig.addConfigExtension(string, (CustomUnitSpawnList) null);
            }
        }
        String string2 = iniFile.getString(str, "effectOnCreate", (String) null);
        if (string2 != null) {
            customProjectileTemplate.effectOnCreate = customUnitConfig.addConfigExtension(string2, (CustomUnitSpawnList) null);
        }
        customProjectileTemplate.trailEffectRate = iniFile.getFloat(str, "trailEffectRate", Float.valueOf(customProjectileTemplate.trailEffectRate)).floatValue();
        if (customProjectileTemplate.hasTrail) {
            customProjectileTemplate.lightColor = -1118720;
        }
        customProjectileTemplate.wobbleAmplitude = iniFile.getFloat(str, "wobbleAmplitude", Float.valueOf(customProjectileTemplate.wobbleAmplitude)).floatValue();
        customProjectileTemplate.wobbleFrequency = iniFile.getTime(str, "wobbleFrequency", Float.valueOf(customProjectileTemplate.wobbleFrequency)).floatValue();
        if (customProjectileTemplate.wobbleFrequency <= 0.0f) {
            throw new RuntimeException("wobbleFrequency must be greater than 0");
        }
        customProjectileTemplate.spawnProjectilesOnEndOfLife = UnitSpawnList.load(customUnitConfig, iniFile, str, "spawnProjectilesOnEndOfLife", (UnitSpawnList) null);
        customProjectileTemplate.spawnProjectilesOnExplode = UnitSpawnList.load(customUnitConfig, iniFile, str, "spawnProjectilesOnExplode", (UnitSpawnList) null);
        customProjectileTemplate.spawnProjectilesOnCreate = UnitSpawnList.load(customUnitConfig, iniFile, str, "spawnProjectilesOnCreate", (UnitSpawnList) null);
        customProjectileTemplate.lightColor = iniFile.getColorAsInt(str, "lightColor", Integer.valueOf(customProjectileTemplate.lightColor)).intValue();
        customProjectileTemplate.lightSize = iniFile.getFloat(str, "lightSize", Float.valueOf(customProjectileTemplate.lightSize)).floatValue();
        customProjectileTemplate.lightCastOnGround = iniFile.getBoolean(str, "lightCastOnGround", Boolean.valueOf(customProjectileTemplate.lightCastOnGround)).booleanValue();
        customProjectileTemplate.largeHitEffect = iniFile.getBoolean(str, "largeHitEffect", Boolean.valueOf(customProjectileTemplate.largeHitEffect)).booleanValue();
        customProjectileTemplate.turnSpeed = iniFile.getFloat(str, "turnSpeed", Float.valueOf(customProjectileTemplate.turnSpeed)).floatValue();
        customProjectileTemplate.turnSpeedWhenNear = iniFile.getFloat(str, "turnSpeedWhenNear", Float.valueOf(customProjectileTemplate.turnSpeedWhenNear)).floatValue();
        customProjectileTemplate.sweepSpeed = iniFile.getFloat(str, "sweepSpeed", Float.valueOf(customProjectileTemplate.sweepSpeed)).floatValue();
        customProjectileTemplate.sweepOffset = iniFile.getFloat(str, "sweepOffset", Float.valueOf(customProjectileTemplate.sweepOffset)).floatValue();
        customProjectileTemplate.sweepOffsetFromTargetRadius = iniFile.getFloat(str, "sweepOffsetFromTargetRadius", Float.valueOf(customProjectileTemplate.sweepOffsetFromTargetRadius)).floatValue();
        customProjectileTemplate.drawUnderUnits = iniFile.getBoolean(str, "drawUnderUnits", Boolean.valueOf(customProjectileTemplate.drawUnderUnits)).booleanValue();
        customProjectileTemplate.lightingEffect = iniFile.getBoolean(str, "lightingEffect", Boolean.valueOf(customProjectileTemplate.lightingEffect)).booleanValue();
        customProjectileTemplate.laserEffect = iniFile.getBoolean(str, "laserEffect", Boolean.valueOf(customProjectileTemplate.laserEffect)).booleanValue();
        if (customProjectileTemplate.laserEffect && customProjectileTemplate.beamImage == null) {
            customProjectileTemplate.color = ArgbColor.a(80, 255, 0, 0);
        }
        if (customProjectileTemplate.lightingEffect && customProjectileTemplate.targetGround) {
            throw new RuntimeException("lightingEffect must be targeted, cannot be targetGround");
        }
        if (customProjectileTemplate.laserEffect && customProjectileTemplate.targetGround) {
            throw new RuntimeException("laserEffect must be targeted, cannot be targetGround");
        }
        customProjectileTemplate.ballisticDelayMoveHeight = iniFile.getFloat(str, "ballistic_delaymove_height", Float.valueOf(customProjectileTemplate.ballisticDelayMoveHeight)).floatValue();
        customProjectileTemplate.ballisticHeight = iniFile.getFloat(str, "ballistic_height", Float.valueOf(customProjectileTemplate.ballisticHeight)).floatValue();
        customProjectileTemplate.targetSpeed = iniFile.getFloat(str, "targetSpeed", Float.valueOf(customProjectileTemplate.targetSpeed)).floatValue();
        customProjectileTemplate.targetSpeedAcceleration = iniFile.getFloat(str, "targetSpeedAcceleration", Float.valueOf(customProjectileTemplate.targetSpeedAcceleration)).floatValue();
        customProjectileTemplate.autoTargetingOnDeadTarget = iniFile.getBoolean(str, "autoTargetingOnDeadTarget", Boolean.valueOf(customProjectileTemplate.autoTargetingOnDeadTarget)).booleanValue();
        customProjectileTemplate.autoTargetingOnDeadTargetRange = iniFile.getFloat(str, "autoTargetingOnDeadTargetRange", Float.valueOf(customProjectileTemplate.autoTargetingOnDeadTargetRange)).floatValue();
        customProjectileTemplate.autoTargetingOnDeadTargetLead = iniFile.getFloat(str, "autoTargetingOnDeadTargetLead", Float.valueOf(customProjectileTemplate.autoTargetingOnDeadTargetLead)).floatValue();
        customProjectileTemplate.retargetingInFlight = iniFile.getBoolean(str, "retargetingInFlight", Boolean.valueOf(customProjectileTemplate.retargetingInFlight)).booleanValue();
        customProjectileTemplate.retargetingInFlightSearchDelay = iniFile.getFloat(str, "retargetingInFlightSearchDelay", Float.valueOf(customProjectileTemplate.retargetingInFlightSearchDelay)).floatValue();
        customProjectileTemplate.retargetingInFlightSearchRange = iniFile.getFloat(str, "retargetingInFlightSearchRange", Float.valueOf(customProjectileTemplate.retargetingInFlightSearchRange)).floatValue();
        customProjectileTemplate.retargetingInFlightSearchLead = iniFile.getFloat(str, "retargetingInFlightSearchLead", Float.valueOf(customProjectileTemplate.retargetingInFlightSearchLead)).floatValue();
        customProjectileTemplate.retargetingInFlightSearchOnlyTags = iniFile.getAnimationSet(customUnitConfig, str, "retargetingInFlightSearchOnlyTags", (AnimationSet) null);
        if (customProjectileTemplate.autoTargetingOnDeadTargetRange > 1500.0f) {
            throw new RuntimeException("for performance autoTargetingOnDeadTargetRange cannot be >1500");
        }
        if (customProjectileTemplate.retargetingInFlightSearchRange > 1500.0f) {
            throw new RuntimeException("for performance retargetingInFlightSearchRange cannot be >1500");
        }
        customProjectileTemplate.color = iniFile.getColorAsInt(str, "color", Integer.valueOf(customProjectileTemplate.color)).intValue();
        customProjectileTemplate.teamColorRatio = iniFile.getFloat(str, "teamColorRatio", Float.valueOf(customProjectileTemplate.teamColorRatio)).floatValue();
        if (customProjectileTemplate.teamColorRatio < 0.0f || customProjectileTemplate.teamColorRatio > 1.0f) {
            throw new RuntimeException("teamColorRatio should be between 0-1 got:" + customProjectileTemplate.teamColorRatio);
        }
        customProjectileTemplate.teamColorRatioSourceRatio = iniFile.getFloat(str, "teamColorRatio_sourceRatio", Float.valueOf(1.0f - customProjectileTemplate.teamColorRatio)).floatValue();
        if (customProjectileTemplate.teamColorRatioSourceRatio < 0.0f || customProjectileTemplate.teamColorRatioSourceRatio > 1.0f) {
            throw new RuntimeException("teamColorRatio_sourceRatio should be between 0-1 got:" + customProjectileTemplate.teamColorRatioSourceRatio);
        }
        if (customProjectileTemplate.teamColorRatio == 0.0f && customProjectileTemplate.teamColorRatioSourceRatio != 1.0f) {
            throw new RuntimeException("teamColorRatio_sourceRatio requires teamColorRatio");
        }
        customProjectileTemplate.drawSize = iniFile.getFloat(str, "drawSize", Float.valueOf(customProjectileTemplate.drawSize)).floatValue();
        customProjectileTemplate.flameWeapon = iniFile.getBoolean(str, "flameWeapon", Boolean.valueOf(customProjectileTemplate.flameWeapon)).booleanValue();
        customProjectileTemplate.hitSound = iniFile.getBoolean(str, "hitSound", Boolean.valueOf(customProjectileTemplate.hitSound)).booleanValue();
        customProjectileTemplate.targetGroundHeightOffset = iniFile.getFloat(str, "targetGroundHeightOffset", Float.valueOf(customProjectileTemplate.targetGroundHeightOffset)).floatValue();
        customProjectileTemplate.targetGroundSpread = iniFile.getFloat(str, "targetGroundSpread", Float.valueOf(customProjectileTemplate.targetGroundSpread)).floatValue();
        customProjectileTemplate.speedSpread = iniFile.getFloat(str, "speedSpread", Float.valueOf(customProjectileTemplate.speedSpread)).floatValue();
        customProjectileTemplate.explodeOnEndOfLife = iniFile.getBoolean(str, "explodeOnEndOfLife", Boolean.valueOf(customProjectileTemplate.explodeOnEndOfLife)).booleanValue();
        customProjectileTemplate.ignoreParentShootDamageMultiplier = iniFile.getBoolean(str, "ignoreParentShootDamageMultiplier", Boolean.valueOf(customProjectileTemplate.ignoreParentShootDamageMultiplier)).booleanValue();
        customProjectileTemplate.pushForce = iniFile.getFloat(str, "pushForce", Float.valueOf(customProjectileTemplate.pushForce)).floatValue();
        customProjectileTemplate.pushVelocity = iniFile.getFloat(str, "pushVelocity", Float.valueOf(customProjectileTemplate.pushVelocity)).floatValue();
        customProjectileTemplate.buildingDamageMultiplier = iniFile.getFloat(str, "buildingDamageMultiplier", Float.valueOf(customProjectileTemplate.buildingDamageMultiplier)).floatValue();
        customProjectileTemplate.shieldDamageMultiplier = iniFile.getFloat(str, "shieldDamageMultiplier", Float.valueOf(customProjectileTemplate.shieldDamageMultiplier)).floatValue();
        customProjectileTemplate.shieldDeflectionMultiplier = iniFile.getFloat(str, "shieldDefectionMultiplier", Float.valueOf(customProjectileTemplate.shieldDeflectionMultiplier)).floatValue();
        customProjectileTemplate.hullDamageMultiplier = iniFile.getFloat(str, "hullDamageMultiplier", Float.valueOf(customProjectileTemplate.hullDamageMultiplier)).floatValue();
        customProjectileTemplate.armourIgnoreAmount = iniFile.getFloat(str, "armourIgnoreAmount", Float.valueOf(customProjectileTemplate.armourIgnoreAmount)).floatValue();
        customProjectileTemplate.areaExpandTime = iniFile.getFloat(str, "areaExpandTime", Float.valueOf(customProjectileTemplate.areaExpandTime)).floatValue();
        String string3 = iniFile.getString(str, "explodeEffect", (String) null);
        if (string3 != null) {
            customProjectileTemplate.explodeEffect = customUnitConfig.addConfigExtension(string3, (CustomUnitSpawnList) null);
        }
        String string4 = iniFile.getString(str, "explodeEffectOnShield", (String) null);
        if (string4 != null) {
            customProjectileTemplate.explodeEffectOnShield = customUnitConfig.addConfigExtension(string4, (CustomUnitSpawnList) null);
        }
        UnitSpawner unitSpawnerA = UnitSpawner.load(customUnitConfig, iniFile, str, "spawnUnit");
        if (unitSpawnerA != null && !unitSpawnerA.isEmpty()) {
            customProjectileTemplate.spawnUnit = unitSpawnerA;
        }
        customProjectileTemplate.unloadUpToXUnitsFromSource = iniFile.getInt(str, "unloadUpToXUnitsFromSource", Integer.valueOf(customProjectileTemplate.unloadUpToXUnitsFromSource)).intValue();
        customProjectileTemplate.teleportSource = iniFile.getBoolean(str, "teleportSource", Boolean.valueOf(customProjectileTemplate.teleportSource)).booleanValue();
        customProjectileTemplate.convertHitToSourceTeam = iniFile.getBoolean(str, "convertHitToSourceTeam", Boolean.valueOf(customProjectileTemplate.convertHitToSourceTeam)).booleanValue();
        customProjectileTemplate.tags = AnimationTag.parse(iniFile.getString(str, "tags", (String) null));
        FastArrayList keysStartingWith = iniFile.getKeysStartingWith(str, "mutator");
        FastArrayList<String> fastArrayList = new FastArrayList();
        Iterator it = keysStartingWith.iterator();
        while (it.hasNext()) {
            String[] strArrSplit = ((String) it.next()).split("_");
            if (strArrSplit.length > 1) {
                String str2 = strArrSplit[0];
                String str3 = str2 + "_";
                if (!fastArrayList.contains(str3) && str2.length() > "mutator".length()) {
                    fastArrayList.add(str3);
                }
            }
        }
        for (String str4 : fastArrayList) {
            UnitFilter unitFilter = new UnitFilter();
            unitFilter.requiredTags = AnimationTag.parse(iniFile.getString(str, str4 + "ifUnitWithTags", (String) null));
            unitFilter.excludedTags = AnimationTag.parse(iniFile.getString(str, str4 + "ifUnitWithoutTags", (String) null));
            if (unitFilter.requiredTags == null && unitFilter.excludedTags == null) {
                throw new RuntimeException("[" + str + "]" + str4 + " requires: unitWithTags and/or unitWithoutTags");
            }
            unitFilter.c = iniFile.getFloat(str, str4 + "directDamageMultiplier", Float.valueOf(1.0f)).floatValue();
            unitFilter.d = iniFile.getFloat(str, str4 + "areaDamageMultiplier", Float.valueOf(1.0f)).floatValue();
            UnitPrice unitPriceA = UnitPrice.load(customUnitConfig, iniFile, str, str4 + "addResourcesDirectHit", true);
            if (unitPriceA != null && unitPriceA.hasAnyValue()) {
                unitFilter.e = unitPriceA;
                if (customProjectileTemplate.targetGround) {
                    throw new RuntimeException("[" + str + "]" + str4 + "addResourcesDirectHit doesn't work with targetGround, as it will never get direct hits (use addResourcesAreaHit)");
                }
            }
            UnitPrice unitPriceA2 = UnitPrice.load(customUnitConfig, iniFile, str, str4 + "addResourcesAreaHit", true);
            if (unitPriceA2 != null && unitPriceA2.hasAnyValue()) {
                unitFilter.f = unitPriceA2;
                if (logicBooleanUnit3 == null) {
                    throw new RuntimeException("[" + str + "]" + str4 + "addResourcesAreaHit requires areaRadius to be set");
                }
            }
            String string5 = iniFile.getString(str, str4 + "changedExplodeEffect", (String) null);
            if (string5 != null) {
                unitFilter.spawnList = customUnitConfig.addConfigExtension(string5, (CustomUnitSpawnList) null);
                if (unitFilter.spawnList != null && !unitFilter.spawnList.hasItems()) {
                    unitFilter.spawnList = null;
                }
            }
            boolean z = false;
            boolean z2 = false;
            if (!Utility.approximatelyEqualStrict(unitFilter.c, 1.0f)) {
                z = true;
            }
            if (!Utility.approximatelyEqualStrict(unitFilter.d, 1.0f) && customProjectileTemplate.areaDamage != 0 && customProjectileTemplate.areaRadius > 0) {
                z2 = true;
            }
            if (unitFilter.e != null) {
                z = true;
            }
            if (unitFilter.f != null) {
                z2 = true;
            }
            if (z) {
                if (customProjectileTemplate.directHitFilters == null) {
                    customProjectileTemplate.directHitFilters = new FastArrayList();
                }
                customProjectileTemplate.directHitFilters.add(unitFilter);
            }
            if (z2) {
                if (customProjectileTemplate.areaHitFilters == null) {
                    customProjectileTemplate.areaHitFilters = new FastArrayList();
                }
                customProjectileTemplate.hasSplashDamage = true;
                customProjectileTemplate.areaHitFilters.add(unitFilter);
            }
            if (unitFilter.spawnList != null) {
                if (customProjectileTemplate.spawnListFilters == null) {
                    customProjectileTemplate.spawnListFilters = new FastArrayList();
                }
                customProjectileTemplate.spawnListFilters.add(unitFilter);
            }
        }
        if (customProjectileTemplate.areaDamage != 0 && customProjectileTemplate.areaRadius > 0) {
            customProjectileTemplate.hasSplashDamage = true;
        }
        if ((customProjectileTemplate.pushForce != 0.0f || customProjectileTemplate.pushVelocity != 0.0f) && customProjectileTemplate.areaRadius > 0) {
            customProjectileTemplate.hasSplashDamage = true;
        }
        customProjectileTemplate.noExplosion = !customProjectileTemplate.hasSplashDamage;
        customUnitConfig.projectileTemplates.add(customProjectileTemplate);
    }

    /* JADX INFO: renamed from: a */
    public static void save(CustomProjectileTemplate customProjectileTemplate, GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeUnitTypeId(customProjectileTemplate.customUnitConfig);
        gameOutputStream.writeStringUTF(customProjectileTemplate.projectileName);
    }

    /* JADX INFO: renamed from: b */
    public static ProjectileTemplate loadFromStream(GameInputStream gameInputStream) throws IOException {
        UnitType unitTypeQ = gameInputStream.readUnitType();
        String utf = gameInputStream.readUTF();
        if (unitTypeQ == null) {
            return null;
        }
        if (!(unitTypeQ instanceof CustomUnitConfig)) {
            GameEngine.logColored("ProjectileTemplate:readInLinkCustom: Got non CustomUnitMetadata object of:" + unitTypeQ.getUnitTypeDescriptionShort() + " loading real_meta");
            return null;
        }
        CustomProjectileTemplate customProjectileTemplateFindProjectileTemplateByName = ((CustomUnitConfig) unitTypeQ).findProjectileTemplateByName(utf);
        if (customProjectileTemplateFindProjectileTemplateByName == null) {
            GameEngine.logColored("ProjectileTemplate:readInLinkCustom: Could not find projectile with name:" + utf);
            return null;
        }
        return customProjectileTemplateFindProjectileTemplateByName;
    }

    /* JADX INFO: renamed from: a */
    public void setupTarget(BaseUnit baseUnit, Projectile projectile, BaseUnit baseUnit2, float f, float f2, float f3) {
        if (baseUnit2 == null) {
            projectile.fliesToPosition = true;
            projectile.targetX = f;
            projectile.targetY = f2;
            if (this.targetGroundSpread != 0.0f) {
                projectile.targetX += Utility.getDeterministicRandomInt((GameObject) baseUnit, (int) ((-this.targetGroundSpread) * 100.0f), (int) (this.targetGroundSpread * 100.0f), 2) / 100.0f;
                baseUnit.unitCounter = (int) (baseUnit.unitCounter + projectile.targetX);
                projectile.targetY += Utility.getDeterministicRandomInt((GameObject) baseUnit, (int) ((-this.targetGroundSpread) * 100.0f), (int) (this.targetGroundSpread * 100.0f), 3) / 100.0f;
                baseUnit.unitCounter = (int) (baseUnit.unitCounter + projectile.targetY);
            }
            projectile.targetZ = 0.0f;
            projectile.targetZ += this.targetGroundHeightOffset;
            return;
        }
        if (projectile.hasFixedTarget) {
            projectile.fliesToPosition = true;
            if (!this.disableLeadTargeting) {
                float f4 = projectile.speed;
                if (this.targetSpeed != -1.0f) {
                    f4 = this.targetSpeed;
                }
                if (this.leadTargetingSpeedCalculation >= 0.0f) {
                    f4 = this.leadTargetingSpeedCalculation;
                }
                PointF pointFA = baseUnit2.calculatePredictedAttackPoint(projectile.posX, projectile.posY, f4, projectile.lifeTimer, f3);
                projectile.targetX = pointFA.x;
                projectile.targetY = pointFA.y;
            } else {
                projectile.targetX = baseUnit2.posX;
                projectile.targetY = baseUnit2.posY;
            }
            if (this.targetGroundIncludeTargetHeight) {
                projectile.targetZ = baseUnit2.posZ;
            } else {
                projectile.targetZ = 0.0f;
            }
            projectile.targetZ += this.targetGroundHeightOffset;
            if (this.targetGroundSpread != 0.0f) {
                projectile.targetX += Utility.getDeterministicRandomInt((GameObject) baseUnit, (int) ((-this.targetGroundSpread) * 100.0f), (int) (this.targetGroundSpread * 100.0f), 2) / 100.0f;
                projectile.targetY += Utility.getDeterministicRandomInt((GameObject) baseUnit, (int) ((-this.targetGroundSpread) * 100.0f), (int) (this.targetGroundSpread * 100.0f), 7) / 100.0f;
                return;
            }
            return;
        }
        projectile.targetUnit = baseUnit2;
    }
}
