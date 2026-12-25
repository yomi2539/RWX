package com.corrodinggames.rts.game;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface;
import com.corrodinggames.rts.game.units.buildings.Projectile;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.condition.StoredResources;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.s */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/s.class */
public final class TeamUnitStats {

    /* JADX INFO: renamed from: b */
    public int unitCount;

    /* JADX INFO: renamed from: c */
    public int completedUnitCount;

    /* JADX INFO: renamed from: d */
    public int totalUnitCount;

    /* JADX INFO: renamed from: e */
    public int factoryQueueCount;

    /* JADX INFO: renamed from: f */
    public int incompleteUnitCount;

    /* JADX INFO: renamed from: g */
    public int creditIncomeRate;

    /* JADX INFO: renamed from: m */
    public boolean hasAdvancedUnit;

    /* JADX INFO: renamed from: n */
    public int nonBuildingUnitValue;

    /* JADX INFO: renamed from: o */
    public int buildingUnitValue;
    public int a = 5;
    public StoredResources h = new StoredResources();
    public StoredResources i = new StoredResources();
    public StoredResources j = new StoredResources();
    public StoredResources k = new StoredResources();
    public StoredResources l = new StoredResources();
    public AnimationTagList p = new AnimationTagList();
    public AnimationTagList q = new AnimationTagList();

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX INFO: renamed from: a */
    public void addUnit(BaseUnit baseUnit) {
        this.totalUnitCount++;
        if (baseUnit.buildProgress < 1.0f) {
            this.incompleteUnitCount++;
        } else {
            this.completedUnitCount++;
        }
        UnitType unitTypeR = baseUnit.getUnitType();
        if (!unitTypeR.isIgnoredInUnitCount()) {
            this.unitCount++;
        }
        if (!this.hasAdvancedUnit && !baseUnit.isExcludedFromUnitLogic() && baseUnit.getUnitType().hasCreditResourceCost()) {
            this.hasAdvancedUnit = true;
        }
        UnitPrice unitPriceDq = baseUnit.getUnitCustomData();
        if (unitPriceDq != null) {
            this.k.addPriceInRange(unitPriceDq, 0.0d, Double.MAX_VALUE);
            this.l.addPriceInRange(unitPriceDq, -1.7976931348623157E308d, 0.0d);
        }
        if (baseUnit instanceof FactoryQueueInterface) {
            FactoryQueueInterface factoryQueueInterface = (FactoryQueueInterface) baseUnit;
            int iF = factoryQueueInterface.getQueuedUnitCount(false);
            this.unitCount += iF;
            this.factoryQueueCount += iF;
            if (iF != 0) {
                addQueuedProjectileTags(factoryQueueInterface);
            }
        }
        addUnitTags(baseUnit);
        float fCy = baseUnit.getCreditIncomeRate();
        if (fCy != 0.0f && baseUnit.buildProgress >= 1.0f) {
            this.creditIncomeRate = (int) (this.creditIncomeRate + fCy);
        }
        StoredResources unitRotationData = baseUnit.getGlobalCustomResourceGenerationRates();
        if (!unitRotationData.isEmpty() && baseUnit.buildProgress >= 1.0f) {
            this.h.addAll(unitRotationData);
            this.i.addAllInRange(unitRotationData, 0.0d, Double.MAX_VALUE);
            this.j.addAllInRange(unitRotationData, -1.7976931348623157E308d, 0.0d);
        }
        if (baseUnit.isIncludedInUnitValue()) {
            int iB = baseUnit.getBuildPrice().getTotalCredits();
            UnitPrice unitPriceB = unitTypeR.getStreamingCost();
            if (unitPriceB != null) {
                iB += unitPriceB.getTotalCredits();
            }
            if (unitTypeR.isBuildingUnit()) {
                this.buildingUnitValue += iB;
            } else {
                this.nonBuildingUnitValue += iB;
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX INFO: renamed from: b */
    public void removeUnit(BaseUnit baseUnit) {
        this.totalUnitCount--;
        if (baseUnit.buildProgress < 1.0f) {
            this.incompleteUnitCount--;
        } else {
            this.completedUnitCount--;
        }
        UnitType unitTypeR = baseUnit.getUnitType();
        if (!unitTypeR.isIgnoredInUnitCount()) {
            this.unitCount--;
        }
        UnitPrice unitPriceDq = baseUnit.getUnitCustomData();
        if (unitPriceDq != null) {
            this.k.subtractPriceInRange(unitPriceDq, 0.0d, Double.MAX_VALUE);
            this.l.subtractPriceInRange(unitPriceDq, -1.7976931348623157E308d, 0.0d);
        }
        if (baseUnit instanceof FactoryQueueInterface) {
            FactoryQueueInterface factoryQueueInterface = (FactoryQueueInterface) baseUnit;
            int iF = factoryQueueInterface.getQueuedUnitCount(false);
            this.unitCount -= iF;
            this.factoryQueueCount -= iF;
            if (iF != 0) {
                removeQueuedProjectileTags(factoryQueueInterface);
            }
        }
        removeUnitTags(baseUnit);
        float fCy = baseUnit.getCreditIncomeRate();
        if (fCy != 0.0f && baseUnit.buildProgress >= 1.0f) {
            this.creditIncomeRate = (int) (this.creditIncomeRate - fCy);
        }
        StoredResources unitRotationData = baseUnit.getGlobalCustomResourceGenerationRates();
        if (!unitRotationData.isEmpty() && baseUnit.buildProgress >= 1.0f) {
            this.h.subtractAll(unitRotationData);
            this.i.subtractAllInRange(unitRotationData, 0.0d, Double.MAX_VALUE);
            this.j.subtractAllInRange(unitRotationData, -1.7976931348623157E308d, 0.0d);
        }
        if (baseUnit.isIncludedInUnitValue()) {
            int iB = baseUnit.getBuildPrice().getTotalCredits();
            UnitPrice unitPriceB = unitTypeR.getStreamingCost();
            if (unitPriceB != null) {
                iB += unitPriceB.getTotalCredits();
            }
            if (unitTypeR.isBuildingUnit()) {
                this.buildingUnitValue -= iB;
            } else {
                this.nonBuildingUnitValue -= iB;
            }
        }
    }

    /* JADX INFO: renamed from: c */
    private final void addUnitTags(BaseUnit baseUnit) {
        AnimationSet unitCombatAnimation = baseUnit.getTags();
        if (unitCombatAnimation != null) {
            for (AnimationTag animationTag : unitCombatAnimation.tags) {
                AnimationTagEntry animationTagEntryA = getOrCreateTagEntry(animationTag);
                if (baseUnit.buildProgress < 1.0f) {
                    animationTagEntryA.c++;
                } else {
                    animationTagEntryA.b++;
                }
            }
        }
    }

    /* JADX INFO: renamed from: d */
    private final void removeUnitTags(BaseUnit baseUnit) {
        AnimationSet unitCombatAnimation = baseUnit.getTags();
        if (unitCombatAnimation != null) {
            for (AnimationTag animationTag : unitCombatAnimation.tags) {
                AnimationTagEntry animationTagEntryA = getOrCreateTagEntry(animationTag);
                if (baseUnit.buildProgress < 1.0f) {
                    animationTagEntryA.c--;
                } else {
                    animationTagEntryA.b--;
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    private final void addQueuedProjectileTags(FactoryQueueInterface factoryQueueInterface) {
        UnitType unitType;
        AnimationSet animationSetX;
        FastArrayList<Projectile> fastArrayListDx = factoryQueueInterface.getQueuedProjectiles();
        if (fastArrayListDx.size != 0) {
            for (Projectile projectile : fastArrayListDx) {
                if (projectile.f && (unitType = projectile.unitType) != null && (animationSetX = unitType.getAnimationSet()) != null) {
                    for (AnimationTag animationTag : animationSetX.tags) {
                        getOrCreateTagEntry(animationTag).d += projectile.launchDelay;
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: b */
    private final void removeQueuedProjectileTags(FactoryQueueInterface factoryQueueInterface) {
        UnitType unitType;
        AnimationSet animationSetX;
        FastArrayList<Projectile> fastArrayListDx = factoryQueueInterface.getQueuedProjectiles();
        if (fastArrayListDx.size != 0) {
            for (Projectile projectile : fastArrayListDx) {
                if (projectile.f && (unitType = projectile.unitType) != null && (animationSetX = unitType.getAnimationSet()) != null) {
                    for (AnimationTag animationTag : animationSetX.tags) {
                        getOrCreateTagEntry(animationTag).d -= projectile.launchDelay;
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public final AnimationTagEntry getOrCreateTagEntry(AnimationTag animationTag) {
        AnimationTagEntry[] animationTagEntryArr = this.q.b;
        int i = this.q.c;
        for (int i2 = 0; i2 < i; i2++) {
            AnimationTagEntry animationTagEntry = animationTagEntryArr[i2];
            if (animationTagEntry.a == animationTag) {
                return animationTagEntry;
            }
            if (animationTagEntry.a == null) {
                animationTagEntry.a = animationTag;
                return animationTagEntry;
            }
        }
        AnimationTagEntry animationTagEntry2 = new AnimationTagEntry();
        animationTagEntry2.a = animationTag;
        this.q.add(animationTagEntry2);
        return animationTagEntry2;
    }
}
