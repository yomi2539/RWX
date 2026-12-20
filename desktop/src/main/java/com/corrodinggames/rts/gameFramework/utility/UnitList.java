package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.game.units.BaseUnit;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.RandomAccess;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.u */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/u.class */
public final class UnitList extends AbstractList<BaseUnit> implements Serializable, Cloneable, RandomAccess {
    /* JADX INFO: renamed from: a */
    public static final BaseUnit[] EMPTY_BASE_UNITS = new BaseUnit[0];
    /* JADX INFO: renamed from: b */
    public int size;
    /* JADX INFO: renamed from: c */
    transient BaseUnit[] elements = EMPTY_BASE_UNITS;

    /* JADX INFO: renamed from: e */
    static /* synthetic */ int getModCount(UnitList unitList) {
        return unitList.modCount;
    }

    /* JADX INFO: renamed from: d */
    static /* synthetic */ int incrementModCount(UnitList unitList) {
        int i = unitList.modCount + 1;
        unitList.modCount = i;
        return i;
    }

    /* JADX INFO: renamed from: a */
    public BaseUnit[] getElements() {
        return this.elements;
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public boolean add(BaseUnit baseUnit) {
        BaseUnit[] baseUnitArr = this.elements;
        int i = this.size;
        if (i == baseUnitArr.length) {
            BaseUnit[] baseUnitArr2 = new BaseUnit[i + (i < 6 ? 12 : i >> 1)];
            System.arraycopy(baseUnitArr, 0, baseUnitArr2, 0, i);
            baseUnitArr = baseUnitArr2;
            this.elements = baseUnitArr2;
        }
        baseUnitArr[i] = baseUnit;
        this.size = i + 1;
        this.modCount++;
        return true;
    }

    /* JADX INFO: renamed from: b */
    public final void addFast(BaseUnit baseUnit) {
        BaseUnit[] baseUnitArr = this.elements;
        int i = this.size;
        if (i == baseUnitArr.length) {
            BaseUnit[] baseUnitArr2 = new BaseUnit[i + (i < 6 ? 12 : i >> 1)];
            System.arraycopy(baseUnitArr, 0, baseUnitArr2, 0, i);
            baseUnitArr = baseUnitArr2;
            this.elements = baseUnitArr2;
        }
        baseUnitArr[i] = baseUnit;
        this.size = i + 1;
    }

    @Override // java.util.AbstractList, java.util.List
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public void add(int i, BaseUnit baseUnit) {
        BaseUnit[] baseUnitArr = this.elements;
        int i2 = this.size;
        if (i > i2 || i < 0) {
            indexOutOfBounds(i, i2);
        }
        if (i2 < baseUnitArr.length) {
            System.arraycopy(baseUnitArr, i, baseUnitArr, i + 1, i2 - i);
        } else {
            BaseUnit[] baseUnitArr2 = new BaseUnit[newCapacity(i2)];
            System.arraycopy(baseUnitArr, 0, baseUnitArr2, 0, i);
            System.arraycopy(baseUnitArr, i, baseUnitArr2, i + 1, i2 - i);
            baseUnitArr = baseUnitArr2;
            this.elements = baseUnitArr2;
        }
        baseUnitArr[i] = baseUnit;
        this.size = i2 + 1;
        this.modCount++;
    }

    /* JADX INFO: renamed from: c */
    private static int newCapacity(int i) {
        return i + (i < 6 ? 12 : i >> 1);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean addAll(Collection collection) {
        BaseUnit[] baseUnitArr = (BaseUnit[]) collection.toArray();
        int length = baseUnitArr.length;
        if (length == 0) {
            return false;
        }
        BaseUnit[] baseUnitArr2 = this.elements;
        int i = this.size;
        int i2 = i + length;
        if (i2 > baseUnitArr2.length) {
            BaseUnit[] baseUnitArr3 = new BaseUnit[newCapacity(i2 - 1)];
            System.arraycopy(baseUnitArr2, 0, baseUnitArr3, 0, i);
            baseUnitArr2 = baseUnitArr3;
            this.elements = baseUnitArr3;
        }
        System.arraycopy(baseUnitArr, 0, baseUnitArr2, i, length);
        this.size = i2;
        this.modCount++;
        return true;
    }

    @Override // java.util.AbstractList, java.util.List
    public boolean addAll(int i, Collection collection) {
        int i2 = this.size;
        if (i > i2 || i < 0) {
            indexOutOfBounds(i, i2);
        }
        BaseUnit[] baseUnitArr = (BaseUnit[]) collection.toArray();
        int length = baseUnitArr.length;
        if (length == 0) {
            return false;
        }
        BaseUnit[] baseUnitArr2 = this.elements;
        int i3 = i2 + length;
        if (i3 <= baseUnitArr2.length) {
            System.arraycopy(baseUnitArr2, i, baseUnitArr2, i + length, i2 - i);
        } else {
            BaseUnit[] baseUnitArr3 = new BaseUnit[newCapacity(i3 - 1)];
            System.arraycopy(baseUnitArr2, 0, baseUnitArr3, 0, i);
            System.arraycopy(baseUnitArr2, i, baseUnitArr3, i + length, i2 - i);
            baseUnitArr2 = baseUnitArr3;
            this.elements = baseUnitArr3;
        }
        System.arraycopy(baseUnitArr, 0, baseUnitArr2, i, length);
        this.size = i3;
        this.modCount++;
        return true;
    }

    /* JADX INFO: renamed from: a */
    static IndexOutOfBoundsException indexOutOfBounds(int i, int i2) {
        throw new IndexOutOfBoundsException("Invalid index " + i + ", size is " + i2);
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public void clear() {
        if (this.size != 0) {
            Arrays.fill(this.elements, 0, this.size, (Object) null);
            this.size = 0;
            this.modCount++;
        }
    }

    public Object clone() {
        try {
            UnitList unitList = (UnitList) super.clone();
            unitList.elements = (BaseUnit[]) this.elements.clone();
            return unitList;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @Override // java.util.AbstractList, java.util.List
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public BaseUnit get(int i) {
        if (i >= this.size) {
            indexOutOfBounds(i, this.size);
        }
        return this.elements[i];
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final int size() {
        return this.size;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final boolean isEmpty() {
        return this.size == 0;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean contains(Object obj) {
        BaseUnit[] baseUnitArr = this.elements;
        int i = this.size;
        if (obj != null) {
            for (int i2 = 0; i2 < i; i2++) {
                if (obj.equals(baseUnitArr[i2])) {
                    return true;
                }
            }
            return false;
        }
        for (int i3 = 0; i3 < i; i3++) {
            if (baseUnitArr[i3] == null) {
                return true;
            }
        }
        return false;
    }

    @Override // java.util.AbstractList, java.util.List
    public int indexOf(Object obj) {
        BaseUnit[] baseUnitArr = this.elements;
        int i = this.size;
        if (obj != null) {
            for (int i2 = 0; i2 < i; i2++) {
                if (obj.equals(baseUnitArr[i2])) {
                    return i2;
                }
            }
            return -1;
        }
        for (int i3 = 0; i3 < i; i3++) {
            if (baseUnitArr[i3] == null) {
                return i3;
            }
        }
        return -1;
    }

    @Override // java.util.AbstractList, java.util.List
    public int lastIndexOf(Object obj) {
        BaseUnit[] baseUnitArr = this.elements;
        if (obj != null) {
            for (int i = this.size - 1; i >= 0; i--) {
                if (obj.equals(baseUnitArr[i])) {
                    return i;
                }
            }
            return -1;
        }
        for (int i2 = this.size - 1; i2 >= 0; i2--) {
            if (baseUnitArr[i2] == null) {
                return i2;
            }
        }
        return -1;
    }

    @Override // java.util.AbstractList, java.util.List
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    public BaseUnit remove(int i) {
        BaseUnit[] baseUnitArr = this.elements;
        int i2 = this.size;
        if (i >= i2) {
            indexOutOfBounds(i, i2);
        }
        BaseUnit baseUnit = baseUnitArr[i];
        int i3 = i2 - 1;
        System.arraycopy(baseUnitArr, i + 1, baseUnitArr, i, i3 - i);
        baseUnitArr[i3] = null;
        this.size = i3;
        this.modCount++;
        return baseUnit;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean remove(Object obj) {
        BaseUnit[] baseUnitArr = this.elements;
        int i = this.size;
        if (obj != null) {
            for (int i2 = 0; i2 < i; i2++) {
                if (obj.equals(baseUnitArr[i2])) {
                    int i3 = i - 1;
                    System.arraycopy(baseUnitArr, i2 + 1, baseUnitArr, i2, i3 - i2);
                    baseUnitArr[i3] = null;
                    this.size = i3;
                    this.modCount++;
                    return true;
                }
            }
            return false;
        }
        for (int i4 = 0; i4 < i; i4++) {
            if (baseUnitArr[i4] == null) {
                int i5 = i - 1;
                System.arraycopy(baseUnitArr, i4 + 1, baseUnitArr, i4, i5 - i4);
                baseUnitArr[i5] = null;
                this.size = i5;
                this.modCount++;
                return true;
            }
        }
        return false;
    }

    @Override // java.util.AbstractList
    protected void removeRange(int i, int i2) {
        if (i == i2) {
            return;
        }
        BaseUnit[] baseUnitArr = this.elements;
        int i3 = this.size;
        if (i >= i3) {
            throw new IndexOutOfBoundsException("fromIndex " + i + " >= size " + this.size);
        }
        if (i2 > i3) {
            throw new IndexOutOfBoundsException("toIndex " + i2 + " > size " + this.size);
        }
        if (i > i2) {
            throw new IndexOutOfBoundsException("fromIndex " + i + " > toIndex " + i2);
        }
        System.arraycopy(baseUnitArr, i2, baseUnitArr, i, i3 - i2);
        int i4 = i2 - i;
        Arrays.fill(baseUnitArr, i3 - i4, i3, (Object) null);
        this.size = i3 - i4;
        this.modCount++;
    }

    @Override // java.util.AbstractList, java.util.List
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    public BaseUnit set(int i, BaseUnit baseUnit) {
        BaseUnit[] baseUnitArr = this.elements;
        if (i >= this.size) {
            indexOutOfBounds(i, this.size);
        }
        BaseUnit baseUnit2 = baseUnitArr[i];
        baseUnitArr[i] = baseUnit;
        return baseUnit2;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public Object[] toArray() {
        int i = this.size;
        Object[] objArr = new Object[i];
        System.arraycopy(this.elements, 0, objArr, 0, i);
        return objArr;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public Object[] toArray(Object[] objArr) {
        int i = this.size;
        if (objArr.length < i) {
            objArr = (Object[]) Array.newInstance(objArr.getClass().getComponentType(), i);
        }
        System.arraycopy(this.elements, 0, objArr, 0, i);
        if (objArr.length > i) {
            objArr[i] = null;
        }
        return objArr;
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.List
    public Iterator iterator() {
        return new UnitListIterator(this);
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public int hashCode() {
        BaseUnit[] baseUnitArr = this.elements;
        int iHashCode = 1;
        int i = this.size;
        for (int i2 = 0; i2 < i; i2++) {
            BaseUnit baseUnit = baseUnitArr[i2];
            iHashCode = (31 * iHashCode) + (baseUnit == null ? 0 : baseUnit.hashCode());
        }
        return iHashCode;
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof List)) {
            return false;
        }
        List list = (List) obj;
        int i = this.size;
        if (list.size() != i) {
            return false;
        }
        BaseUnit[] baseUnitArr = this.elements;
        if (list instanceof RandomAccess) {
            for (int i2 = 0; i2 < i; i2++) {
                BaseUnit baseUnit = baseUnitArr[i2];
                Object obj2 = list.get(i2);
                if (baseUnit == null) {
                    if (obj2 != null) {
                        return false;
                    }
                } else if (!baseUnit.equals(obj2)) {
                    return false;
                }
            }
            return true;
        }
        Iterator it = list.iterator();
        for (int i3 = 0; i3 < i; i3++) {
            BaseUnit baseUnit2 = baseUnitArr[i3];
            Object next = it.next();
            if (baseUnit2 == null) {
                if (next != null) {
                    return false;
                }
            } else if (!baseUnit2.equals(next)) {
                return false;
            }
        }
        return true;
    }
}
