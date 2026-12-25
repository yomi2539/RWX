package com.corrodinggames.rts.game.units.air;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.TransportUnitInterface;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.game.units.actions.NoneAction;
import com.corrodinggames.rts.game.units.land.HovercraftUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.local.Locale;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.ArgbColor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.b.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/b/d.class */
public class Dropship extends AirUnit implements TransportUnitInterface {
    float e;
    float f;
    boolean g;
    /* JADX INFO: renamed from: o */
    FastArrayList<BaseUnit> transportedUnits;
    Rect p;
    static Texture a = null;
    static Texture b = null;
    static Texture c = null;
    static Texture[] d = new Texture[10];
    public static final AbstractUnitAction q = new NoneAction(109) { // from class: com.corrodinggames.rts.game.units.b.d.1
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Will unload all units when stopped";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("gui.actions.unload", new Object[0]);
        }

        @Override
        // com.corrodinggames.rts.game.units.actions.NoneAction, com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public int getActiveCount(BaseUnit baseUnit, boolean z) {
            return ((Dropship) baseUnit).transportedUnits.size();
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z) {
            return (((Dropship) baseUnit).g || ((OrderableUnit) baseUnit).isOverLiquid() || ((Dropship) baseUnit).transportedUnits.size() <= 0) ? false : true;
        }
    };
    public static final AbstractUnitAction r = new NoneAction(110) { // from class: com.corrodinggames.rts.game.units.b.d.2
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Stop unloading";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("gui.actions.cancel", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z) {
            return ((Dropship) baseUnit).g;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public boolean isEnabled(BaseUnit baseUnit) {
            return canAfford(baseUnit, false);
        }
    };
    static ArrayList s = new ArrayList();

    static {
        s.add(q);
        s.add(r);
    }

    @Override
    // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeFloat(this.e);
        gameOutputStream.writeFloat(this.f);
        gameOutputStream.writeBoolean(this.g);
        gameOutputStream.writeInt(this.transportedUnits.size());
        Iterator it = this.transportedUnits.iterator();
        while (it.hasNext()) {
            gameOutputStream.writeUnitIdOrNullBaseUnit((BaseUnit) it.next());
        }
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        this.e = gameInputStream.readFloat();
        this.f = gameInputStream.readFloat();
        this.g = gameInputStream.readBoolean();
        this.transportedUnits.clear();
        int i = gameInputStream.readInt();
        for (int i2 = 0; i2 < i; i2++) {
            BaseUnit baseUnit = gameInputStream.readBaseUnit();
            if (baseUnit != null) {
                this.transportedUnits.add(baseUnit);
            }
        }
        super.readFromInputStream(gameInputStream);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bY */
    public int getTransportedUnitsWeight() {
        return HovercraftUnit.getTotalTransportSlots(this.transportedUnits);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bZ */
    public int getMaxTransportWeight() {
        return 4;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.dropship;
    }

    /* JADX INFO: renamed from: L */
    public static void initTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        b = gameEngine.renderGraphicsEngine.a(R.drawable.dropship);
        c = gameEngine.renderGraphicsEngine.a(R.drawable.dropship_shadow);
        a = gameEngine.renderGraphicsEngine.a(R.drawable.dropship_dead);
        d = PlayerTeam.getTeamColorTextures(b);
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
    /* JADX INFO: renamed from: d */
    public Texture getTurretTexture(int i) {
        return null;
    }

    public Dropship(boolean z) {
        super(z);
        this.e = 0.0f;
        this.transportedUnits = new FastArrayList();
        this.p = new Rect();
        setWidth(45);
        setHeight(47);
        this.radius = 20.0f;
        this.displayRadius = this.radius + 0.0f;
        this.maxHealth = 500.0f;
        this.currentHealth = this.maxHealth;
        this.baseTexture = b;
        this.shadowTexture = c;
        this.posZ = 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        GameEngine.getInstance().effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
        this.baseTexture = a;
        setDrawLayer(0);
        this.isAlive = false;
        releaseTransportedUnits(true);
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.MovableUnit, com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: I */
    public boolean isMovableUnit() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.MovableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: i */
    public boolean isAirUnit() {
        return this.posZ >= 4.0f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: ct */
    public boolean isAirborne() {
        return true;
    }

    @Override
    // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        super.update(f);
        if (this.isDead) {
            return;
        }
        boolean zCK = isOverLiquid();
        if (this.g && !zCK && !this.isMoving && this.posZ < 4.0f) {
            this.f = Utility.moveTowardsZero(this.f, f);
            if (this.f == 0.0f) {
                this.f = 30.0f;
                if (this.transportedUnits.size() == 0) {
                    this.g = false;
                } else {
                    boolean z = this.transportedUnits.size() % 2 == 0;
                    float fFastCos = this.posX + (Utility.fastCos(this.rotationSpeed) * (-9.0f));
                    float fFastSin = this.posY + (Utility.fastSin(this.rotationSpeed) * (-9.0f));
                    float fFastCos2 = fFastCos + (Utility.fastCos(this.rotationSpeed + 90.0f) * (z ? -7 : 7)) + (Utility.fastSin(this.rotationSpeed + 90.0f) * (z ? -7 : 7));
                    BaseUnit baseUnit = (BaseUnit) this.transportedUnits.remove(this.transportedUnits.size() - 1);
                    if (!GameViewUtils.isPositionBlockedForUnit(baseUnit, fFastCos2, fFastSin)) {
                        fFastCos2 += 10.0f;
                    }
                    if (!GameViewUtils.isPositionBlockedForUnit(baseUnit, fFastCos2, fFastSin)) {
                        fFastCos2 -= 20.0f;
                    }
                    if (!GameViewUtils.isPositionBlockedForUnit(baseUnit, fFastCos2, fFastSin)) {
                        fFastCos2 -= 10.0f;
                        fFastSin += 10.0f;
                    }
                    if (!GameViewUtils.isPositionBlockedForUnit(baseUnit, fFastCos2, fFastSin)) {
                        fFastSin -= 20.0f;
                    }
                    if (!GameViewUtils.isPositionBlockedForUnit(baseUnit, fFastCos2, fFastSin)) {
                        this.transportedUnits.add(baseUnit);
                    } else {
                        baseUnit.transportContainer = null;
                        baseUnit.posX = fFastCos2;
                        baseUnit.posY = fFastSin;
                        baseUnit.worldX += 0.1f;
                        baseUnit.rotationSpeed = this.rotationSpeed + 180.0f;
                        baseUnit.attackTargetUnit = this;
                        baseUnit.bS = 45.0f;
                        if (baseUnit instanceof OrderableUnit) {
                            OrderableUnit orderableUnit = (OrderableUnit) baseUnit;
                            orderableUnit.clearAllWaypoints();
                            orderableUnit.appendMoveWaypoint(this.posX + (Utility.fastCos(this.rotationSpeed) * (-66.0f)), this.posY + (Utility.fastSin(this.rotationSpeed) * (-66.0f)));
                        }
                        if (this.transportedUnits.size() == 0) {
                            this.g = false;
                        }
                    }
                }
            }
        }
        this.e += 2.0f * f;
        if (this.e > 360.0f) {
            this.e -= 360.0f;
        }
        boolean zI = this.isAirUnit();
        if (isAlive()) {
            if (hasNoCurrentWaypoint() && !zCK) {
                this.posZ = Utility.distanceSq(this.posZ, 2.0f, 0.4f * f);
            } else {
                this.posZ = Utility.distanceSq(this.posZ, 35.0f + (Utility.fastSin(this.e) * 1.5f), 0.35f * f);
            }
        }
        if (zI != this.isAirUnit()) {
            this.movementActiveThisFrame = true;
            if (this.isAirUnit()) {
                setDrawLayer(5);
            } else {
                setDrawLayer(2);
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: E */
    public PointF getTurretBarrelPosition(int i) {
        float fG = getTurretBarrelLength(i);
        float f = this.rotationSpeed;
        tempPointF2.a(this.posX + (Utility.fastCos(f) * fG), this.posY + (Utility.fastSin(f) * fG));
        return tempPointF2;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void fireTurretAt(BaseUnit baseUnit, int i) {
        PointF pointFE = getTurretBarrelPosition(i);
        Projectile projectileA = Projectile.createProjectileWithLevel(this, pointFE.x, pointFE.y, this.posZ, i);
        projectileA.color = ArgbColor.a(255, 150, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE, 40);
        projectileA.damage = 35.0f;
        projectileA.targetUnit = baseUnit;
        projectileA.lifeTimer = 80.0f;
        projectileA.speed = 4.0f;
        projectileA.renderScale = 2.0f;
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.effectManager.createLightEffect(pointFE.x, pointFE.y, this.posZ, -1127220);
        gameEngine.effectManager.createFlameEffect(pointFE.x, pointFE.y, this.posZ, this.movementLevels[i].targetX);
        gameEngine.soundEngine.playSound(SoundEngine.gunFire4Sound, 0.3f, this.posX, this.posY);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: m */
    public float getBaseEngagementRange() {
        return 140.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b */
    public float getAttackDelay(int i) {
        return 40.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: z */
    public float getMoveSpeed() {
        return 2.3f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: A */
    public float getMaxTurnSpeed() {
        return 1.4f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: c */
    public float getTurretRestingRotationSpeed(int i) {
        return 99.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: E */
    public boolean isFixedFiring() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: C */
    public float getMoveAccelerationSpeed() {
        return 0.03f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: D */
    public float getMoveDecelerationSpeed() {
        return 0.05f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: g */
    public float getTurretBarrelLength(int i) {
        return 15.0f;
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.SizedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void remove() {
        releaseTransportedUnits(true);
        super.remove();
    }

    /* JADX INFO: renamed from: f */
    public void releaseTransportedUnits(boolean z) {
        for (BaseUnit baseUnit : this.transportedUnits) {
            baseUnit.transportContainer = null;
            baseUnit.posX = this.posX + (Utility.fastCos(this.rotationSpeed) * (-9.0f));
            baseUnit.posY = this.posY + (Utility.fastSin(this.rotationSpeed) * (-9.0f));
            if (z) {
                baseUnit.markForDeath();
            }
        }
        this.transportedUnits.clear();
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.TransportUnitInterface
    /* JADX INFO: renamed from: bA */
    public boolean isTransportUnloadingActive() {
        return this.g;
    }

    /* JADX INFO: renamed from: M */
    public void startUnloading() {
        this.g = true;
        this.f = 30.0f;
    }

    /* JADX INFO: renamed from: ds */
    public void stopUnloading() {
        this.g = false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bN */
    public float getPushMass() {
        return 16000.0f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: d */
    public boolean canLoadUnit(BaseUnit baseUnit, boolean z) {
        if (this.g || !HovercraftUnit.fitsTransportSlots(this.transportedUnits, 4, baseUnit) || baseUnit == this) {
            return false;
        }
        if (this.team != baseUnit.team && !z) {
            return false;
        }
        return GameViewUtils.canTransport(baseUnit, true, true);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean loadUnit(BaseUnit baseUnit, boolean z) {
        if (!canLoadUnit(baseUnit, z)) {
            return false;
        }
        attachTransportedUnit(baseUnit);
        return true;
    }

    /* JADX INFO: renamed from: C */
    public void attachTransportedUnit(BaseUnit baseUnit) {
        baseUnit.transportContainer = this;
        this.transportedUnits.add(baseUnit);
        GameEngine.getInstance().gameUI.deselectUnit(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.TransportUnitInterface
    /* JADX INFO: renamed from: e */
    public void removeTransportedUnit(BaseUnit baseUnit) {
        if (baseUnit.transportContainer == this) {
            this.transportedUnits.remove(baseUnit);
            baseUnit.transportContainer = null;
        } else {
            GameEngine.logWarningAndStack("Unit is not being transported");
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a */
    public void performUnitAction(AbstractUnitAction abstractUnitAction, boolean z) {
        if (abstractUnitAction == q) {
            startUnloading();
        }
        if (abstractUnitAction == r) {
            stopUnloading();
        }
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.TransportUnitInterface
    /* JADX INFO: renamed from: bB */
    public int getTransportedUnitCount() {
        return this.transportedUnits.size();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: cr */
    public boolean canTransportUnits() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: cp */
    public ActionId getUnloadActionId() {
        return q.getActionId();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: N */
    public ArrayList getAvailableActions() {
        return s;
    }

    @Override // com.corrodinggames.rts.game.units.TransportUnitInterface
    /* JADX INFO: renamed from: f */
    public boolean canUnloadTransportedUnits() {
        return !isOverLiquid();
    }

    @Override // com.corrodinggames.rts.game.units.TransportUnitInterface
    /* JADX INFO: renamed from: j */
    public boolean isUnloadActionEnabled() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: bz */
    public FastArrayList getTransportedUnitList() {
        return this.transportedUnits;
    }
}
