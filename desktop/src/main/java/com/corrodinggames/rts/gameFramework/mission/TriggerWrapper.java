package com.corrodinggames.rts.gameFramework.mission;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.m */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/m.class */
public class TriggerWrapper {

    /* JADX INFO: renamed from: a */
    MapTrigger trigger;

    /* JADX INFO: renamed from: a */
    public String getResolvedText() {
        if (this.trigger.text == null) {
            return "<null>";
        }
        return this.trigger.text.resolveText();
    }

    /* JADX INFO: renamed from: b */
    public boolean isActive() {
        return this.trigger.isActive;
    }
}
