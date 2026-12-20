package com.corrodinggames.rts.gameFramework.mission;

import android.graphics.Color;
import android.graphics.Paint;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.map.MapObject;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.TransportUnitInterface;
import com.corrodinggames.rts.game.units.custom.LocaleString;
import com.corrodinggames.rts.game.units.custom.UnitSpawner;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.mission.conditions.TriggerCondition;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/a.class */
public class MapTrigger {
        /* JADX INFO: renamed from: a */
    public String name;
        /* JADX INFO: renamed from: b */
    public String rawId;
        /* JADX INFO: renamed from: c */
    public String uniqueId;
        /* JADX INFO: renamed from: g */
    public TriggerType triggerType;
        /* JADX INFO: renamed from: h */
    public boolean allToActivate;
    public boolean i;
        /* JADX INFO: renamed from: j */
    public boolean isActive;
        /* JADX INFO: renamed from: k */
    public int activationTime;
    public int l;
        /* JADX INFO: renamed from: m */
    public boolean hasCompleted;
        /* JADX INFO: renamed from: p */
    public int repeatDelay;
        /* JADX INFO: renamed from: t */
    public MapObject mapObject;
    /* JADX INFO: renamed from: v */
    public UnitSpawner unitSpawner;
        /* JADX INFO: renamed from: w */
    public float textOffsetX;
        /* JADX INFO: renamed from: x */
    public float textOffsetY;
        /* JADX INFO: renamed from: y */
    public PlayerTeam team;
        /* JADX INFO: renamed from: z */
    public LocaleString text;
    /* JADX INFO: renamed from: A */
    public LocaleString globalMessage;
    /* JADX INFO: renamed from: B */
    public Paint textPaint;
    /* JADX INFO: renamed from: C */
    public boolean hasArrowStyle;
    /* JADX INFO: renamed from: d */
    public TriggerGroup activationTriggers = new TriggerGroup();
    /* JADX INFO: renamed from: e */
    public TriggerGroup deactivationTriggers = new TriggerGroup();
    /* JADX INFO: renamed from: f */
    public FastArrayList<TriggerCondition> conditions = new FastArrayList();
    /* JADX INFO: renamed from: n */
    public int warmupStartTime = -1;
    /* JADX INFO: renamed from: o */
    public int repeatCount = Integer.MAX_VALUE;
    /* JADX INFO: renamed from: q */
    public int resetActivationAfter = -1;
    /* JADX INFO: renamed from: r */
    public int delay = -1;
    /* JADX INFO: renamed from: s */
    public int warmup = -1;
    /* JADX INFO: renamed from: u */
    public boolean pendingActivation = false;

    /* JADX INFO: renamed from: a */
    public void addCondition(TriggerCondition triggerCondition) {
        this.conditions.add(triggerCondition);
    }

    /* JADX INFO: renamed from: a */
    public void markPropertyVisited(String str) {
        this.mapObject.getDescription(str);
    }

    /* JADX INFO: renamed from: b */
    public String getDescription(String str) {
        return this.mapObject.getDescription(str);
    }

    /* JADX INFO: renamed from: a */
    public String getPropertyOrDefault(String str, String str2) {
        return this.mapObject.getPropertyOrDefault(str, str2);
    }

    /* JADX INFO: renamed from: c */
    public boolean hasDescription(String str) {
        return this.mapObject.getDescription(str) != null;
    }

    /* JADX INFO: renamed from: a */
    public int getInt(String str, int i) throws MapLoadException {
        String strA = getPropertyOrDefault(str, (String) null);
        if (strA == null) {
            return i;
        }
        try {
            return Integer.parseInt(strA);
        } catch (NumberFormatException e) {
            throw error(str + ": Unexpected integer value:'" + strA + "'");
        }
    }

    /* JADX INFO: renamed from: b */
    public int getMilliseconds(String str, int i) throws MapLoadException {
        double d;
        String strB = getDescription(str);
        if (strB == null) {
            return i;
        }
        if (strB.endsWith("ms")) {
            strB = strB.substring(0, strB.length() - 2);
            d = 1.0d;
        } else if (strB.endsWith("s")) {
            strB = strB.substring(0, strB.length() - 1);
            d = 1000.0d;
        } else {
            d = 1.0d;
        }
        try {
            return (int) (Double.parseDouble(strB) * d);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            throw error(str + ": Unexpected time:'" + strB + "'");
        }
    }

    /* JADX INFO: renamed from: a */
    public float getFloat(String str, float f) throws MapLoadException {
        String strA = getPropertyOrDefault(str, (String) null);
        if (strA == null) {
            return f;
        }
        try {
            return Float.parseFloat(strA);
        } catch (NumberFormatException e) {
            throw error(str + ": Unexpected float value:'" + strA + "'");
        }
    }

    /* JADX INFO: renamed from: d */
    public Integer getInteger(String str) throws MapLoadException {
        String strA = getPropertyOrDefault(str, (String) null);
        if (strA == null) {
            return null;
        }
        try {
            return Integer.valueOf(Integer.parseInt(strA));
        } catch (NumberFormatException e) {
            throw error(str + ": Unexpected integer value:'" + strA + "'");
        }
    }

    /* JADX INFO: renamed from: e */
    public Boolean getBooleanOrNull(String str) throws MapLoadException {
        String strA = getPropertyOrDefault(str, (String) null);
        if (strA == null) {
            return null;
        }
        if (strA.equalsIgnoreCase("true")) {
            return true;
        }
        if (strA.equalsIgnoreCase("false")) {
            return false;
        }
        throw error(str + ": Unexpected boolean value:'" + strA + "'");
    }

    /* JADX INFO: renamed from: a */
    public boolean getBooleanWithFallback(String str, String str2, boolean z) throws MapLoadException {
        Boolean boolE = getBooleanOrNull(str);
        if (boolE != null) {
            return boolE.booleanValue();
        }
        Boolean boolE2 = getBooleanOrNull(str2);
        if (boolE2 != null) {
            return boolE2.booleanValue();
        }
        return z;
    }

    /* JADX INFO: renamed from: a */
    public boolean getBoolean(String str, boolean z) throws MapLoadException {
        String strA = getPropertyOrDefault(str, (String) null);
        if (strA == null) {
            return z;
        }
        if (strA.equalsIgnoreCase("true")) {
            return true;
        }
        if (strA.equalsIgnoreCase("false")) {
            return false;
        }
        throw error(str + ": Unexpected boolean value:'" + strA + "'");
    }

    /* JADX INFO: renamed from: c */
    public int getColor(String str, int i) throws MapLoadException {
        String strB = getDescription(str);
        if (strB == null) {
            return i;
        }
        if (strB.equals(VariableScope.nullOrMissingString)) {
            throw error(str + ": Unknown color:" + strB);
        }
        try {
            return Color.a(strB);
        } catch (IllegalArgumentException e) {
            throw error(str + ": Unknown color:" + strB);
        }
    }

    /* JADX INFO: renamed from: a */
    public LocaleString getLocaleString(String str, LocaleString localeString) {
        return this.mapObject.createLocaleStringFromProperty(str, localeString);
    }

    /* JADX INFO: renamed from: a */
    public boolean containsUnit(BaseUnit baseUnit) {
        return this.mapObject.containsUnitPosition(baseUnit);
    }

    /* JADX INFO: renamed from: f */
    public MapLoadException error(String str) {
        return errorWithCause(str, (Exception) null);
    }

    /* JADX INFO: renamed from: a */
    public MapLoadException errorWithCause(String str, Exception exc) {
        String str2 = "MapTrigger-Error (" + this.name + " id:" + this.rawId + "): " + str;
        NetworkEngine.reportDesync(str2);
        if (exc == null) {
            return new MapLoadException(str2);
        }
        return new MapLoadException(str2, exc);
    }

    /* JADX INFO: renamed from: g */
    public void reportError(String str) {
        NetworkEngine.reportDesync("MapTrigger-Error (" + this.name + " id:" + this.rawId + " type:" + this.triggerType + "): " + str);
    }

    /* JADX INFO: renamed from: h */
    public void logDebug(String str) {
        GameEngine.log("MapTrigger-Debug (" + this.rawId + " type:" + this.triggerType + "): " + str);
    }

    /* JADX INFO: renamed from: a */
    public PlayerTeam getTeam() {
        return this.team;
    }

    /* JADX INFO: renamed from: b */
    public int getCenterX() {
        return (int) this.mapObject.tileRect.d();
    }

    /* JADX INFO: renamed from: c */
    public int getCenterY() {
        return (int) this.mapObject.tileRect.e();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX INFO: renamed from: b */
    public boolean isUnitEligible(BaseUnit baseUnit) {
        PlayerTeam playerTeamA = getTeam();
        if (playerTeamA != null && baseUnit.team != playerTeamA) {
            return false;
        }
        if (hasDescription("onlyIfEmpty") && baseUnit.canTransportUnits() && (baseUnit instanceof TransportUnitInterface) && ((TransportUnitInterface) baseUnit).getTransportedUnitCount() > 0) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: d */
    public boolean shouldActivate() {
        boolean z;
        int i = GameEngine.getInstance().gameTimeMillis;
        boolean z2 = true;
        boolean z3 = false;
        if (!this.hasCompleted && this.delay != -1) {
            if (this.delay <= i) {
                z3 = true;
                this.hasCompleted = true;
            } else {
                z2 = false;
            }
        }
        if (this.activationTriggers.hasTriggers()) {
            if (this.activationTriggers.isSatisfied()) {
                z3 = true;
            } else {
                z2 = false;
            }
        }
        if (this.conditions.size > 0) {
            for (TriggerCondition triggerCondition : this.conditions) {
                if (triggerCondition.isEnabled(this)) {
                    if (triggerCondition.isMet(this)) {
                        z3 = true;
                    } else {
                        z2 = false;
                    }
                }
            }
        }
        if (this.allToActivate) {
            z = z3 && z2;
        } else {
            z = z3;
            if (z2) {
                z = true;
            }
        }
        if (z) {
            if (this.warmupStartTime == -1) {
                this.warmupStartTime = i;
            }
            if (this.warmup <= 0 || i >= this.warmupStartTime + this.warmup) {
                return true;
            }
            return false;
        }
        this.warmupStartTime = -1;
        return false;
    }
}
