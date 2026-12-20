package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/d.class */
public class ANRWatchdog extends Thread {
    /* JADX INFO: renamed from: a */
    private static final ANRCallback defaultAnrCallback = new ANRCallback() { // from class: com.corrodinggames.rts.gameFramework.utility.d.1
        @Override // com.corrodinggames.rts.gameFramework.utility.ANRCallback
        public void onANR(ANRException aNRException) {
            throw aNRException;
        }
    };
    /* JADX INFO: renamed from: b */
    private static final InterruptCallback defaultInterruptCallback = new InterruptCallback() { // from class: com.corrodinggames.rts.gameFramework.utility.d.2
        @Override // com.corrodinggames.rts.gameFramework.utility.InterruptCallback
        public void onInterrupt(InterruptedException interruptedException) {
            Log.c("ANRWatchdog", "Interrupted: " + interruptedException.getMessage());
        }
    };
    /* JADX INFO: renamed from: c */
    private ANRCallback anrCallback;

    /* JADX INFO: renamed from: d */
    private InterruptCallback interruptCallback;

    /* JADX INFO: renamed from: f */
    private final int intervalMs;

    /* JADX INFO: renamed from: g */
    private String threadNamePrefix;
    /* JADX INFO: renamed from: h */
    private boolean includeEmptyStacks;
    /* JADX INFO: renamed from: i */
    private boolean reportWhenDebuggerConnected;

    /* JADX INFO: renamed from: j */
    private volatile int tickCount;

    public ANRWatchdog() {
        this(5000);
    }

    public ANRWatchdog(int i) {
        this.anrCallback = defaultAnrCallback;
        this.interruptCallback = defaultInterruptCallback;
        this.threadNamePrefix = VariableScope.nullOrMissingString;
        this.includeEmptyStacks = false;
        this.reportWhenDebuggerConnected = false;
        this.tickCount = 0;
        this.intervalMs = i;
    }

    /* JADX INFO: renamed from: a */
    public ANRWatchdog setAnrCallback(ANRCallback aNRCallback) {
        if (aNRCallback == null) {
            this.anrCallback = defaultAnrCallback;
        } else {
            this.anrCallback = aNRCallback;
        }
        return this;
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        setName("|ANR-WatchDog|");
        while (!isInterrupted()) {
            try {
                Thread.sleep(this.intervalMs);
                this.tickCount = (this.tickCount + 1) % Integer.MAX_VALUE;
            } catch (InterruptedException e) {
                this.interruptCallback.onInterrupt(e);
                return;
            }
        }
    }
}
