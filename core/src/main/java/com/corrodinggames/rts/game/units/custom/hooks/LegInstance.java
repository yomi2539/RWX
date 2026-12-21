package com.corrodinggames.rts.game.units.custom.hooks;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.i */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/i.class */
public class LegInstance {
    /* JADX INFO: renamed from: a */
    public int legIndex;
    /* JADX INFO: renamed from: b */
    public float x;
    /* JADX INFO: renamed from: c */
    public float y;
    /* JADX INFO: renamed from: e */
    public float stepTimer;
    /* JADX INFO: renamed from: f */
    public float targetX;
    /* JADX INFO: renamed from: g */
    public float targetY;
    /* JADX INFO: renamed from: h */
    public float distanceSq;
    /* JADX INFO: renamed from: i */
    public float angle;
    /* JADX INFO: renamed from: k */
    public boolean moving;
    /* JADX INFO: renamed from: l */
    public boolean overWater;
    /* JADX INFO: renamed from: p */
    public float animationOffsetX;
    /* JADX INFO: renamed from: q */
    public float animationOffsetY;
    /* JADX INFO: renamed from: r */
    public float animationRotation;
    /* JADX INFO: renamed from: d */
    public float height = 0.1f;
    /* JADX INFO: renamed from: j */
    public boolean landed = true;
    /* JADX INFO: renamed from: m */
    public boolean needsReset = true;
    /* JADX INFO: renamed from: n */
    public boolean snapToTarget = false;
    /* JADX INFO: renamed from: o */
    public boolean needsTargetUpdate = true;
    /* JADX INFO: renamed from: s */
    public float alpha = 1.0f;
}
