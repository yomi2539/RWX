package com.corrodinggames.rts.game.units.custom.hooks;

import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.TeamRelation;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.*;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.graphics.opengl.GraphicsUtils;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import com.corrodinggames.rts.gameFramework.utility.StringUtils;
import com.corrodinggames.rts.gameFramework.utility.Vector3D;

import java.util.ArrayList;
import java.util.Collections;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/c.class */
public class CustomUnitDecalRenderer extends CustomUnitRenderHook {
    /* JADX INFO: renamed from: c */
    FastArrayList shadowDecals = new FastArrayList();
    /* JADX INFO: renamed from: d */
    FastArrayList onTopDecals = new FastArrayList();
    /* JADX INFO: renamed from: e */
    FastArrayList beforeBodyDecals = new FastArrayList();
    /* JADX INFO: renamed from: f */
    FastArrayList afterBodyDecals = new FastArrayList();
    /* JADX INFO: renamed from: g */
    FastArrayList beforeUIDecals = new FastArrayList();
    boolean h;
    /* JADX INFO: renamed from: a */
    static Paint scratchPaint = new Paint();
    /* JADX INFO: renamed from: b */
    static GamePaint defaultLinePaint = new GamePaint();
    /* JADX INFO: renamed from: i */
    static final PointF scratchPoint = new PointF();
    /* JADX INFO: renamed from: j */
    static final DecalListProcessor emptyDecalListProcessor = new DecalListProcessor(VariableScope.nullOrMissingString);
    /* JADX INFO: renamed from: k */
    static final Rect scratchRect = new Rect();
    /* JADX INFO: renamed from: l */
    static final RectF scratchRectF = new RectF();

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: c */
    public static DecalDefinition findDecalByName(CustomUnitConfig customUnitConfig, String str) {
        for (DecalDefinition decalDefinition : customUnitConfig.customAttachments) {
            if (str.equalsIgnoreCase(decalDefinition.name)) {
                return decalDefinition;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public static DecalListProcessor createDecalList(CustomUnitConfig customUnitConfig, String str) {
        if (str == null || str.equals(VariableScope.nullOrMissingString) || str.equalsIgnoreCase("NONE")) {
            return null;
        }
        DecalListProcessor decalListProcessor = new DecalListProcessor(str);
        customUnitConfig.registerConfigProcessor(decalListProcessor);
        return decalListProcessor;
    }

    /* JADX INFO: renamed from: a */
    public static void load(CustomUnitConfig customUnitConfig, IniFile iniFile) throws ConfigParseException {
        String str;
        FastArrayList fastArrayList;
        CustomUnitDecalRenderer customUnitDecalRenderer = null;
        for (String str2 : iniFile.getSectionsStartingWith("decal_")) {
            customUnitConfig.checkModMinVersion("1.15p9", 115009, str2, "decals");
            String strSubstring = str2.substring("decal_".length());
            DecalDefinition decalDefinition = new DecalDefinition();
            decalDefinition.name = strSubstring;
            if (strSubstring.contains(",")) {
                throw new ConfigParseException("[" + str2 + "]Decal name: '" + strSubstring + "' cannot have ','");
            }
            if (strSubstring.contains(" ")) {
                throw new ConfigParseException("[" + str2 + "]Decal name: '" + strSubstring + "' cannot have spaces");
            }
            if (strSubstring.contains("(")) {
                throw new ConfigParseException("[" + str2 + "]Decal name: '" + strSubstring + "' cannot have '('");
            }
            decalDefinition.layer = (DecalLayer) iniFile.getEnum(str2, "layer", DecalLayer.onTop, DecalLayer.class);
            decalDefinition.order = iniFile.getFloat(str2, "order", Float.valueOf(0.0f)).floatValue();
            decalDefinition.onlyWhenSelectedByOwnPlayer = iniFile.getBoolean(str2, "onlyWhenSelectedByOwnPlayer", (Boolean) false).booleanValue();
            decalDefinition.onlyWhenSelectedByEnemyPlayer = iniFile.getBoolean(str2, "onlyWhenSelectedByEnemyPlayer", (Boolean) false).booleanValue();
            decalDefinition.onlyWhenSelectedByAllyNotOwnPlayer = iniFile.getBoolean(str2, "onlyWhenSelectedByAllyNotOwnPlayer", (Boolean) false).booleanValue();
            decalDefinition.onlyWhenSelectedByAnyPlayer = iniFile.getBoolean(str2, "onlyWhenSelectedByAnyPlayer", (Boolean) false).booleanValue();
            int i2 = decalDefinition.onlyWhenSelectedByOwnPlayer ? 0 + 1 : 0;
            if (decalDefinition.onlyWhenSelectedByEnemyPlayer) {
                i2++;
            }
            if (decalDefinition.onlyWhenSelectedByAllyNotOwnPlayer) {
                i2++;
            }
            if (decalDefinition.onlyWhenSelectedByAnyPlayer) {
                i2++;
            }
            if (i2 >= 2) {
                throw new ConfigParseException("[" + str2 + "]Doesn't make sense to set more than one onlyWhenSelectedBy* to true at a time.");
            }
            if (i2 > 0) {
                decalDefinition.onlyWhenSelected = true;
            } else {
                decalDefinition.onlyWhenSelected = false;
            }
            decalDefinition.includeParentsSelection = iniFile.getBoolean(str2, "includeParentsSelection", (Boolean) false).booleanValue();
            decalDefinition.onlyTeam = (TeamRelation) iniFile.getEnum(str2, "onlyTeam", TeamRelation.any, TeamRelation.class);
            decalDefinition.onlyPlayersWithUnitControl = iniFile.getBoolean(str2, "onlyPlayersWithUnitControl", (Boolean) false).booleanValue();
            decalDefinition.onlyWithZoomLevelOrMore = iniFile.getFloat(str2, "onlyWithZoomLevelOrMore", Float.valueOf(0.0f)).floatValue();
            boolean z = false;
            if (decalDefinition.layer == DecalLayer.beforeUI) {
                z = true;
            }
            decalDefinition.onlyWhileActive = iniFile.getBoolean(str2, "onlyWhileActive", (Boolean) false).booleanValue();
            decalDefinition.onlyWhileAlive = iniFile.getBoolean(str2, "onlyWhileAlive", Boolean.valueOf(z)).booleanValue();
            decalDefinition.onlyInPreview = iniFile.getBoolean(str2, "onlyInPreview", (Boolean) false).booleanValue();
            decalDefinition.onlyOnNonPreview = iniFile.getBoolean(str2, "onlyOnNonPreview", (Boolean) false).booleanValue();
            if (decalDefinition.onlyInPreview && decalDefinition.onlyOnNonPreview) {
                throw new ConfigParseException("[" + str2 + "]decal with both onlyInPreview and onlyOnNonPreview will never be visible");
            }
            if (decalDefinition.onlyWithZoomLevelOrMore > 5.0f) {
                throw new ConfigParseException("[" + str2 + "]decal with onlyWithZoomLevelOrMore:" + decalDefinition.onlyWithZoomLevelOrMore + " will never be visible");
            }
            if (decalDefinition.onlyWithZoomLevelOrMore < 0.0f) {
                throw new ConfigParseException("[" + str2 + "]onlyWithZoomLevelOrMore:" + decalDefinition.onlyWithZoomLevelOrMore + " cannot be less than zero");
            }
            Integer logicBooleanUnit = iniFile.getInt(str2, "onlyOnBodyFrameOf", (Integer) null);
            if (logicBooleanUnit != null) {
                decalDefinition.onlyOnBodyFrameOf = logicBooleanUnit.intValue();
                if (decalDefinition.onlyOnBodyFrameOf < 0) {
                    throw new ConfigParseException("[" + str2 + "]onlyOnBodyFrameOf cannot be: " + decalDefinition.onlyOnBodyFrameOf);
                }
            }
            LogicBoolean logicBooleanNumber = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "imageScale", null);
            if (logicBooleanNumber != null) {
                if (LogicBoolean.isStaticNumber(logicBooleanNumber)) {
                    decalDefinition.imageScale = LogicBoolean.getKnownStaticNumber(logicBooleanNumber);
                } else {
                    decalDefinition.dynamicScale = true;
                    decalDefinition.imageScaleLogic = logicBooleanNumber;
                }
            }
            LogicBoolean logicBooleanNumber2 = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "imageScaleX", null);
            LogicBoolean logicBooleanNumber3 = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "imageScaleY", null);
            if (logicBooleanNumber2 != null || logicBooleanNumber3 != null) {
                decalDefinition.dynamicScale = true;
                decalDefinition.imageScaleXLogic = logicBooleanNumber2;
                decalDefinition.imageScaleYLogic = logicBooleanNumber3;
            }
            Integer logicBooleanUnit2 = iniFile.getInt(str2, "total_frames", (Integer) null);
            if (logicBooleanUnit2 != null) {
                decalDefinition.totalFrames = logicBooleanUnit2.intValue();
                if (decalDefinition.totalFrames < 1) {
                    throw new ConfigParseException("[" + str2 + "] TOTAL_FRAMES cannot be: " + decalDefinition.totalFrames + " (must be 1 or more)");
                }
            }
            decalDefinition.frameVerticalOrdering = iniFile.getBoolean(str2, "frame_verticalOrdering", (Boolean) false).booleanValue();
            decalDefinition.frameWidth = iniFile.getInt(str2, "frame_width", (Integer) (-1)).intValue();
            decalDefinition.frameHeight = iniFile.getInt(str2, "frame_height", (Integer) (-1)).intValue();
            if (decalDefinition.frameWidth != -1 && decalDefinition.totalFrames != -1) {
                throw new ConfigParseException("[" + str2 + "]TOTAL_FRAMES and frame_width cannot be both set");
            }
            if (decalDefinition.frameHeight != -1 && decalDefinition.frameHeight <= 0) {
                throw new ConfigParseException("[" + str2 + "]frame_height cannot be: " + decalDefinition.frameHeight);
            }
            if (decalDefinition.frameWidth != -1 && decalDefinition.frameWidth <= 0) {
                throw new ConfigParseException("[" + str2 + "]frame_width cannot be: " + decalDefinition.frameWidth);
            }
            if (decalDefinition.totalFrames != -1 && decalDefinition.totalFrames <= 0) {
                throw new ConfigParseException("[" + str2 + "]TOTAL_FRAMES cannot be: " + decalDefinition.totalFrames);
            }
            if (decalDefinition.frameHeight != -1 || decalDefinition.frameWidth != -1 || decalDefinition.totalFrames != -1) {
                decalDefinition.hasFrameConfig = true;
            }
            boolean zBooleanValue = iniFile.getBoolean(str2, "teamColors", (Boolean) false).booleanValue();
            Texture textureA = customUnitConfig.loadTexture(iniFile, str2, "image");
            if (textureA != null) {
                DecalImageSlice decalImageSlice = new DecalImageSlice();
                decalImageSlice.texture = textureA;
                if (decalImageSlice.texture != null && zBooleanValue) {
                    decalImageSlice.teamTextures = customUnitConfig.createTeamColoredTextures(textureA, customUnitConfig.teamColoringMode);
                }
                decalImageSlice.updateFromDefinition(decalDefinition);
                decalDefinition.image = decalImageSlice;
                decalDefinition.hasImage = true;
            }
            String string = iniFile.getString(str2, "imageStack", (String) null);
            if (string != null && !string.equals(VariableScope.nullOrMissingString)) {
                decalDefinition.hasImage = true;
                ArrayList arrayList = new ArrayList();
                for (String str3 : string.split(",")) {
                    String strTrim = str3.trim();
                    boolean z2 = zBooleanValue;
                    String strTrim2 = null;
                    if (strTrim.contains("(") && strTrim.contains(")")) {
                        String[] strArrB = StringUtils.splitAtFirst(strTrim, "(");
                        if (strArrB == null) {
                            throw new ConfigParseException("[" + str2 + "]imageStack: Unexpected format for: " + string);
                        }
                        strTrim = strArrB[0];
                        strTrim2 = strArrB[1].trim();
                    }
                    String[] strArrSplit = strTrim.split("\\*");
                    String str4 = strArrSplit[0];
                    int i3 = 1;
                    if (strArrSplit.length >= 2) {
                        i3 = Integer.parseInt(strArrSplit[1]);
                    }
                    if (strTrim2 != null) {
                        if (!strTrim2.endsWith(")")) {
                            throw new ConfigParseException("[" + str2 + "]imageStack: Missing ')' in: " + string);
                        }
                        for (String str5 : StringUtils.splitOutsideParens(strTrim2.substring(0, strTrim2.length() - 1), ",", false, false)) {
                            if (!str5.trim().equals(VariableScope.nullOrMissingString)) {
                                String[] strArrB2 = StringUtils.splitAtFirst(str5, "=");
                                if (strArrB2 == null) {
                                    throw new RuntimeException("[" + str2 + "]imageStack: Unexpected key format for: " + string);
                                }
                                String strTrim3 = strArrB2[0].trim();
                                String strTrim4 = strArrB2[1].trim();
                                if (strTrim3.equalsIgnoreCase("teamColors")) {
                                    z2 = IniFile.parseBoolean(str2, "imageStack", strTrim4);
                                } else if (strTrim3.equalsIgnoreCase("teamColor")) {
                                    z2 = IniFile.parseBoolean(str2, "imageStack", strTrim4);
                                } else {
                                    throw new RuntimeException("[" + str2 + "]imageStack: Unknown parameter: " + strTrim3);
                                }
                            }
                        }
                    }
                    DecalImageSlice decalImageSlice2 = new DecalImageSlice();
                    decalImageSlice2.texture = customUnitConfig.loadTexture(customUnitConfig.resourceLoadPath, str4, customUnitConfig.imageSmoothing, str2, "imageStack");
                    if (decalImageSlice2.texture == null) {
                        throw new ConfigParseException("[" + str2 + "]failed to load image " + str4);
                    }
                    if (z2) {
                        decalImageSlice2.teamTextures = customUnitConfig.createTeamColoredTextures(decalImageSlice2.texture, customUnitConfig.teamColoringMode);
                    }
                    decalImageSlice2.updateFromDefinition(decalDefinition);
                    for (int i4 = 0; i4 < i3; i4++) {
                        arrayList.add(decalImageSlice2);
                    }
                }
                if (arrayList.size() > 0) {
                    decalDefinition.imageStack = (DecalImageSlice[]) arrayList.toArray(new DecalImageSlice[0]);
                }
            }
            decalDefinition.stackHeightOffset = iniFile.getFloat(str2, "stack_hOffset", Float.valueOf(1.0f)).floatValue();
            decalDefinition.stackFrameOffset = iniFile.getInt(str2, "stack_frameOffset", (Integer) 0).intValue();
            decalDefinition.stackIndexStart = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "stack_indexStart", null);
            decalDefinition.stackIndexCount = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "stack_indexCount", null);
            Boolean bool = iniFile.getBoolean(str2, "stack_drawInReverseOrder", (Boolean) null);
            if ((bool != null && bool.booleanValue()) || (bool == null && decalDefinition.stackHeightOffset < 0.0f)) {
                decalDefinition.stackDrawInReverseOrder = true;
            }
            decalDefinition.frameLogic = iniFile.getLogicBooleanWithReturnType(customUnitConfig, str2, "frame", (LogicBoolean) null, LogicBoolean.ReturnType.number);
            decalDefinition.addBodyFrameMultipliedBy = iniFile.getInt(str2, "addBodyFrameMultipliedBy", (Integer) 0).intValue();
            decalDefinition.isVisible = iniFile.getLogicBoolean(customUnitConfig, str2, "isVisible", (LogicBoolean) null);
            decalDefinition.xOffsetRelative = iniFile.getFloat(str2, "xOffsetRelative", Float.valueOf(0.0f)).floatValue();
            decalDefinition.yOffsetRelative = iniFile.getFloat(str2, "yOffsetRelative", Float.valueOf(0.0f)).floatValue();
            decalDefinition.xOffsetAbsoluteLogic = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "xOffsetAbsolute", null);
            decalDefinition.yOffsetAbsoluteLogic = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "yOffsetAbsolute", null);
            if (LogicBoolean.isStaticNumber(decalDefinition.xOffsetAbsoluteLogic)) {
                decalDefinition.xOffsetAbsolute = LogicBoolean.getKnownStaticNumber(decalDefinition.xOffsetAbsoluteLogic);
                decalDefinition.xOffsetAbsoluteLogic = null;
            }
            if (LogicBoolean.isStaticNumber(decalDefinition.yOffsetAbsoluteLogic)) {
                decalDefinition.yOffsetAbsolute = LogicBoolean.getKnownStaticNumber(decalDefinition.yOffsetAbsoluteLogic);
                decalDefinition.yOffsetAbsoluteLogic = null;
            }
            decalDefinition.heightOffset = iniFile.getFloat(str2, "hOffset", Float.valueOf(0.0f)).floatValue();
            decalDefinition.dirOffset = iniFile.getFloat(str2, "dirOffset", Float.valueOf(0.0f)).floatValue();
            decalDefinition.pivotOffset = iniFile.getFloat(str2, "pivotOffset", Float.valueOf(0.0f)).floatValue();
            decalDefinition.alwaysStartDirAtZero = iniFile.getBooleanFromTwoKeys(str2, "alwaysStartDirAtZero", "alwayStartDirAtZero", (Boolean) false).booleanValue();
            decalDefinition.alwaysStartHeightAtZero = iniFile.getBoolean(str2, "alwaysStartHeightAtZero", (Boolean) false).booleanValue();
            if (decalDefinition.xOffsetRelative != 0.0f) {
            }
            decalDefinition.basePosition = iniFile.getInt(customUnitConfig, str2, "basePosition", null);
            decalDefinition.drawLineTo = iniFile.getInt(customUnitConfig, str2, "drawLineTo", null);
            String string2 = iniFile.getString(str2, "basePositionFromLegEnd", (String) null);
            if (string2 != null || 0 != 0) {
                if (string2 != null && 0 != 0) {
                    throw new ConfigParseException("[" + str2 + "]basePositionFromLegEnd and basePositionFromLegMiddle cannot be used at the same time");
                }
                if (0 != 0) {
                    str = null;
                    decalDefinition.basePositionFromLegMiddle = true;
                } else {
                    str = string2;
                }
                decalDefinition.basePositionFromLegIndex = customUnitConfig.findLegConfigIndex(str);
                if (decalDefinition.basePositionFromLegIndex == -1) {
                    throw new ConfigParseException("[" + str2 + "]basePositionFromLeg* failed to find: " + str);
                }
            }
            String string3 = iniFile.getString(str2, "basePositionFromTurret", (String) null);
            if (string3 != null) {
                TurretConfig turretConfigFindProjectileConfigByName = customUnitConfig.findProjectileConfigByName(string3);
                if (turretConfigFindProjectileConfigByName == null) {
                    throw new ConfigParseException("[" + str2 + "]basePositionFromTurret failed to find: " + string3);
                }
                decalDefinition.basePositionFromTurretIndex = turretConfigFindProjectileConfigByName.turretIndex;
            }
            if (decalDefinition.basePositionFromLegIndex != -1 && decalDefinition.basePositionFromTurretIndex != -1) {
                throw new ConfigParseException("[" + str2 + "]basePositionFromTurret and basePositionFromLeg cannot be used at the same time");
            }
            if ((decalDefinition.basePositionFromLegIndex != -1 || decalDefinition.basePositionFromTurretIndex != -1) && decalDefinition.basePosition != null) {
                throw new ConfigParseException("[" + str2 + "]basePositionFromTurret/basePositionFromLeg cannot be used at the same time as basePosition");
            }
            decalDefinition.shadowImage = customUnitConfig.loadTexture(iniFile, str2, "image_shadow");
            decalDefinition.shadowOffsetX = iniFile.getFloat(str2, "shadowOffsetX", Float.valueOf(1.0f)).floatValue();
            decalDefinition.shadowOffsetY = iniFile.getFloat(str2, "shadowOffsetY", Float.valueOf(1.0f)).floatValue();
            decalDefinition.color = iniFile.getColorAsInt(str2, "color", (Integer) (-1)).intValue();
            decalDefinition.lineWidth = iniFile.getFloat(str2, "lineWidth", Float.valueOf(1.0f)).floatValue();
            float f = 1.0f;
            LogicBoolean logicBooleanNumber4 = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "alpha", null);
            if (logicBooleanNumber4 != null) {
                if (LogicBoolean.isStaticNumber(logicBooleanNumber4)) {
                    float knownStaticNumber = LogicBoolean.getKnownStaticNumber(logicBooleanNumber4);
                    if (knownStaticNumber < 0.0f || knownStaticNumber > 1.0f) {
                        throw new ConfigParseException("[" + str2 + "]alpha should be between 0-1");
                    }
                    f = knownStaticNumber;
                } else {
                    decalDefinition.alpha = logicBooleanNumber4;
                }
            }
            if (decalDefinition.color != -1 || decalDefinition.lineWidth != 1.0f || f != 1.0f) {
                decalDefinition.paint = new GamePaint();
                decalDefinition.paint.b(decalDefinition.color);
                if (decalDefinition.color != -1) {
                    GraphicsUtils.a(decalDefinition.paint);
                }
                int iF = (int) (decalDefinition.paint.f() * f);
                if (iF < 0) {
                    iF = 0;
                }
                if (iF > 255) {
                    iF = 255;
                }
                decalDefinition.paint.c(iF);
                decalDefinition.paint.a(decalDefinition.lineWidth);
            }
            boolean z3 = true;
            if (LogicBoolean.isStaticFalse(decalDefinition.isVisible)) {
                z3 = false;
            }
            if (decalDefinition.drawLineTo == null && !decalDefinition.hasImage) {
                z3 = false;
            }
            if (f == 0.0f) {
                z3 = false;
            }
            customUnitConfig.customAttachments.add(decalDefinition);
            if (z3) {
                if (customUnitDecalRenderer == null) {
                    customUnitDecalRenderer = new CustomUnitDecalRenderer();
                    customUnitConfig.addOnDestroyListener(customUnitDecalRenderer);
                }
                if (!decalDefinition.onlyWhenSelected) {
                    customUnitDecalRenderer.h = true;
                }
                if (decalDefinition.shadowImage != null && decalDefinition.layer != DecalLayer.shadow) {
                    customUnitDecalRenderer.shadowDecals.add(decalDefinition);
                }
                if (decalDefinition.layer == DecalLayer.afterBody) {
                    fastArrayList = customUnitDecalRenderer.afterBodyDecals;
                } else if (decalDefinition.layer == DecalLayer.beforeBody) {
                    fastArrayList = customUnitDecalRenderer.beforeBodyDecals;
                } else if (decalDefinition.layer == DecalLayer.beforeUI) {
                    fastArrayList = customUnitDecalRenderer.beforeUIDecals;
                } else if (decalDefinition.layer == DecalLayer.shadow) {
                    fastArrayList = customUnitDecalRenderer.shadowDecals;
                } else if (decalDefinition.layer == DecalLayer.inactive) {
                    fastArrayList = null;
                } else {
                    fastArrayList = customUnitDecalRenderer.onTopDecals;
                }
                if (fastArrayList != null) {
                    fastArrayList.add(decalDefinition);
                    Collections.sort(fastArrayList);
                }
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: b */
    public void onUpdateActive(CustomUnit customUnit, float f) {
        GameEngine.getInstance();
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: a */
    public void onCreated(CustomUnit customUnit) {
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: d */
    public void renderBeforeBody(CustomUnit customUnit, float f) {
        renderDecals(customUnit, f, DecalLayer.shadow, this.shadowDecals);
        renderDecals(customUnit, f, DecalLayer.beforeBody, this.beforeBodyDecals);
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: e */
    public void renderAfterBody(CustomUnit customUnit, float f) {
        renderDecals(customUnit, f, DecalLayer.afterBody, this.afterBodyDecals);
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: c */
    public void renderOnTop(CustomUnit customUnit, float f) {
        renderDecals(customUnit, f, DecalLayer.onTop, this.onTopDecals);
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: f */
    public void renderBeforeUI(CustomUnit customUnit, float f) {
        renderDecals(customUnit, f, DecalLayer.beforeUI, this.beforeUIDecals);
    }

    /* JADX INFO: renamed from: a */
    public static Rect computeFrameSourceRect(DecalDefinition decalDefinition, DecalImageSlice decalImageSlice, Texture texture, int i2) {
        int i3 = decalImageSlice.frameWidth;
        int i4 = decalImageSlice.frameHeight;
        int i5 = 0;
        int i6 = 0;
        if (i2 > 0) {
            if (!decalDefinition.frameVerticalOrdering) {
                int i7 = 0;
                int i8 = i2;
                int i9 = decalImageSlice.frameCountX;
                if (i2 >= i9) {
                    i7 = 0 + (i2 / i9);
                    i8 = i2 % i9;
                }
                i5 = i8 * i3;
                i6 = i7 * i4;
            } else {
                int i10 = i2;
                int i11 = 0;
                int i12 = decalImageSlice.frameCountY;
                if (i2 >= i12) {
                    i11 = 0 + (i2 / i12);
                    i10 = i2 % i12;
                }
                i5 = i11 * i3;
                i6 = i10 * i4;
            }
        }
        Rect rect = scratchRect;
        rect.a = i5;
        rect.b = i6;
        rect.c = i5 + i3;
        rect.d = i6 + i4;
        return rect;
    }

    /* JADX INFO: renamed from: a */
    public static RectF computeFrameDestRect(DecalDefinition decalDefinition, DecalImageSlice decalImageSlice, Texture texture, float f, float f2) {
        int i2 = decalImageSlice.frameWidth;
        int i3 = decalImageSlice.frameHeight;
        float f3 = f - (i2 / 2);
        float f4 = f2 - (i3 / 2);
        RectF rectF = scratchRectF;
        rectF.a = f3;
        rectF.c = f3 + i2;
        rectF.b = f4;
        rectF.d = f4 + i3;
        return rectF;
    }

    /* JADX INFO: renamed from: a */
    public final void renderDecals(CustomUnit customUnit, float f, DecalLayer decalLayer, FastArrayList fastArrayList) {
        renderDecals(customUnit, f, decalLayer, fastArrayList, (PointF) null);
    }


    /* JADX INFO: renamed from: a */
    public static final void renderDecals(
            CustomUnit jx, float float2, DecalLayer fx, FastArrayList m, PointF pointF
    ) {
        int var5 = m.size;
        if (var5 != 0) {
            boolean var6 = jx.isSelected;
            boolean var7 = false;
            BaseUnit var8 = jx.getParentOrTransportUnit();
            if (var8 != null) {
                if (var8.isSelected) {
                    var7 = true;
                }

                BaseUnit var9 = var8.getParentOrTransportUnit();
                if (var9 != null && var9.isSelected) {
                    var7 = true;
                }
            }

            GameEngine var39 = GameEngine.getInstance();
            float var10 = var39.zoom;
            boolean var11 = fx == DecalLayer.shadow;
            Object[] var12 = m.getElements();

            for (int var13 = 0; var13 < var5; var13++) {
                DecalDefinition var14 = (DecalDefinition)var12[var13];
                if ((!var14.onlyWhenSelected || var6 || var7) && !(var14.onlyWithZoomLevelOrMore > var10) && (!var14.onlyWhileActive || jx.isAlive()) && (!var14.onlyWhileAlive || !jx.isDead)) {
                    if (var14.onlyWhenSelected) {
                        boolean var15 = var6;
                        if (var14.includeParentsSelection && var7) {
                            var15 = true;
                        }

                        if (!var15) {
                            continue;
                        }

                        PlayerTeam var16 = var39.playerTeam;
                        PlayerTeam var17 = jx.team;
                        if (var16 != null && (var14.onlyWhenSelectedByOwnPlayer && var17 != var16 || var14.onlyWhenSelectedByEnemyPlayer && !var17.isEnemyTeam(var39.playerTeam) || var14.onlyWhenSelectedByAllyNotOwnPlayer && (!var17.isAlliedTeam(var39.playerTeam) || var17 == var16))) {
                            continue;
                        }
                    }

                    if ((var14.isVisible == null || var14.isVisible.read(jx))
                            && (var14.onlyOnBodyFrameOf < 0 || jx.animationFrameIndex == var14.onlyOnBodyFrameOf)
                            && (!var14.onlyPlayersWithUnitControl || var39.gameUI.canControlUnit(jx))
                            && (var14.onlyTeam == TeamRelation.any || var14.onlyTeam == null || var39.playerTeam == null || var39.playerTeam.matchesTeamRelation(var14.onlyTeam, jx.team))
                            && (!var14.onlyInPreview || jx.isUnitParalyzed)
                            && (!var14.onlyOnNonPreview || !jx.isUnitParalyzed)) {
                        float var18;
                        float var19;
                        float var40;
                        float var42;
                        float var44;
                        if (var14.basePositionFromLegIndex != -1) {
                            LegInstance[] var20 = jx.legInstances;
                            LegConfig[] var21 = jx.unitConfig.legConfig;
                            if (var20 == null || var20.length <= var14.basePositionFromLegIndex || var21 == null || var21.length <= var14.basePositionFromLegIndex) {
                                continue;
                            }

                            LegInstance var22 = var20[var14.basePositionFromLegIndex];
                            LegConfig var23 = var21[var14.basePositionFromLegIndex];
                            var40 = jx.posX + var22.x;
                            var42 = jx.posY + var22.y;
                            var44 = jx.posZ + var22.height;
                            var18 = var22.angle + var22.animationRotation + var23.drawDirOffset + 90.0F;
                            var19 = var22.angle + var22.animationRotation + var23.drawDirOffset;
                            if (var14.basePositionFromLegMiddle) {
                                float var24 = jx.rotationSpeed;
                                if (jx.unitConfig.lockLegRotationWithMainTurret) {
                                    var24 = jx.movementLevels[jx.unitConfig.mainTurretIndex].targetX;
                                }

                                float var25 = Utility.fastCos(var24);
                                float var26 = Utility.fastSin(var24);
                                float var27 = var25 * var23.attachY - var26 * var23.attachX;
                                float var28 = var26 * var23.attachY + var25 * var23.attachX;
                                float var29 = Utility.getAngleBetweenPoints(var22.x, var22.y, var27, var28);
                                float var30 = Utility.distanceSq(var22.x, var22.y, var27, var28);
                                var18 = var29 + 90.0F;
                                var19 = var29 + 90.0F;
                            }
                        } else if (var14.basePositionFromTurretIndex != -1) {
                            if (var14.basePositionFromTurretIndex >= jx.movementLevels.length) {
                                continue;
                            }

                            int var49 = var14.basePositionFromTurretIndex;
                            Vector3D var55 = jx.getTurretBasePosition3D(var49);
                            var40 = var55.x;
                            var42 = var55.y;
                            var44 = jx.posZ + var55.z;
                            var18 = jx.movementLevels[var49].targetX + 90.0F;
                            var19 = jx.movementLevels[var49].targetX;
                        } else {
                            Object var50;
                            if (var14.basePosition == null) {
                                var50 = jx;
                            } else {
                                var50 = var14.basePosition.readUnit(jx);
                                if (var50 == null) {
                                    continue;
                                }
                            }

                            var40 = ((BaseUnit)var50).posX;
                            var42 = ((BaseUnit)var50).posY;
                            var44 = ((BaseUnit)var50).posZ;
                            if (pointF != null && var14.basePosition == null) {
                                var40 = pointF.x;
                                var42 = pointF.y;
                                var18 = 0.0F;
                            }

                            var18 = ((BaseUnit)var50).rotationSpeed + 90.0F;
                            var19 = ((BaseUnit)var50).rotationSpeed;
                            if (var14.basePosition == null && jx.unitConfig.lockBodyRotationWithMainTurret) {
                                float var56 = jx.movementLevels[jx.unitConfig.mainTurretIndex].targetX;
                                var18 = var56 + 90.0F;
                                var19 = var56;
                            }
                        }

                        if (var14.alwaysStartDirAtZero) {
                            var18 = 0.0F;
                        }

                        if (var14.alwaysStartHeightAtZero) {
                            var44 = 0.0F;
                        }

                        var19 += var14.pivotOffset;
                        var18 += var14.dirOffset;
                        var40 += var14.xOffsetAbsolute;
                        var42 += var14.yOffsetAbsolute;
                        if (var14.xOffsetAbsoluteLogic != null) {
                            var40 += var14.xOffsetAbsoluteLogic.readNumber(jx);
                        }

                        if (var14.yOffsetAbsoluteLogic != null) {
                            var42 += var14.yOffsetAbsoluteLogic.readNumber(jx);
                        }

                        if (var14.xOffsetRelative != 0.0F || var14.yOffsetRelative != 0.0F) {
                            float var51 = Utility.fastCos(var19);
                            float var57 = Utility.fastSin(var19);
                            float var61 = var14.xOffsetRelative;
                            float var65 = var14.yOffsetRelative;
                            var40 += var51 * var65 - var57 * var61;
                            var42 += var57 * var65 + var51 * var61;
                        }

                        var44 += var14.heightOffset;
                        if (var11 && var14.shadowImage != null) {
                            GraphicsEngine var54 = var39.renderGraphicsEngine;
                            float var60 = var40 - var39.viewpointXSnapped + var14.shadowOffsetX;
                            float var64 = var42 - var39.viewpointYSnapped + var14.shadowOffsetY;
                            Paint var70 = jx.getSelectionPaint();
                            Texture var75 = var14.shadowImage;
                            var54.k();
                            var54.a(var18, var60, var64);
                            var54.a(var75, var60, var64, var70);
                            var54.l();
                            return;
                        }

                        if (var14.hasImage) {
                            GraphicsEngine var52 = var39.renderGraphicsEngine;
                            float var58 = var40 - var39.viewpointXSnapped;
                            float var62 = var42 - var39.viewpointYSnapped - var44;
                            float var66 = var18;
                            Paint var68 = var14.paint;
                            if (var68 == null) {
                                var68 = jx.getRenderPaint();
                            }

                            if (var14.alpha != null) {
                                float var71 = var14.alpha.readNumber(jx);
                                if (var71 != 1.0F) {
                                    Paint var76 = scratchPaint;
                                    var76.b(var68.e());
                                    var76.a(var68.c());
                                    int var80 = (int)(var68.f() * var71);
                                    if (var80 < 0) {
                                        var80 = 0;
                                    }

                                    if (var80 > 255) {
                                        var80 = 255;
                                    }

                                    var76.c(var80);
                                    var68 = var76;
                                }
                            }

                            int var72;
                            if (var14.frameLogic != null) {
                                var72 = (int)var14.frameLogic.readNumber(jx);
                            } else {
                                var72 = 0;
                            }

                            var72 += jx.animationFrameIndex * var14.addBodyFrameMultipliedBy;
                            if (var14.image != null) {
                                DecalImageSlice var77 = var14.image;
                                Texture var81;
                                if (var77.teamTextures != null) {
                                    var81 = var77.teamTextures[jx.team.getTeamColorIndex()];
                                } else {
                                    var81 = var77.texture;
                                }

                                var52.k();
                                var52.a(var18, var58, var62);
                                float var84 = var14.imageScale;
                                float var88 = var14.imageScale;
                                if (var14.dynamicScale) {
                                    if (var14.imageScaleLogic != null) {
                                        float var90 = var14.imageScaleLogic.readNumber(jx);
                                        var84 = var90;
                                        var88 = var90;
                                    }

                                    if (var14.imageScaleXLogic != null) {
                                        var84 *= var14.imageScaleXLogic.readNumber(jx);
                                    }

                                    if (var14.imageScaleYLogic != null) {
                                        var88 *= var14.imageScaleYLogic.readNumber(jx);
                                    }
                                }

                                if (var84 != 1.0F || var88 != 1.0F) {
                                    var52.a(var84, var88, var58, var62);
                                }

                                if (!var14.hasFrameConfig) {
                                    var52.a(var81, var58, var62, (Paint)var68);
                                } else {
                                    Rect var91 = computeFrameSourceRect(var14, var77, var81, var72);
                                    RectF var31 = computeFrameDestRect(var14, var77, var81, var58, var62);
                                    var52.a(var81, var91, var31, (Paint)var68);
                                }

                                var52.l();
                            }

                            if (var14.imageStack != null) {
                                float var78 = var14.imageScale;
                                float var82 = var14.imageScale;
                                if (var14.dynamicScale) {
                                    if (var14.imageScaleLogic != null) {
                                        float var85 = var14.imageScaleLogic.readNumber(jx);
                                        var78 = var85;
                                        var82 = var85;
                                    }

                                    if (var14.imageScaleXLogic != null) {
                                        var78 *= var14.imageScaleXLogic.readNumber(jx);
                                    }

                                    if (var14.imageScaleYLogic != null) {
                                        var82 *= var14.imageScaleYLogic.readNumber(jx);
                                    }
                                }

                                DecalImageSlice[] var86 = var14.imageStack;
                                int var89 = 0;
                                int var92 = var86.length;
                                if (var14.stackIndexStart != null) {
                                    var89 = (int)var14.stackIndexStart.readNumber(jx);
                                    if (var89 < 0) {
                                        var89 = 0;
                                    }

                                    if (var89 >= var86.length) {
                                        var89 = var86.length;
                                    }
                                }

                                if (var14.stackIndexCount != null) {
                                    int var93 = (int)var14.stackIndexCount.readNumber(jx);
                                    var92 = var89 + var93;
                                    if (var92 < 0) {
                                        var92 = 0;
                                    }

                                    if (var92 >= var86.length) {
                                        var92 = var86.length;
                                    }
                                }

                                for (int var94 = var89; var94 < var92; var94++) {
                                    int var32 = var94;
                                    if (var14.stackDrawInReverseOrder) {
                                        var32 = var14.imageStack.length - 1 - var94;
                                    }

                                    DecalImageSlice var33 = var86[var32];
                                    Texture var34;
                                    if (var33.teamTextures != null) {
                                        var34 = var33.teamTextures[jx.team.getTeamColorIndex()];
                                    } else {
                                        var34 = var33.texture;
                                    }

                                    float var35 = var32 * var14.stackHeightOffset;
                                    var52.k();
                                    var52.a(var66, var58, var62 - var35);
                                    if (var78 != 1.0F || var82 != 1.0F) {
                                        var52.a(var78, var82, var58, var62 - var35);
                                    }

                                    int var36 = var72 + var32 * var14.stackFrameOffset;
                                    Rect var37 = computeFrameSourceRect(var14, var33, var34, var36);
                                    RectF var38 = computeFrameDestRect(var14, var33, var34, var58, var62 - var35);
                                    var52.a(var34, var37, var38, (Paint)var68);
                                    var52.l();
                                }
                            }
                        }

                        BaseUnit var53 = null;
                        if (var14.drawLineTo != null) {
                            var53 = var14.drawLineTo.readUnit(jx);
                        }

                        if (var53 != null) {
                            float var59 = var40 - var39.viewpointXSnapped;
                            float var63 = var42 - var39.viewpointYSnapped - var44;
                            float var67 = var53.posX - var39.viewpointXSnapped;
                            float var69 = var53.posY - var39.viewpointYSnapped - var53.posZ;
                            Paint var74 = var14.paint;
                            if (var74 == null) {
                                var74 = defaultLinePaint;
                            }

                            if (var14.alpha != null) {
                                float var79 = var14.alpha.readNumber(jx);
                                if (var79 != 1.0F) {
                                    Paint var83 = scratchPaint;
                                    var83.b(var74.e());
                                    int var87 = (int)(var74.f() * var79);
                                    if (var87 < 0) {
                                        var87 = 0;
                                    }

                                    if (var87 > 255) {
                                        var87 = 255;
                                    }

                                    var83.c(var87);
                                    var74 = var83;
                                }
                            }

                            var39.renderGraphicsEngine.a(var59, var63, var67, var69, (Paint)var74);
                        }
                    }
                }
            }
        }
    }
}
