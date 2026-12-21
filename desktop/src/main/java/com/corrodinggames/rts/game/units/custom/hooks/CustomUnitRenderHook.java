package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.units.custom.CustomUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/a.class */
public abstract class CustomUnitRenderHook {
    /* JADX INFO: renamed from: a */
    public void onInactiveUpdate(CustomUnit customUnit, float f) {
    }

    /* JADX INFO: renamed from: b */
    public void onUpdateActive(CustomUnit customUnit, float f) {
    }

    /* JADX INFO: renamed from: a */
    public void onCreated(CustomUnit customUnit) {
    }

    /* JADX INFO: renamed from: a */
    public void onConfigChanged(CustomUnit customUnit, CustomUnitConfig customUnitConfig) {
    }

    /* JADX INFO: renamed from: b */
    public void onDestroyed(CustomUnit customUnit) {
    }

    /* JADX INFO: renamed from: c */
    public void onRemoved(CustomUnit customUnit) {
    }

    /* JADX INFO: renamed from: c */
    public void renderOnTop(CustomUnit customUnit, float f) {
    }

    /* JADX INFO: renamed from: d */
    public void renderBeforeBody(CustomUnit customUnit, float f) {
    }

    /* JADX INFO: renamed from: e */
    public void renderAfterBody(CustomUnit customUnit, float f) {
    }

    /* JADX INFO: renamed from: f */
    public void renderBeforeUI(CustomUnit customUnit, float f) {
    }
}
