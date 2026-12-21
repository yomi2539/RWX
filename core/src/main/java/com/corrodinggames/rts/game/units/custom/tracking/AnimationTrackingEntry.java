package com.corrodinggames.rts.game.units.custom.tracking;

import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import io.github.rwx.render.canvas.Paint;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.c.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/c/a.class */
public class AnimationTrackingEntry extends AnimationTrackingTarget {
    /* JADX INFO: renamed from: a */
    public AnimationSet animationSet;
    /* JADX INFO: renamed from: b */
    public boolean trackAllies = false;
    /* JADX INFO: renamed from: c */
    public boolean trackEnemies = false;
    /* JADX INFO: renamed from: d */
    public int maxConnections;
    /* JADX INFO: renamed from: e */
    Texture connectionTexture;
    /* JADX INFO: renamed from: f */
    public Paint connectionPaint;
}
