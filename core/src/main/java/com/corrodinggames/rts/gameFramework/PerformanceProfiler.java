package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.Paint;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.br */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/br.class */
public final class PerformanceProfiler {

    /* JADX INFO: renamed from: a */
    GameEngine gameEngine;

    /* JADX INFO: renamed from: c */
    public static int dataCapacity = 40;
    public int b = 0;
    public int d = 0;
    ProfilerData e = new ProfilerData(this);
    Paint f = new Paint();
    Rect g = new Rect();
    int h = -1;

    public PerformanceProfiler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    /* JADX INFO: renamed from: a */
    public static final long getCurrentTimeNanos() {
        return System.nanoTime();
    }

    /* JADX INFO: renamed from: a */
    public static final float getElapsedMillisSince(long j) {
        return (System.nanoTime() - j) / 1000000.0f;
    }

    /* JADX INFO: renamed from: a */
    public static final double millisBetween(long j, long j2) {
        return (j2 - j) / 1000000.0d;
    }

    /* JADX INFO: renamed from: a */
    public static final void logElapsedTime(String str, long j) {
        GameEngine.log(str + VariableScope.nullOrMissingString + formatMillis(getElapsedMillisSince(j)));
    }

    /* JADX INFO: renamed from: a */
    public final void beginSection(ProfilerSection profilerSection) {
    }

    /* JADX INFO: renamed from: b */
    public final void endSection(ProfilerSection profilerSection) {
    }

    /* JADX INFO: renamed from: a */
    public static final String formatMillis(double d) {
        return VariableScope.nullOrMissingString + Utility.padString(d, 3) + "ms";
    }

    /* JADX INFO: renamed from: b */
    public static final String formatNanosAsMillis(double d) {
        return VariableScope.nullOrMissingString + (d / 1000000.0d) + "ms";
    }

    /* JADX INFO: renamed from: b */
    public final void endFrame() {
    }

    /* JADX INFO: renamed from: c */
    public final void drawOverlay() {
    }

    public final void a(boolean z, boolean z2) {
    }
}
