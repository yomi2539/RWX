package com.corrodinggames.rts.gameFramework;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.bt */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/bt.class */
public class ProfilerTimer {

    /* JADX INFO: renamed from: a */
    boolean enabled;

    /* JADX INFO: renamed from: b */
    int count;

    /* JADX INFO: renamed from: c */
    double totalTimeMs;

    /* JADX INFO: renamed from: d */
    double peakTimeMs;

    /* JADX INFO: renamed from: e */
    long startTimeNs;

    /* JADX INFO: renamed from: f */
    String name;

    public ProfilerTimer(String str) {
        this.enabled = true;
        this.name = str;
    }

    public ProfilerTimer(String str, boolean z) {
        this.enabled = true;
        this.name = str;
        this.enabled = z;
    }

    /* JADX INFO: renamed from: a */
    public void start() {
        if (this.enabled) {
            if (this.startTimeNs != 0) {
                this.startTimeNs = Long.MIN_VALUE;
            } else {
                this.startTimeNs = PerformanceProfiler.getCurrentTimeNanos();
            }
        }
    }

    /* JADX INFO: renamed from: b */
    public void stop() {
        if (this.enabled) {
            double dA = PerformanceProfiler.millisBetween(this.startTimeNs, PerformanceProfiler.getCurrentTimeNanos());
            this.totalTimeMs += dA;
            this.count++;
            if (dA > this.peakTimeMs) {
                this.peakTimeMs = dA;
            }
            this.startTimeNs = 0L;
        }
    }

    /* JADX INFO: renamed from: c */
    public String getSummary() {
        String str;
        if (!this.enabled) {
            return "{ Not enabled }";
        }
        if (this.count > 0) {
            str = ((("{ #" + this.count + " = ") + "peak:" + Utility.padString(this.peakTimeMs, 2) + "ms ") + "avg:" + Utility.padString(this.totalTimeMs / ((double) this.count), 2) + "ms ") + "total:" + Utility.padString(this.totalTimeMs, 2) + "ms ";
        } else {
            str = "{ #0 = NA";
        }
        return str + "}";
    }

    /* JADX INFO: renamed from: d */
    public void stopAndLog() {
        if (this.enabled) {
            stop();
            logSummary();
        }
    }

    /* JADX INFO: renamed from: e */
    public void logSummary() {
        if (this.enabled && this.count > 0) {
            GameEngine.log(GameEngine.addColorCodes(this.name + " - " + getSummary(), "\u001b[36m"));
            reset();
        }
    }

    /* JADX INFO: renamed from: f */
    public void reset() {
        this.count = 0;
        this.totalTimeMs = 0.0d;
        this.peakTimeMs = 0.0d;
    }
}
