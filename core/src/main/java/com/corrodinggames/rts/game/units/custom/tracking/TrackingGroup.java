package com.corrodinggames.rts.game.units.custom.tracking;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.c.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/c/e.class */
public class TrackingGroup {
    /* JADX INFO: renamed from: a */
    AnimationTrackingEntry entry;
    /* JADX INFO: renamed from: b */
    FastArrayList<TrackingData> connections = new FastArrayList<>();

    public TrackingGroup(AnimationTrackingEntry animationTrackingEntry) {
        this.entry = animationTrackingEntry;
    }

    /* JADX INFO: renamed from: a */
    public TrackingData findByUnit(BaseUnit baseUnit) {
        int i = this.connections.size;
        Object[] objArrA = this.connections.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            TrackingData trackingData = (TrackingData) objArrA[i2];
            if (trackingData.unit == baseUnit) {
                return trackingData;
            }
        }
        return null;
    }
}
