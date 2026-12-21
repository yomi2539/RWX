package com.corrodinggames.rts.gameFramework.pathfinding;

import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.k.m */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/k/m.class */
public final class PathOpenListPool {
    int a;
    int b;
    public static int c;
    /* JADX INFO: renamed from: e */
    final BucketedNodeQueue queue = new BucketedNodeQueue();

    /* JADX INFO: renamed from: d */
    final DirectAccessPathNodeArrayList pool = new DirectAccessPathNodeArrayList(1000 + 100);

    PathOpenListPool() {
        for (int i = 0; i < 1000; i++) {
            this.pool.add(new PathOpenListNode());
        }
    }

    /* JADX INFO: renamed from: a */
    PathOpenListNode acquireNode() {
        if (this.pool.size == 0) {
            c++;
            return new PathOpenListNode();
        }
        return this.pool.removeLastNode();
    }

    /* JADX INFO: renamed from: a */
    final void releaseNode(PathOpenListNode pathOpenListNode) {
        if (pathOpenListNode != null) {
            this.pool.addDirect(pathOpenListNode);
        }
    }

    /* JADX INFO: renamed from: b */
    void resetPool() {
        if (this.pool.size() > 50000) {
            GameEngine.log("PathOpenList: resetPool:memoryPool over 50000 clearing");
            this.pool.clear();
        }
        this.queue.clearIntoPool(this);
    }

    /* JADX INFO: renamed from: a */
    public void setTarget(int i, int i2) {
        resetPool();
        this.a = i;
        this.b = i2;
    }

    /* JADX INFO: renamed from: a */
    public final void addOpenNode(int i, short s, short s2) {
        PathOpenListNode pathOpenListNodeA = acquireNode();
        pathOpenListNodeA.setPosition(s, s2);
        pathOpenListNodeA.calculateScore(i, this.a, this.b);
        this.queue.add(pathOpenListNodeA);
    }

    /* JADX INFO: renamed from: c */
    public final PathOpenListNode pollNode() {
        PathOpenListNode pathOpenListNodeA = this.queue.poll();
        if (pathOpenListNodeA != null) {
            releaseNode(pathOpenListNodeA);
        }
        return pathOpenListNodeA;
    }
}
