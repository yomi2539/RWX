package com.corrodinggames.rts.gameFramework.utility;

import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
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
    private final int intervalMs;
    private ANRCallback anrCallback;
    /* JADX INFO: renamed from: e */
    private final Handler handler;
    private InterruptCallback interruptCallback;
    /* JADX INFO: renamed from: g */
    private String threadNamePrefix;
    /* JADX INFO: renamed from: h */
    private boolean includeEmptyStacks;
    /* JADX INFO: renamed from: i */
    private boolean reportWhenDebuggerConnected;
    private volatile int tickCount;
    /* JADX INFO: renamed from: k */
    private final Runnable tickRunnable;

    public ANRWatchdog() {
        this(5000);
    }

    public ANRWatchdog(int i) {
        this.anrCallback = defaultAnrCallback;
        this.interruptCallback = defaultInterruptCallback;
        this.handler = new Handler(Looper.b());
        this.threadNamePrefix = VariableScope.nullOrMissingString;
        this.includeEmptyStacks = false;
        this.reportWhenDebuggerConnected = false;
        this.tickCount = 0;
        this.tickRunnable = new Runnable() { // from class: com.corrodinggames.rts.gameFramework.utility.d.3
            @Override // java.lang.Runnable
            public void run() {
                ANRWatchdog.this.tickCount = (ANRWatchdog.this.tickCount + 1) % Integer.MAX_VALUE;
            }
        };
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
        ANRException aNRExceptionA;
        setName("|ANR-WatchDog|");
        int i = -1;
        while (!isInterrupted()) {
            int i2 = this.tickCount;
            this.handler.a(this.tickRunnable);
            try {
                Thread.sleep(this.intervalMs);
                if (this.tickCount == i2) {
                    if (!this.reportWhenDebuggerConnected && Debug.isDebuggerConnected()) {
                        if (this.tickCount != i) {
                            Log.c("ANRWatchdog", "An ANR was detected but ignored because the debugger is connected (you can prevent this with setIgnoreDebugger(true))");
                        }
                        i = this.tickCount;
                    } else {
                        if (this.threadNamePrefix != null) {
                            aNRExceptionA = ANRException.create(this.threadNamePrefix, this.includeEmptyStacks);
                        } else {
                            aNRExceptionA = ANRException.create();
                        }
                        this.anrCallback.onANR(aNRExceptionA);
                        return;
                    }
                }
            } catch (InterruptedException e) {
                this.interruptCallback.onInterrupt(e);
                return;
            }
        }
    }
}
