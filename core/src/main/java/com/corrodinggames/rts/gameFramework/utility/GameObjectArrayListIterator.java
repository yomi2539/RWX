package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.gameFramework.GameObject;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.t */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/t.class */
class GameObjectArrayListIterator implements Iterator {

    /* JADX INFO: renamed from: b */
    private int remaining;

    /* JADX INFO: renamed from: c */
    private int lastRetrieved;

    /* JADX INFO: renamed from: d */
    private int expectedModCount;
    /* JADX INFO: renamed from: a */
    final /* synthetic */ GameObjectArrayList list;

    GameObjectArrayListIterator(GameObjectArrayList gameObjectArrayList) {
        this.list = gameObjectArrayList;
        this.remaining = this.list.size;
        this.lastRetrieved = -1;
        this.expectedModCount = GameObjectArrayList.getModCount(this.list);
    }

    @Override // java.util.Iterator
    public boolean hasNext() {
        return this.remaining != 0;
    }

    @Override // java.util.Iterator
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public GameObject next() {
        GameObjectArrayList gameObjectArrayList = this.list;
        int i = this.remaining;
        int i2 = GameObjectArrayList.getModCount(gameObjectArrayList);
        if (i2 != this.expectedModCount) {
            throw new ConcurrentModificationException("on:" + this.list.name + " (modCount:" + i2 + " expectedModCount:" + this.expectedModCount + ")");
        }
        if (i == 0) {
            throw new NoSuchElementException();
        }
        this.remaining = i - 1;
        GameObject[] gameObjectArr = gameObjectArrayList.elements;
        int i3 = gameObjectArrayList.size - i;
        this.lastRetrieved = i3;
        return gameObjectArr[i3];
    }

    @Override // java.util.Iterator
    public void remove() {
        GameObject[] gameObjectArr = this.list.elements;
        int i = this.lastRetrieved;
        int i2 = GameObjectArrayList.getModCount(this.list);
        if (i2 != this.expectedModCount) {
            throw new ConcurrentModificationException("on:" + this.list.name + " (modCount:" + i2 + " expectedModCount:" + this.expectedModCount + ")");
        }
        if (i < 0) {
            throw new IllegalStateException();
        }
        System.arraycopy(gameObjectArr, i + 1, gameObjectArr, i, this.remaining);
        GameObjectArrayList gameObjectArrayList = this.list;
        int i3 = gameObjectArrayList.size - 1;
        gameObjectArrayList.size = i3;
        gameObjectArr[i3] = null;
        this.lastRetrieved = -1;
        this.expectedModCount = GameObjectArrayList.incrementModCount(this.list);
    }
}
