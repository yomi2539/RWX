package com.corrodinggames.rts.game.units.air;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.b.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/b/f.class */
public class Helicopter extends AirUnit {
    static Texture a = null;
    static Texture b = null;
    static Texture c = null;
    static Texture d = null;
    static Texture e = null;
    static Texture[] f = new Texture[10];
    boolean g;
    /* JADX INFO: renamed from: o */
    float rotorSpeed;

    /* JADX INFO: renamed from: p */
    float bobPhase;

    /* JADX INFO: renamed from: q */
    float rotorPhase;
    Rect r;
    Rect s;

    @Override
    // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeFloat(this.bobPhase);
        gameOutputStream.writeFloat(this.rotorSpeed);
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        if (gameInputStream.getProtocolVersion() >= 9) {
            this.bobPhase = gameInputStream.readFloat();
            this.rotorSpeed = gameInputStream.readFloat();
            if (gameInputStream.getProtocolVersion() == 8) {
                this.g = gameInputStream.readBoolean();
            }
        } else {
            this.rotorSpeed = 0.5f;
        }
        super.readFromInputStream(gameInputStream);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.helicopter;
    }

    /* JADX INFO: renamed from: f */
    public static void initTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        b = gameEngine.renderGraphicsEngine.a(R.drawable.helicopter);
        c = gameEngine.renderGraphicsEngine.a(R.drawable.helicopter_blades);
        d = gameEngine.renderGraphicsEngine.a(R.drawable.helicopter_shadow);
        e = gameEngine.renderGraphicsEngine.a(R.drawable.helicopter_shadow_blades);
        a = gameEngine.renderGraphicsEngine.a(R.drawable.helicopter_dead);
        f = PlayerTeam.getTeamColorTextures(b);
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
        return d;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getTurretTexture(int i) {
        return null;
    }

    public Helicopter(boolean z) {
        super(z);
        this.g = false;
        this.bobPhase = 0.0f;
        this.r = new Rect();
        this.s = new Rect();
        setWidth(26);
        setHeight(46);
        this.radius = 13.0f;
        this.displayRadius = this.radius + 2.0f;
        this.maxHealth = 150.0f;
        this.currentHealth = this.maxHealth;
        this.baseTexture = b;
        this.shadowTexture = d;
        this.posZ = 0.0f;
        this.rotorSpeed = 0.14f;
        this.rotorPhase = 0.0f;
        setDrawLayer(5);
    }

    @Override // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        GameEngine.getInstance().effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
        this.baseTexture = a;
        setDrawLayer(0);
        this.isAlive = false;
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: n */
    public void initializeAfterPlacement() {
        super.initializeAfterPlacement();
        this.posZ = 20.0f;
        this.rotorSpeed = 0.5f;
    }

    @Override // com.corrodinggames.rts.game.units.MovableUnit, com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: I */
    public boolean isMovableUnit() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.MovableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: i */
    public boolean isAirUnit() {
        return true;
    }

    @Override
    // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f2) {
        super.update(f2);
        if (this.isDead) {
            return;
        }
        this.rotorSpeed = Utility.distanceSq(this.rotorSpeed, 0.5f, 0.003f * f2);
        this.rotorPhase += 70.0f * this.rotorSpeed * f2;
        if (this.rotorPhase >= 360.0f) {
            this.rotorPhase -= 360.0f;
            this.rotorPhase += Utility.getDeterministicRandomInt(this, 0, 4);
        }
        if (this.rotorSpeed > 0.4f) {
            this.bobPhase += 2.0f * f2;
            if (this.bobPhase > 360.0f) {
                this.bobPhase -= 360.0f;
            }
            this.posZ = Utility.distanceSq(this.posZ, 20.0f + (Utility.fastSin(this.bobPhase) * 1.5f), 0.1f * f2);
        }
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void fireTurretAt(BaseUnit baseUnit, int i) {
        PointF pointFE = getTurretBarrelPosition(i);
        Projectile projectileA = Projectile.createProjectileWithLevel(this, pointFE.x, pointFE.y, this.posZ, i);
        PointF pointFK = getShadowOffsetForLevel(i);
        projectileA.trackOffsetX = pointFK.x;
        projectileA.trackOffsetY = pointFK.y;
        projectileA.damage = 17.0f;
        projectileA.targetUnit = baseUnit;
        projectileA.lifeTimer = 30.0f;
        projectileA.speed = 8.0f;
        projectileA.hasExploded = false;
        projectileA.color = ArgbColor.a(255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0);
        projectileA.isInstantHit = true;
        projectileA.playsHitSound = false;
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.soundEngine.playSoundAt(SoundEngine.gunFireSound, 0.2f, 1.0f + Utility.randomFloatInRange(-0.08f, 0.08f), pointFE.x, pointFE.y);
        gameEngine.effectManager.createFlameEffect(pointFE.x, pointFE.y, this.posZ, this.movementLevels[i].targetX);
        gameEngine.effectManager.createLightEffect(pointFE.x, pointFE.y, this.posZ, -1118720);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: m */
    public float getBaseEngagementRange() {
        return 130.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b */
    public float getAttackDelay(int i) {
        return 60.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: z */
    public float getMoveSpeed() {
        if (this.posZ < 15.0f) {
            return 0.0f;
        }
        return 2.2f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: bc */
    public float getReverseSpeedPercentage() {
        return 0.1f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: A */
    public float getMaxTurnSpeed() {
        return 6.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: B */
    public float getTurnAcceleration() {
        return 0.4f;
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

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: c */
    public float getTurretRestingRotationSpeed(int i) {
        return 16.0f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a_ */
    public Rect getTextureRect(boolean z) {
        return super.getTextureRect(z);
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: c */
    public boolean drawUnit(float f2) {
        if (!super.drawUnit(f2)) {
            return false;
        }
        if (!this.isDead) {
            Paint paintAN = getRenderPaint();
            GameEngine gameEngine = GameEngine.getInstance();
            this.s.a(0, 0, c.m(), c.l());
            float f3 = this.rotorPhase;
            if (this.isUnitStunned) {
            }
            gameEngine.renderGraphicsEngine.a(c, this.s, this.posX - GameEngine.getInstance().viewpointXSnapped, (this.posY - GameEngine.getInstance().viewpointYSnapped) - this.posZ, f3, paintAN);
            return true;
        }
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: C */
    public float getMoveAccelerationSpeed() {
        return 0.07f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: D */
    public float getMoveDecelerationSpeed() {
        return 0.1f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: g */
    public float getTurretBarrelLength(int i) {
        return 7.0f;
    }
}
