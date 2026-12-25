package com.corrodinggames.rts.game.units;

import android.graphics.Paint;
import android.graphics.PointF;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.land.BuilderUnit;
import com.corrodinggames.rts.game.units.land.LandUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.g */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/g.class */
public class UnitSpawner extends LandUnit implements UnitPathPoints {
        /* JADX INFO: renamed from: a */
    public boolean stressTestMode;
        /* JADX INFO: renamed from: b */
    PointF[] spawnPoints;
        /* JADX INFO: renamed from: c */
    PointF[] spawnDirections;
    static Paint d;
    static Paint e;
    static Paint f;
        /* JADX INFO: renamed from: g */
    int updateCount;
        /* JADX INFO: renamed from: h */
    float totalElapsedTime;
        /* JADX INFO: renamed from: i */
    float spawnTimer;
        /* JADX INFO: renamed from: j */
    int spawnedCount;

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: f, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.builder;
    }

    public UnitSpawner(boolean z) {
        super(z);
        this.spawnPoints = new PointF[6];
        this.spawnDirections = new PointF[this.spawnPoints.length];
        d = new Paint();
        d.a(40, 0, 255, 0);
        d.a(true);
        d.a(2.0f);
        d.a(Paint.Cap.ROUND);
        e = new Paint();
        e.a(d);
        e.a(55, 255, 60, 60);
        f = new Paint();
        f.a(60, 255, 255, 255);
        setWidth(20);
        setHeight(20);
        this.radius = 10.0f;
        this.posX = -1000.0f;
        this.posY = -1000.0f;
        this.displayRadius = this.radius;
        this.maxHealth = 170000.0f;
        this.currentHealth = this.maxHealth;
        this.baseTexture = BuilderUnit.builderTexture_dead;
        for (int i = 0; i < this.spawnPoints.length; i++) {
            this.spawnPoints[i] = new PointF();
            this.spawnDirections[i] = new PointF();
        }
    }

    @Override // com.corrodinggames.rts.game.units.UnitPathPoints
    /* JADX INFO: renamed from: b */
    public PointF[] getControlPoints() {
        return this.spawnPoints;
    }

    @Override // com.corrodinggames.rts.game.units.land.LandUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: v */
    public Texture getUnitIconTexture() {
        if (this.team.teamId == -1) {
            return null;
        }
        return landUnitIconTextures[this.team.getTeamColorIndex()];
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public boolean canRepairTarget(BaseUnit baseUnit) {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getBaseTexture() {
        if (this.isDead) {
            return BuilderUnit.builderTexture_dead;
        }
        return BuilderUnit.builderTexture_teamColors[this.team.getTeamColorIndex()];
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: k */
    public Texture getShadowTexture() {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getTurretTexture(int i) {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.UnitPathPoints
    /* JADX INFO: renamed from: e_ */
    public PointF[] getTargetPoints() {
        return this.spawnDirections;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX INFO: renamed from: a */
    public static void updateRepairTargetPoints(float f2, UnitPathPoints unitPathPoints) {
        OrderableUnit orderableUnit = (OrderableUnit) unitPathPoints;
        PointF[] pointFArrB = unitPathPoints.getControlPoints();
        PointF[] pointFArrE_ = unitPathPoints.getTargetPoints();
        BaseUnit currentRepairOrReclaimTarget = orderableUnit.getCurrentRepairOrReclaimTarget();
        orderableUnit.aN = currentRepairOrReclaimTarget != null;
        if (currentRepairOrReclaimTarget == null) {
            if (pointFArrB[0].x != 0.0f || pointFArrB[0].y != 0.0f) {
                for (int i = 0; i < pointFArrB.length; i++) {
                    PointF pointF = pointFArrB[i];
                    PointF pointF2 = pointFArrE_[i];
                    pointF.x = 0.0f;
                    pointF.y = 0.0f;
                    pointF2.x = 0.0f;
                    pointF2.y = 0.0f;
                }
                return;
            }
            return;
        }
        for (int i2 = 0; i2 < pointFArrB.length; i2++) {
            PointF pointF3 = pointFArrB[i2];
            PointF pointF4 = pointFArrE_[i2];
            pointF3.x = Utility.distanceSq(pointF3.x, pointF4.x, 0.1f * f2);
            pointF3.y = Utility.distanceSq(pointF3.y, pointF4.y, 0.1f * f2);
            pointF3.x += (pointF4.x - pointF3.x) * 0.04f * f2;
            pointF3.y += (pointF4.y - pointF3.y) * 0.04f * f2;
            float f3 = currentRepairOrReclaimTarget.radius * 0.75f;
            if (Utility.abs(pointF3.x - pointF4.x) < 1.0f) {
                pointF4.x = Utility.randomRepairTargetOffset(-f3, f3);
            }
            if (Utility.abs(pointF3.y - pointF4.y) < 1.0f) {
                pointF4.y = Utility.randomRepairTargetOffset(-f3, f3);
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
        this.baseTexture = BuilderUnit.builderTexture_dead;
        setDrawLayer(0);
        this.isAlive = false;
        gameEngine.soundEngine.playSound(SoundEngine.unitExplodeSound, 0.8f, this.posX, this.posY);
        addScorchMark();
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.land.LandUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f2) {
        super.update(f2);
        if (!this.isDead) {
            updateRepairTargetPoints(f2, this);
        }
        this.currentHealth = this.maxHealth;
        this.updateCount++;
        this.totalElapsedTime += f2;
        this.spawnTimer += f2;
        GameEngine.getInstance();
        if (!this.stressTestMode) {
            if (this.spawnTimer > 3.0f) {
                this.spawnTimer = 0.0f;
                spawnRandomUnit();
                return;
            }
            return;
        }
        GameEngine.log("Stress test active");
        for (int i = 0; i < 6000; i++) {
            spawnRandomUnit();
        }
        removeFromGame();
    }

    /* JADX INFO: renamed from: w */
    public void spawnRandomUnit() {
        GameEngine gameEngine = GameEngine.getInstance();
        this.spawnedCount++;
        UnitType unitType = (UnitType) UnitTypeEnum.ae.get(Utility.getDeterministicRandomInt((GameObject) this, 0, UnitTypeEnum.ae.size() - 1, 1 + this.spawnedCount));
        boolean z = true;
        if (CustomUnitConfig.instance == unitType) {
            z = false;
        }
        if (unitType == UnitTypeEnum.spreadingFire) {
            z = false;
        }
        if (z) {
            BaseUnit baseUnitA = unitType.createUnitInstance();
            baseUnitA.posX = Utility.getDeterministicRandomInt((GameObject) this, 200, ((int) gameEngine.tileMap.getWorldWidth()) - 200, 2 + this.updateCount + this.spawnedCount);
            baseUnitA.posY = Utility.getDeterministicRandomInt((GameObject) this, 200, ((int) gameEngine.tileMap.getWorldHeight()) - 200, 3 + this.updateCount + this.spawnedCount + (this.spawnedCount * 9));
            try {
                baseUnitA.setTeam(Utility.getDeterministicRandomInt((GameObject) this, 0, 3, 4 + this.updateCount + this.spawnedCount + (this.spawnedCount * 9)));
                PlayerTeam.activateUnitForTeam(baseUnitA);
                if (baseUnitA.isExcludedFromUnitLogic()) {
                    baseUnitA.remove();
                }
                if (baseUnitA.isBio()) {
                    baseUnitA.remove();
                }
            } catch (MapLoadException e2) {
                throw new RuntimeException(e2);
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void drawStatusBars(float f2, boolean z) {
        if (!this.isDead) {
        }
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: e */
    public float getTurretWarmup(int i) {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: f */
    public float getTurretWarmupCallDownRate(int i) {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: c */
    public boolean drawUnit(float f2) {
        if (!super.drawUnit(f2)) {
            return false;
        }
        GameEngine.getInstance();
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void fireTurretAt(BaseUnit baseUnit, int i) {
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b_ */
    public boolean requiresFacingForActions() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: y */
    public int getBaseBuildRange() {
        return 850000;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b */
    public float getDistanceToTarget(BaseUnit baseUnit) {
        return 1.0E7f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: c */
    public float getNanoRepairSpeed(BaseUnit baseUnit) {
        return 1.0E7f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: m */
    public float getBaseEngagementRange() {
        return 30.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b */
    public float getAttackDelay(int i) {
        return 100.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: z */
    public float getMoveSpeed() {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: A */
    public float getMaxTurnSpeed() {
        if (isOverLiquid()) {
            return 4.7f;
        }
        return 4.8f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: B */
    public float getTurnAcceleration() {
        return 0.35f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: c */
    public float getTurretRestingRotationSpeed(int i) {
        return 99.0f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: C */
    public float getMoveAccelerationSpeed() {
        return 0.04f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: D */
    public float getMoveDecelerationSpeed() {
        return 0.1f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: E */
    public boolean isFixedFiring() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: g */
    public float getTurretBarrelLength(int i) {
        return 10.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: F */
    public boolean canDrawShadow() {
        return GameEngine.getInstance().settingsEngine.renderExtraShadows && !this.isDead;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: G */
    public float getShadowOffsetX() {
        return 1.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: H */
    public float getShadowOffsetY() {
        return 1.0f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: u */
    public boolean isExcludedFromUnitLogic() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.MovableUnit, com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: I */
    public boolean isMovableUnit() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: d */
    public boolean canBeAttackedBy(BaseUnit baseUnit) {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: J */
    public boolean isDamageImmune() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a */
    public float applyDamage(BaseUnit baseUnit, float f2, Projectile projectile) {
        return super.applyDamage(baseUnit, 0.0f, projectile);
    }
}
