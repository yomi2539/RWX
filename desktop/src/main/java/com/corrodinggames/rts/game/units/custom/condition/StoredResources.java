package com.corrodinggames.rts.game.units.custom.condition;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.ui.TextRenderQueue;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

import java.io.IOException;
import java.util.Collections;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/f.class */
public final class StoredResources {
    /* JADX INFO: renamed from: a */
    public static final StoredResources EMPTY = new StoredResources().lock();
    /* JADX INFO: renamed from: b */
    public final FastArrayList<StoredResourceEntry> entries = new FastArrayList();
    /* JADX INFO: renamed from: c */
    boolean locked;

    /* JADX INFO: renamed from: a */
    public StoredResources lock() {
        this.locked = true;
        return this;
    }

    /* JADX INFO: renamed from: b */
    public void clear() {
        this.entries.clear();
    }

    /* JADX INFO: renamed from: c */
    public boolean isEmpty() {
        if (this.entries.size == 0) {
            return true;
        }
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            if (((StoredResourceEntry) objArrA[i2]).amount != 0.0d) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: renamed from: a */
    public double getAmount(Resource resource) {
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource == resource) {
                return storedResourceEntry.amount;
            }
        }
        return 0.0d;
    }

    /* JADX INFO: renamed from: b */
    public double getAmountIncludingEquivalent(Resource resource) {
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        int i2 = 0;
        for (int i3 = 0; i3 < i; i3++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i3];
            if (storedResourceEntry.resource == resource) {
                i2 = (int) (((double) i2) + storedResourceEntry.amount);
            }
            if (storedResourceEntry.resource.equivalentGlobalResource == resource) {
                i2 = (int) (((double) i2) + storedResourceEntry.amount);
            }
        }
        return i2;
    }

    /* JADX INFO: renamed from: a */
    public void copyFrom(StoredResources storedResources) {
        clear();
        addAll(storedResources);
    }

    /* JADX INFO: renamed from: a */
    public void setAmount(Resource resource, double d) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource == resource) {
                storedResourceEntry.amount = d;
                return;
            }
        }
        StoredResourceEntry storedResourceEntry2 = new StoredResourceEntry(resource);
        storedResourceEntry2.amount = d;
        this.entries.add(storedResourceEntry2);
    }

    /* JADX INFO: renamed from: a */
    public void multiplyAmounts(double d) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            ((StoredResourceEntry) objArrA[i2]).amount *= d;
        }
    }

    /* JADX INFO: renamed from: b */
    public void addAmount(Resource resource, double d) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        if (d == 0.0d) {
            return;
        }
        FastArrayList fastArrayList = this.entries;
        int i = fastArrayList.size;
        Object[] objArrA = fastArrayList.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource == resource) {
                storedResourceEntry.amount += d;
                return;
            }
        }
        StoredResourceEntry storedResourceEntry2 = new StoredResourceEntry(resource);
        storedResourceEntry2.amount = d;
        fastArrayList.add(storedResourceEntry2);
    }

    public void c(Resource resource, double d) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        if (d == 0.0d) {
            return;
        }
        FastArrayList fastArrayList = this.entries;
        int i = fastArrayList.size;
        Object[] objArrA = fastArrayList.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource == resource) {
                storedResourceEntry.amount += d;
                return;
            }
        }
        StoredResourceEntry storedResourceEntry2 = new StoredResourceEntry(resource);
        storedResourceEntry2.amount = d;
        fastArrayList.add(storedResourceEntry2);
    }

    /* JADX INFO: renamed from: d */
    public void subtractAmount(Resource resource, double d) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        addAmount(resource, -d);
    }

    /* JADX INFO: renamed from: a */
    public void addPriceInRange(UnitPrice unitPrice, double d, double d2) {
        if (unitPrice.credits >= d && unitPrice.credits <= d2) {
            c(Resource.CREDITS, unitPrice.credits);
        }
        addAllInRange(unitPrice.resources, d, d2);
    }

    /* JADX INFO: renamed from: b */
    public void subtractPriceInRange(UnitPrice unitPrice, double d, double d2) {
        if (unitPrice.credits >= d && unitPrice.credits <= d2) {
            c(Resource.CREDITS, -unitPrice.credits);
        }
        subtractAllInRange(unitPrice.resources, d, d2);
    }

    /* JADX INFO: renamed from: a */
    public void addPrice(UnitPrice unitPrice) {
        c(Resource.CREDITS, unitPrice.credits);
        addAll(unitPrice.resources);
    }

    /* JADX INFO: renamed from: b */
    public void addAll(StoredResources storedResources) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            addAmount(storedResourceEntry.resource, storedResourceEntry.amount);
        }
    }

    /* JADX INFO: renamed from: a */
    public void addAllInRange(StoredResources storedResources, double d, double d2) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.amount >= d && storedResourceEntry.amount <= d2) {
                addAmount(storedResourceEntry.resource, storedResourceEntry.amount);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void addAllScaled(StoredResources storedResources, double d) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            addAmount(storedResourceEntry.resource, storedResourceEntry.amount * d);
        }
    }

    /* JADX INFO: renamed from: c */
    public void subtractAll(StoredResources storedResources) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            subtractAmount(storedResourceEntry.resource, storedResourceEntry.amount);
        }
    }

    /* JADX INFO: renamed from: b */
    public void subtractAllInRange(StoredResources storedResources, double d, double d2) {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.amount >= d && storedResourceEntry.amount <= d2) {
                subtractAmount(storedResourceEntry.resource, storedResourceEntry.amount);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static StoredResources combine(StoredResources storedResources, StoredResources storedResources2) {
        StoredResources storedResources3 = new StoredResources();
        storedResources3.addAll(storedResources);
        storedResources3.addAll(storedResources2);
        return storedResources3;
    }

    /* JADX INFO: renamed from: b */
    public static StoredResources subtract(StoredResources storedResources, StoredResources storedResources2) {
        StoredResources storedResources3 = new StoredResources();
        storedResources3.addAll(storedResources);
        storedResources3.subtractAll(storedResources2);
        return storedResources3;
    }

    /* JADX INFO: renamed from: b */
    public static StoredResources multiply(StoredResources storedResources, double d) {
        StoredResources storedResources2 = new StoredResources();
        storedResources2.addAllScaled(storedResources, d);
        return storedResources2;
    }

    /* JADX INFO: renamed from: d */
    public static StoredResources copy(StoredResources storedResources) {
        StoredResources storedResources2 = new StoredResources();
        storedResources2.addAll(storedResources);
        return storedResources2;
    }

    /* JADX INFO: renamed from: a */
    public static int getAffordableCount(StoredResources storedResources, BaseUnit baseUnit) {
        double dA;
        int iMin = 9999;
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.amount > 0.0d) {
                if (storedResourceEntry.resource.global) {
                    dA = baseUnit.team.getCustomResourceAmount(storedResourceEntry.resource);
                } else {
                    dA = baseUnit.getCustomResourceAmount(storedResourceEntry.resource);
                }
                iMin = Utility.min(iMin, (int) (dA / storedResourceEntry.amount));
            }
        }
        return iMin;
    }

    /* JADX INFO: renamed from: b */
    public static boolean canAfford(StoredResources storedResources, BaseUnit baseUnit) {
        double dA;
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource.global) {
                dA = baseUnit.team.getCustomResourceAmount(storedResourceEntry.resource);
            } else {
                dA = baseUnit.getCustomResourceAmount(storedResourceEntry.resource);
            }
            if (storedResourceEntry.amount > dA) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: renamed from: a */
    public static boolean canAffordScaled(StoredResources storedResources, BaseUnit baseUnit, double d) {
        double dA;
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource.global) {
                dA = baseUnit.team.getCustomResourceAmount(storedResourceEntry.resource);
            } else {
                dA = baseUnit.getCustomResourceAmount(storedResourceEntry.resource);
            }
            if (storedResourceEntry.amount * d > dA) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: renamed from: c */
    public static void payFromUnit(StoredResources storedResources, BaseUnit baseUnit) {
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource.global) {
                baseUnit.team.getCustomResources().subtractAmount(storedResourceEntry.resource, storedResourceEntry.amount);
            } else {
                baseUnit.getCustomResources().subtractAmount(storedResourceEntry.resource, storedResourceEntry.amount);
            }
        }
    }

    /* JADX INFO: renamed from: b */
    public static void payScaledFromUnit(StoredResources storedResources, BaseUnit baseUnit, double d) {
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource.global) {
                baseUnit.team.getCustomResources().subtractAmount(storedResourceEntry.resource, storedResourceEntry.amount * d);
            } else {
                baseUnit.getCustomResources().subtractAmount(storedResourceEntry.resource, storedResourceEntry.amount * d);
            }
        }
    }

    /* JADX INFO: renamed from: d */
    public static void addToUnit(StoredResources storedResources, BaseUnit baseUnit) {
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource.global) {
                baseUnit.team.getCustomResources().addAmount(storedResourceEntry.resource, storedResourceEntry.amount);
            } else {
                baseUnit.getCustomResources().addAmount(storedResourceEntry.resource, storedResourceEntry.amount);
            }
        }
    }

    /* JADX INFO: renamed from: c */
    public static void addScaledToUnit(StoredResources storedResources, BaseUnit baseUnit, double d) {
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource.global) {
                baseUnit.team.getCustomResources().addAmount(storedResourceEntry.resource, storedResourceEntry.amount * d);
            } else {
                baseUnit.getCustomResources().addAmount(storedResourceEntry.resource, storedResourceEntry.amount * d);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static boolean transferResources(StoredResources storedResources, BaseUnit baseUnit, BaseUnit baseUnit2) {
        boolean z = false;
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            Resource resource = storedResourceEntry.resource;
            double d = storedResourceEntry.amount;
            if (d != 0.0d) {
                double dA = resource.getAmount(baseUnit);
                double dA2 = resource.getAmount(baseUnit2);
                if (d >= 0.0d) {
                    if (dA > 0.0d) {
                        double dMin = Utility.min(dA, d);
                        resource.addAmount(baseUnit, -dMin);
                        resource.addAmount(baseUnit2, dMin);
                        z = true;
                    }
                } else if (dA2 > 0.0d) {
                    double dMin2 = Utility.min(dA2, -d);
                    resource.addAmount(baseUnit2, -dMin2);
                    resource.addAmount(baseUnit, dMin2);
                    z = true;
                }
            }
        }
        return z;
    }

    /* JADX INFO: renamed from: a */
    public String format(boolean z, boolean z2, int i, boolean z3, boolean z4) {
        TextRenderQueue textRenderQueue = new TextRenderQueue();
        format(textRenderQueue, z, z2, i, z3, z4, null, 0);
        return textRenderQueue.getText();
    }

    /* JADX INFO: renamed from: a */
    public void format(TextRenderQueue textRenderQueue, boolean z, boolean z2, int i, boolean z3, boolean z4, BaseUnit baseUnit, int i2) {
        String str;
        int i3 = this.entries.size;
        if (i3 == 0) {
            return;
        }
        if (z) {
            str = "\n";
        } else {
            str = " | ";
        }
        int i4 = 0;
        Object[] objArrA = this.entries.getElements();
        for (int i5 = 0; i5 < i3; i5++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i5];
            if ((storedResourceEntry.amount > 0.0d || z4) && i4 < i) {
                Resource resource = storedResourceEntry.resource;
                if (z3 || !resource.isHidden()) {
                    boolean z5 = false;
                    if (resource.iconImage != null && resource.iconImageUseInText) {
                        z5 = true;
                        int iC = textRenderQueue.getCharWidth() - 2;
                        if (iC < 2) {
                            iC = 2;
                        }
                        textRenderQueue.addTexture(resource.iconImage, iC * 3, iC);
                    }
                    String str2 = resource.formatValue(storedResourceEntry.amount, false, z5) + str;
                    boolean z6 = false;
                    int iIntValue = 0;
                    if (resource.displayColor != null && resource.displayColorUseInText) {
                        z6 = true;
                        iIntValue = resource.displayColor.intValue();
                    }
                    if (baseUnit != null && resource.getAmount(baseUnit) < storedResourceEntry.amount) {
                        z6 = true;
                        iIntValue = i2;
                    }
                    if (z6) {
                        textRenderQueue.addColoredTextWithColor(str2, iIntValue);
                    } else {
                        textRenderQueue.addText(str2);
                    }
                    i4++;
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void write(GameOutputStream gameOutputStream) throws IOException {
        if (this.entries.size == 0) {
            gameOutputStream.writeByte(-1);
            return;
        }
        gameOutputStream.writeByte(0);
        gameOutputStream.writeShort((short) this.entries.size);
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            gameOutputStream.writeStringUTF(storedResourceEntry.resource.name);
            gameOutputStream.writeDouble(storedResourceEntry.amount);
        }
    }

    /* JADX INFO: renamed from: a */
    public void read(GameInputStream gameInputStream) throws IOException {
        if (this.locked) {
            throw new RuntimeException("StoredResources are locked");
        }
        if (gameInputStream.readByte() == -1) {
            return;
        }
        short shortValue = gameInputStream.readShortValue();
        this.entries.clear();
        for (int i = 0; i < shortValue; i++) {
            Resource resourceB = Resource.findByName(gameInputStream.readUTF());
            double d = gameInputStream.readDouble();
            if (resourceB != null && d != 0.0d) {
                this.entries.add(new StoredResourceEntry(resourceB, d));
            }
        }
    }

    /* JADX INFO: renamed from: d */
    public int getCount() {
        int i = 0;
        int i2 = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i3 = 0; i3 < i2; i3++) {
            if (((StoredResourceEntry) objArrA[i3]).amount != 0.0d) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: renamed from: e */
    public boolean contentEquals(StoredResources storedResources) {
        if (getCount() != storedResources.getCount()) {
            return false;
        }
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (!Utility.approximatelyEqualDouble(storedResourceEntry.amount, storedResources.getAmount(storedResourceEntry.resource))) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: renamed from: f */
    public boolean overlaps(StoredResources storedResources) {
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.amount > 0.0d && storedResources.getAmountIncludingEquivalent(storedResourceEntry.resource) > 0.0d) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public StoredResources getMissingResources(BaseUnit baseUnit) {
        double dA;
        StoredResources storedResources = new StoredResources();
        int i = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource.global) {
                dA = baseUnit.team.getCustomResourceAmount(storedResourceEntry.resource);
            } else {
                dA = baseUnit.getCustomResourceAmount(storedResourceEntry.resource);
            }
            if (dA < storedResourceEntry.amount) {
                storedResources.addAmount(storedResourceEntry.resource, storedResourceEntry.amount - dA);
            }
        }
        if (storedResources.isEmpty()) {
            return EMPTY;
        }
        return storedResources;
    }

    /* JADX INFO: renamed from: a */
    public String getMissingResourceNames(BaseUnit baseUnit, String str, int i, boolean z) {
        double dA;
        String str2 = null;
        int i2 = 0;
        int i3 = this.entries.size;
        Object[] objArrA = this.entries.getElements();
        for (int i4 = 0; i4 < i3; i4++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i4];
            if (z || !storedResourceEntry.resource.isHidden()) {
                if (storedResourceEntry.resource.global) {
                    dA = baseUnit.team.getCustomResourceAmount(storedResourceEntry.resource);
                } else {
                    dA = baseUnit.getCustomResourceAmount(storedResourceEntry.resource);
                }
                if (dA < storedResourceEntry.amount) {
                    double d = storedResourceEntry.amount - dA;
                    String strI = storedResourceEntry.resource.getDisplayName();
                    if (str2 == null) {
                        str2 = strI;
                    } else {
                        str2 = str2 + str + strI;
                    }
                    i2++;
                    if (i2 > i) {
                        break;
                    }
                } else {
                    continue;
                }
            }
        }
        return str2;
    }

    /* JADX INFO: renamed from: g */
    public void replaceWith(StoredResources storedResources) {
        clear();
        addAll(storedResources);
    }

    /* JADX INFO: renamed from: c */
    public void ensureEntry(Resource resource) {
        FastArrayList fastArrayList = this.entries;
        int i = fastArrayList.size;
        Object[] objArrA = fastArrayList.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            if (((StoredResourceEntry) objArrA[i2]).resource == resource) {
                return;
            }
        }
        StoredResourceEntry storedResourceEntry = new StoredResourceEntry(resource);
        storedResourceEntry.amount = 0.0d;
        fastArrayList.add(storedResourceEntry);
    }

    /* JADX INFO: renamed from: e */
    public void sortByDisplayPosition() {
        // from class: com.corrodinggames.rts.game.units.custom.e.f.1
// java.util.Comparator
        /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
        Collections.sort(this.entries, (storedResourceEntry, storedResourceEntry2) -> {
            if (storedResourceEntry.resource == null || storedResourceEntry2.resource == null) {
                return 0;
            }
            return Float.compare(storedResourceEntry.resource.displayPos, storedResourceEntry2.resource.displayPos);
        });
    }
}
