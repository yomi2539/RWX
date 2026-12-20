package com.corrodinggames.rts.gameFramework.utility;

import java.util.concurrent.ConcurrentLinkedQueue;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.aj */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/aj.class */
public class RunnableQueue {
    /* JADX INFO: renamed from: a */
    ConcurrentLinkedQueue queue = new ConcurrentLinkedQueue();

    /* JADX INFO: renamed from: a */
    public void add(Runnable runnable) {
        this.queue.add(runnable);
    }

    /* JADX INFO: renamed from: a */
    public void runAll() {
        while (true) {
            Runnable runnable = (Runnable) this.queue.poll();
            if (runnable != null) {
                runnable.run();
            } else {
                return;
            }
        }
    }
}
