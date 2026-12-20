package com.corrodinggames.rts.gameFramework.mission.conditions;

import com.corrodinggames.rts.gameFramework.mission.MapTrigger;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.a.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/a/a.class */
public abstract class TriggerCondition {
    /* JADX INFO: renamed from: b */
    public abstract boolean isMet(MapTrigger mapTrigger);

    /* JADX INFO: renamed from: a */
    public boolean isEnabled(MapTrigger mapTrigger) {
        return true;
    }

    /* JADX INFO: renamed from: c */
    public boolean onActivate(MapTrigger mapTrigger) {
        return false;
    }
}
