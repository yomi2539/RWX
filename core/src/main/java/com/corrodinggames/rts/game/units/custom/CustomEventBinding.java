package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.logic.CustomAction;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.ae */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/ae.class */
public class CustomEventBinding {
    /* JADX INFO: renamed from: a */
    UnitEventType eventType;
    /* JADX INFO: renamed from: b */
    CustomAction action;
    /* JADX INFO: renamed from: c */
    CustomUnitConfig customUnitConfig;
    /* JADX INFO: renamed from: d */
    AnimationTag requiredTag;
    /* JADX INFO: renamed from: e */
    int recursionLimit = 1;
}
