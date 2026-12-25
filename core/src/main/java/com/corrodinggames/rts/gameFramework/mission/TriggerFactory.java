package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.map.MapObject;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.LocaleString;
import com.corrodinggames.rts.game.units.custom.UnitSpawner;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.mission.conditions.TeamTagDetectCondition;
import com.corrodinggames.rts.gameFramework.mission.conditions.UnitCountCondition;
import io.github.rwx.render.canvas.Paint;
import io.github.rwx.render.canvas.Typeface;

import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/c.class */
public class TriggerFactory {
    /* JADX INFO: renamed from: a */
    public static MapTrigger loadTrigger(MissionEngine missionEngine, MapObject mapObject) throws MapLoadException {
        try {
            GameEngine gameEngine = GameEngine.getInstance();
            String str = mapObject.name;
            if (str == null) {
                str = "NULL";
            }
            String description = mapObject.getDescription("id");
            if (description != null && !description.equals(VariableScope.nullOrMissingString)) {
                str = description;
            }
            String strTrim = str.trim();
            String str2 = mapObject.type;
            if (str2 != null) {
                TriggerType triggerTypeA = TriggerType.fromTypeName(str2);
                if (triggerTypeA == null) {
                    MissionEngine.reportError("Error: Unknown type:" + str2 + " found on " + strTrim);
                    return null;
                }
                MapTrigger mapTrigger = new MapTrigger();
                mapTrigger.mapObject = mapObject;
                mapTrigger.triggerType = triggerTypeA;
                mapTrigger.rawId = strTrim;
                int i = 0;
                Iterator it = missionEngine.triggers.iterator();
                while (it.hasNext()) {
                    if (((MapTrigger) it.next()).rawId.equalsIgnoreCase(mapTrigger.rawId)) {
                        i++;
                    }
                }
                mapTrigger.uniqueId = mapTrigger.rawId;
                if (i != 0) {
                    mapTrigger.uniqueId += "_" + i;
                }
                mapTrigger.name = mapObject.name;
                Integer numD = mapTrigger.getInteger("team");
                if (numD != null) {
                    mapTrigger.team = PlayerTeam.getTeamByIndex(numD.intValue());
                    if (mapTrigger.team == null) {
                        mapTrigger.reportError("Cannot find team:" + numD);
                        return null;
                    }
                }
                mapTrigger.delay = mapTrigger.getMilliseconds("delay", mapTrigger.delay);
                mapTrigger.repeatDelay = mapTrigger.getMilliseconds("repeatDelay", mapTrigger.repeatDelay);
                mapTrigger.repeatCount = mapTrigger.getInt("repeatCount", mapTrigger.repeatCount);
                mapTrigger.resetActivationAfter = mapTrigger.getMilliseconds("resetActivationAfter", mapTrigger.resetActivationAfter);
                mapTrigger.allToActivate = mapTrigger.getBoolean("allToActivate", false);
                mapTrigger.activationTriggers.requireAll = mapTrigger.allToActivate;
                mapTrigger.warmup = mapTrigger.getMilliseconds("warmup", mapTrigger.warmup);
                mapTrigger.globalMessage = mapTrigger.getLocaleString("globalMessage", (LocaleString) null);
                mapTrigger.textOffsetX = mapTrigger.getFloat("textOffsetX", 0.0f);
                mapTrigger.textOffsetY = mapTrigger.getFloat("textOffsetY", 0.0f);
                if (mapTrigger.triggerType == TriggerType.mapText || mapTrigger.triggerType == TriggerType.objective) {
                    mapTrigger.text = mapTrigger.getLocaleString("text", (LocaleString) null);
                }
                if (mapTrigger.triggerType == TriggerType.mapText) {
                    missionEngine.hasMapText = true;
                    mapTrigger.textPaint = new Paint();
                    mapTrigger.textPaint.a(true);
                    mapTrigger.textPaint.a(Paint.Align.CENTER);
                    mapTrigger.textPaint.a(Typeface.a(Typeface.c, 1));
                    mapTrigger.textPaint.b(mapTrigger.getColor("textColor", -1));
                    gameEngine.setScaledTextSize(mapTrigger.textPaint, mapTrigger.getInt("textSize", 20));
                    if (mapTrigger.textPaint.f() == 0) {
                        mapTrigger.reportError("Text has an alpha of 0");
                    }
                    String strB = mapTrigger.getDescription("style");
                    if (strB != null && !strB.equals(VariableScope.nullOrMissingString)) {
                        if (strB.equalsIgnoreCase("arrow")) {
                            mapTrigger.hasArrowStyle = true;
                        } else {
                            mapTrigger.reportError("Unknown style: " + strB);
                        }
                    }
                }
                if (mapTrigger.triggerType == TriggerType.event_unitAdd) {
                    try {
                        mapTrigger.unitSpawner = UnitSpawner.parse(mapTrigger.getDescription("spawnUnits"), "<unitAdd>", "spawnUnits");
                        if (mapTrigger.getTeam() == null) {
                            mapTrigger.reportError("No team set");
                        }
                    } catch (ConfigParseException e) {
                        MissionEngine.reportError(e.getMessage());
                        return null;
                    }
                }
                if (mapTrigger.triggerType == TriggerType.event_teamTags) {
                    mapTrigger.markPropertyVisited("addTeamTags");
                    mapTrigger.markPropertyVisited("removeTeamTags");
                }
                if (mapTrigger.triggerType == TriggerType.event_changeCredits) {
                    mapTrigger.markPropertyVisited("add");
                    mapTrigger.markPropertyVisited("set");
                }
                if (mapTrigger.triggerType == TriggerType.trigger_unitDetect) {
                    mapTrigger.addCondition(UnitCountCondition.create(mapTrigger));
                }
                if (mapTrigger.triggerType == TriggerType.trigger_teamTagDetect) {
                    mapTrigger.addCondition(TeamTagDetectCondition.create(mapTrigger));
                }
                mapTrigger.markPropertyVisited("comment");
                mapTrigger.markPropertyVisited("team");
                mapTrigger.markPropertyVisited("globalMessage");
                mapTrigger.markPropertyVisited("globalMessage_delayPerChar");
                mapTrigger.markPropertyVisited("globalMessage_textColor");
                mapTrigger.markPropertyVisited("debugMessage");
                mapTrigger.markPropertyVisited("showOnMap");
                mapTrigger.markPropertyVisited("text");
                mapTrigger.markPropertyVisited("target");
                mapTrigger.markPropertyVisited("onlyIfEmpty");
                if (mapTrigger.triggerType == TriggerType.event_move) {
                    mapTrigger.markPropertyVisited("unload");
                }
                if (mapTrigger.triggerType == TriggerType.event_unitRemove) {
                    mapTrigger.markPropertyVisited("onlyIfEmpty");
                }
                return mapTrigger;
            }
            MissionEngine.reportError("Error: no type field set for: " + strTrim);
            return null;
        } catch (RuntimeException e2) {
            throw new MapLoadException("Error while reading: " + mapObject.getTriggerTag(), e2);
        }
    }
}
