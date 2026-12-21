package com.corrodinggames.rts.game.units.custom.condition;

import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/e.class */
public final class StoredResourceEntry {
    /* JADX INFO: renamed from: a */
    public final Resource resource;
    /* JADX INFO: renamed from: b */
    public double amount;

    public StoredResourceEntry(Resource resource) {
        this.resource = resource;
    }

    public StoredResourceEntry(Resource resource, double d) {
        this.resource = resource;
        this.amount = d;
    }
}
