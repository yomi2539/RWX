package com.corrodinggames.rts.game.units.buildings;

import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import io.github.rwx.geometry.PointF;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.d.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/d/l.class */
public interface FactoryQueueInterface {
    /* JADX INFO: renamed from: dA */
    boolean isTransportOverCapacity();

    /* JADX INFO: renamed from: b */
    void onProjectileQueued(Projectile projectile);

    /* JADX INFO: renamed from: a */
    void onProjectileReady(Projectile projectile);

    /* JADX INFO: renamed from: h */
    int getQueuedUnitCount(UnitType unitType);

    /* JADX INFO: renamed from: f */
    int getQueuedUnitCount(boolean z);

    /* JADX INFO: renamed from: a */
    int getQueuedActionCount(ActionId actionId, boolean z);

    /* JADX INFO: renamed from: dy */
    boolean isQueueEmpty();

    /* JADX INFO: renamed from: a */
    void setRallyPoint(PointF pointF);

    /* JADX INFO: renamed from: dz */
    void finishCurrentQueueItem();

    /* JADX INFO: renamed from: dw */
    Projectile getCurrentProjectile();

    /* JADX INFO: renamed from: dx */
    FastArrayList getQueuedProjectiles();

    /* JADX INFO: renamed from: c */
    boolean shouldRefundProjectile(Projectile projectile);
}
