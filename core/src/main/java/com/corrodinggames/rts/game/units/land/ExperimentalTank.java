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
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.ArgbColor;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.e.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/e/d.class */
public class ExperimentalTank extends LandUnit {
    static Texture a = null;
    static Texture b = null;
    static Texture c = null;
    static Texture[] d = new Texture[10];
    int e;
    float f;
    Rect g;

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.experimentalTank;
    }

    /* JADX INFO: renamed from: f */
    public static void initTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        Texture textureA = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_tank);
        d = PlayerTeam.getTeamColorTextures(textureA);
        a = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_tank_dead);
        b = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_tank_turret);
        c = attackUnit(textureA, textureA.m() / 2, textureA.l());
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getBaseTexture() {
        if (this.isDead) {
            return a;
        }
        return d[this.team.getTeamColorIndex()];
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: k */
    public Texture getShadowTexture() {
        return c;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: F */
    public boolean canDrawShadow() {
        return GameEngine.getInstance().settingsEngine.renderExtraShadows && this.posZ > -2.0f && this.buildProgress >= 1.0f;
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
        if (isAntiAirTurret(i)) {
            return null;
        }
        return b;
    }

    public ExperimentalTank(boolean z) {
        super(z);
        this.g = new Rect();
        setSizeFromTextureFrames(d[7], 2);
        this.radius = 37.0f;
        this.displayRadius = this.radius + 1.0f;
        this.maxHealth = 6000.0f;
        this.currentHealth = this.maxHealth;
        this.baseTexture = d[7];
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        GameEngine.getInstance();
        playExplosionEffect(UnitSize.largeUnit);
        this.baseTexture = a;
        setDrawLayer(0);
        this.isAlive = false;
        return true;
    }

    @Override
    // com.corrodinggames.rts.game.units.land.LandUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        super.update(f);
        if (!this.isDead) {
            if (this.spawnExitLockTimer != 0.0f) {
                setDrawLayer(2);
            } else {
                setDrawLayer(4);
            }
        }
        if (this.isMoving) {
            this.f += f;
            if (this.f > 5.0f) {
                this.f = 0.0f;
                this.e = 1 - this.e;
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bN */
    public float getPushMass() {
        return 80000.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void fireTurretAt(BaseUnit baseUnit, int i) {
        if (!isAntiAirTurret(i)) {
            PointF pointFE = getTurretBarrelPosition(i);
            Projectile projectileA = Projectile.createSimpleProjectile(this, pointFE.x, pointFE.y);
            PointF pointFK = getShadowOffsetForLevel(i);
            projectileA.trackOffsetX = pointFK.x;
            projectileA.trackOffsetY = pointFK.y;
            projectileA.color = ArgbColor.a(255, 247, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_EISU, 129);
            projectileA.lifeTimer = 120.0f;
            projectileA.speed = 5.0f;
            projectileA.targetUnit = baseUnit;
            projectileA.splashDamage = 60.0f;
            projectileA.damage = 40.0f;
            projectileA.explosionRadius = 45.0f;
            projectileA.damageEnemiesOnly = true;
            projectileA.renderScale = 2.0f;
            projectileA.isSmallExplosion = true;
            projectileA.textureFrame = (short) 9;
            projectileA.renderScale = 1.0f;
            projectileA.drawLayer = this.drawLayer;
            GameEngine gameEngine = GameEngine.getInstance();
            gameEngine.effectManager.createLightEffect(pointFE.x, pointFE.y, this.posZ, 16745216);
            gameEngine.effectManager.createFlameEffect(pointFE.x, pointFE.y, this.posZ, this.movementLevels[i].targetX);
            gameEngine.effectManager.createLightEffect(projectileA, -1127220);
            gameEngine.soundEngine.playSound(SoundEngine.largeGunFire1Sound, 0.3f, this.posX, this.posY);
            return;
        }
        PointF pointFE2 = getTurretBarrelPosition(i);
        pointFE2.a(this.posX, this.posY);
        Projectile projectileA2 = Projectile.createSimpleProjectile(this, this.posX, this.posY);
        projectileA2.color = ArgbColor.a(255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE, 50);
        projectileA2.damage = 60.0f;
        projectileA2.targetUnit = baseUnit;
        projectileA2.lifeTimer = 190.0f;
        projectileA2.speed = 3.0f;
        projectileA2.targetSpeed = 6.0f;
        projectileA2.isBallistic = true;
        projectileA2.minHeight = 10.0f;
        projectileA2.maxHeight = 15.0f;
        projectileA2.hasTrail = true;
        projectileA2.isSmallExplosion = true;
        projectileA2.autoRetarget = true;
        projectileA2.drawLayer = this.drawLayer;
        GameEngine gameEngine2 = GameEngine.getInstance();
        gameEngine2.soundEngine.playSound(SoundEngine.missileFireSound, 0.2f, this.posX, this.posY);
        gameEngine2.effectManager.createLightEffect(projectileA2, -1118720);
        gameEngine2.effectManager.createLightEffect(pointFE2.x, pointFE2.y, this.posZ, -1127220);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public boolean canTurretAttackUnit(int i, BaseUnit baseUnit, boolean z, boolean z2) {
        if (!z && z2 && !isWithinEngagementRange(baseUnit)) {
            return false;
        }
        if (isAntiAirTurret(i)) {
            if (!baseUnit.isAirUnit()) {
                return false;
            }
            return true;
        }
        if (baseUnit.isAirUnit()) {
            return false;
        }
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: m */
    public float getBaseEngagementRange() {
        return 310.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b */
    public float getAttackDelay(int i) {
        if (isAntiAirTurret(i)) {
            i -= 4;
        }
        return 110 - (i * 20);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: e */
    public float getTurretWarmup(int i) {
        if (isAntiAirTurret(i)) {
            i -= 4;
        }
        return i * 20;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: z */
    public float getMoveSpeed() {
        return 0.4f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: bc */
    public float getReverseSpeedPercentage() {
        return 1.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public int bh() {
        return 1;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: A */
    public float getMaxTurnSpeed() {
        return 0.8f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: B */
    public float getTurnAcceleration() {
        return 0.04f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: w */
    public float getTurretTurnSpeedAcceleration(int i) {
        if (isAntiAirTurret(i)) {
            return 1.0f;
        }
        return 0.08f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: c */
    public float getTurretRestingRotationSpeed(int i) {
        if (isAntiAirTurret(i)) {
            return 4.5f;
        }
        return 2.5f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: C */
    public float getMoveAccelerationSpeed() {
        return 0.03f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: D */
    public float getMoveDecelerationSpeed() {
        return 0.08f;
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
        int i = 0 + (this.e * this.es);
        this.g.a(i, 0, i + this.es, 0 + this.et);
        return this.g;
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: c */
    public boolean drawUnit(float f) {
        if (!super.drawUnit(f)) {
            return false;
        }
        GameViewUtils.drawUnitEffects((OrderableUnit) this);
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
        return 20.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: G */
    public PointF getTurretBasePosition(int i) {
        PointF pointFG = super.getTurretBasePosition(i);
        float fFastCos = pointFG.x;
        float fFastSin = pointFG.y;
        if (!isAntiAirTurret(i)) {
            if (i <= 1) {
                fFastCos += Utility.fastCos(this.rotationSpeed) * 5.0f;
                fFastSin += Utility.fastSin(this.rotationSpeed) * 5.0f;
            }
            float f = (-45) + (90 * i);
            fFastCos += Utility.fastCos(this.rotationSpeed + f) * 18.0f;
            fFastSin += Utility.fastSin(this.rotationSpeed + f) * 18.0f;
        }
        tempPointF3.a(fFastCos, fFastSin);
        return tempPointF3;
    }

    /* JADX INFO: renamed from: R */
    public boolean isAntiAirTurret(int i) {
        if (i >= 4) {
            return true;
        }
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bl */
    public int getTechLevel() {
        return 6;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: e */
    public void drawSelectionIndicator(float f) {
        super.drawSelectionIndicator(f);
        GameViewUtils.drawCircle(this, getBaseEngagementRange());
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

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: H */
    public float getTurretRecoilOffset(int i) {
        return -2.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: I */
    public float getTurretRecoilOutTime(int i) {
        return 4.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: J */
    public float getTurretRecoilReturnTime(int i) {
        return 12.0f;
    }
}
