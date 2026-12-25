package com.corrodinggames.rts.gameFramework.mission;

import android.graphics.PointF;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.gameFramework.Command;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.mission.conditions.TriggerCondition;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.ui.Message;
import com.corrodinggames.rts.gameFramework.ui.MinimapEffectType;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/d.class */
public class TriggerExecutor {
    /* JADX INFO: renamed from: a */
    public static void execute(final MissionEngine f, final MapTrigger a) throws MapLoadException {
        final GameEngine instance = GameEngine.getInstance();
        boolean b = false;
        if (!a.isActive) {
            b = true;
        }
        f.logTriggerActivated(a);
        a.i = true;
        a.isActive = true;
        a.activationTime = instance.gameTimeMillis;
        boolean b2 = false;
        if (a.globalMessage != null) {
            final Message addMessage = instance.gameUI.messageManager.addMessage(null, a.globalMessage.resolveText());
            if (addMessage != null) {
                final String s = "globalMessage_delayPerChar";
                final String b3 = a.getDescription(s);
                if (b3 != null) {
                    if (b3.equals("slow")) {
                        addMessage.delayPerCharMs = 18;
                    }
                    else {
                        final int n = a.getMilliseconds(s, -1);
                        if (n != -1) {
                            addMessage.delayPerCharMs = n;
                        }
                    }
                }
                final int n = a.getColor("globalMessage_textColor", -1);
                if (n != -1) {
                    addMessage.textColor = n;
                }
            }
            b2 = true;
        }
        final String b4 = a.getDescription("debugMessage");
        if (b4 != null) {
            a.logDebug("Debug: " + b4);
            if (instance.isGameStarted && instance.isDebugTempMode) {
                NetworkEngine.a((String)null, "Debug: " + b4);
            }
            b2 = true;
        }
        if (a.getBoolean("showOnMap", false)) {
            instance.minimap.addEffect(a.getCenterX(), a.getCenterY(), MinimapEffectType.message);
            b2 = true;
        }
        if (a.conditions.size > 0) {
            final Iterator iterator = a.conditions.iterator();
            while (iterator.hasNext()) {
                if (((TriggerCondition)iterator.next()).onActivate(a)) {
                    b2 = true;
                }
            }
        }
        if (a.triggerType == TriggerType.objective) {
            if (b) {
                a.logDebug("objective met");
            }
            b2 = true;
        }
        if (a.triggerType == TriggerType.trigger_basic) {
            b2 = true;
        }
        if (a.triggerType == TriggerType.trigger_unitDetect) {
            b2 = true;
        }
        if (a.triggerType == TriggerType.trigger_teamTagDetect) {
            b2 = true;
        }
        if (a.triggerType == TriggerType.mapText) {
            b2 = true;
        }
        if (a.triggerType == TriggerType.moveCamera) {
            b2 = true;
            final float n2 = (float)a.getCenterX();
            final float n3 = (float)a.getCenterY();
            instance.centerViewpoint(n2, n3);
        }
        if (a.triggerType == TriggerType.event_unitAdd) {
            final float n2 = (float)a.getCenterX();
            final float n3 = (float)a.getCenterY();
            final float float3 = 0.0f;
            final float float4 = 0.0f;
            final PlayerTeam a2 = a.getTeam();
            final BaseUnit am = null;
            final boolean boolean6 = false;
            final FastArrayList m = null;
            final boolean boolean7 = false;
            if (a2 == null) {
                a.reportError("No team set, cannot spawn");
            }
            else if (a.unitSpawner != null) {
                a.unitSpawner.spawn(n2, n3, float3, float4, a2, boolean6, am, m, boolean7);
            }
            else {
                a.reportError("No valid unit list to spawn");
            }
            b2 = true;
        }
        if (a.triggerType == TriggerType.event_changeCredits) {
            final PlayerTeam a3 = a.getTeam();
            if (a3 == null) {
                a.reportError("Team not set for changeCredits");
                return;
            }
            final Integer d = a.getInteger("set");
            if (d != null) {
                a3.credits = d;
            }
            final Integer d2 = a.getInteger("add");
            if (d2 != null) {
                a3.addCredits((float)d2);
            }
            b2 = true;
        }
        else if (a.triggerType == TriggerType.event_teamTags) {
            final PlayerTeam a4 = a.getTeam();
            if (a4 == null) {
                a.reportError("Team not set for event_teamTags");
                return;
            }
            final String a5 = a.getPropertyOrDefault("addTeamTags", (String)null);
            if (a5 != null) {
                a4.addTeamAnimationTags(AnimationTag.parse(a5));
            }
            final String a6 = a.getPropertyOrDefault("removeTeamTags", (String)null);
            if (a6 != null) {
                a4.removeTeamAnimationTags(AnimationTag.parse(a6));
            }
            b2 = true;
        }
        else {
            if (a.triggerType != TriggerType.event_move) {
                if (a.triggerType == TriggerType.event_unitRemove) {
                    final FastArrayList<BaseUnit> list = new FastArrayList();
                    for (final BaseUnit object : BaseUnit.bE) {
                        if (object instanceof OrderableUnit && a.containsUnit(object) && a.isUnitEligible(object)) {
                            list.add(object);
                        }
                    }
                    if (list.size() > 0) {
                        for (final BaseUnit baseUnit : list) {
                            baseUnit.removeFromGame();
                            if (baseUnit instanceof OrderableUnit && baseUnit.isBuildingUnit()) {
                                instance.pathfindingEngine.updateCostsForUnit((OrderableUnit)baseUnit);
                            }
                        }
                    }
                    b2 = true;
                }
                if (!b2) {
                    a.logDebug("Trigger activated with no effect");
                }
                return;
            }
            final String b5 = a.getDescription("target");
            if (b5 == null) {
                MissionEngine.reportScriptError("Move trigger has no target id:" + a.name);
                return;
            }
            final PointF f2 = f.findPoint(b5);
            if (f2 == null) {
                MissionEngine.reportScriptError("Move trigger: Cannot find target for:" + a.name + " target:" + b5);
                return;
            }
            final PlayerTeam a7 = a.getTeam();
            if (a7 == null) {
                MissionEngine.reportScriptError("Team not set map trigger:" + a.name);
                return;
            }
            int n4 = 0;
            final Command commandForTeam = instance.commandController.createCommandForTeam(a7);
            for (final BaseUnit baseUnit2 : BaseUnit.bE) {
                if (baseUnit2.team == a7 && baseUnit2 instanceof OrderableUnit && a.containsUnit(baseUnit2) && a.isUnitEligible(baseUnit2)) {
                    commandForTeam.addUnitToCommand((OrderableUnit)baseUnit2);
                    ++n4;
                }
            }
            commandForTeam.setMoveTarget(f2.x, f2.y);
            if (b) {
                f.logTrigger("firstActivation: move at:" + instance.gameTimeMillis + " for teamId:" + a7.teamId + " to targetId:" + b5 + " (#units:" + n4 + ")");
            }
            if (a.getDescription("unload") != null) {
                for (final BaseUnit baseUnit3 : BaseUnit.bE) {
                    if (baseUnit3.team == a7 && baseUnit3 instanceof OrderableUnit && a.containsUnit(baseUnit3) && a.isUnitEligible(baseUnit3) && baseUnit3.canTransportUnits()) {
                        final OrderableUnit targetUnit = (OrderableUnit)baseUnit3;
                        final Command commandForTeam2 = instance.commandController.createCommandForTeam(a7);
                        commandForTeam2.isQueued = true;
                        commandForTeam2.addUnitToCommand(targetUnit);
                        commandForTeam2.setActionId(targetUnit.getUnloadActionId());
                    }
                }
            }
            b2 = true;
        }
    }
}
