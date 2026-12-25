package com.corrodinggames.rts.game.units.land;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitSize;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.e.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/e/c.class */
public class ExperimentalHoverTank extends HoverLandUnit {
    static Texture a = null;
    static Texture b = null;
    static Texture c = null;
    public static Texture d = null;
    public static Texture e = null;
    static Texture[] f = new Texture[10];
    int g;
    /* JADX INFO: renamed from: h */
    float bobPhase;
    /* JADX INFO: renamed from: i */
    Projectile chargedProjectile;
    Rect j;
    /* JADX INFO: renamed from: k */
    Paint paint;

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.experimentalHoverTank;
    }

    /* JADX INFO: renamed from: f */
    public static void initTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        Texture textureA = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_hovertank);
        f = PlayerTeam.getTeamColorTextures(textureA);
        a = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_hovertank_dead);
        b = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_hovertank_turret);
        c = attackUnit(textureA, textureA.m() / 1, textureA.l());
        d = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_hovertank_shield);
        e = gameEngine.renderGraphicsEngine.a(R.drawable.shield_mid);
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        if (this.chargedProjectile != null && this.chargedProjectile.isDestroyed) {
            this.chargedProjectile = null;
        }
        gameOutputStream.writeObjectId(this.chargedProjectile);
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        this.chargedProjectile = (Projectile) gameInputStream.readGameObject(Projectile.class);
        super.readFromInputStream(gameInputStream);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getBaseTexture() {
        if (this.isDead) {
            return a;
        }
        return f[this.team.getTeamColorIndex()];
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: k */
    public Texture getShadowTexture() {
        return c;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: F */
    public boolean canDrawShadow() {
        return GameEngine.getInstance().settingsEngine.renderExtraShadows && this.posZ > -2.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: G */
    public float getShadowOffsetX() {
        return 4.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: H */
    public float getShadowOffsetY() {
        return 4.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getTurretTexture(int i) {
        return b;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: T */
    public Texture getShieldTexture() {
        return d;
    }

    public ExperimentalHoverTank(boolean z) {
        super(z);
        this.bobPhase = 0.0f;
        this.j = new Rect();
        this.paint = GameViewUtils.createRenderPaint();
        setSizeFromTextureFrames(f[7], 1);
        this.radius = 30.0f;
        this.displayRadius = this.radius + 1.0f;
        this.maxHealth = 3500.0f;
        this.currentHealth = this.maxHealth;
        this.unitEnergyMax = 5000.0f;
        this.shield = this.unitEnergyMax;
        this.baseTexture = f[7];
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        GameEngine.getInstance();
        this.baseTexture = a;
        setDrawLayer(0);
        this.isAlive = false;
        playExplosionEffect(UnitSize.largeUnit);
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bW */
    public float getSecondaryBarProgress() {
        if (this.unitEnergyMax > 0.0f && this.shield < this.unitEnergyMax) {
            return this.shield / this.unitEnergyMax;
        }
        return super.getSecondaryBarProgress();
    }

    @Override
    // com.corrodinggames.rts.game.units.land.HoverLandUnit, com.corrodinggames.rts.game.units.land.LandUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f2) {
        super.update(f2);
        if (this.isDead || !isAlive()) {
            return;
        }
        if (!this.isDead) {
            if (this.spawnExitLockTimer != 0.0f) {
                setDrawLayer(2);
            } else {
                setDrawLayer(4);
            }
        }
        if (this.isMoving) {
        }
        this.bobPhase += 1.0f * f2;
        if (this.bobPhase > 360.0f) {
            this.bobPhase -= 360.0f;
        }
        this.posZ = Utility.distanceSq(this.posZ, 4.0f + (Utility.fastSin(this.bobPhase) * 2.0f), 0.1f * f2);
        this.shield = Utility.distanceSq(this.shield, this.unitEnergyMax, 0.25f * f2);
        this.unitShieldMax = Utility.distanceSq(this.unitShieldMax, 0.0f, 4.0f * f2);
        if (this.unitShieldMax > 50.0f) {
            this.unitShieldMax = 50.0f;
        }
        if (this.chargedProjectile != null) {
            PointF pointFE = getTurretBarrelPosition(0);
            this.chargedProjectile.posX = pointFE.x;
            this.chargedProjectile.posY = pointFE.y;
            this.chargedProjectile.posZ = this.posZ;
            if (this.chargedProjectile.isDestroyed) {
                this.chargedProjectile = null;
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bN */
    public float getPushMass() {
        return 80000.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: L */
    public float getShadowOffsetSpread(int i) {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: K */
    public PointF getShadowOffsetForLevel(int i) {
        PointF pointFK = super.getShadowOffsetForLevel(i);
        if (this.chargedProjectile != null) {
            pointFK.x += this.chargedProjectile.trackOffsetX;
            pointFK.y += this.chargedProjectile.trackOffsetY;
        }
        return pointFK;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: q */
    public float getTurretDamage(int i) {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void fireTurretAt(BaseUnit baseUnit, int i) {
        GameEngine.getInstance();
        PointF pointFE = getTurretBarrelPosition(i);
        if (this.chargedProjectile != null) {
            boolean z = false;
            if (this.chargedProjectile.isDestroyed) {
                z = true;
            }
            if (this.chargedProjectile.targetUnit != baseUnit) {
                z = true;
            }
            if (z) {
                this.chargedProjectile = null;
            }
        }
        float fB = getAttackDelay(i) + getTurretWarmup(i) + 5.0f;
        if (this.chargedProjectile != null) {
            this.chargedProjectile.lifeTimer = fB;
            return;
        }
        Projectile projectileA = Projectile.createSimpleProjectile(this, pointFE.x, pointFE.y);
        projectileA.damage = 380.0f;
        projectileA.targetUnit = baseUnit;
        projectileA.lifeTimer = fB;
        projectileA.persistsAfterExplosion = true;
        projectileA.isInstantHit = true;
        projectileA.isSmallExplosion = true;
        projectileA.isBeam = true;
        projectileA.age = 70.0f;
        projectileA.maxLifeTime = 230.0f;
        projectileA.targetDamageMultiplier = 0.75f;
        projectileA.drawLayer = this.drawLayer;
        this.chargedProjectile = projectileA;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: m */
    public float getBaseEngagementRange() {
        return 180.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b */
    public float getAttackDelay(int i) {
        return 8.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: e */
    public float getTurretWarmup(int i) {
        return 8.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: z */
    public float getMoveSpeed() {
        return 0.6f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: bc */
    public float getReverseSpeedPercentage() {
        return 1.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: A */
    public float getMaxTurnSpeed() {
        return 1.1f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: B */
    public float getTurnAcceleration() {
        return 0.03f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: c */
    public float getTurretRestingRotationSpeed(int i) {
        return 1.5f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: C */
    public float getMoveAccelerationSpeed() {
        return 0.02f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: D */
    public float getMoveDecelerationSpeed() {
        return 0.02f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a_ */
    public Rect getTextureRect(boolean z) {
        if (this.isDead && !z) {
            return super.getTextureRect(z);
        }
        if (z) {
            return super.getTextureRect(z);
        }
        int i = 0 + (this.g * this.es);
        this.j.a(i, 0, i + this.es, 0 + this.et);
        return this.j;
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: c */
    public boolean drawUnit(float f2) {
        Texture textureT;
        if (!super.drawUnit(f2)) {
            return false;
        }
        GameViewUtils.drawUnitEffects((OrderableUnit) this);
        if (!this.isDead) {
            float fClamp = 0.0f;
            if (this.chargedProjectile != null) {
                fClamp = Utility.clamp(this.chargedProjectile.getLifetimeProgress(), 0.25f) * 3.0f;
            }
            GameViewUtils.drawUnitEffectTexture(this, MammothTank.e, fClamp, 0);
        }
        GameEngine gameEngine = GameEngine.getInstance();
        if (!this.isDead && this.shield > 0.0f && this.energy == 0.0f && (textureT = getShieldTexture()) != null) {
            this.paint.a((int) ((0.09f + ((this.shield / this.unitEnergyMax) * 0.4f) + ((Utility.clamp(this.unitShieldMax, 50.0f) / 50.0f) * 0.5f)) * 255.0f), 255, 255, 255);
            gameEngine.renderGraphicsEngine.a(textureT, this.posX - gameEngine.viewpointXSnapped, (this.posY - gameEngine.viewpointYSnapped) - this.posZ, getRenderRotation(false) - 90.0f, this.paint);
            return true;
        }
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: af */
    public boolean canAttackFlyingUnits() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: g */
    public float getTurretBarrelLength(int i) {
        return 8.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: G */
    public PointF getTurretBasePosition(int i) {
        tempPointF3.a(this.posX, this.posY);
        return tempPointF3;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bl */
    public int getTechLevel() {
        return 1;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: bi */
    public boolean isSlidingMovement() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: bj */
    public boolean isIgnoreMoveOrders() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: cw */
    public int getTransportSlotsNeeded() {
        return 5;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: dd */
    public boolean isExperimental() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: e */
    public void drawSelectionIndicator(float f2) {
        super.drawSelectionIndicator(f2);
        GameViewUtils.drawCircle(this, getBaseEngagementRange());
    }
}
