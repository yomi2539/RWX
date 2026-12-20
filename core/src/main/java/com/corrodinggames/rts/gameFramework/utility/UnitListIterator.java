package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.game.units.BaseUnit;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.v */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/v.class */
class UnitListIterator implements Iterator {
    /* JADX INFO: renamed from: b */
    private int remaining;

    /* JADX INFO: renamed from: c */
    private int lastRetrieved;

    /* JADX INFO: renamed from: d */
    private int expectedModCount;
    /* JADX INFO: renamed from: a */
    final /* synthetic */ UnitList list;

    UnitListIterator(UnitList unitList) {
        this.list = unitList;
        this.remaining = this.list.size;
        this.lastRetrieved = -1;
        this.expectedModCount = UnitList.getModCount(this.list);
    }

    @Override // java.util.Iterator
    public boolean hasNext() {
        return this.remaining != 0;
    }

    @Override // java.util.Iterator
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public BaseUnit next() {
        UnitList unitList = this.list;
        int i = this.remaining;
        if (UnitList.getModCount(unitList) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (i == 0) {
            throw new NoSuchElementException();
        }
        this.remaining = i - 1;
        BaseUnit[] baseUnitArr = unitList.elements;
        int i2 = unitList.size - i;
        this.lastRetrieved = i2;
        return baseUnitArr[i2];
    }

    @Override // java.util.Iterator
    public void remove() {
        BaseUnit[] baseUnitArr = this.list.elements;
        int i = this.lastRetrieved;
        if (UnitList.getModCount(this.list) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (i < 0) {
            throw new IllegalStateException();
        }
        System.arraycopy(baseUnitArr, i + 1, baseUnitArr, i, this.remaining);
        UnitList unitList = this.list;
        int i2 = unitList.size - 1;
        unitList.size = i2;
        baseUnitArr[i2] = null;
        this.lastRetrieved = -1;
        this.expectedModCount = UnitList.incrementModCount(this.list);
    }
}
