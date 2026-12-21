package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

import java.util.Collections;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/c.class */
public final class CustomUnitAnimationSet {

    /* JADX INFO: renamed from: a */
    CustomUnitAnimationType animationType;

    /* JADX INFO: renamed from: b */
    int animationId;

    /* JADX INFO: renamed from: c */
    String animationName;

    /* JADX INFO: renamed from: d */
    float maxTime;
    /* JADX INFO: renamed from: e */
    public CustomUnitData[] values;
    /* JADX INFO: renamed from: g */
    private FastArrayList<CustomUnitData> pendingValues = new FastArrayList();
    public final boolean f = false;

    /* JADX INFO: renamed from: a */
    public CustomUnitAnimation getLastEvent() {
        CustomUnitAnimation customUnitAnimation = null;
        if (this.pendingValues.size() > 0) {
            customUnitAnimation = (CustomUnitAnimation) this.pendingValues.get(this.pendingValues.size() - 1);
            if (customUnitAnimation.finalized) {
                customUnitAnimation = null;
            }
        }
        return customUnitAnimation;
    }

    /* JADX INFO: renamed from: a */
    public void fireEvents(CustomUnit customUnit, float f, float f2, boolean z) {
        if (z || f2 <= f) {
            return;
        }
        CustomUnitData[] customUnitDataArr = this.values;
        int length = customUnitDataArr.length;
        int i = -1;
        while (i + 1 < length && f > customUnitDataArr[i + 1].value) {
            i++;
        }
        int i2 = i;
        while (i2 + 1 < length && f2 > customUnitDataArr[i2 + 1].value) {
            i2++;
        }
        if (i2 <= i) {
            return;
        }
        for (int i3 = i + 1; i3 <= i2; i3++) {
            ((CustomUnitAnimation) customUnitDataArr[i3]).trigger(customUnit);
        }
    }

    /* JADX INFO: renamed from: b */
    public void finalizeLastEvent() throws ConfigParseException {
        CustomUnitAnimation customUnitAnimationA;
        if (this.animationType == CustomUnitAnimationType.event && (customUnitAnimationA = getLastEvent()) != null) {
            customUnitAnimationA.finalize();
        }
    }

    /* JADX INFO: renamed from: a */
    public void parseKey(CustomUnitConfig customUnitConfig, float f, String str, String str2) throws ConfigParseException {
        if (this.animationType == CustomUnitAnimationType.event) {
            CustomUnitAnimation customUnitAnimationA = getLastEvent();
            if (customUnitAnimationA == null) {
                customUnitAnimationA = new CustomUnitAnimation(f, 0.0f);
                this.pendingValues.add(customUnitAnimationA);
            }
            customUnitAnimationA.parseKey(customUnitConfig, str, str2);
            return;
        }
        try {
            addKeyframe(f, Float.parseFloat(str2));
        } catch (NumberFormatException e) {
            throw new ConfigParseException("Failed to parse float:" + str2);
        }
    }

    /* JADX INFO: renamed from: a */
    public void addKeyframe(float f, float f2) throws ConfigParseException {
        if (this.animationType == CustomUnitAnimationType.event) {
            throw new ConfigParseException("Adding key frame value to event set");
        }
        if (this.pendingValues.size() == 0 && f > 0.0f && f2 != 0.0f) {
            this.pendingValues.add(new CustomUnitData(0.0f, 0.0f));
        }
        this.pendingValues.add(new CustomUnitData(f, f2));
    }

    /* JADX INFO: renamed from: a */
    public void scaleKeyframes(float f) {
        Iterator it = this.pendingValues.iterator();
        while (it.hasNext()) {
            ((CustomUnitData) it.next()).value *= f;
        }
    }

    /* JADX INFO: renamed from: c */
    public void finalizeKeyframes() {
        Collections.sort(this.pendingValues);
        CustomUnitData customUnitData = null;
        for (CustomUnitData customUnitData2 : this.pendingValues) {
            if (customUnitData != null) {
                customUnitData2.inverseTimeDelta = 1.0f / (customUnitData2.value - customUnitData.value);
                customUnitData2.valueDelta = customUnitData2.keyValue - customUnitData.keyValue;
            }
            customUnitData = customUnitData2;
            this.maxTime = customUnitData2.value;
        }
        this.values = (CustomUnitData[]) this.pendingValues.toArray(new CustomUnitData[0]);
        this.pendingValues = null;
    }

    /* JADX INFO: renamed from: b */
    public float getValue(float f) {
        CustomUnitData[] customUnitDataArr = this.values;
        int length = customUnitDataArr.length;
        if (length == 1 || f <= customUnitDataArr[0].value) {
            return customUnitDataArr[0].keyValue;
        }
        if (f >= this.maxTime) {
            return customUnitDataArr[length - 1].keyValue;
        }
        int i = 1;
        while (f > customUnitDataArr[i].value) {
            i++;
            if (i >= length) {
                return customUnitDataArr[length - 1].keyValue;
            }
        }
        CustomUnitData customUnitData = customUnitDataArr[i - 1];
        CustomUnitData customUnitData2 = customUnitDataArr[i];
        return customUnitData.keyValue + (customUnitData2.valueDelta * (f - customUnitData.value) * customUnitData2.inverseTimeDelta);
    }
}
