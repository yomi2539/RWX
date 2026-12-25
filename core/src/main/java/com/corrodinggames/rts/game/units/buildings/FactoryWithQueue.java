package com.corrodinggames.rts.game.units.buildings;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.d.i */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/d/i.class */
public abstract class FactoryWithQueue extends BaseBuilding implements FactoryQueueInterface {
    public static final Paint y = new Paint();
    /* JADX INFO: renamed from: z */
    FactoryQueueManager queueManager;
    Rect A;
    Rect B;

    static {
        y.a(255, 0, 255, 0);
        y.a(1.5f);
        y.a(true);
    }

    public FactoryWithQueue(boolean z) {
        super(z);
        this.queueManager = createQueueManager();
        this.A = new Rect();
        this.B = new Rect();
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeInt(this.buildingAnimationState);
        this.queueManager.writeToStream(gameOutputStream);
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        if (gameInputStream.getProtocolVersion() >= 69) {
            setBuildingAnimationState(gameInputStream.readInt());
        }
        this.queueManager.readFromStream(gameInputStream);
        super.readFromInputStream(gameInputStream);
    }

    /* JADX INFO: renamed from: du */
    public FactoryQueueManager createQueueManager() {
        return new FactoryQueueManager(this);
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: b */
    public void onProjectileQueued(Projectile projectile) {
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: c */
    public boolean shouldRefundProjectile(Projectile projectile) {
        return true;
    }

    /* JADX INFO: renamed from: a */
    public void onProjectileReady(Projectile projectile) {
        float f;
        if (this.queueManager.b != null) {
            f = this.radius * 2.0f;
        } else {
            f = this.radius * 3.0f;
        }
        BaseUnit baseUnitA = this.queueManager.spawnUnitFromProjectile(projectile, f, false, 0.0f);
        if (baseUnitA != null) {
            if (baseUnitA.posY - baseUnitA.radius < this.posY + getSpawnYOffset()) {
                baseUnitA.posY = this.posY + getSpawnYOffset() + baseUnitA.radius;
            }
            PlayerTeam.activateUnitForTeam(baseUnitA);
        }
    }

    /* JADX INFO: renamed from: dv */
    public int getSpawnYOffset() {
        return -100;
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: f */
    public int getQueuedUnitCount(boolean z) {
        return this.queueManager.getQueuedActionCount(AbstractUnitAction.NONE_ACTION_ID, z, true);
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: a */
    public final int getQueuedActionCount(ActionId actionId, boolean z) {
        return this.queueManager.getQueuedActionCount(actionId, z);
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: dw */
    public Projectile getCurrentProjectile() {
        return this.queueManager.getCurrentProjectile();
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: bD */
    public UnitPrice getQueuedActionPriceDelta() {
        return this.queueManager.getQueuedActionPriceDelta();
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: dx */
    public FastArrayList getQueuedProjectiles() {
        return this.queueManager.c;
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: h */
    public int getQueuedUnitCount(UnitType unitType) {
        return this.queueManager.getQueuedUnitCount(unitType);
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: dy */
    public boolean isQueueEmpty() {
        return this.queueManager.isEmptyQueue();
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: dz */
    public void finishCurrentQueueItem() {
        this.queueManager.e = 1.0f;
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: a */
    public void setRallyPoint(PointF pointF) {
        this.queueManager.b = pointF;
    }

    @Override // com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: dA */
    public boolean isTransportOverCapacity() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bV */
    public float getProgressBarFraction() {
        if (isAlive() && !this.queueManager.isEmptyQueue()) {
            return this.queueManager.e;
        }
        return super.getProgressBarFraction();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public AbstractUnitAction getUnitAction(UnitType unitType) {
        return this.queueManager.findQueueActionForUnitType(unitType);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a */
    public void performUnitAction(AbstractUnitAction abstractUnitAction, boolean z) {
        this.queueManager.toggleQueueAction(abstractUnitAction, z, (PointF) null, (BaseUnit) null);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b */
    public void stopMoving(AbstractUnitAction abstractUnitAction, boolean z) {
        this.queueManager.togglePendingQueueAction(abstractUnitAction, z);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a */
    public void cancelPendingUnitAction(AbstractUnitAction abstractUnitAction) {
        this.queueManager.removePendingQueueAction(abstractUnitAction);
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        super.update(f);
        if (!isAlive() || this.isDead) {
            return;
        }
        this.queueManager.update(f);
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: c */
    public boolean drawUnit(float f) {
        return super.drawUnit(f);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bv */
    public void destroyUnit() {
        PlayerTeam.restoreHiddenUnitResources((BaseUnit) this);
        this.queueManager.clearQueue(true);
        super.destroyUnit();
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.SizedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void remove() {
        PlayerTeam.restoreHiddenUnitResources((BaseUnit) this);
        this.queueManager.clearQueue(true);
        super.remove();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void fireTurretAt(BaseUnit baseUnit, int i) {
        throw new RuntimeException("Unit cannot shoot");
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: m */
    public float getBaseEngagementRange() {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b */
    public float getAttackDelay(int i) {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: c */
    public float getTurretRestingRotationSpeed(int i) {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: ca */
    public void drawRallyPoint() {
        if (this.queueManager.b != null) {
            final GameEngine instance = GameEngine.getInstance();
            instance.renderGraphicsEngine.a((float) (int) (this.posX - instance.viewpointXSnapped), (float) (int) (this.posY - instance.viewpointYSnapped), (float) (int) (this.queueManager.b.x - instance.viewpointXSnapped), (float) (int) (this.queueManager.b.y - instance.viewpointYSnapped), FactoryWithQueue.y);
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a */
    public int getQueuedActionCount(AnimationTag animationTag) {
        return this.queueManager.getQueuedActionCount(animationTag);
    }
}
