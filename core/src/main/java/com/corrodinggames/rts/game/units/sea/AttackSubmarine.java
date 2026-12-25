package com.corrodinggames.rts.game.units.sea;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitMovementType;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.NoneAction;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import io.github.rwx.geometry.PointF;
import io.github.rwx.render.canvas.ArgbColor;

import java.io.IOException;
import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.h.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/h/e.class */
public class AttackSubmarine extends WaterUnit {
    boolean a;
    boolean b;
    float c;
    static Texture d = null;
    static Texture e = null;
    static Texture f = null;
    public static Texture g = null;
    public static Texture[] h = new Texture[10];
    static Texture[] i = new Texture[10];
    public static final AbstractUnitAction j = new NoneAction(151) { // from class: com.corrodinggames.rts.game.units.h.e.1
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Surface unit. Allows it to fire missiles";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return "Surface";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z) {
            return !((AttackSubmarine) baseUnit).a;
        }
    };
    public static final AbstractUnitAction k = new NoneAction(152) { // from class: com.corrodinggames.rts.game.units.h.e.2
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Dive unit underwater. Evades most attacks";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return "Dive";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z) {
            return ((AttackSubmarine) baseUnit).a;
        }
    };
    static ArrayList l = new ArrayList();

    @Override
    // com.corrodinggames.rts.game.units.sea.WaterUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeBoolean(this.a);
        gameOutputStream.writeFloat(this.c);
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.sea.WaterUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        this.a = gameInputStream.readBoolean();
        this.b = !isSubmerged();
        if (gameInputStream.getProtocolVersion() >= 21) {
            this.c = gameInputStream.readFloat();
        }
        L();
        super.readFromInputStream(gameInputStream);
    }

    static {
        l.add(j);
        l.add(k);
    }

    @Override // com.corrodinggames.rts.game.units.sea.WaterUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: v */
    public Texture getUnitIconTexture() {
        if (this.team.teamId == -1) {
            return null;
        }
        return h[this.team.getTeamColorIndex()];
    }

    /* JADX INFO: renamed from: b */
    public static void initTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        e = gameEngine.renderGraphicsEngine.a(R.drawable.attack_submarine);
        f = attackUnit(e, e.m(), e.l());
        d = gameEngine.renderGraphicsEngine.a(R.drawable.attack_submarine_dead);
        g = gameEngine.renderGraphicsEngine.a(R.drawable.unit_icon_water);
        h = PlayerTeam.getTeamColorTextures(g);
        i = PlayerTeam.getTeamColorTextures(e);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: F */
    public boolean canDrawShadow() {
        return GameEngine.getInstance().settingsEngine.renderExtraShadows && this.posZ >= 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: G */
    public float getShadowOffsetX() {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: H */
    public float getShadowOffsetY() {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getBaseTexture() {
        if (this.isDead) {
            return d;
        }
        return i[this.team.getTeamColorIndex()];
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: k */
    public Texture getShadowTexture() {
        return f;
    }

    @Override // com.corrodinggames.rts.game.units.sea.WaterUnit, com.corrodinggames.rts.game.units.BaseUnit
    public UnitMovementType getMovementType() {
        return UnitMovementType.WATER;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: f, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.attackSubmarine;
    }

    @Override // com.corrodinggames.rts.game.units.sea.WaterUnit
    /* JADX INFO: renamed from: K */
    public boolean shouldCreateSmokeEffect() {
        if (!isSubmerged()) {
            return true;
        }
        return false;
    }

    public AttackSubmarine(boolean z) {
        super(z);
        this.a = false;
        this.b = true;
        this.c = 0.0f;
        setSizeFromTexture(e);
        this.radius = 15.0f;
        this.displayRadius = this.radius - 2.0f;
        this.maxHealth = 260.0f;
        this.currentHealth = this.maxHealth;
        this.baseTexture = e;
    }

    public void L() {
        if (!this.b) {
            setDrawLayer(1);
        } else {
            setDrawLayer(2);
        }
    }

    @Override // com.corrodinggames.rts.game.units.sea.WaterUnit
    /* JADX INFO: renamed from: s */
    public void adjustZPosition(float f2) {
        float f3;
        GameEngine gameEngine = GameEngine.getInstance();
        if (this.a) {
            f3 = 1.0f;
        } else {
            f3 = -8.0f;
        }
        if (Utility.abs(this.posZ - f3) > 2.0f) {
            this.c = Utility.distanceSq(this.c, 0.08f, 0.003f * f2);
        } else {
            this.c = Utility.distanceSq(this.c, 0.02f, 0.003f * f2);
        }
        this.posZ = Utility.distanceSq(this.posZ, f3, this.c * f2);
        boolean z = false;
        if (this.b && isSubmerged()) {
            this.b = false;
            L();
            z = true;
        }
        if (!this.b && !isSubmerged()) {
            this.b = true;
            L();
            z = true;
        }
        if (z) {
            gameEngine.effectManager.createDirectedExplosion(this.posX, this.posY, 0.0f, 0, 0.0f, 0.0f, this.rotationSpeed);
        }
    }

    @Override
    // com.corrodinggames.rts.game.units.sea.WaterUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f2) {
        super.update(f2);
        if (!isAlive() || this.isDead) {
        }
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: m */
    public float getBaseEngagementRange() {
        if (!isSubmerged()) {
            return 250.0f;
        }
        return 180.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b */
    public float getAttackDelay(int i2) {
        return 170.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: e */
    public float getTurretWarmup(int i2) {
        return 10.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: z */
    public float getMoveSpeed() {
        if (!isSubmerged()) {
            return 0.8f;
        }
        return 0.45f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: A */
    public float getMaxTurnSpeed() {
        return 1.2f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: B */
    public float getTurnAcceleration() {
        return 0.06f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: c */
    public float getTurretRestingRotationSpeed(int i2) {
        return 2.5f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretTurnSpeedAcceleration(int i2) {
        return 0.08f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: C */
    public float getMoveAccelerationSpeed() {
        return 0.018f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: D */
    public float getMoveDecelerationSpeed() {
        return 0.1f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getTurretTexture(int i2) {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.MovableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: Q */
    public boolean isSubmerged() {
        return this.posZ < -1.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: ah */
    public boolean canAttackLandTargets() {
        if (!isSubmerged()) {
            return true;
        }
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: ae */
    public boolean canAttackSubmergedUnits() {
        if (!isSubmerged()) {
            return false;
        }
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: af */
    public boolean canAttackFlyingUnits() {
        if (!isSubmerged()) {
            return true;
        }
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: ag */
    public boolean canAttackSurfaceUnits() {
        if (!isSubmerged()) {
            return true;
        }
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretDamage(int i2) {
        return 42.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void fireTurretAt(BaseUnit baseUnit, int i2) {
        if (!isSubmerged()) {
            PointF pointFE = getTurretBarrelPosition(i2);
            Projectile projectileA = Projectile.createProjectileWithLevel(this, pointFE.x, pointFE.y, this.posZ, i2);
            PointF pointFK = getShadowOffsetForLevel(i2);
            projectileA.trackOffsetX = pointFK.x;
            projectileA.trackOffsetY = pointFK.y;
            projectileA.color = ArgbColor.a(255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE, 50);
            projectileA.damage = 42.0f;
            projectileA.targetUnit = baseUnit;
            projectileA.lifeTimer = 190.0f;
            projectileA.speed = 2.0f;
            projectileA.isBallistic = true;
            projectileA.hasTrail = true;
            projectileA.isSmallExplosion = true;
            GameEngine gameEngine = GameEngine.getInstance();
            gameEngine.soundEngine.playSound(SoundEngine.missileFireSound, 0.8f, this.posX, this.posY);
            gameEngine.effectManager.createLightEffect(this.posX, this.posY, this.posZ, -1118720);
            return;
        }
        PointF pointFE2 = getTurretBarrelPosition(i2);
        Projectile projectileA2 = Projectile.createProjectileWithLevel(this, pointFE2.x, pointFE2.y, this.posZ, i2);
        PointF pointFK2 = getShadowOffsetForLevel(i2);
        projectileA2.trackOffsetX = pointFK2.x;
        projectileA2.trackOffsetY = pointFK2.y;
        projectileA2.color = ArgbColor.a(255, 30, 30, 150);
        projectileA2.renderScale = 1.0f;
        projectileA2.damage = 42.0f;
        projectileA2.targetUnit = baseUnit;
        projectileA2.lifeTimer = 250.0f;
        projectileA2.speed = 1.3f;
        projectileA2.isBallistic = false;
        projectileA2.hasTrail = true;
        projectileA2.isSmallExplosion = true;
        GameEngine.getInstance();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        GameEngine.getInstance().effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
        this.baseTexture = d;
        setDrawLayer(0);
        this.isAlive = false;
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a */
    public void performUnitAction(AbstractUnitAction abstractUnitAction, boolean z) {
        if (abstractUnitAction == j) {
            this.a = true;
        }
        if (abstractUnitAction == k) {
            this.a = false;
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: N */
    public ArrayList getAvailableActions() {
        return l;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: e */
    public void drawSelectionIndicator(float f2) {
        super.drawSelectionIndicator(f2);
        GameViewUtils.drawCircle(this, getBaseEngagementRange());
    }
}
