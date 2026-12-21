package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.q */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/q.class */
public class TaskQueue {

    /* JADX INFO: renamed from: a */
    FastArrayList tasks = new FastArrayList();

    /* JADX INFO: renamed from: a */
    public void addTask(Runnable runnable) {
        this.tasks.add(runnable);
    }

    /* JADX INFO: renamed from: a */
    public void runTasks() {
        if (this.tasks.size > 0) {
            Iterator it = this.tasks.iterator();
            while (it.hasNext()) {
                ((Runnable) it.next()).run();
            }
        }
    }

    /* JADX INFO: renamed from: b */
    public void runAndClearTasks() {
        if (this.tasks.size > 0) {
            Iterator it = this.tasks.iterator();
            while (it.hasNext()) {
                ((Runnable) it.next()).run();
            }
            this.tasks.clear();
        }
    }
}
