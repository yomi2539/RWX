package com.corrodinggames.rts.game.units.custom.condition;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.condition.resources.AbstractResource;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/c.class */
public class ResourceConditionChecker {
    /* JADX INFO: renamed from: a */
    public final FastArrayList missingResources = new FastArrayList();

    /* JADX INFO: renamed from: a */
    public void addMissing(Resource resource) {
        if (!this.missingResources.contains(resource)) {
            this.missingResources.add(resource);
        }
    }

    /* JADX INFO: renamed from: a */
    public void recordMissing(StoredResources storedResources, BaseUnit baseUnit, double d) {
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            StoredResourceEntry storedResourceEntry = (StoredResourceEntry) objArrA[i2];
            if (storedResourceEntry.resource.getAmount(baseUnit) < storedResourceEntry.amount * d) {
                addMissing(storedResourceEntry.resource);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void recordMissing(UnitPrice unitPrice, BaseUnit baseUnit, double d) {
        if (!unitPrice.resources.isEmpty()) {
            recordMissing(unitPrice.resources, baseUnit, d);
        }
        if (unitPrice.credits > 0 && baseUnit.team.credits < ((double) unitPrice.credits) * d) {
            addMissing(AbstractResource.CREDITS);
        }
    }

    /* JADX INFO: renamed from: a */
    public boolean hasMissing(StoredResources storedResources) {
        int i = storedResources.entries.size;
        Object[] objArrA = storedResources.entries.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            if (this.missingResources.contains(((StoredResourceEntry) objArrA[i2]).resource)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public boolean hasMissing(UnitPrice unitPrice) {
        if (unitPrice.credits > 0 && this.missingResources.contains(AbstractResource.CREDITS)) {
            return true;
        }
        if (!unitPrice.resources.isEmpty() && hasMissing(unitPrice.resources)) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public void clear() {
        this.missingResources.clear();
    }
}
