package com.corrodinggames.rts.gameFramework.pathfinding;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.k.j */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/k/j.class */
public abstract class NodeQueue {
    /* JADX INFO: renamed from: a */
    public abstract void add(PathOpenListNode pathOpenListNode);

    /* JADX INFO: renamed from: a */
    public abstract PathOpenListNode poll();

    /* JADX INFO: renamed from: b */
    public abstract void clear();
}
