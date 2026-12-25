package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.WrapperUnitAction;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.CustomUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.UnitSpawner;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.ui.LagHidingManager;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.m */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/m.class */
public final class AttachmentManagerHook extends CustomUnitRenderHook {
    /* JADX INFO: renamed from: a */
    public static final AttachmentManagerHook INSTANCE = new AttachmentManagerHook();

    /* JADX INFO: renamed from: a */
    public static void load(CustomUnitConfig customUnitConfig, IniFile iniFile) throws ConfigParseException {
        FastArrayList<String> sectionsStartingWith = iniFile.getSectionsStartingWith("attachment_");
        if (sectionsStartingWith.size() > 0) {
            customUnitConfig.addOnCreateListener(INSTANCE);
            short s = 0;
            for (String str : sectionsStartingWith) {
                String strSubstring = str.substring("attachment_".length());
                AttachmentSlotDefinition attachmentSlotDefinition = new AttachmentSlotDefinition();
                parseSlot(attachmentSlotDefinition, customUnitConfig, iniFile, str, strSubstring);
                attachmentSlotDefinition.slotName = strSubstring;
                attachmentSlotDefinition.slotIndex = s;
                s = (short) (s + 1);
                customUnitConfig.attachmentSlotDefinitions.add(attachmentSlotDefinition);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static void parseSlot(AttachmentSlotDefinition attachmentSlotDefinition, CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2) throws ConfigParseException {
        attachmentSlotDefinition.offsetX = iniFile.getFloatStrictRaw(str, "x");
        attachmentSlotDefinition.offsetY = iniFile.getFloatStrictRaw(str, "y");
        attachmentSlotDefinition.height = iniFile.getFloat(str, "height", Float.valueOf(attachmentSlotDefinition.height)).floatValue();
        attachmentSlotDefinition.lockDir = iniFile.getBoolean(str, "lockDir", Boolean.valueOf(attachmentSlotDefinition.lockDir)).booleanValue();
        attachmentSlotDefinition.redirectDamageToParent = iniFile.getBoolean(str, "redirectDamageToParent", Boolean.valueOf(attachmentSlotDefinition.redirectDamageToParent)).booleanValue();
        attachmentSlotDefinition.redirectDamageToParentShieldOnly = iniFile.getBoolean(str, "redirectDamageToParent_shieldOnly", Boolean.valueOf(attachmentSlotDefinition.redirectDamageToParentShieldOnly)).booleanValue();
        if (!attachmentSlotDefinition.redirectDamageToParent && attachmentSlotDefinition.redirectDamageToParentShieldOnly) {
            throw new ConfigParseException("[" + str + "] redirectDamageToParent_shieldOnly requires redirectDamageToParent");
        }
        attachmentSlotDefinition.canBeAttackedAndDamaged = iniFile.getBoolean(str, "canBeAttackedAndDamaged", Boolean.valueOf(attachmentSlotDefinition.canBeAttackedAndDamaged)).booleanValue();
        attachmentSlotDefinition.isUnselectable = iniFile.getBoolean(str, "isUnselectable", Boolean.valueOf(attachmentSlotDefinition.isUnselectable)).booleanValue();
        attachmentSlotDefinition.isUnselectableAsTarget = iniFile.getBoolean(str, "isUnselectableAsTarget", Boolean.valueOf(attachmentSlotDefinition.isUnselectable)).booleanValue();
        attachmentSlotDefinition.isVisible = iniFile.getBoolean(str, "isVisible", Boolean.valueOf(attachmentSlotDefinition.isVisible)).booleanValue();
        attachmentSlotDefinition.showMiniHp = iniFile.getBoolean(str, "showMiniHp", Boolean.valueOf(attachmentSlotDefinition.showMiniHp)).booleanValue();
        attachmentSlotDefinition.hideHp = iniFile.getBoolean(str, "hideHp", Boolean.valueOf(attachmentSlotDefinition.hideHp)).booleanValue();
        attachmentSlotDefinition.showAllActionsFrom = iniFile.getLogicBoolean(customUnitConfig, str, "showAllActionsFrom", (LogicBoolean) null);
        if (LogicBoolean.isStaticFalse(attachmentSlotDefinition.showAllActionsFrom)) {
            attachmentSlotDefinition.showAllActionsFrom = null;
        }
        Float f = iniFile.getFloat(str, "idleDir", (Float) null);
        Float f2 = iniFile.getFloat(str, "idleDirReversing", (Float) null);
        if (f != null) {
            attachmentSlotDefinition.idleDir = f.floatValue();
            attachmentSlotDefinition.idleDirReversing = f.floatValue();
        }
        if (f2 != null) {
            attachmentSlotDefinition.idleDirReversing = f2.floatValue();
        } else {
            attachmentSlotDefinition.idleDirReversing = attachmentSlotDefinition.idleDir;
        }
        attachmentSlotDefinition.resetRotationWhenNotAttacking = iniFile.getBoolean(str, "resetRotationWhenNotAttacking", (Boolean) false).booleanValue();
        attachmentSlotDefinition.rotateWithParent = iniFile.getBoolean(str, "rotateWithParent", Boolean.valueOf(attachmentSlotDefinition.rotateWithParent)).booleanValue();
        attachmentSlotDefinition.lockLegMovement = iniFile.getBoolean(str, "lockLegMovement", Boolean.valueOf(attachmentSlotDefinition.lockLegMovement)).booleanValue();
        attachmentSlotDefinition.freezeLegMovement = iniFile.getBoolean(str, "freezeLegMovement", Boolean.valueOf(attachmentSlotDefinition.freezeLegMovement)).booleanValue();
        attachmentSlotDefinition.lockRotation = iniFile.getBoolean(str, "lockRotation", Boolean.valueOf(attachmentSlotDefinition.lockRotation)).booleanValue();
        if (attachmentSlotDefinition.lockRotation && attachmentSlotDefinition.resetRotationWhenNotAttacking) {
            throw new ConfigParseException("[" + str + "] Cannot use lockRotation and resetRotationWhenIdle at same time");
        }
        attachmentSlotDefinition.keepAliveWhenParentDies = iniFile.getBoolean(str, "keepAliveWhenParentDies", Boolean.valueOf(attachmentSlotDefinition.keepAliveWhenParentDies)).booleanValue();
        attachmentSlotDefinition.spawnUnit = UnitSpawner.loadSingle(customUnitConfig, iniFile, str, "onCreateSpawnUnitOf");
        if (attachmentSlotDefinition.spawnUnit.isEmpty()) {
            attachmentSlotDefinition.spawnUnit = null;
        }
        attachmentSlotDefinition.createIncompleteIfParentIs = iniFile.getBoolean(str, "createIncompleteIfParentIs", Boolean.valueOf(attachmentSlotDefinition.createIncompleteIfParentIs)).booleanValue();
        attachmentSlotDefinition.onConvertKeepExistingUnitInSameSlot = iniFile.getBoolean(str, "onConvertKeepExistingUnitInSameSlot", Boolean.valueOf(attachmentSlotDefinition.onConvertKeepExistingUnitInSameSlot)).booleanValue();
        attachmentSlotDefinition.onParentTeamChangeKeepCurrentTeam = iniFile.getBoolean(str, "onParentTeamChangeKeepCurrentTeam", Boolean.valueOf(attachmentSlotDefinition.onParentTeamChangeKeepCurrentTeam)).booleanValue();
        attachmentSlotDefinition.setDrawLayerOnBottom = iniFile.getBoolean(str, "setDrawLayerOnBottom", Boolean.valueOf(attachmentSlotDefinition.setDrawLayerOnBottom)).booleanValue();
        if (attachmentSlotDefinition.setDrawLayerOnBottom) {
            attachmentSlotDefinition.setDrawLayerOnTop = false;
        }
        attachmentSlotDefinition.setDrawLayerOnTop = iniFile.getBoolean(str, "setDrawLayerOnTop", Boolean.valueOf(attachmentSlotDefinition.setDrawLayerOnTop)).booleanValue();
        if (attachmentSlotDefinition.setDrawLayerOnTop && attachmentSlotDefinition.setDrawLayerOnBottom) {
            throw new ConfigParseException("[" + str + "] Cannot use setDrawLayerOnTop and setDrawLayerOnBottom at same time");
        }
        attachmentSlotDefinition.addTransportedUnits = iniFile.getBoolean(str, "addTransportedUnits", Boolean.valueOf(attachmentSlotDefinition.addTransportedUnits)).booleanValue();
        attachmentSlotDefinition.unloadInCurrentPosition = iniFile.getBoolean(str, "unloadInCurrentPosition", Boolean.valueOf(attachmentSlotDefinition.unloadInCurrentPosition)).booleanValue();
        attachmentSlotDefinition.smoothlyBlendPositionWhenExistingUnitAdded = iniFile.getBoolean(str, "smoothlyBlendPositionWhenExistingUnitAdded", Boolean.valueOf(attachmentSlotDefinition.smoothlyBlendPositionWhenExistingUnitAdded)).booleanValue();
        if (attachmentSlotDefinition.smoothlyBlendPositionWhenExistingUnitAdded) {
            attachmentSlotDefinition.smoothBlendPositionTimeMillis = 500.0f;
        } else {
            attachmentSlotDefinition.smoothBlendPositionTimeMillis = 0.0f;
        }
        attachmentSlotDefinition.detachIfWantingToMove = iniFile.getBoolean(str, "deattachIfWantingToMove", Boolean.valueOf(attachmentSlotDefinition.detachIfWantingToMove)).booleanValue();
        attachmentSlotDefinition.hidden = iniFile.getBoolean(str, "hidden", Boolean.valueOf(attachmentSlotDefinition.hidden)).booleanValue();
        attachmentSlotDefinition.prioritizeParentsMainTarget = iniFile.getBoolean(str, "prioritizeParentsMainTarget", Boolean.valueOf(attachmentSlotDefinition.prioritizeParentsMainTarget)).booleanValue();
        attachmentSlotDefinition.onlyAttackParentsMainTarget = iniFile.getBoolean(str, "onlyAttackParentsMainTarget", Boolean.valueOf(attachmentSlotDefinition.onlyAttackParentsMainTarget)).booleanValue();
        attachmentSlotDefinition.alwaysAllowedToAttackParentsMainTarget = iniFile.getBoolean(str, "alwaysAllowedToAttackParentsMainTarget", Boolean.valueOf(attachmentSlotDefinition.alwaysAllowedToAttackParentsMainTarget)).booleanValue();
        attachmentSlotDefinition.canAttack = iniFile.getBoolean(str, "canAttack", Boolean.valueOf(attachmentSlotDefinition.canAttack)).booleanValue();
        attachmentSlotDefinition.keepWaypointsNeedingMovement = iniFile.getBoolean(str, "keepWaypointsNeedingMovement", Boolean.valueOf(attachmentSlotDefinition.keepWaypointsNeedingMovement)).booleanValue();
        if (attachmentSlotDefinition.addTransportedUnits) {
            customUnitConfig.attachmentBool = true;
        }
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: a */
    public void onInactiveUpdate(CustomUnit customUnit, float f) {
        onUpdateActive(customUnit, f);
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: b */
    public void onUpdateActive(CustomUnit customUnit, float f) {
        float f2;
        GameEngine gameEngine = GameEngine.getInstance();
        CustomUnitConfig customUnitConfig = customUnit.unitConfig;
        FastArrayList fastArrayList = customUnitConfig.attachmentSlotDefinitions;
        if (fastArrayList.size == 0) {
            return;
        }
        if (customUnitConfig.attachmentBool) {
            Object[] objArrA = fastArrayList.getElements();
            for (int i = 0; i < fastArrayList.size; i++) {
                AttachmentSlotDefinition attachmentSlotDefinition = (AttachmentSlotDefinition) objArrA[i];
                if (attachmentSlotDefinition.addTransportedUnits && customUnit.transportedUnits.size > 0 && getAttachedUnit(customUnit, attachmentSlotDefinition) == null) {
                    Iterator it = customUnit.transportedUnits.iterator();
                    while (it.hasNext()) {
                        BaseUnit baseUnit = (BaseUnit) it.next();
                        if ((baseUnit instanceof OrderableUnit) && baseUnit.parentEntity == null && customUnit.attachUnit((OrderableUnit) baseUnit, attachmentSlotDefinition)) {
                            baseUnit.transportContainer = null;
                            break;
                        }
                    }
                }
            }
        }
        FastArrayList fastArrayList2 = customUnit.C;
        if (fastArrayList2 == null) {
            return;
        }
        float f3 = customUnit.rotationSpeed - customUnit.previousRotationSpeed;
        customUnit.previousRotationSpeed = customUnit.rotationSpeed;
        Object[] objArrA2 = fastArrayList2.getElements();
        for (int i2 = fastArrayList2.size - 1; i2 >= 0; i2--) {
            OrderableUnit orderableUnit = (OrderableUnit) objArrA2[i2];
            if (orderableUnit != null) {
                if (orderableUnit.isDead) {
                    orderableUnit.detachFromParent();
                    objArrA2[i2] = null;
                } else {
                    if (customUnit.transportContainer != null) {
                        if (orderableUnit.transportContainer == null) {
                            orderableUnit.transportContainer = customUnit.transportContainer;
                            gameEngine.gameUI.deselectUnit(orderableUnit);
                        }
                    } else if (orderableUnit.transportContainer != null && orderableUnit.transportContainer != customUnit) {
                        orderableUnit.transportContainer = null;
                    }
                    AttachmentSlotDefinition attachmentSlotDefinition2 = (AttachmentSlotDefinition) fastArrayList.get(i2);
                    float fFastCos = Utility.fastCos(customUnit.rotationSpeed);
                    float fFastSin = Utility.fastSin(customUnit.rotationSpeed);
                    float f4 = (fFastCos * attachmentSlotDefinition2.offsetY) - (fFastSin * attachmentSlotDefinition2.offsetX);
                    float f5 = (fFastSin * attachmentSlotDefinition2.offsetY) + (fFastCos * attachmentSlotDefinition2.offsetX);
                    float f6 = f4 + customUnit.posX;
                    float f7 = f5 + customUnit.posY;
                    float f8 = customUnit.posZ + attachmentSlotDefinition2.height;
                    if (GameViewUtils.isTimeActive(orderableUnit.attachmentStartTimeMillis, (int) attachmentSlotDefinition2.smoothBlendPositionTimeMillis)) {
                        orderableUnit.posX += (f6 - orderableUnit.posX) * 0.05f;
                        orderableUnit.posY += (f7 - orderableUnit.posY) * 0.05f;
                        orderableUnit.posZ += (f8 - orderableUnit.posZ) * 0.05f;
                    } else {
                        orderableUnit.posX = f6;
                        orderableUnit.posY = f7;
                        orderableUnit.posZ = f8;
                    }
                    if (orderableUnit.buildProgress < 1.0f && attachmentSlotDefinition2.createIncompleteIfParentIs) {
                        orderableUnit.setBuildProgress(customUnit.buildProgress);
                        orderableUnit.paidBuildProgress = customUnit.buildProgress;
                    }
                    if (attachmentSlotDefinition2.setDrawLayerOnTop) {
                        if (orderableUnit.drawLayer <= customUnit.drawLayer) {
                            int i3 = 0;
                            if (orderableUnit instanceof CustomUnit) {
                                i3 = ((CustomUnit) orderableUnit).unitConfig.drawLayer;
                            }
                            orderableUnit.drawLayer = customUnit.drawLayer;
                            orderableUnit.drawOrder = customUnit.drawOrder + 1 + i3;
                        }
                    } else if (attachmentSlotDefinition2.setDrawLayerOnBottom && orderableUnit.drawLayer >= customUnit.drawLayer) {
                        orderableUnit.drawLayer = customUnit.drawLayer;
                        orderableUnit.drawOrder = customUnit.drawOrder - 1;
                    }
                    if (customUnit.isRotating) {
                        f2 = customUnit.rotationSpeed + attachmentSlotDefinition2.idleDirReversing;
                    } else {
                        f2 = customUnit.rotationSpeed + attachmentSlotDefinition2.idleDir;
                    }
                    if (!orderableUnit.isBuildingUnit()) {
                        if (attachmentSlotDefinition2.lockRotation) {
                            orderableUnit.setRotation(f2);
                        } else {
                            if (f3 != 0.0f && attachmentSlotDefinition2.rotateWithParent) {
                                orderableUnit.addRotation(f3);
                            }
                            if (attachmentSlotDefinition2.resetRotationWhenNotAttacking && orderableUnit.attackTarget == null) {
                                orderableUnit.faceTowardPosition(f, f2);
                            }
                        }
                    }
                    if (attachmentSlotDefinition2.onlyAttackParentsMainTarget) {
                        orderableUnit.attackTarget = customUnit.attackTarget;
                        orderableUnit.turretRotation = 5.0f;
                    }
                    if (attachmentSlotDefinition2.alwaysAllowedToAttackParentsMainTarget && orderableUnit.attackTarget == null) {
                        orderableUnit.attackTarget = customUnit.attackTarget;
                    }
                    if (attachmentSlotDefinition2.prioritizeParentsMainTarget && customUnit.attackTarget != null && orderableUnit.attackTarget != customUnit.attackTarget) {
                        boolean z = false;
                        if (attachmentSlotDefinition2.alwaysAllowedToAttackParentsMainTarget) {
                            z = true;
                        }
                        if (orderableUnit.isValidAttackTarget(customUnit.attackTarget, z)) {
                            orderableUnit.attackTarget = customUnit.attackTarget;
                            orderableUnit.turretRotation = 5.0f;
                        }
                    }
                    if (orderableUnit instanceof CustomUnit) {
                        CustomUnit customUnit2 = (CustomUnit) orderableUnit;
                        if (attachmentSlotDefinition2.lockLegMovement) {
                            customUnit2.previousLegX = customUnit2.posX;
                            customUnit2.previousLegX = customUnit2.posY;
                            customUnit2.previousLegZ = customUnit2.posZ;
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void detachAttachments(CustomUnit customUnit, boolean z) {
        FastArrayList fastArrayList = customUnit.C;
        if (fastArrayList == null) {
            return;
        }
        FastArrayList fastArrayList2 = customUnit.unitConfig.attachmentSlotDefinitions;
        Object[] objArrA = fastArrayList.getElements();
        for (int i = fastArrayList.size - 1; i >= 0; i--) {
            OrderableUnit orderableUnit = (OrderableUnit) objArrA[i];
            if (orderableUnit != null) {
                AttachmentSlotDefinition attachmentSlotDefinition = (AttachmentSlotDefinition) fastArrayList2.get(i);
                orderableUnit.detachFromParent();
                objArrA[i] = null;
                if (z && !attachmentSlotDefinition.keepAliveWhenParentDies) {
                    orderableUnit.removeFromGame();
                }
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: b */
    public void onDestroyed(CustomUnit customUnit) {
        detachAttachments(customUnit, true);
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: c */
    public void onRemoved(CustomUnit customUnit) {
        detachAttachments(customUnit, true);
    }


    @Override
    /* JADX INFO: renamed from: a */
    public void onCreated(CustomUnit j) {
        boolean var2 = false;
        FastArrayList var3 = j.unitConfig.attachmentSlotDefinitions;
        Object[] var4 = var3.getElements();

        for (int var5 = var3.size - 1; var5 >= 0; var5--) {
            AttachmentSlotDefinition var6 = (AttachmentSlotDefinition) var4[var5];
            if (var6.spawnUnit != null) {
                OrderableUnit var7 = getAttachedUnit(j, var6);
                if (var7 != null) {
                    if (var6.onConvertKeepExistingUnitInSameSlot) {
                        continue;
                    }

                    var7.removeFromGame();
                }

                FastArrayList var8 = new FastArrayList();
                var6.spawnUnit.spawn(var8, j.team, j, true);
                if (var8.size() > 1) {
                    GameEngine.logColored("onCreateSpawnUnitOf: created an extra " + (var8.size() - 1) + " units");

                    for (int var9 = 1; var9 < var8.size(); var9++) {
                        ((BaseUnit) var8.get(var9)).removeFromGame();
                    }
                }

                if (var8.size() == 0) {
                    GameEngine.logColored("onCreateSpawnUnitOf: Warning no units created");
                } else {
                    BaseUnit var11 = (BaseUnit) var8.get(0);
                    if (!(var11 instanceof OrderableUnit)) {
                        GameEngine.logColored("onCreateSpawnUnitOf: Warning " + var11.getUnitType().getUnitTypeDescriptionShort() + " not an orderable unit type, cannot attach");
                        var11.removeFromGame();
                    } else {
                        OrderableUnit var10 = (OrderableUnit) var11;
                        if (j.attachUnit(var10, var6)) {
                            var10.attachmentStartTimeMillis = -9999;
                            if (j.buildProgress < 1.0F && var6.createIncompleteIfParentIs) {
                                var10.setBuildProgress(j.buildProgress);
                                var10.paidBuildProgress = j.buildProgress;
                            }

                            var2 = true;
                        }
                    }
                }
            }
        }

        if (var2) {
            this.onUpdateActive(j, 0.0F);
        }
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: a */
    public void onConfigChanged(CustomUnit customUnit, CustomUnitConfig customUnitConfig) {
        FastArrayList fastArrayList = customUnit.C;
        FastArrayList fastArrayList2 = customUnit.unitConfig.attachmentSlotDefinitions;
        if (fastArrayList2.size() == 0) {
            customUnit.C = null;
            return;
        }
        if (fastArrayList == null) {
            return;
        }
        for (int size = fastArrayList.size() - 1; size >= 0; size--) {
            OrderableUnit orderableUnit = (OrderableUnit) fastArrayList.get(size);
            if (orderableUnit != null && size >= fastArrayList2.size()) {
                orderableUnit.removeFromGame();
                fastArrayList.remove(size);
            }
        }
        for (int size2 = fastArrayList.size() - 1; size2 >= 0; size2--) {
            OrderableUnit orderableUnit2 = (OrderableUnit) fastArrayList.get(size2);
            if (orderableUnit2 != null) {
                orderableUnit2.attachmentData = (AttachmentSlotDefinition) fastArrayList2.get(size2);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static AttachmentSlotDefinition getSlotDefinition(CustomUnit customUnit, short s) {
        FastArrayList fastArrayList = customUnit.unitConfig.attachmentSlotDefinitions;
        if (fastArrayList.size <= s) {
            return null;
        }
        return (AttachmentSlotDefinition) fastArrayList.get(s);
    }

    /* JADX INFO: renamed from: a */
    public static OrderableUnit getAttachedUnit(CustomUnit customUnit, AttachmentSlotDefinition attachmentSlotDefinition) {
        short s;
        FastArrayList fastArrayList = customUnit.C;
        if (fastArrayList == null || fastArrayList.size <= (s = attachmentSlotDefinition.slotIndex)) {
            return null;
        }
        return (OrderableUnit) fastArrayList.get(s);
    }

    /* JADX INFO: renamed from: a */
    public static boolean setAttachedUnit(CustomUnit customUnit, AttachmentSlotDefinition attachmentSlotDefinition, OrderableUnit orderableUnit) {
        CustomUnitConfig customUnitConfig = customUnit.unitConfig;
        short s = attachmentSlotDefinition.slotIndex;
        if (customUnitConfig.attachmentSlotDefinitions.size <= s && orderableUnit != null) {
            GameEngine.logColored("setAttachedUnitLookup: slot:" + ((int) s) + " larger than max slot size:" + customUnitConfig.attachmentSlotDefinitions.size);
            return false;
        }
        if (customUnit.C == null) {
            customUnit.C = new FastArrayList();
        }
        FastArrayList fastArrayList = customUnit.C;
        if (fastArrayList.size() == 0) {
            customUnit.previousRotationSpeed = customUnit.rotationSpeed;
        }
        if (orderableUnit == null && s >= fastArrayList.size()) {
            return true;
        }
        while (fastArrayList.size() <= s) {
            fastArrayList.add(null);
        }
        fastArrayList.set(s, orderableUnit);
        return true;
    }

    /* JADX INFO: renamed from: a */
    public static void addAttachedUnitActions(CustomUnit customUnit, FastArrayList fastArrayList, boolean z) {
        AttachmentSlotDefinition attachmentSlotDefinitionDn;
        boolean zA;
        FastArrayList<BaseUnit> fastArrayList2 = customUnit.C;
        if (fastArrayList2 != null) {
            for (BaseUnit baseUnit : fastArrayList2) {
                if (baseUnit != null && (baseUnit instanceof OrderableUnit) && (attachmentSlotDefinitionDn = baseUnit.getAttachmentData()) != null && attachmentSlotDefinitionDn.showAllActionsFrom != null) {
                    for (AbstractUnitAction abstractUnitAction : baseUnit.getAvailableActions()) {
                        if (z) {
                            zA = LagHidingManager.readLogicBooleanWithSnapshot(attachmentSlotDefinitionDn.showAllActionsFrom, customUnit);
                        } else {
                            zA = attachmentSlotDefinitionDn.showAllActionsFrom.read(customUnit);
                        }
                        if (zA) {
                            fastArrayList.add(new WrapperUnitAction(abstractUnitAction, (OrderableUnit) baseUnit, abstractUnitAction.getActionId()));
                        }
                    }
                }
            }
        }
    }
}
