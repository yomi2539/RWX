package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.ba */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/ba.class */
public class LegConfig {
    /* JADX INFO: renamed from: a */
    int legIndex;
    /* JADX INFO: renamed from: b */
    String legName;
    /* JADX INFO: renamed from: c */
    boolean isLeg;
    /* JADX INFO: renamed from: d */
    public float offsetX;
    /* JADX INFO: renamed from: e */
    public float offsetY;
    /* JADX INFO: renamed from: i */
    public float endDirOffset;
    /* JADX INFO: renamed from: j */
    public float attachX;
    /* JADX INFO: renamed from: k */
    public float attachY;
    /* JADX INFO: renamed from: l */
    public boolean lockMovement;
    /* JADX INFO: renamed from: p */
    public boolean hiddenStatic;
    /* JADX INFO: renamed from: q */
    public LogicBoolean hiddenLogic;
    /* JADX INFO: renamed from: w */
    public float resetAngle;
    /* JADX INFO: renamed from: x */
    public Texture legTexture;
    /* JADX INFO: renamed from: y */
    public Texture[] legTeamTextures;
    public boolean z;
    public float A;
    /* JADX INFO: renamed from: B */
    public Texture footTexture;
    /* JADX INFO: renamed from: C */
    public Texture[] footTeamTextures;
    /* JADX INFO: renamed from: D */
    public Texture shadowTexture;
    /* JADX INFO: renamed from: E */
    public boolean explicitZoomSettings;
    /* JADX INFO: renamed from: H */
    public boolean drawFootOnTop;
    /* JADX INFO: renamed from: S */
    public int[] adjacentLegIndices;
    /* JADX INFO: renamed from: T */
    public float spinRate;
    /* JADX INFO: renamed from: f */
    public float liftingHeightOffset = 2.0f;
    /* JADX INFO: renamed from: g */
    public float targetHeight = 0.0f;
    /* JADX INFO: renamed from: h */
    public boolean targetHeightRelative = true;
    /* JADX INFO: renamed from: m */
    public float estimatingPositionMultiplier = 1.0f;
    /* JADX INFO: renamed from: n */
    public boolean holdDisMinCheckNeighbours = true;
    /* JADX INFO: renamed from: o */
    public boolean favourOppositeSideNeighbours = false;
    /* JADX INFO: renamed from: r */
    public float alpha = 1.0f;
    /* JADX INFO: renamed from: s */
    public float moveSpeed = 1.0f;
    /* JADX INFO: renamed from: t */
    public float moveWarmUp = 0.0f;
    /* JADX INFO: renamed from: u */
    public float rotateSpeed = 3.0f;
    /* JADX INFO: renamed from: v */
    public float heightSpeed = 0.3f;
    /* JADX INFO: renamed from: F */
    public boolean drawLegWhenZoomedOut = true;
    /* JADX INFO: renamed from: G */
    public boolean drawFootWhenZoomedOut = true;
    /* JADX INFO: renamed from: I */
    public boolean dustEffect = true;
    /* JADX INFO: renamed from: J */
    public boolean explodeOnDeath = true;
    /* JADX INFO: renamed from: K */
    public float holdDisMin = 7.0f;
    /* JADX INFO: renamed from: L */
    public int holdDisMinMaxMovingLegs = 3;
    /* JADX INFO: renamed from: M */
    public boolean holdMoveOnlyIfFurthest = true;
    /* JADX INFO: renamed from: N */
    public float holdDisMax = 16.0f;
    /* JADX INFO: renamed from: O */
    public float hardLimit = 50.0f;
    /* JADX INFO: renamed from: P */
    public boolean drawOverBody = false;
    /* JADX INFO: renamed from: Q */
    public boolean drawUnderAllUnits = false;
    /* JADX INFO: renamed from: R */
    public float drawDirOffset = 0.0f;

    /* JADX INFO: renamed from: a */
    public void copyFrom(LegConfig legConfig) {
        this.offsetX = legConfig.offsetX;
        this.offsetY = legConfig.offsetY;
        this.endDirOffset = legConfig.endDirOffset;
        this.attachX = legConfig.attachX;
        this.attachY = legConfig.attachY;
        this.liftingHeightOffset = legConfig.liftingHeightOffset;
        this.targetHeight = legConfig.targetHeight;
        this.targetHeightRelative = legConfig.targetHeightRelative;
        this.lockMovement = legConfig.lockMovement;
        this.estimatingPositionMultiplier = legConfig.estimatingPositionMultiplier;
        this.holdDisMinCheckNeighbours = legConfig.holdDisMinCheckNeighbours;
        this.favourOppositeSideNeighbours = legConfig.favourOppositeSideNeighbours;
        this.moveWarmUp = legConfig.moveWarmUp;
        this.hiddenStatic = legConfig.hiddenStatic;
        this.alpha = legConfig.alpha;
        this.moveSpeed = legConfig.moveSpeed;
        this.rotateSpeed = legConfig.rotateSpeed;
        this.resetAngle = legConfig.resetAngle;
        this.legTexture = legConfig.legTexture;
        this.legTeamTextures = legConfig.legTeamTextures;
        this.A = legConfig.A;
        this.z = legConfig.z;
        this.footTexture = legConfig.footTexture;
        this.footTeamTextures = legConfig.footTeamTextures;
        this.shadowTexture = legConfig.shadowTexture;
        this.explicitZoomSettings = legConfig.explicitZoomSettings;
        this.drawLegWhenZoomedOut = legConfig.drawLegWhenZoomedOut;
        this.drawFootWhenZoomedOut = legConfig.drawFootWhenZoomedOut;
        this.heightSpeed = legConfig.heightSpeed;
        this.drawFootOnTop = legConfig.drawFootOnTop;
        this.dustEffect = legConfig.dustEffect;
        this.explodeOnDeath = legConfig.explodeOnDeath;
        this.holdDisMin = legConfig.holdDisMin;
        this.holdDisMinMaxMovingLegs = legConfig.holdDisMinMaxMovingLegs;
        this.holdMoveOnlyIfFurthest = legConfig.holdMoveOnlyIfFurthest;
        this.holdDisMax = legConfig.holdDisMax;
        this.hardLimit = legConfig.hardLimit;
        this.drawOverBody = legConfig.drawOverBody;
        this.drawUnderAllUnits = legConfig.drawUnderAllUnits;
        this.drawDirOffset = legConfig.drawDirOffset;
        this.spinRate = legConfig.spinRate;
    }

    /* JADX INFO: renamed from: a */
    public static void parse(LegConfig legConfig, CustomUnitConfig customUnitConfig, IniFile iniFile, String str, boolean z, ArrayList arrayList) {
        if (!z) {
            legConfig.lockMovement = true;
            legConfig.explodeOnDeath = false;
        }
        int iIntValue = iniFile.getInt(str, "copyFrom", (Integer) 0).intValue();
        if (iIntValue != 0) {
            if (iIntValue - 1 >= arrayList.size()) {
                throw new RuntimeException("copyFrom: Leg/Arm copy target not loaded yet: " + iIntValue);
            }
            legConfig.copyFrom((LegConfig) arrayList.get(iIntValue - 1));
        }
        legConfig.offsetX = iniFile.getFloatStrictRaw(str, "x");
        legConfig.offsetY = iniFile.getFloatStrictRaw(str, "y");
        legConfig.legName = str.replace("_", VariableScope.nullOrMissingString);
        legConfig.isLeg = z;
        Float f = iniFile.getFloat(str, "attach_x", (Float) null);
        if (f != null) {
            legConfig.attachX = f.floatValue();
        }
        Float f2 = iniFile.getFloat(str, "attach_y", (Float) null);
        if (f2 != null) {
            legConfig.attachY = f2.floatValue();
        }
        legConfig.liftingHeightOffset = iniFile.getFloat(str, "liftingHeightOffset", Float.valueOf(legConfig.liftingHeightOffset)).floatValue();
        legConfig.targetHeight = iniFile.getFloat(str, "targetHeight", Float.valueOf(legConfig.targetHeight)).floatValue();
        legConfig.targetHeightRelative = iniFile.getBoolean(str, "targetHeightRelative", Boolean.valueOf(legConfig.targetHeightRelative)).booleanValue();
        legConfig.endDirOffset = iniFile.getFloat(str, "endDirOffset", Float.valueOf(0.0f)).floatValue();
        legConfig.lockMovement = iniFile.getBoolean(str, "lockMovement", Boolean.valueOf(legConfig.lockMovement)).booleanValue();
        legConfig.estimatingPositionMultiplier = iniFile.getFloat(str, "estimatingPositionMultiplier", Float.valueOf(legConfig.estimatingPositionMultiplier)).floatValue();
        legConfig.hiddenLogic = iniFile.getLogicBoolean(customUnitConfig, str, "hidden", legConfig.hiddenLogic);
        legConfig.hiddenStatic = legConfig.hiddenLogic == LogicBoolean.trueBoolean;
        legConfig.alpha = iniFile.getFloat(str, "alpha", Float.valueOf(legConfig.alpha)).floatValue();
        Float f3 = iniFile.getFloat(str, "moveSpeed", (Float) null);
        if (f3 != null) {
            legConfig.moveSpeed = f3.floatValue();
        }
        legConfig.moveWarmUp = iniFile.getTime(str, "moveWarmUp", Float.valueOf(legConfig.moveWarmUp)).floatValue();
        legConfig.rotateSpeed = iniFile.getFloat(str, "rotateSpeed", Float.valueOf(legConfig.rotateSpeed)).floatValue();
        Float f4 = iniFile.getFloat(str, "resetAngle", (Float) null);
        if (f4 != null) {
            legConfig.resetAngle = f4.floatValue();
        }
        boolean zBooleanValue = iniFile.getBoolean(str, "image_end_teamColors", (Boolean) false).booleanValue();
        Texture textureA = customUnitConfig.loadTexture(iniFile, str, "image_foot");
        if (textureA != null) {
            legConfig.footTexture = textureA;
            if (zBooleanValue) {
                legConfig.footTeamTextures = customUnitConfig.createTeamColoredTextures(legConfig.footTexture, customUnitConfig.teamColoringMode);
            } else {
                legConfig.footTeamTextures = null;
            }
        }
        Texture textureA2 = customUnitConfig.loadTexture(iniFile, str, "image_end");
        if (textureA2 != null) {
            legConfig.footTexture = textureA2;
            if (zBooleanValue) {
                legConfig.footTeamTextures = customUnitConfig.createTeamColoredTextures(legConfig.footTexture, customUnitConfig.teamColoringMode);
            } else {
                legConfig.footTeamTextures = null;
            }
        }
        Texture textureA3 = customUnitConfig.loadTexture(iniFile, str, "image_foot_shadow");
        if (textureA3 != null) {
            legConfig.shadowTexture = textureA3;
        }
        Texture textureA4 = customUnitConfig.loadTexture(iniFile, str, "image_end_shadow");
        if (textureA4 != null) {
            legConfig.shadowTexture = textureA4;
        }
        Texture textureA5 = customUnitConfig.loadTexture(iniFile, str, "image_leg");
        if (textureA5 != null) {
            legConfig.legTexture = textureA5;
        }
        Texture textureA6 = customUnitConfig.loadTexture(iniFile, str, "image_middle");
        if (textureA6 != null) {
            legConfig.legTexture = textureA6;
        }
        boolean zBooleanValue2 = iniFile.getBoolean(str, "image_middle_teamColors", (Boolean) false).booleanValue();
        if (legConfig.legTexture != null && zBooleanValue2) {
            legConfig.legTeamTextures = customUnitConfig.createTeamColoredTextures(legConfig.legTexture, customUnitConfig.teamColoringMode);
        } else {
            legConfig.legTeamTextures = null;
        }
        Float f5 = iniFile.getFloat(str, "heightSpeed", (Float) null);
        if (f5 != null) {
            legConfig.heightSpeed = f5.floatValue();
        }
        Boolean bool = iniFile.getBoolean(str, "draw_foot_on_top", (Boolean) null);
        if (bool != null) {
            legConfig.drawFootOnTop = bool.booleanValue();
        }
        Boolean bool2 = iniFile.getBoolean(str, "dust_effect", (Boolean) null);
        if (bool2 != null) {
            legConfig.dustEffect = bool2.booleanValue();
        }
        Boolean bool3 = iniFile.getBoolean(str, "drawLegWhenZoomedOut", (Boolean) null);
        if (bool3 != null) {
            legConfig.drawLegWhenZoomedOut = bool3.booleanValue();
            legConfig.explicitZoomSettings = true;
        }
        Boolean bool4 = iniFile.getBoolean(str, "drawFootWhenZoomedOut", (Boolean) null);
        if (bool4 != null) {
            legConfig.drawFootWhenZoomedOut = bool4.booleanValue();
            legConfig.explicitZoomSettings = true;
        }
        if (!legConfig.explicitZoomSettings && !legConfig.lockMovement && !legConfig.drawOverBody) {
            if (customUnitConfig.radius < 30) {
                legConfig.drawLegWhenZoomedOut = false;
            }
            if (customUnitConfig.radius < 20) {
                legConfig.drawFootWhenZoomedOut = false;
            }
        }
        Boolean bool5 = iniFile.getBoolean(str, "explodeOnDeath", (Boolean) null);
        if (bool5 != null) {
            legConfig.explodeOnDeath = bool5.booleanValue();
        }
        Float f6 = iniFile.getFloat(str, "holdDisMin", (Float) null);
        if (f6 != null) {
            legConfig.holdDisMin = f6.floatValue();
        }
        legConfig.holdDisMinMaxMovingLegs = iniFile.getInt(str, "holdDisMin_maxMovingLegs", Integer.valueOf(legConfig.holdDisMinMaxMovingLegs)).intValue();
        legConfig.holdMoveOnlyIfFurthest = iniFile.getBoolean(str, "hold_moveOnlyIfFurthest", Boolean.valueOf(legConfig.holdMoveOnlyIfFurthest)).booleanValue();
        legConfig.holdDisMinCheckNeighbours = iniFile.getBoolean(str, "holdDisMin_checkNeighbours", Boolean.valueOf(legConfig.holdDisMinCheckNeighbours)).booleanValue();
        legConfig.favourOppositeSideNeighbours = iniFile.getBoolean(str, "favourOppositeSideNeighbours", Boolean.valueOf(legConfig.favourOppositeSideNeighbours)).booleanValue();
        Float f7 = iniFile.getFloat(str, "holdDisMax", (Float) null);
        if (f7 != null) {
            legConfig.holdDisMax = f7.floatValue();
        }
        Float f8 = iniFile.getFloat(str, "hardLimit", (Float) null);
        if (f8 != null) {
            legConfig.hardLimit = f8.floatValue();
        }
        legConfig.drawOverBody = iniFile.getBoolean(str, "drawOverBody", Boolean.valueOf(legConfig.drawOverBody)).booleanValue();
        if (legConfig.drawOverBody) {
            customUnitConfig.drawLegsOverBody = true;
        }
        legConfig.drawUnderAllUnits = iniFile.getBoolean(str, "drawUnderAllUnits", Boolean.valueOf(legConfig.drawUnderAllUnits)).booleanValue();
        if (legConfig.drawUnderAllUnits) {
            customUnitConfig.drawLegsUnderAllUnits = true;
        }
        if (legConfig.drawUnderAllUnits && legConfig.drawOverBody) {
            throw new RuntimeException("Both drawUnderAllUnits and drawOverBody can not be set true at the same time in leg/arm");
        }
        legConfig.drawDirOffset = iniFile.getFloat(str, "drawDirOffset", Float.valueOf(legConfig.drawDirOffset)).floatValue();
        legConfig.spinRate = iniFile.getFloat(str, "spinRate", Float.valueOf(legConfig.spinRate)).floatValue();
    }
}
