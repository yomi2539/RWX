package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.game.units.air.AirUnit;
import com.corrodinggames.rts.game.units.buildings.BaseBuilding;
import com.corrodinggames.rts.game.units.buildings.LaserDefense;
import com.corrodinggames.rts.game.units.buildings.RepairBay;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.UnitEventType;
import com.corrodinggames.rts.game.units.custom.condition.StoredResources;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.hooks.AttachmentSlotDefinition;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.game.units.custom.tracking.AnimationTrackingManager;
import com.corrodinggames.rts.game.units.land.BuilderUnit;
import com.corrodinggames.rts.game.units.land.HoverLandUnit;
import com.corrodinggames.rts.game.units.land.LandUnit;
import com.corrodinggames.rts.game.units.sea.WaterUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.SizedObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.effects.*;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.*;
import io.github.rwx.geometry.Point;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.MultiplyAddColorFilter;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;
import java.util.*;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.am */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/am.class */
public abstract class BaseUnit extends SizedObject {
    public float br;
    public int bs;

    /* JADX INFO: renamed from: bt */
    public BaseUnit unitTarget1;

    /* JADX INFO: renamed from: bu */
    public BaseUnit unitTarget2;

    /* JADX INFO: renamed from: bv */
    public BaseUnit unitTarget3;

    /* JADX INFO: renamed from: bw */
    public VariableScope unitVariables;

    /* JADX INFO: renamed from: bx */
    public UnitPrice price;

    /* JADX INFO: renamed from: by */
    public UnitPrice additionalCost;

    /* JADX INFO: renamed from: bz */
    public int timeAliveStamp;

    /* JADX INFO: renamed from: bA */
    public int customTimerStamp;

    /* JADX INFO: renamed from: bB */
    public int lastConvertedStamp;

    /* JADX INFO: renamed from: bC */
    public int unitCounter;

    /* JADX INFO: renamed from: bD */
    public boolean isVisible;
    public static final UnitList bE = new UnitList();
    private static final TransactionalArrayList a = new TransactionalArrayList();
    public static HashMap bF = new HashMap();
    public static HashMap bG = new HashMap();
    public static HashMap bH = new HashMap();
    public static final Paint bI = new GamePaint();
    public static final Paint bJ;
    /* JADX INFO: renamed from: bK */
    static final MultiplyAddColorFilter selectedUnitColorFilter;

    /* JADX INFO: renamed from: bL */
    public boolean isHighlighted;

    /* JADX INFO: renamed from: bM */
    public boolean isActive;

    /* JADX INFO: renamed from: bN */
    public boolean isAIUnit;

    /* JADX INFO: renamed from: bO */
    public boolean isBuilder;

    /* JADX INFO: renamed from: bP */
    public boolean isTargetable;

    /* JADX INFO: renamed from: bQ */
    public BaseUnit targetUnit;

    /* JADX INFO: renamed from: bR */
    public BaseUnit attackTargetUnit;
    public float bS;

    /* JADX INFO: renamed from: bT */
    public boolean isAlive;

    /* JADX INFO: renamed from: bU */
    public int collisionGroup;

    /* JADX INFO: renamed from: bV */
    public boolean isDead;

    /* JADX INFO: renamed from: bW */
    public long unitCreationTime;

    /* JADX INFO: renamed from: bX */
    public PlayerTeam team;

    /* JADX INFO: renamed from: bY */
    public boolean isHidden;

    /* JADX INFO: renamed from: bZ */
    public float worldX;

    /* JADX INFO: renamed from: ca */
    public float worldY;

    /* JADX INFO: renamed from: cb */
    public boolean collisionActive;

    /* JADX INFO: renamed from: cc */
    public float velocityX;

    /* JADX INFO: renamed from: cd */
    public float velocityY;

    /* JADX INFO: renamed from: ce */
    public float direction;

    /* JADX INFO: renamed from: cf */
    public float rotation;

    /* JADX INFO: renamed from: cg */
    public float rotationSpeed;

    /* JADX INFO: renamed from: ch */
    public float targetRotation;

    /* JADX INFO: renamed from: ci */
    public boolean isRotating;

    /* JADX INFO: renamed from: cj */
    public float radius;

    /* JADX INFO: renamed from: ck */
    public float displayRadius;

    /* JADX INFO: renamed from: cl */
    public float spawnExitLockTimer;

    /* JADX INFO: renamed from: cm */
    public float buildProgress;

    /* JADX INFO: renamed from: cn */
    public float paidBuildProgress;

    /* JADX INFO: renamed from: co */
    public boolean isUnitStunned;

    /* JADX INFO: renamed from: cp */
    public boolean isUnitParalyzed;

    /* JADX INFO: renamed from: cq */
    public boolean isUnitInvulnerable;

    /* JADX INFO: renamed from: cr */
    public boolean isUnitUntargetable;

    /* JADX INFO: renamed from: cs */
    public boolean isUnitDisabled;

    /* JADX INFO: renamed from: ct */
    public boolean isUnitCapturable;

    /* JADX INFO: renamed from: cu */
    public float currentHealth;

    /* JADX INFO: renamed from: cv */
    public float maxHealth;

    /* JADX INFO: renamed from: cw */
    public float unitArmor;

    /* JADX INFO: renamed from: cx */
    public float shield;

    /* JADX INFO: renamed from: cy */
    public float unitShieldMax;

    /* JADX INFO: renamed from: cz */
    public float energy;

    /* JADX INFO: renamed from: cA */
    public float unitEnergyMax;

    /* JADX INFO: renamed from: cB */
    public float currentEnergy;
    /* JADX INFO: renamed from: cC */
    public float accumulatedHpChange;

    /* JADX INFO: renamed from: cD */
    public float hpChangeDecayRate;

    /* JADX INFO: renamed from: cE */
    public int ammo;

    /* JADX INFO: renamed from: cF */
    public int unitFlags;

    /* JADX INFO: renamed from: cG */
    public boolean isSelected;

    /* JADX INFO: renamed from: cH */
    public int lastSelectedTick;

    /* JADX INFO: renamed from: cI */
    public boolean wasSelectedBeforeDrag;

    /* JADX INFO: renamed from: cJ */
    public float selectionFlashTimer;

    /* JADX INFO: renamed from: cK */
    public boolean isMoving;

    /* JADX INFO: renamed from: cL */
    public UnitMovementData[] movementLevels;

    /* JADX INFO: renamed from: cM */
    public boolean isUnitTransporting;

    /* JADX INFO: renamed from: cN */
    public BaseUnit transportContainer;

    /* JADX INFO: renamed from: cO */
    public OrderableUnit parentEntity;

    /* JADX INFO: renamed from: cP */
    public AttachmentSlotDefinition attachmentData;

    /* JADX INFO: renamed from: cQ */
    public int attachmentStartTimeMillis;

    /* JADX INFO: renamed from: cR */
    public boolean hasMinimapPosition;

    /* JADX INFO: renamed from: cS */
    public int minimapScreenX;

    /* JADX INFO: renamed from: cT */
    public int minimapScreenY;

    /* JADX INFO: renamed from: cU */
    public int killCount;

    /* JADX INFO: renamed from: cV */
    public float totalDamageDealt;
    public static final Paint cW;
    public static final Paint cX;
    public static final Paint cY;
    public static final Paint cZ;
    public static final Paint da;
    public static final Paint db;
    public static final Paint dc;
    public static final Paint dd;
    public static final Paint de;
    public static final Paint df;
    public static final Paint dg;
    public static final Paint dh;
    public static final Paint di;
    public static final Paint dj;
    public static final Paint dk;

    /* JADX INFO: renamed from: dl */
    public int spatialIndexTileX;

    /* JADX INFO: renamed from: dm */
    public int spatialIndexTileY;

    /* JADX INFO: renamed from: dn */
    public int spatialIndexTeamId;

    /* JADX INFO: renamed from: do */
    public float damageEffectTimer;

    /* JADX INFO: renamed from: dp */
    public float damageEffectDurationTimer;

    /* JADX INFO: renamed from: dq */
    public float damageEffectTimer2;
    static final RectF dr;
    static Paint ds;
    static Paint dt;
    public static final RectF du;
    public static final Rect dv;
    static final Rect dw;
    static final ArrayList dx;
    static ArrayList dy;

    /* JADX INFO: renamed from: dz */
    public UnitType unitType;
    static final RectF dA;
    static final RectF dB;
    static final Rect dC;
    static final PointF dD;
    static final PointF dE;

    /* JADX INFO: renamed from: dF */
    UnitEffectData[] unitEffects;
    static final PointF dG;

    /* JADX INFO: renamed from: dH */
    StoredResources unitCustomEffects;

    /* JADX INFO: renamed from: dI */
    public AnimationTrackingManager unitCustomComponents;

    /* JADX INFO: renamed from: dJ */
    UnitPrice unitCustomData;

    public abstract UnitMovementType getMovementType();

    /* JADX INFO: renamed from: i */
    public abstract boolean isAirUnit();

    /* JADX INFO: renamed from: Q */
    public abstract boolean isSubmerged();

    /* JADX INFO: renamed from: aj */
    public abstract boolean canUnitAttack();

    /* JADX INFO: renamed from: ak */
    public abstract boolean canMove();

    /* JADX INFO: renamed from: s_ */
    public abstract boolean isVisibleOnScreen();

    /* JADX INFO: renamed from: r */
    public abstract UnitType getUnitType();

    /* JADX INFO: renamed from: l */
    public abstract boolean canAttack();

    protected BaseUnit(boolean z) {
        super(z);
        this.bs = -9999;
        this.unitTarget1 = null;
        this.unitTarget2 = null;
        this.unitTarget3 = null;
        this.timeAliveStamp = -9999;
        this.customTimerStamp = -9999;
        this.lastConvertedStamp = -9999;
        this.isActive = false;
        this.isAIUnit = false;
        this.isBuilder = false;
        this.isTargetable = false;
        this.targetUnit = null;
        this.isAlive = true;
        this.collisionGroup = 1;
        this.isDead = false;
        this.unitCreationTime = 0L;
        this.worldX = 0.0f;
        this.worldY = 0.0f;
        this.collisionActive = false;
        this.velocityX = 0.0f;
        this.velocityY = 0.0f;
        this.direction = 0.0f;
        this.rotation = 0.0f;
        this.buildProgress = 1.0f;
        this.paidBuildProgress = 1.0f;
        this.isUnitStunned = false;
        this.isUnitParalyzed = false;
        this.isUnitInvulnerable = false;
        this.isUnitUntargetable = false;
        this.isUnitDisabled = false;
        this.isUnitCapturable = false;
        this.lastSelectedTick = -9999;
        this.selectionFlashTimer = 0.0f;
        this.isMoving = true;
        this.transportContainer = null;
        this.parentEntity = null;
        this.attachmentData = null;
        this.attachmentStartTimeMillis = -9999;
        this.spatialIndexTileX = -1;
        this.spatialIndexTileY = -1;
        this.spatialIndexTeamId = -99;
        this.damageEffectTimer2 = 70.0f;
        this.unitCustomEffects = new StoredResources();
        this.unitCustomComponents = new AnimationTrackingManager();
        this.unitCustomData = null;
        resetToBaseLevel();
        if (!z) {
            this.isHighlighted = true;
            bE.add(this);
            a.queueAdd(this);
        }
        this.timeAliveStamp = GameEngine.getInstance().gameTimeMillis;
        this.unitType = getUnitType();
    }

    /* JADX INFO: renamed from: c */
    public static BaseUnit getPrototypeForUnitType(UnitType unitType) {
        BaseUnit baseUnit = (BaseUnit) bG.get(unitType);
        if (baseUnit == null) {
            if (CustomUnitConfig.instance == null) {
                GameEngine.log("Could not find:" + unitType.getUnitTypeDescriptionShort() + " and missing place holder is null");
                return null;
            }
            baseUnit = (BaseUnit) bG.get(CustomUnitConfig.instance);
            if (baseUnit == null) {
                GameEngine.log("name: " + CustomUnitConfig.instance.name);
                GameEngine.log("contains:" + bG.containsKey(CustomUnitConfig.instance));
                Iterator it = bG.keySet().iterator();
                while (it.hasNext()) {
                    GameEngine.log("has:" + ((UnitType) it.next()).getUnitTypeDescriptionShort());
                }
                GameEngine.log("Could not find:" + unitType.getUnitTypeDescriptionShort() + " and missing place holder could not be found");
            }
        }
        return baseUnit;
    }

    /* JADX INFO: renamed from: a */
    public static Texture getUnitTextureSize(Texture texture) {
        return attackUnit(texture, texture.m(), texture.l());
    }

    /* JADX INFO: renamed from: a */
    public static Texture attackUnit(Texture texture, int i, int i2) {
        Texture textureA = texture.a(i, i2, false);
        texture.x();
        textureA.j();
        int iM = textureA.m();
        int iL = textureA.l();
        for (int i3 = 0; i3 < iM; i3++) {
            for (int i4 = 0; i4 < iL; i4++) {
                textureA.a(i3, i4, ArgbColor.a(ArgbColor.a(texture.a(i3, i4)), 0, 0, 0));
            }
        }
        textureA.p();
        textureA.s();
        texture.y();
        textureA.a("shadow:" + texture.a());
        textureA.n = true;
        return textureA;
    }

    static {
        bI.a(true);
        bI.a(255, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_BUTTON_8, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_BUTTON_8, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_BUTTON_8);
        bJ = new GamePaint();
        bJ.a(true);
        selectedUnitColorFilter = new MultiplyAddColorFilter(ArgbColor.a(255, 255, 255), ArgbColor.a(100, 100, 100));
        bJ.a(255, 255, 255, 255);
        bJ.a(selectedUnitColorFilter);
        cW = new Paint();
        cX = new GamePaint();
        cY = new GamePaint();
        cZ = new GamePaint();
        da = new GamePaint();
        db = new GamePaint();
        dc = new GamePaint();
        dd = new Paint();
        de = new Paint();
        df = new Paint();
        dg = new GamePaint();
        dh = new GamePaint();
        di = new GamePaint();
        dj = new GamePaint();
        dk = new Paint();
        cW.a(Paint.Style.STROKE);
        cW.a(2.0f);
        setPaintTransparent(cW);
        cX.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0, 255, 0);
        cX.a(Paint.Style.STROKE);
        cX.a(2.0f);
        setPaintTransparency(cX, true);
        cY.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0, 255, 0);
        cY.a(Paint.Style.STROKE);
        cY.a(2.0f);
        setPaintTransparent(cY);
        cZ.a(130, 0, 255, 0);
        cZ.a(Paint.Style.STROKE);
        cZ.a(2.0f);
        setPaintTransparent(cZ);
        dd.a(70, 0, 255, 0);
        dd.a(Paint.Style.STROKE);
        dd.a(1.0f);
        setPaintTransparent(dd);
        da.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 255, 0, 0);
        da.a(Paint.Style.STROKE);
        da.a(2.0f);
        setPaintTransparent(da);
        de.a(70, 255, 0, 0);
        de.a(Paint.Style.STROKE);
        de.a(1.0f);
        setPaintTransparent(de);
        dc.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 255, 255, 0);
        dc.a(Paint.Style.STROKE);
        dc.a(2.0f);
        setPaintTransparent(dc);
        df.a(70, 255, 255, 0);
        df.a(Paint.Style.STROKE);
        df.a(1.0f);
        setPaintTransparent(df);
        db.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 255, 255, 255);
        db.a(Paint.Style.STROKE);
        db.a(2.0f);
        setPaintTransparent(db);
        dg.a(90, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG);
        dg.a(Paint.Style.STROKE);
        dg.a(1.0f);
        setPaintTransparent(dg);
        dh.a(100, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG);
        dh.a(Paint.Style.STROKE);
        dh.a(2.0f);
        setPaintTransparent(dh);
        di.a(90, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_TERRESTRIAL_ANALOG, 0, 0);
        di.a(Paint.Style.STROKE);
        di.a(1.0f);
        setPaintTransparent(di);
        dj.a(Paint.Style.STROKE);
        dk.a(Paint.Style.STROKE);
        dr = new RectF();
        ds = new Paint();
        dt = new Paint();
        du = new RectF();
        dv = new Rect();
        dw = new Rect();
        dx = new ArrayList();
        dy = new ArrayList();
        dA = new RectF();
        dB = new RectF();
        dC = new Rect();
        dD = new PointF();
        dE = new PointF();
        dG = new PointF();
    }

    /* JADX INFO: renamed from: bF */
    public static TransactionalArrayList<BaseUnit> getGlobalUnitList() {
        a.commit();
        return a;
    }

    /* JADX INFO: renamed from: bG */
    public static void commitPendingUnitChanges() {
        a.commit();
    }

    /* JADX INFO: renamed from: bH */
    public static void loadAllUnits() {
        LandUnit.loadTextures();
        BaseBuilding.initBuildingIconTextures();
        HoverLandUnit.initIconTextures();
        WaterUnit.loadTextures();
        AirUnit.loadAirUnitTextures();
        if (GameEngine.getInstance().usesCoreUnitTypes()) {
            Iterator it = EnumSet.allOf(UnitTypeEnum.class).iterator();
            while (it.hasNext()) {
                ((UnitTypeEnum) it.next()).abstractMethodB();
            }
        } else {
            BuilderUnit.loadTextures();
            LaserDefense.initializeTextures();
            RepairBay.initializeTextures();
            Tree.initTextures();
        }
        UnitTypeEnum.loadUnitTypeSounds();
    }

    /* JADX INFO: renamed from: bI */
    public boolean isBuildingUnit() {
        return false;
    }

    /* JADX INFO: renamed from: bJ */
    public boolean canBuildUnits() {
        return false;
    }

    public static HashMap createUnitTypePrototypeCache() {
        HashMap map = new HashMap();
        if (GameEngine.getInstance().usesCoreUnitTypes()) {
            for (UnitTypeEnum unitTypeEnum : EnumSet.allOf(UnitTypeEnum.class)) {
                BaseUnit baseUnitCreateUnitInstanceWithBoolean = unitTypeEnum.createUnitInstanceWithBoolean(true);
                baseUnitCreateUnitInstanceWithBoolean.remove();
                baseUnitCreateUnitInstanceWithBoolean.setUnitTeam(PlayerTeam.TEAM_ALL);
                baseUnitCreateUnitInstanceWithBoolean.isUnitParalyzed = true;
                map.put(unitTypeEnum, baseUnitCreateUnitInstanceWithBoolean);
            }
        }
        for (CustomUnitConfig customUnitConfig : CustomUnitConfig.activeConfigs) {
            BaseUnit baseUnitCreateCustomUnit = customUnitConfig.createCustomUnit(true);
            baseUnitCreateCustomUnit.remove();
            baseUnitCreateCustomUnit.setUnitTeam(PlayerTeam.TEAM_ALL);
            baseUnitCreateCustomUnit.isUnitParalyzed = true;
            map.put(customUnitConfig, baseUnitCreateCustomUnit);
        }
        return map;
    }

    /* JADX INFO: renamed from: bL */
    public static void rebuildUnitTypePrototypeCaches() {
        bG = createUnitTypePrototypeCache();
        bH = createUnitTypePrototypeCache();
        bF = createUnitTypePrototypeCache();
    }

    /* JADX INFO: renamed from: a */
    public static BaseUnit findTurretPosition(UnitType unitType) {
        return (BaseUnit) bF.get(unitType);
    }

    /* JADX INFO: renamed from: b */
    public static BaseUnit findAttackDamageSource(UnitType unitType) {
        return getPrototypeForUnitType(unitType);
    }

    /* JADX INFO: renamed from: bM */
    public static int computeAllUnitsChecksum() {
        int iBw = 0;
        if (GameEngine.getInstance().usesCoreUnitTypes()) {
            for (UnitTypeEnum unitTypeEnum : EnumSet.allOf(UnitTypeEnum.class)) {
                iBw = (iBw * 31) + findTurretPosition(unitTypeEnum).computeUnitChecksum();
            }
        }
        return iBw;
    }

    /* JADX INFO: renamed from: d */
    public static BaseUnit getBuildingBlockoutUnit(UnitType unitType) {
        BaseUnit baseUnit = (BaseUnit) bH.get(unitType);
        if (baseUnit == null) {
            baseUnit = (BaseUnit) bH.get(CustomUnitConfig.instance);
        }
        return baseUnit;
    }

    @Override
    // com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeBoolean(this.isActive);
        gameOutputStream.writeUnitIdOrNullBaseUnit(this.targetUnit);
        gameOutputStream.writeUnitIdOrNullBaseUnit(this.attackTargetUnit);
        gameOutputStream.writeFloat(this.bS);
        gameOutputStream.writeBoolean(this.isAlive);
        gameOutputStream.writeBoolean(this.isDead);
        gameOutputStream.writeLong(this.unitCreationTime);
        gameOutputStream.writeTeamIdByte(this.team);
        gameOutputStream.writeFloat(this.worldX);
        gameOutputStream.writeFloat(this.worldY);
        gameOutputStream.writeFloat(this.velocityX);
        gameOutputStream.writeFloat(this.velocityY);
        gameOutputStream.writeFloat(this.rotation);
        gameOutputStream.writeFloat(this.rotationSpeed);
        gameOutputStream.writeFloat(this.radius);
        gameOutputStream.writeFloat(this.displayRadius);
        gameOutputStream.writeFloat(this.spawnExitLockTimer);
        gameOutputStream.writeFloat(this.buildProgress);
        gameOutputStream.writeBoolean(this.isUnitParalyzed);
        gameOutputStream.writeBoolean(this.isUnitDisabled);
        gameOutputStream.writeFloat(this.currentHealth);
        gameOutputStream.writeFloat(this.maxHealth);
        gameOutputStream.writeBoolean(this.isMoving);
        gameOutputStream.writeFloat(this.movementLevels[0].targetX);
        gameOutputStream.writeFloat(this.movementLevels[0].velocityY);
        gameOutputStream.writeUnitIdOrNullBaseUnit(this.transportContainer);
        gameOutputStream.writeByte(26);
        gameOutputStream.writeInt(this.killCount);
        gameOutputStream.writeFloat(this.totalDamageDealt);
        gameOutputStream.writeFloat(this.direction);
        gameOutputStream.writeFloat(this.targetRotation);
        int techLevel = getTechLevel();
        gameOutputStream.writeInt(techLevel);
        for (int i = 0; i < techLevel; i++) {
            UnitMovementData unitMovementData = this.movementLevels[i];
            gameOutputStream.writeFloat(unitMovementData.targetX);
            gameOutputStream.writeFloat(unitMovementData.velocityX);
            gameOutputStream.writeFloat(unitMovementData.velocityY);
            gameOutputStream.writeFloat(unitMovementData.rotation);
            gameOutputStream.writeFloat(unitMovementData.speed);
            gameOutputStream.writeFloat(unitMovementData.shadowOffsetX);
            gameOutputStream.writeFloat(unitMovementData.shadowOffsetY);
            BaseUnit baseUnit = unitMovementData.targetUnit;
            if (baseUnit != null && baseUnit.isDead) {
                baseUnit = null;
            }
            gameOutputStream.writeUnitIdOrNullBaseUnit(baseUnit);
            gameOutputStream.writeBoolean(this.isUnitTransporting);
        }
        gameOutputStream.writeInt(this.bs);
        gameOutputStream.writeFloat(this.shield);
        gameOutputStream.writeFloat(this.unitShieldMax);
        gameOutputStream.writeFloat(this.energy);
        gameOutputStream.writeFloat(this.unitEnergyMax);
        gameOutputStream.writeBoolean(this.isUnitInvulnerable);
        gameOutputStream.writeBoolean(this.isUnitUntargetable);
        gameOutputStream.writeBoolean(this.isUnitCapturable);
        gameOutputStream.writeBoolean(this.isAIUnit);
        gameOutputStream.writeFloat(this.currentEnergy);
        gameOutputStream.writeBoolean(this.isRotating);
        gameOutputStream.writeBoolean(this.unitEffects != null);
        if (this.unitEffects != null) {
            gameOutputStream.writeInt(this.unitEffects.length);
            for (int i2 = 0; i2 < this.unitEffects.length; i2++) {
                UnitEffectData unitEffectData = this.unitEffects[i2];
                gameOutputStream.writeBoolean(unitEffectData.isActive);
                gameOutputStream.writeInt(unitEffectData.unitLevel);
            }
        }
        gameOutputStream.writeFloat(this.unitArmor);
        gameOutputStream.writeUnitIdIfAlive(this.unitTarget1);
        gameOutputStream.writeInt(this.ammo);
        gameOutputStream.writeInt(this.unitFlags);
        gameOutputStream.writeInt(this.timeAliveStamp);
        gameOutputStream.writeInt(this.customTimerStamp);
        gameOutputStream.writeInt(this.lastConvertedStamp);
        gameOutputStream.writeInt(this.unitCounter);
        gameOutputStream.writeBoolean(this.isBuilder);
        gameOutputStream.writeBoolean(this.isTargetable);
        this.unitCustomEffects.write(gameOutputStream);
        this.unitCustomComponents.writeState(gameOutputStream);
        gameOutputStream.writeUnitIdIfAlive((BaseUnit) this.parentEntity);
        short sA = -1;
        if (this.parentEntity != null && this.attachmentData != null) {
            sA = this.attachmentData.getSlotIndex();
        }
        gameOutputStream.writeShort(sA);
        gameOutputStream.writeInt(this.attachmentStartTimeMillis);
        VariableScope.writeOutUnitOrPlaceholder(gameOutputStream, this.unitTarget2);
        VariableScope.writeOutUnitOrPlaceholder(gameOutputStream, this.unitTarget3);
        VariableScope.writeOut(gameOutputStream, this.unitVariables);
        UnitPrice.writeNullable(gameOutputStream, this.price);
        UnitPrice.writeNullable(gameOutputStream, this.additionalCost);
        gameOutputStream.writeFloat(this.paidBuildProgress);
        super.writeTo(gameOutputStream);
    }

    @Override // com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        AttachmentSlotDefinition attachmentSlotDefinitionA;
        this.isActive = gameInputStream.readBoolean();
        this.targetUnit = gameInputStream.readBaseUnit();
        this.attackTargetUnit = gameInputStream.readBaseUnit();
        this.bS = gameInputStream.readFloat();
        this.isAlive = gameInputStream.readBoolean();
        this.isDead = gameInputStream.readBoolean();
        this.unitCreationTime = gameInputStream.readLong();
        setUnitTeam(gameInputStream.readRequiredPlayerTeam());
        this.worldX = gameInputStream.readFloat();
        this.worldY = gameInputStream.readFloat();
        this.velocityX = gameInputStream.readFloat();
        this.velocityY = gameInputStream.readFloat();
        this.rotation = gameInputStream.readFloat();
        this.rotationSpeed = gameInputStream.readFloat();
        gameInputStream.readFloat();
        gameInputStream.readFloat();
        this.spawnExitLockTimer = gameInputStream.readFloat();
        this.buildProgress = gameInputStream.readFloat();
        this.isUnitParalyzed = gameInputStream.readBoolean();
        this.isUnitDisabled = gameInputStream.readBoolean();
        setHealth(gameInputStream.readFloat());
        this.maxHealth = gameInputStream.readFloat();
        this.isMoving = gameInputStream.readBoolean();
        this.movementLevels[0].targetX = gameInputStream.readFloat();
        this.movementLevels[0].velocityY = gameInputStream.readFloat();
        this.transportContainer = gameInputStream.readBaseUnit();
        byte b = gameInputStream.readByte();
        if (b >= 1) {
            this.killCount = gameInputStream.readInt();
            this.totalDamageDealt = gameInputStream.readFloat();
        }
        if (b >= 2) {
            this.direction = gameInputStream.readFloat();
            this.targetRotation = gameInputStream.readFloat();
            int i = gameInputStream.readInt();
            setUnitLevel(i);
            for (int i2 = 0; i2 < i; i2++) {
                UnitMovementData unitMovementData = this.movementLevels[i2];
                unitMovementData.targetX = gameInputStream.readFloat();
                unitMovementData.velocityX = gameInputStream.readFloat();
                unitMovementData.velocityY = gameInputStream.readFloat();
                unitMovementData.rotation = gameInputStream.readFloat();
                unitMovementData.speed = gameInputStream.readFloat();
                if (b >= 8) {
                    unitMovementData.shadowOffsetX = gameInputStream.readFloat();
                    unitMovementData.shadowOffsetY = gameInputStream.readFloat();
                    unitMovementData.targetUnit = gameInputStream.readBaseUnit();
                }
                if (b >= 12) {
                    this.isUnitTransporting = gameInputStream.readBoolean();
                }
            }
        }
        if (b >= 3) {
            this.bs = gameInputStream.readInt();
        }
        if (b >= 4) {
            this.shield = gameInputStream.readFloat();
            this.unitShieldMax = gameInputStream.readFloat();
            this.energy = gameInputStream.readFloat();
            this.unitEnergyMax = gameInputStream.readFloat();
        }
        if (b >= 5) {
            this.isUnitInvulnerable = gameInputStream.readBoolean();
            this.isUnitUntargetable = gameInputStream.readBoolean();
        }
        if (b >= 6) {
            this.isUnitCapturable = gameInputStream.readBoolean();
        }
        if (b >= 7) {
            this.isAIUnit = gameInputStream.readBoolean();
        }
        if (b >= 9) {
            this.currentEnergy = gameInputStream.readFloat();
        }
        if (b >= 10) {
            this.isRotating = gameInputStream.readBoolean();
        }
        if (b >= 11 && gameInputStream.readBoolean()) {
            this.unitEffects = new UnitEffectData[gameInputStream.readInt()];
            for (int i3 = 0; i3 < this.unitEffects.length; i3++) {
                this.unitEffects[i3] = new UnitEffectData();
                UnitEffectData unitEffectData = this.unitEffects[i3];
                unitEffectData.isActive = gameInputStream.readBoolean();
                unitEffectData.unitLevel = gameInputStream.readInt();
            }
        }
        if (b >= 13) {
            this.unitArmor = gameInputStream.readFloat();
        }
        if (b >= 14) {
            this.unitTarget1 = gameInputStream.readBaseUnit();
        }
        if (b >= 15) {
            this.ammo = gameInputStream.readInt();
            this.unitFlags = gameInputStream.readInt();
        }
        if (b >= 16) {
            this.timeAliveStamp = gameInputStream.readInt();
            this.customTimerStamp = gameInputStream.readInt();
            this.lastConvertedStamp = gameInputStream.readInt();
        }
        if (b >= 17) {
            this.unitCounter = gameInputStream.readInt();
        }
        if (b >= 18) {
            this.isBuilder = gameInputStream.readBoolean();
            this.isTargetable = gameInputStream.readBoolean();
        }
        if (b >= 19) {
            this.unitCustomEffects.read(gameInputStream);
            this.unitCustomComponents.readState(this, gameInputStream);
        }
        if (b >= 20) {
            OrderableUnit unitEntity = gameInputStream.readOrderableUnit();
            short shortValue = gameInputStream.readShortValue();
            if (shortValue != -1) {
                boolean z = false;
                if (unitEntity != null && (this instanceof OrderableUnit) && (attachmentSlotDefinitionA = unitEntity.getAttachmentSlotDefinition(shortValue)) != null && unitEntity.attachUnit((OrderableUnit) this, attachmentSlotDefinitionA)) {
                    z = true;
                }
                if (!z) {
                    markForDeath();
                }
            }
        }
        if (b >= 21) {
            this.attachmentStartTimeMillis = gameInputStream.readInt();
        }
        if (b >= 22) {
            if (b < 24) {
                throw new IOException("extension >=22 but <24");
            }
            this.unitTarget2 = VariableScope.readInUnitOrPlaceholder(gameInputStream);
            this.unitTarget3 = VariableScope.readInUnitOrPlaceholder(gameInputStream);
        }
        if (b >= 23) {
            this.unitVariables = VariableScope.readIn(gameInputStream);
        }
        if (b >= 25) {
            this.price = UnitPrice.readNullable(gameInputStream);
            this.additionalCost = UnitPrice.readNullable(gameInputStream);
        }
        if (b >= 26) {
            this.paidBuildProgress = gameInputStream.readFloat();
        }
        if (this.isDead) {
            GameEngine gameEngine = GameEngine.getInstance();
            bE.remove(this);
            gameEngine.unitSpatialIndex.updateUnitIndex(this);
        }
        super.readFromInputStream(gameInputStream);
    }

    @Override // com.corrodinggames.rts.gameFramework.SizedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void remove() {
        PlayerTeam.restoreHiddenUnitResources(this);
        if (this.isHighlighted) {
            bE.remove(this);
            a.queueRemove(this);
        }
        GameEngine.getInstance().gameUI.deselectUnit(this);
        super.remove();
    }

    /* JADX INFO: renamed from: bN */
    public float getPushMass() {
        return 3000.0f;
    }

    /* JADX INFO: renamed from: s */
    public int getSoftCollisionDivisor(BaseUnit baseUnit) {
        return 0;
    }

    /* JADX INFO: renamed from: bO */
    public boolean isBio() {
        return false;
    }

    /* JADX INFO: renamed from: bP */
    public boolean isBug() {
        return false;
    }

    /* JADX INFO: renamed from: bQ */
    public float getKnockbackResistance() {
        return -1.0f;
    }

    /* JADX INFO: renamed from: bR */
    final void updateCollisionGroup() {
        int i = 1;
        if (isAirUnit()) {
            i = 3;
        } else if (isSubmerged()) {
            i = 2;
        }
        if (this.transportContainer != null) {
            i = -1;
        }
        if (!this.isAlive) {
            i = -1;
        }
        this.collisionGroup = i;
    }

    /* JADX INFO: renamed from: o */
    public void setHealth(float f) {
        this.currentHealth = f;
    }

    /* JADX INFO: renamed from: bS */
    public void resetToBaseLevel() {
        setUnitLevel(1);
    }

    /* JADX INFO: renamed from: O */
    public void setUnitLevel(int i) {
        int length;
        int techLevel = getTechLevel();
        if (techLevel < i) {
            techLevel = i;
        }
        if (this.movementLevels == null) {
            length = 0;
            this.movementLevels = new UnitMovementData[techLevel];
        } else if (this.movementLevels.length < techLevel) {
            length = this.movementLevels.length;
            this.movementLevels = (UnitMovementData[]) Arrays.copyOf(this.movementLevels, techLevel);
        } else {
            return;
        }
        for (int i2 = length; i2 < this.movementLevels.length; i2++) {
            this.movementLevels[i2] = new UnitMovementData();
        }
    }

    /* JADX INFO: renamed from: a */
    public static void setPaintTransparent(Paint paint) {
        setPaintTransparency(paint, false);
    }

    /* JADX INFO: renamed from: a */
    public static void setPaintTransparency(Paint paint, boolean z) {
        if (!GameEngine.isPC() && z) {
            paint.a(0.0f);
        }
    }

    /* JADX INFO: renamed from: d */
    public float getRenderRotation(boolean z) {
        return this.rotationSpeed + 90.0f;
    }

    /* JADX INFO: renamed from: bT */
    public final boolean isAlive() {
        return this.transportContainer == null && this.buildProgress >= 1.0f;
    }

    /* JADX INFO: renamed from: x */
    public float getHealthFraction() {
        if (this.currentHealth < this.maxHealth) {
            return this.currentHealth / this.maxHealth;
        }
        return -1.0f;
    }

    /* JADX INFO: renamed from: bU */
    public boolean shouldShowHealthBarChanges() {
        return true;
    }

    /* JADX INFO: renamed from: bV */
    public float getProgressBarFraction() {
        if (this.buildProgress < 1.0f) {
            if (this.parentEntity == null || this.parentEntity.buildProgress >= 1.0f) {
                return this.buildProgress;
            }
            return -1.0f;
        }
        return -1.0f;
    }

    /* JADX INFO: renamed from: bW */
    public float getSecondaryBarProgress() {
        return -1.0f;
    }

    /* JADX INFO: renamed from: bX */
    public boolean isSecondaryBarRecharging() {
        return false;
    }

    /* JADX INFO: renamed from: bY */
    public int getTransportedUnitsWeight() {
        return -1;
    }

    /* JADX INFO: renamed from: bZ */
    public int getMaxTransportWeight() {
        return -1;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void drawStatusBars(float f, boolean z) {
        float f2;
        int iLongToIntArray;
        int iLongToIntArray2;
        int iLongToIntArray3;
        int iLongToIntArray4;
        if (this.isDead || this.transportContainer != null) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        float f3 = this.radius;
        if (z) {
            return;
        }
        boolean z2 = false;
        int transportedUnitsWeight = getTransportedUnitsWeight();
        if (getProgressBarFraction() >= 0.0f) {
            z2 = true;
        }
        if (getSecondaryBarProgress() >= 0.0f) {
            z2 = true;
        }
        if (this.isSelected || gameEngine.settingsEngine.showHp) {
            if (getHealthFraction() >= 0.0f) {
                z2 = true;
            }
            if (transportedUnitsWeight >= 0) {
                z2 = true;
            }
        }
        if (!z2) {
            return;
        }
        float f4 = this.posX - gameEngine.viewpointXSnapped;
        float f5 = (this.posY - gameEngine.viewpointYSnapped) - this.posZ;
        float f6 = f3 + 4.0f;
        int i = 4;
        float f7 = 2.0f * f3;
        if (this.isUnitStunned) {
            f2 = 1.0f;
        } else {
            f2 = gameEngine.zoom;
        }
        if (f2 < 1.0f) {
            gameEngine.renderGraphicsEngine.k();
            gameEngine.restoreZoomTransform();
            f4 *= gameEngine.zoom;
            f5 *= gameEngine.zoom;
            f6 *= gameEngine.zoom;
        }
        float f8 = 3.0f;
        if (this.isSelected || gameEngine.settingsEngine.showHp) {
            if (getHealthFraction() >= 0.0f) {
                boolean z3 = false;
                boolean z4 = false;
                AttachmentSlotDefinition attachmentSlotDefinitionDn = getAttachmentData();
                if (attachmentSlotDefinitionDn != null) {
                    z3 = attachmentSlotDefinitionDn.showMiniHp;
                    z4 = attachmentSlotDefinitionDn.hideHp;
                }
                if (!z4) {
                    if (gameEngine.playerTeam.isEnemyTeam(this.team)) {
                        iLongToIntArray = Utility.packArgb(200, 183, 44, 44);
                        iLongToIntArray2 = Utility.packArgb(120, 255, 60, 60);
                    } else {
                        iLongToIntArray = Utility.packArgb(200, 0, 150, 0);
                        iLongToIntArray2 = Utility.packArgb(120, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE, 0);
                    }
                    Paint paintA = GameViewUtils.getCachedPaint(iLongToIntArray, Paint.Style.FILL);
                    Paint paintA2 = GameViewUtils.getCachedPaint(iLongToIntArray2, Paint.Style.STROKE);
                    int i2 = 4;
                    if (z3) {
                        i2 = 1;
                    }
                    dr.a(f4 - f3, f5 + f6, (f4 - f3) + (f7 * getHealthFraction()), f5 + f6 + i2);
                    gameEngine.renderGraphicsEngine.a(dr, paintA);
                    dr.a(f4 - f3, f5 + f6, (f4 - f3) + f7, f5 + f6 + i2);
                    gameEngine.renderGraphicsEngine.a(dr, paintA2);
                    if (this.accumulatedHpChange != 0.0f && shouldShowHealthBarChanges() && gameEngine.settingsEngine.showHpChanges) {
                        float fX = getHealthFraction();
                        float f9 = fX + ((-this.accumulatedHpChange) / this.maxHealth);
                        if (f9 < 0.0f) {
                            f9 = 0.0f;
                        }
                        if (f9 >= 1.0f) {
                            f9 = 1.0f;
                        }
                        Paint paintA3 = GameViewUtils.getCachedPaint(Utility.packArgb(100, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_RADIO_SERVICE, 208, 26), Paint.Style.FILL);
                        dr.a((f4 - f3) + (f7 * fX), f5 + f6, (f4 - f3) + (f7 * f9), f5 + f6 + i2);
                        gameEngine.renderGraphicsEngine.a(dr, paintA3);
                    }
                }
            }
            if (transportedUnitsWeight >= 0) {
                int maxTransportWeight = getMaxTransportWeight();
                float f10 = f7;
                if (maxTransportWeight > 10) {
                    f10 += 20.0f;
                }
                float f11 = f4 - (f10 / 2.0f);
                float f12 = (int) ((f10 / maxTransportWeight) + 0.5f);
                float f13 = f12 - 2.0f;
                for (int i3 = 1; i3 <= maxTransportWeight; i3++) {
                    float f14 = f11 + ((i3 - 1) * f12);
                    dr.a(f14, f5 + f6 + 3.0f, f14 + f13, f5 + f6 + 3.0f + 3.0f);
                    if (transportedUnitsWeight >= i3) {
                        gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getPaintArgb(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_SATELLITE_SERVICE, 0, 0, 255, Paint.Style.FILL));
                    }
                    gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getPaintArgb(110, 0, 0, 210, Paint.Style.STROKE));
                }
                f8 = 3.0f + 5.0f;
            }
        }
        if (getSecondaryBarProgress() >= 0.0f) {
            int i4 = 2 + 1;
            boolean zIsUnitAtPositionX = isSecondaryBarRecharging();
            dr.a(f4 - f3, f5 + f6 + i4 + f8, (f4 - f3) + (f7 * getSecondaryBarProgress()), f5 + f6 + i4 + 2 + f8);
            if (zIsUnitAtPositionX) {
                iLongToIntArray3 = Utility.packArgb(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_PROG_YELLOW, 103, 117, 119);
            } else {
                iLongToIntArray3 = Utility.packArgb(200, 23, 179, 207);
            }
            gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getCachedPaint(iLongToIntArray3, Paint.Style.FILL));
            dr.a(f4 - f3, f5 + f6 + i4 + f8, (f4 - f3) + f7, f5 + f6 + i4 + 2 + f8);
            if (zIsUnitAtPositionX) {
                iLongToIntArray4 = Utility.packArgb(105, 123, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_AVR_INPUT, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_BUTTON_6);
            } else {
                iLongToIntArray4 = Utility.packArgb(120, 45, 211, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_NETWORK);
            }
            gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getCachedPaint(iLongToIntArray4, Paint.Style.STROKE));
            f8 += 2;
            i = 4;
        }
        if (getProgressBarFraction() >= 0.0f) {
            int i5 = i + 1;
            dr.a(f4 - f3, f5 + f6 + i5 + f8, (f4 - f3) + (f7 * getProgressBarFraction()), f5 + f6 + i5 + i + f8);
            gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getPaintArgb(200, 0, 0, 150, Paint.Style.FILL));
            dr.a(f4 - f3, f5 + f6 + i5 + f8, (f4 - f3) + f7, f5 + f6 + i5 + i + f8);
            gameEngine.renderGraphicsEngine.a(dr, GameViewUtils.getPaintArgb(120, 0, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_DATA_SERVICE, Paint.Style.STROKE));
            float f15 = f8 + i;
        }
        if (f2 < 1.0f) {
            gameEngine.renderGraphicsEngine.l();
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: d */
    public void drawOverlay(float f) {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: p */
    public void drawSelectionOverlays(float f) {
        if (!this.isDead && this.transportContainer == null && this.isSelected) {
            GameEngine gameEngine = GameEngine.getInstance();
            if (this.team == gameEngine.playerTeam || gameEngine.gameUI.canControlUnit(this)) {
                if (gameEngine.settingsEngine.showUnitWaypoints && gameEngine.selectedWaypointDrawCount <= 40) {
                    gameEngine.selectedWaypointDrawCount++;
                    drawWaypointLines();
                }
                drawRallyPoint();
            }
            if (GameViewUtils.isSingleSelected(this)) {
                drawRangeGuide();
            }
        }
    }

    /* JADX INFO: renamed from: ca */
    public void drawRallyPoint() {
    }

    /* JADX INFO: renamed from: O */
    public void drawWaypointLines() {
        GameEngine gameEngine = GameEngine.getInstance();
        UnitCommand unitCommand = null;
        UnitCommand unitCommand2 = null;
        if (this instanceof OrderableUnit) {
            OrderableUnit orderableUnit = (OrderableUnit) this;
            int waypointCount = orderableUnit.getWaypointCount();
            float f = this.posX;
            float f2 = this.posY;
            for (int i = 0; i < waypointCount; i++) {
                UnitCommand waypointAt = orderableUnit.getWaypointAt(i);
                if (waypointAt != null) {
                    if (GameEngine.isPC()) {
                        ds.a(2.0f);
                    } else {
                        ds.a(0.0f);
                    }
                    if (waypointAt.getCommandType() == UnitCommandType.attack) {
                        ds.b(ArgbColor.a(160, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0, 0));
                    } else if (waypointAt.getCommandType() == UnitCommandType.attackMove) {
                        ds.b(ArgbColor.a(160, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0));
                    } else if (waypointAt.getCommandType() == UnitCommandType.build || waypointAt.getCommandType() == UnitCommandType.repair) {
                        ds.b(ArgbColor.a(160, 0, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT));
                    } else if (waypointAt.getCommandType() == UnitCommandType.loadInto || waypointAt.getCommandType() == UnitCommandType.loadUp) {
                        ds.b(ArgbColor.a(160, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT));
                    } else if (waypointAt.getCommandType() == UnitCommandType.reclaim) {
                        ds.b(ArgbColor.a(160, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0, 42));
                    } else if (waypointAt.getCommandType() == UnitCommandType.guard || waypointAt.getCommandType() == UnitCommandType.guardAt) {
                        ds.b(ArgbColor.a(160, 97, 20, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_LAST_CHANNEL));
                    } else if (waypointAt.getCommandType() == UnitCommandType.patrol) {
                        ds.b(ArgbColor.a(160, 0, 210, 210));
                        if (unitCommand == null) {
                            unitCommand = waypointAt;
                        } else {
                            unitCommand2 = waypointAt;
                        }
                    } else {
                        ds.b(ArgbColor.a(160, 0, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT, 0));
                    }
                    float targetX = waypointAt.getTargetX();
                    float targetY = waypointAt.getTargetY();
                    BaseUnit targetUnit = waypointAt.getTargetUnit();
                    if (targetUnit != null && waypointAt.isUnitTargetCommand() && !targetUnit.isBuildingUnit() && !targetUnit.isVisibleToTeam(gameEngine.playerTeam)) {
                        float angleBetweenPoints = Utility.getAngleBetweenPoints(f, f2, targetX, targetY);
                        targetX = f + (Utility.fastCos(angleBetweenPoints) * 400.0f);
                        targetY = f2 + (Utility.fastSin(angleBetweenPoints) * 400.0f);
                    }
                    gameEngine.renderGraphicsEngine.a(f - gameEngine.viewpointXSnapped, f2 - gameEngine.viewpointYSnapped, targetX - gameEngine.viewpointXSnapped, targetY - gameEngine.viewpointYSnapped, ds);
                    if (0 != 0) {
                        float fDistance = Utility.distance(f, f2, targetX, targetY);
                        float angleBetweenPoints2 = Utility.getAngleBetweenPoints(f, f2, targetX, targetY);
                        float f3 = gameEngine.gameUI.tooltipDelay * fDistance;
                        float fFastCos = f + (Utility.fastCos(angleBetweenPoints2) * f3);
                        float fFastSin = f2 + (Utility.fastSin(angleBetweenPoints2) * f3);
                        dr.a(fFastCos - 1.0f, fFastSin - 1.0f, fFastCos + 1.0f, fFastSin + 1.0f);
                        dr.a(-gameEngine.viewpointXSnapped, -gameEngine.viewpointYSnapped);
                        gameEngine.renderGraphicsEngine.a(dr, ds);
                    }
                    f = targetX;
                    f2 = targetY;
                }
            }
        }
        if (unitCommand != null && unitCommand2 != null && unitCommand != unitCommand2) {
            ds.b(ArgbColor.a(50, 0, 210, 210));
            UnitCommand unitCommand3 = unitCommand;
            gameEngine.renderGraphicsEngine.a(unitCommand2.getTargetX() - gameEngine.viewpointXSnapped, unitCommand2.getTargetY() - gameEngine.viewpointYSnapped, unitCommand3.getTargetX() - gameEngine.viewpointXSnapped, unitCommand3.getTargetY() - gameEngine.viewpointYSnapped, ds);
        }
    }

    /* JADX INFO: renamed from: cb */
    public void drawRangeGuide() {
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: e */
    public void drawSelectionIndicator(float f) {
        Paint paint;
        boolean z = false;
        if (this.selectionFlashTimer != 0.0f) {
            this.selectionFlashTimer = Utility.moveTowardsZero(this.selectionFlashTimer, f);
            if (this.selectionFlashTimer % 15.0f < 7.0f) {
                z = true;
            }
        }
        if (this.isSelected || z) {
            GameEngine gameEngine = GameEngine.getInstance();
            if (shouldShowSelectionIndicator()) {
                float f2 = this.posX - gameEngine.viewpointXSnapped;
                float f3 = (this.posY - gameEngine.viewpointYSnapped) - this.posZ;
                PlayerTeam playerTeam = gameEngine.playerTeam;
                if (playerTeam == this.team) {
                    if (this.displayRadius < 8.0f) {
                        paint = cX;
                    } else {
                        paint = cY;
                    }
                } else if (playerTeam.isEnemyTeam(this.team)) {
                    paint = da;
                } else if (this.team != null && gameEngine.replayEngine.isReplaying()) {
                    cW.b(PlayerTeam.getTeamColorArgbByIndex(this.team.teamColorId));
                    paint = cW;
                } else {
                    paint = dc;
                }
                if (z) {
                    paint = db;
                }
                if (isBuildingUnit()) {
                    if (paint == cY) {
                        paint = cZ;
                    }
                    Rect unitAIUpdateTime = getDisplayFootprint();
                    if (unitAIUpdateTime != null) {
                        dr.a(unitAIUpdateTime);
                        dr.b *= gameEngine.tileMap.tileWorldSizeY;
                        dr.d *= gameEngine.tileMap.tileWorldSizeY;
                        dr.a *= gameEngine.tileMap.tileWorldSizeX;
                        dr.c *= gameEngine.tileMap.tileWorldSizeX;
                        float selectionRadius = getSelectionRadius();
                        dr.a(-(getTileOffsetX() - gameEngine.tileMap.halfTileWorldSizeX), -(getTileOffsetY() - gameEngine.tileMap.halfTileWorldSizeY));
                        Utility.grow(dr, selectionRadius);
                        dr.a(f2, f3);
                        gameEngine.renderGraphicsEngine.a(dr.a - 11.0f, dr.b, dr.c + 11.0f, dr.b, paint);
                        gameEngine.renderGraphicsEngine.a(dr.a - 11.0f, dr.d, dr.c + 11.0f, dr.d, paint);
                        gameEngine.renderGraphicsEngine.a(dr.a, dr.b - 11.0f, dr.a, dr.d + 11.0f, paint);
                        gameEngine.renderGraphicsEngine.a(dr.c, dr.b - 11.0f, dr.c, dr.d + 11.0f, paint);
                        return;
                    }
                    return;
                }
                float unitSelectionFadeEffect = this.displayRadius + gameEngine.gameUI.getUnitSelectionFadeEffect(this);
                if (gameEngine.isCircleVisibleInCamera(f2, f3, unitSelectionFadeEffect)) {
                    gameEngine.renderGraphicsEngine.a(f2, f3, unitSelectionFadeEffect, paint);
                }
            }
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: c */
    public boolean drawUnit(float f) {
        return true;
    }

    /* JADX INFO: renamed from: cc */
    public Rect getFootprint() {
        return dw;
    }

    /* JADX INFO: renamed from: cd */
    public Rect getConstructionFootprint() {
        return dw;
    }

    /* JADX INFO: renamed from: ce */
    public Rect getDisplayFootprint() {
        return getFootprint();
    }

    /* JADX INFO: renamed from: v */
    public Texture getUnitIconTexture() {
        return null;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: f */
    public boolean drawUnitIcon(float f) {
        Paint paint;
        Texture textureV = getUnitIconTexture();
        if (textureV == null) {
            return false;
        }
        if (this.isDead) {
            return true;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.renderGraphicsEngine.l();
        float f2 = (int) (this.posX - gameEngine.viewpointXSnapped);
        float f3 = (int) (this.posY - gameEngine.viewpointYSnapped);
        float f4 = f2 * gameEngine.zoom;
        float f5 = f3 * gameEngine.zoom;
        if (this.isSelected) {
            paint = bJ;
        } else {
            paint = bI;
        }
        gameEngine.renderGraphicsEngine.a(textureV, f4, f5, paint);
        gameEngine.renderGraphicsEngine.k();
        gameEngine.applyZoomTransform();
        return true;
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public boolean shouldDraw(GameEngine gameEngine) {
        if (!gameEngine.bufferedVisibleWorldRectF.b(this.posX, this.posY) || this.transportContainer != null) {
            return false;
        }
        if ((this.attachmentData != null && (this.attachmentData.hidden || this.attachmentData.C)) || !isVisibleToTeam(gameEngine.playerTeam)) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: c_ */
    public boolean shouldShowOnMinimap() {
        return true;
    }

    /* JADX INFO: renamed from: cf */
    public final boolean isVisibleToLocalPlayer() {
        return isVisibleToTeam(GameEngine.getInstance().playerTeam);
    }

    /* JADX INFO: renamed from: d */
    public boolean isVisibleToTeam(PlayerTeam playerTeam) {
        TileMap tileMap = GameEngine.getInstance().tileMap;
        if ((this.team != playerTeam || this.parentEntity != null) && tileMap.fogEnabled && playerTeam.fogOfWarData != null) {
            tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
            int i = tileMap.cursorTileX;
            int i2 = tileMap.cursorTileY;
            if (tileMap.isInBounds(i, i2) && playerTeam.fogOfWarData[i][i2] >= 5) {
                return false;
            }
            return true;
        }
        return true;
    }

    /* JADX INFO: renamed from: cg */
    public boolean isVisibleToEnemies() {
        return true;
    }

    /* JADX INFO: renamed from: f_ */
    public void updateAliveState() {
        if (this.isDead) {
            this.isAlive = false;
        } else {
            this.isAlive = true;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        Effect effectCreateEffectInternal;
        if (this.isDead) {
            return;
        }
        if (this.unitArmor > 0.0f) {
            if (this.unitArmor > this.maxHealth * 2.0f) {
                this.unitArmor = this.maxHealth * 2.0f;
            }
            this.unitArmor = Utility.moveTowardsZero(this.unitArmor, f);
        }
        if (this.currentHealth < this.maxHealth * 0.33f && this.posZ > -1.0f) {
            GameEngine gameEngine = GameEngine.getInstance();
            this.damageEffectTimer += f;
            this.damageEffectDurationTimer += f;
            this.damageEffectTimer2 += f;
            if (this.damageEffectTimer > 10.0f && this.damageEffectDurationTimer < 300.0f && !isLowHpFireDisabled()) {
                this.damageEffectTimer = 0.0f;
                if (this.shouldDraw && gameEngine.shouldDrawMediumDetailEffects && (effectCreateEffectInternal = gameEngine.effectManager.createEffectInternal(this.posX, this.posY, this.posZ, EffectType.custom, false, EffectQuality.verylow)) != null) {
                    EffectEmitter.setupAlternateFireEffect(effectCreateEffectInternal, true);
                    effectCreateEffectInternal.posX = this.posX;
                    effectCreateEffectInternal.posY = this.posY;
                    effectCreateEffectInternal.posZ = this.posZ;
                    effectCreateEffectInternal.velocityX += Utility.randomFloatInRange(-0.1f, 0.1f) + this.velocityX;
                    effectCreateEffectInternal.velocityY += Utility.randomFloatInRange(-0.1f, 0.1f) + this.velocityY;
                    effectCreateEffectInternal.posX += Utility.randomFloatInRange(-4.0f, 4.0f);
                    effectCreateEffectInternal.posY += Utility.randomFloatInRange(-4.0f, 4.0f);
                }
            }
            if (this.damageEffectTimer2 > 30.0f && this.damageEffectDurationTimer < 600.0f && !isLowHpSmokeDisabled()) {
                this.damageEffectTimer2 = 0.0f;
                gameEngine.effectManager.setOnlyOnScreen();
                Effect effectCreateEffectInternal2 = gameEngine.effectManager.createEffectInternal(this.posX, this.posY, this.posZ, EffectType.custom, false, EffectQuality.verylow);
                if (effectCreateEffectInternal2 != null) {
                    EffectEmitter.setupFireEffect(effectCreateEffectInternal2, true);
                    effectCreateEffectInternal2.posX = this.posX;
                    effectCreateEffectInternal2.posY = this.posY;
                    effectCreateEffectInternal2.posZ = this.posZ;
                    effectCreateEffectInternal2.velocityX += Utility.randomFloatInRange(-0.1f, 0.1f);
                    effectCreateEffectInternal2.velocityY += Utility.randomFloatInRange(-0.1f, 0.1f);
                    effectCreateEffectInternal2.posX += Utility.randomFloatInRange(-4.0f, 4.0f);
                    effectCreateEffectInternal2.posY += Utility.randomFloatInRange(-4.0f, 4.0f);
                }
            }
        } else if (this.damageEffectDurationTimer != 0.0f) {
            this.damageEffectDurationTimer = 0.0f;
        }
        if (this.accumulatedHpChange != 0.0f) {
            this.accumulatedHpChange = Utility.moveTowardsZero(this.accumulatedHpChange, this.maxHealth * this.hpChangeDecayRate * 0.005f * f);
            this.hpChangeDecayRate += f + (0.2f * this.hpChangeDecayRate * f);
            if (this.accumulatedHpChange == 0.0f) {
                this.hpChangeDecayRate = 0.0f;
            }
        }
        if (this.currentHealth <= 0.0f) {
            checkDeathOnZeroHp();
        }
    }

    /* JADX INFO: renamed from: b */
    public float calculateTurnSpeed(BaseUnit baseUnit, float f, Projectile projectile) {
        if (isDestroyed) return f;
        float f2 = f;
        float f3 = 1.0f;
        float f4 = 1.0f;
        float f5 = 1.0f;
        if (projectile != null) {
            f3 = projectile.targetDamageMultiplier;
            f4 = projectile.splashDamageMultiplier;
            f5 = projectile.globalDamageMultiplier;
        }
        if (this.shield < this.unitEnergyMax) {
            float f6 = f2 * f3;
            if (this.unitEnergyMax - this.shield > f6) {
                this.shield += f6;
                f2 -= f6 * f4;
            } else {
                this.shield = this.unitEnergyMax;
                f2 -= f6 * f4;
            }
        }
        if (f2 > 0.0f && this.currentHealth < this.maxHealth) {
            float f7 = f2 * f5;
            float f8 = this.maxHealth - this.currentHealth;
            if (f8 > f7) {
                setHealth(this.currentHealth + f7);
                return 0.0f;
            }
            setHealth(this.maxHealth);
            float f9 = f2 - f8;
            return 0.0f;
        }
        return 0.0f;
    }

    /* JADX INFO: renamed from: J */
    public boolean isDamageImmune() {
        return false;
    }

    /* JADX INFO: renamed from: a */
    public float applyDamage(BaseUnit baseUnit, float f, Projectile projectile) {
        if (isDestroyed) return f;
        GameEngine gameEngine = GameEngine.getInstance();
        if (this.buildProgress < 1.0f) {
            f *= 1.75f;
        }
        float f2 = 1.0f;
        float f3 = 1.0f;
        float f4 = 1.0f;
        if (projectile != null) {
            f2 = projectile.targetDamageMultiplier;
            f3 = projectile.splashDamageMultiplier;
            f4 = projectile.globalDamageMultiplier;
        }
        float f5 = f;
        float f6 = 0.0f;
        if (this.energy == 0.0f && this.shield > 0.0f) {
            float f7 = f5 * f2;
            if (this.shield < f7) {
                f5 -= this.shield * f3;
                f6 = 0.0f + this.shield;
                this.unitShieldMax += this.shield;
                this.shield = 0.0f;
            } else {
                this.shield -= f7;
                this.unitShieldMax += f7;
                f6 = 0.0f + f7;
                f5 -= f5 * f3;
            }
        }
        if (f5 > 0.0f) {
            float f8 = f5 * f4;
            if (this.currentHealth < f8) {
                f5 -= this.currentHealth;
                float f9 = f6 + this.currentHealth;
                setHealth(0.0f);
                this.accumulatedHpChange += this.currentHealth;
            } else {
                setHealth(this.currentHealth - f8);
                float f10 = f6 + f8;
                f5 -= f8;
                this.accumulatedHpChange -= f8;
            }
        }
        this.bs = gameEngine.gameTimeMillis;
        if (baseUnit != null) {
            this.unitTarget1 = baseUnit;
        } else {
            this.unitTarget1 = null;
        }
        checkDeathOnZeroHp();
        return f5;
    }

    /* JADX INFO: renamed from: q */
    public BaseUnit getRecentTarget(float f) {
        if (GameEngine.getInstance().gameTimeMillis - (f * 1000.0f) < this.bs) {
            return this.unitTarget1;
        }
        return null;
    }

    /* JADX INFO: renamed from: ch */
    public void checkDeathOnZeroHp() {
        if (!this.isDead && this.currentHealth <= 0.0f) {
            destroyUnit();
        }
    }

    /* JADX INFO: renamed from: n */
    public void initializeAfterPlacement() {
    }

    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        GameEngine.getInstance().effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
        return false;
    }

    /* JADX INFO: renamed from: bt */
    public void cleanupAfterRemoval() {
    }

    /* JADX INFO: renamed from: bu */
    public void markDestroyed() {
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.gameUI.deselectUnit(this);
        PlayerTeam.restoreHiddenUnitResources(this);
        if (bE.remove(this)) {
        }
        this.isDead = true;
        this.unitCreationTime = gameEngine.gameTimeMillis;
        if (this.currentHealth > 0.0f) {
            this.currentHealth = 0.0f;
        }
        if (this.movementLevels != null) {
            int techLevel = getTechLevel();
            for (int i = 0; i < techLevel; i++) {
                this.movementLevels[i].targetUnit = null;
            }
        }
        gameEngine.unitSpatialIndex.updateUnitIndex(this);
    }

    /* JADX INFO: renamed from: ci */
    public void removeFromGame() {
        markDestroyed();
        remove();
        cleanupAfterRemoval();
    }

    /* JADX INFO: renamed from: cj */
    public void markForDeath() {
        this.currentHealth = -1.0f;
    }

    /* JADX INFO: renamed from: bv */
    public void destroyUnit() {
        markDestroyed();
        if (!handleDeath()) {
            remove();
        }
        cleanupAfterRemoval();
    }

    /* JADX INFO: renamed from: a */
    public boolean isWithinRect(RectF rectF) {
        if (this.posX + this.radius > rectF.a && this.posX - this.radius < rectF.c && this.posY + this.radius > rectF.b && this.posY - this.radius < rectF.d) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: c */
    public final boolean isWithinRange(float f, float f2, float f3) {
        float fDistanceSq = Utility.distanceSq(this.posX, this.posY, f, f2);
        float f4 = this.radius + f3;
        if (fDistanceSq < f4 * f4) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: t */
    public boolean isCollidingWith(BaseUnit baseUnit) {
        float fDistanceSq = Utility.distanceSq(this.posX, this.posY, baseUnit.posX, baseUnit.posY);
        float f = this.radius + baseUnit.radius;
        if (fDistanceSq < f * f) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: P */
    public final void setUnitSelected(int i) throws MapLoadException {
        PlayerTeam playerTeamK = PlayerTeam.getTeamByIndex(i);
        if (playerTeamK == null) {
            throw new MapLoadException("Could not find team with id: " + i);
        }
        changeTeam(playerTeamK);
    }

    /* JADX INFO: renamed from: e */
    public void changeTeam(PlayerTeam playerTeam) {
        if (this.team == playerTeam) {
            return;
        }
        if (playerTeam == null) {
            throw new RuntimeException("Could not set team to null");
        }
        if (this.team != null) {
            PlayerTeam.restoreHiddenUnit(this);
            this.team.onUnitRemoved(this);
        }
        setUnitTeam(playerTeam);
        PlayerTeam.activateUnitForTeam(this);
        if (playerTeam != PlayerTeam.TEAM_ALL) {
            updateFogVisibility(false);
        }
    }

    /* JADX INFO: renamed from: b */
    public void setUnitTeam(PlayerTeam playerTeam) {
        if (playerTeam == null) {
            throw new RuntimeException("Could not set team to null");
        }
        this.team = playerTeam;
    }

    /* JADX INFO: renamed from: Q */
    public final void setTeam(int i) throws MapLoadException {
        this.team = PlayerTeam.getTeamByIndex(i);
        if (this.team == null) {
            throw new MapLoadException("Could not find team with id: " + i);
        }
        setUnitTeam(this.team);
    }

    /* JADX INFO: renamed from: N */
    public ArrayList<AbstractUnitAction> getAvailableActions() {
        return dx;
    }

    /* JADX INFO: renamed from: V */
    public int getUpgradeLevel() {
        return 1;
    }

    /* JADX INFO: renamed from: a */
    public void performUnitAction(AbstractUnitAction abstractUnitAction, boolean z) {
    }

    /* JADX INFO: renamed from: a */
    public void performUnitActionAt(AbstractUnitAction abstractUnitAction, boolean z, PointF pointF, BaseUnit baseUnit) {
        performUnitAction(abstractUnitAction, z);
    }

    /* JADX INFO: renamed from: b */
    public void stopMoving(AbstractUnitAction abstractUnitAction, boolean z) {
    }

    /* JADX INFO: renamed from: a */
    public void cancelPendingUnitAction(AbstractUnitAction abstractUnitAction) {
    }

    /* JADX INFO: renamed from: a */
    public AbstractUnitAction validateActionId(ActionId actionId) {
        ArrayList availableActions = getAvailableActions();
        int size = availableActions.size();
        for (int i = 0; i < size; i++) {
            AbstractUnitAction abstractUnitAction = (AbstractUnitAction) availableActions.get(i);
            if (abstractUnitAction.matchesActionId(actionId)) {
                return abstractUnitAction;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: ck */
    public boolean isUpgradeable() {
        if (isBuildingUnit()) {
            return AbstractUnitAction.isActionIdSpecified(getUpgradeActionId());
        }
        return false;
    }

    /* JADX INFO: renamed from: cl */
    public boolean hasAiHighPriorityAction() {
        return false;
    }

    /* JADX INFO: renamed from: cm */
    public ActionId getUpgradeActionId() {
        return AbstractUnitAction.NONE_ACTION_ID;
    }

    /* JADX INFO: renamed from: cn */
    public float getAiUpgradePriority() {
        return -1.0f;
    }

    /* JADX INFO: renamed from: co */
    public boolean getUnitAIPathfindTarget() {
        return false;
    }

    /* JADX INFO: renamed from: a */
    public void clearAndAddAction(ArrayList arrayList) {
        arrayList.clear();
    }

    /* JADX INFO: renamed from: cp */
    public ActionId getUnloadActionId() {
        return AbstractUnitAction.NONE_ACTION_ID;
    }

    /* JADX INFO: renamed from: e */
    public AbstractUnitAction getUnitAction(UnitType unitType) {
        return null;
    }

    /* JADX INFO: renamed from: cq */
    public final int getAvailableActionCount() {
        int i = 0;
        for (AbstractUnitAction abstractUnitAction : getAvailableActions()) {
            if (abstractUnitAction.isEnabled(this) || abstractUnitAction.isWaitingForTarget()) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: renamed from: c */
    public boolean isUnitArmorEffective(BaseUnit baseUnit, boolean z) {
        if (isDestroyed || baseUnit.isDestroyed) return false;
        BaseUnit baseUnit2 = baseUnit.transportContainer;
        OrderableUnit orderableUnit = baseUnit.parentEntity;
        baseUnit.transportContainer = null;
        baseUnit.parentEntity = null;
        boolean zD = canLoadUnit(baseUnit, z);
        baseUnit.transportContainer = baseUnit2;
        baseUnit.parentEntity = orderableUnit;
        return zD;
    }

    /* JADX INFO: renamed from: d */
    public boolean canLoadUnit(BaseUnit baseUnit, boolean z) {
        return false;
    }

    /* JADX INFO: renamed from: e */
    public boolean loadUnit(BaseUnit baseUnit, boolean z) {
        return false;
    }

    /* JADX INFO: renamed from: cr */
    public boolean canTransportUnits() {
        return false;
    }

    /* JADX INFO: renamed from: cs */
    public float getTransportInteractionRange() {
        return 21.0f;
    }

    /* JADX INFO: renamed from: ct */
    public boolean isAirborne() {
        return isAirUnit();
    }

    /* JADX INFO: renamed from: cu */
    public boolean isNotPassivelyTargetedByOtherUnits() {
        return false;
    }

    /* JADX INFO: renamed from: cv */
    public boolean isWaterUnit() {
        return false;
    }

    /* JADX INFO: renamed from: P */
    public boolean isUntransportable() {
        return false;
    }

    /* JADX INFO: renamed from: cw */
    public int getTransportSlotsNeeded() {
        return 1;
    }

    /* JADX INFO: renamed from: y */
    public int getBaseBuildRange() {
        return 85;
    }

    /* JADX INFO: renamed from: f */
    public float getBuildRange(UnitType unitType) {
        return unitType.getExtraBuildRange(this) + getBaseBuildRange();
    }

    /* JADX INFO: renamed from: u */
    public int getRepairRange(BaseUnit baseUnit) {
        return getBaseBuildRange() + baseUnit.getUnitType().getExtraBuildRange(this);
    }

    /* JADX INFO: renamed from: v */
    public int getReclaimRange(BaseUnit baseUnit) {
        return getBaseBuildRange() + baseUnit.getUnitType().getExtraBuildRange(this);
    }

    /* JADX INFO: renamed from: w */
    public boolean isReclaimRangeMelee(BaseUnit baseUnit) {
        return false;
    }

    /* JADX INFO: renamed from: x */
    public boolean isRepairRangeMelee(BaseUnit baseUnit) {
        return false;
    }

    /* JADX INFO: renamed from: b */
    public float getDistanceToTarget(BaseUnit baseUnit) {
        return 1.0f;
    }

    /* JADX INFO: renamed from: c */
    public float getNanoRepairSpeed(BaseUnit baseUnit) {
        return 0.2f;
    }

    /* JADX INFO: renamed from: y */
    public boolean hasPositiveResourceRate(BaseUnit baseUnit) {
        boolean z = false;
        if (baseUnit.getResourceRate() > 0.0f) {
            z = true;
        }
        return z;
    }

    /* JADX INFO: renamed from: z */
    public float calculateUnitSpeed(BaseUnit baseUnit) {
        float fC = getNanoRepairSpeed(baseUnit) * 5.1f;
        if (baseUnit.getResourceRate() > 0.0f) {
            fC = baseUnit.getResourceRate();
        }
        return fC;
    }

    /* JADX INFO: renamed from: cx */
    public float getNanoFactorySpeed() {
        return 1.0f;
    }

    public float getCreditIncomeRate() {
        return 0.0f;
    }

    /* JADX INFO: renamed from: cz */
    public StoredResources getResourceGenerationRates() {
        float fCy = getCreditIncomeRate();
        if (fCy == 0.0f) {
            return StoredResources.EMPTY;
        }
        StoredResources storedResources = new StoredResources();
        storedResources.addAmount(Resource.CREDITS, fCy);
        return storedResources;
    }

    /* JADX INFO: renamed from: cA */
    public StoredResources getGlobalCustomResourceGenerationRates() {
        return StoredResources.EMPTY;
    }

    /* JADX INFO: renamed from: cB */
    public String getUnitDebugName() {
        return getUnitType().getUnitTypeDescriptionShort() + "(id:" + this.objectId + ")";
    }

    /* JADX INFO: renamed from: f */
    public static String getUnitDisplayName(BaseUnit baseUnit, boolean z) {
        if (baseUnit != null) {
            return baseUnit.getUnitType().getUnitName();
        }
        return "No unit";
    }

    /* JADX INFO: renamed from: A */
    public static String serialize(BaseUnit baseUnit) {
        if (baseUnit != null) {
            return baseUnit.getUnitShortName();
        }
        return "<null unit>";
    }

    /* JADX INFO: renamed from: c */
    public String getUnitShortName() {
        String str = getUnitType().getUnitTypeDescriptionShort() + "(pos:" + ((int) this.posX) + "," + ((int) this.posY) + " id:" + this.objectId + VariableScope.nullOrMissingString;
        if (this.team != null) {
            str = str + " t:" + this.team.teamId;
        }
        if (this.isDead) {
            str = str + " [dead]";
        }
        if (super.isDestroyed) {
            str = str + " [deleted]";
        }
        return str + ")";
    }

    /* JADX INFO: renamed from: cC */
    public String getUnitDebugDetails() {
        String str = (getUnitType().getUnitTypeDescriptionShort() + "(pos:" + ((int) this.posX) + "," + ((int) this.posY) + " id:" + this.objectId + VariableScope.nullOrMissingString) + ", hp:" + this.currentHealth + ", dead:" + this.isDead + ", deleted:" + super.isDestroyed + " tags:" + getTags();
        if (this.team != null) {
            str = str + " t:" + this.team.teamId;
        }
        return str + ")";
    }

    /* JADX INFO: renamed from: cD */
    public float getRenderScale() {
        return 1.0f;
    }

    /* JADX INFO: renamed from: cE */
    public RectF getVisibilityBounds() {
        GameEngine gameEngine = GameEngine.getInstance();
        float maxHealth = getRenderScale();
        dA.a((this.posX - (this.eu * maxHealth)) - gameEngine.viewpointXSnapped, (this.posY - (this.ev * maxHealth)) - gameEngine.viewpointYSnapped, (this.posX + (this.eu * maxHealth)) - gameEngine.viewpointXSnapped, (this.posY + (this.ev * maxHealth)) - gameEngine.viewpointYSnapped);
        return dA;
    }

    /* JADX INFO: renamed from: cF */
    public RectF getUnitBounds() {
        GameEngine gameEngine = GameEngine.getInstance();
        RectF rectF = dA;
        float f = gameEngine.viewpointXSnapped;
        float f2 = gameEngine.viewpointYSnapped;
        float f3 = this.eu;
        float f4 = this.ev;
        rectF.a = (this.posX - f3) - f;
        rectF.c = (this.posX + f3) - f;
        rectF.b = (this.posY - f4) - f2;
        rectF.d = (this.posY + f4) - f2;
        return rectF;
    }

    /* JADX INFO: renamed from: cG */
    public boolean hasShadowFrames() {
        return false;
    }

    /* JADX INFO: renamed from: a_ */
    public Rect getTextureRect(boolean z) {
        dC.a = 0;
        dC.b = 0;
        dC.c = 0 + this.es;
        dC.d = 0 + this.et;
        return dC;
    }

    /* JADX INFO: renamed from: a */
    public Rect getTextureRect(boolean z, int i) {
        int i2 = 0 + (i * this.es);
        dC.a(i2, 0, i2 + this.es, 0 + this.et);
        return dC;
    }

    /* JADX INFO: renamed from: a */
    public Rect getTextureRect(boolean z, int i, int i2) {
        int i3 = this.es;
        int i4 = this.et;
        int i5 = i * i3;
        int i6 = i2 * i4;
        dC.a = i5;
        dC.b = i6;
        dC.c = i5 + i3;
        dC.d = i6 + i4;
        return dC;
    }

    /* JADX INFO: renamed from: a */
    public boolean onCollision(BaseUnit baseUnit, float f) {
        return false;
    }

    /* JADX INFO: renamed from: a_ */
    public void setTypeFromString(String str) {
    }

    /* JADX INFO: renamed from: cH */
    public final boolean isTouchingWater() {
        if (!isOverWater() || this.posZ > 2.0f) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: cI */
    public boolean isOverCliff() {
        return GameViewUtils.isOverCliff(this.posX, this.posY);
    }

    /* JADX INFO: renamed from: cJ */
    public boolean isOverWater() {
        return GameViewUtils.isOverWater(this.posX, this.posY);
    }

    /* JADX INFO: renamed from: cK */
    public boolean isOverLiquid() {
        return GameViewUtils.isOverLiquid(this.posX, this.posY);
    }

    /* JADX INFO: renamed from: bw */
    public int computeUnitChecksum() {
        return (((0 * 31) + ((int) getPushMass())) * 31) + ((int) this.maxHealth);
    }

    /* JADX INFO: renamed from: cL */
    public int getCreditsPrice() {
        return getUnitType().getPriceCreditsForLevel(getUpgradeLevel());
    }

    /* JADX INFO: renamed from: cM */
    public UnitPrice getBuildPrice() {
        return getUnitType().getPriceForLevel(getUpgradeLevel());
    }

    /* JADX INFO: renamed from: cN */
    public UnitPrice getReclaimPrice() {
        return null;
    }

    /* JADX INFO: renamed from: a */
    public PointF calculatePredictedAttackPoint(float f, float f2, float f3, float f4, float f5) {
        float fDistance = 0.0f;
        if (f3 > 0.1d && this.isMoving) {
            float f6 = 1.0f / f3;
            for (int i = 0; i < 3; i++) {
                PointF pointFCalculateMaxAttackRange = calculateMaxAttackRange(fDistance);
                fDistance = Utility.distance(f, f2, pointFCalculateMaxAttackRange.x, pointFCalculateMaxAttackRange.y) * f6;
            }
        }
        if (fDistance > f4) {
            fDistance = f4;
        }
        PointF pointFCalculateMaxAttackRange2 = calculateMaxAttackRange(fDistance);
        float fDistanceSq = Utility.distanceSq(f, f2, pointFCalculateMaxAttackRange2.x, pointFCalculateMaxAttackRange2.y);
        if (f5 >= 0.0f && f5 * f5 < fDistanceSq) {
            float angleBetweenPoints = Utility.getAngleBetweenPoints(f, f2, pointFCalculateMaxAttackRange2.x, pointFCalculateMaxAttackRange2.y);
            pointFCalculateMaxAttackRange2.x = f + (Utility.fastCos(angleBetweenPoints) * f5);
            pointFCalculateMaxAttackRange2.y = f2 + (Utility.fastSin(angleBetweenPoints) * f5);
        }
        dD.a(pointFCalculateMaxAttackRange2);
        return dD;
    }

    /* JADX INFO: renamed from: m */
    PointF calculateMaxAttackRange(float f) {
        dE.a(this.posX + (this.velocityX * f), this.posY + (this.velocityY * f));
        return dE;
    }

    /* JADX INFO: renamed from: o */
    public boolean shouldStayNeutral() {
        return false;
    }

    /* JADX INFO: renamed from: p */
    public boolean shouldCreateNeutral() {
        return false;
    }

    /* JADX INFO: renamed from: cO */
    public boolean canBeCapturedByAI() {
        return false;
    }

    /* JADX INFO: renamed from: f */
    public void assignTeam(PlayerTeam playerTeam) {
        if (shouldCreateNeutral()) {
            setUnitTeam(PlayerTeam.TEAM_ALL);
        } else {
            setUnitTeam(playerTeam);
        }
    }

    /* JADX INFO: renamed from: B */
    public void setCommandTargetUnit(BaseUnit baseUnit) {
        if (baseUnit instanceof EditorOrBuilder) {
            baseUnit = null;
        }
        this.unitTarget2 = baseUnit;
    }

    /* JADX INFO: renamed from: cP */
    public void onUnitSpawned() {
    }

    /* JADX INFO: renamed from: g */
    public float getResourceRate() {
        return 0.0f;
    }

    /* JADX INFO: renamed from: cQ */
    public int getMaxConcurrentReclaimers() {
        return Integer.MAX_VALUE;
    }

    /* JADX INFO: renamed from: cR */
    public AnimationSet getSimilarResourcesTag() {
        return null;
    }

    /* JADX INFO: renamed from: g */
    public boolean canReclaimUnit(BaseUnit baseUnit, boolean z) {
        return false;
    }

    /* JADX INFO: renamed from: h */
    public boolean canReclaimResource(BaseUnit baseUnit, boolean z) {
        return canReclaimUnit(baseUnit, z);
    }

    /* JADX INFO: renamed from: cS */
    public int getReclaimSearchRange() {
        return 500;
    }

    /* JADX INFO: renamed from: c */
    public boolean hasReachedMaxReclaimers(OrderableUnit orderableUnit) {
        int unitTypeName = getMaxConcurrentReclaimers();
        if (unitTypeName < Integer.MAX_VALUE && countReclaimers(orderableUnit) >= unitTypeName) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: d */
    public int countReclaimers(OrderableUnit orderableUnit) {
        UnitCommand currentWaypoint;
        int i = 0;
        PlayerTeam playerTeam = orderableUnit.team;
        BaseUnit[] baseUnitArrA = bE.getElements();
        int size = bE.size();
        for (int i2 = 0; i2 < size; i2++) {
            BaseUnit baseUnit = baseUnitArrA[i2];
            if (baseUnit.team == playerTeam && (baseUnit instanceof OrderableUnit) && (currentWaypoint = ((OrderableUnit) baseUnit).getCurrentWaypoint()) != null && currentWaypoint.getCommandType() == UnitCommandType.reclaim && currentWaypoint.targetUnit == this && baseUnit != orderableUnit) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: renamed from: e */
    public int countRepairers(OrderableUnit orderableUnit) {
        UnitCommand currentWaypoint;
        int i = 0;
        PlayerTeam playerTeam = orderableUnit.team;
        BaseUnit[] baseUnitArrA = bE.getElements();
        int size = bE.size();
        for (int i2 = 0; i2 < size; i2++) {
            BaseUnit baseUnit = baseUnitArrA[i2];
            if (baseUnit.team == playerTeam && (baseUnit instanceof OrderableUnit) && (currentWaypoint = ((OrderableUnit) baseUnit).getCurrentWaypoint()) != null && currentWaypoint.getCommandType() == UnitCommandType.repair && currentWaypoint.targetUnit == this && baseUnit != orderableUnit) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: renamed from: bl */
    public int getTechLevel() {
        return 1;
    }

    /* JADX INFO: renamed from: u */
    public boolean isExcludedFromUnitLogic() {
        return false;
    }

    /* JADX INFO: renamed from: cT */
    public boolean isExcludedFromDefeatCheck() {
        return isExcludedFromUnitLogic() || this.buildProgress < 1.0f || this.team == PlayerTeam.TEAM_UNKNOWN;
    }

    /* JADX INFO: renamed from: cU */
    public boolean isIncludedInUnitValue() {
        return !isExcludedFromUnitLogic();
    }

    /* JADX INFO: renamed from: t */
    public boolean isUnselectable() {
        return false;
    }

    /* JADX INFO: renamed from: cV */
    public boolean isUnselectableAsTarget() {
        return isUnselectable();
    }

    /* JADX INFO: renamed from: cW */
    public boolean canNotBeGivenOrdersByPlayer() {
        return false;
    }

    /* JADX INFO: renamed from: d */
    public boolean canBeAttackedBy(BaseUnit baseUnit) {
        return true;
    }

    /* JADX INFO: renamed from: g */
    public void updateVisibilityForTeam(PlayerTeam playerTeam) {
        if (this.unitEffects == null || this.unitEffects.length != PlayerTeam.TEAM_NEUTRAL) {
            this.unitEffects = new UnitEffectData[PlayerTeam.TEAM_NEUTRAL];
            for (int i = 0; i < this.unitEffects.length; i++) {
                this.unitEffects[i] = new UnitEffectData();
            }
        }
        UnitEffectData unitEffectData = this.unitEffects[playerTeam.teamId];
        if (this.isDead) {
            if (unitEffectData.isActive && isVisibleToTeam(playerTeam)) {
                unitEffectData.isActive = false;
                return;
            }
            return;
        }
        if (isVisibleToTeam(playerTeam)) {
            unitEffectData.isActive = true;
            unitEffectData.unitLevel = getUpgradeLevel();
        }
    }

    /* JADX INFO: renamed from: cX */
    public void updateFogOfWarPreview() {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine.playerTeam != null && this.team != gameEngine.playerTeam && gameEngine.playerTeam.teamId >= 0 && gameEngine.playerTeam.teamId < PlayerTeam.TEAM_NEUTRAL) {
            UnitEffectData unitEffectData = this.unitEffects[gameEngine.playerTeam.teamId];
            if (unitEffectData.buildPreview != null && unitEffectData.buildPreview.isDead) {
                unitEffectData.buildPreview = null;
            }
            if (unitEffectData.buildPreview == null && unitEffectData.isActive && !isVisibleToTeam(gameEngine.playerTeam)) {
                BuildPreview buildPreview = new BuildPreview();
                unitEffectData.buildPreview = buildPreview;
                buildPreview.unitType = getUnitType();
                buildPreview.worldX = this.posX;
                buildPreview.worldY = this.posY;
                buildPreview.isBuilding = false;
                buildPreview.team = this.team;
                buildPreview.previewUnitLevel = unitEffectData.unitLevel;
                buildPreview.placingTeam = gameEngine.playerTeam;
                buildPreview.isVisibleOnMinimap = shouldShowOnMinimap();
                buildPreview.attachedUnit = this;
            }
        }
    }

    /* JADX INFO: renamed from: cY */
    public PointF getRenderOffset() {
        dG.a(0.0f, 0.0f);
        return dG;
    }

    /* JADX INFO: renamed from: cZ */
    public float getTileOffsetX() {
        return GameEngine.getInstance().tileMap.halfTileWorldSizeX;
    }

    /* JADX INFO: renamed from: da */
    public float getTileOffsetY() {
        return GameEngine.getInstance().tileMap.halfTileWorldSizeY;
    }

    /* JADX INFO: renamed from: db */
    public float getSelectionRadius() {
        final GameEngine instance = GameEngine.getInstance();
        return instance.tileMap.halfTileWorldSizeX + 2 + instance.gameUI.getUnitSelectionFadeEffect(this);
    }

    /* JADX INFO: renamed from: a */
    public Point getTileCoordinates(TileMap tileMap, Point point) {
        point.worldX = (int) (((this.posX - getTileOffsetX()) + 1.0f) * tileMap.tileScaleX);
        point.worldY = (int) (((this.posY - getTileOffsetY()) + 1.0f) * tileMap.tileScaleY);
        return point;
    }

    /* JADX INFO: renamed from: a */
    public RectF getConstructionFootprintRect(TileMap tileMap, RectF rectF) {
        tileMap.setCursorTileIndexFromTileIndex((int) (((this.posX - getTileOffsetX()) + 1.0f) * tileMap.tileScaleX), (int) (((this.posY - getTileOffsetY()) + 1.0f) * tileMap.tileScaleY));
        float f = tileMap.cursorTileX;
        float f2 = tileMap.cursorTileY;
        Rect rectCd = getConstructionFootprint();
        rectF.a(f + (rectCd.a * tileMap.tileWorldSizeX), f2 + (rectCd.b * tileMap.tileWorldSizeY), f + ((rectCd.c + 1) * tileMap.tileWorldSizeX), f2 + ((rectCd.d + 1) * tileMap.tileWorldSizeY));
        return rectF;
    }

    /* JADX INFO: renamed from: dc */
    public void startFalling() {
    }

    /* JADX INFO: renamed from: dd */
    public boolean isExperimental() {
        return false;
    }

    /* JADX INFO: renamed from: q */
    public boolean isUnrepairable() {
        return false;
    }

    /* JADX INFO: renamed from: de */
    public AnimationSet getTags() {
        return null;
    }

    /* JADX INFO: renamed from: df */
    public StoredResources getCustomResources() {
        return this.unitCustomEffects;
    }

    /* JADX INFO: renamed from: a */
    public double getCustomResourceAmount(Resource resource) {
        return this.unitCustomEffects.getAmount(resource);
    }

    /* JADX INFO: renamed from: dg */
    public AnimationTrackingManager getTrackingManager() {
        return this.unitCustomComponents;
    }

    /* JADX INFO: renamed from: dh */
    public AnimationSet getTrackingTags() {
        return null;
    }

    /* JADX INFO: renamed from: bd */
    public float getMaxEnergy() {
        return 0.0f;
    }

    /* JADX INFO: renamed from: di */
    public void applyBorrowedResources() {
    }

    /* JADX INFO: renamed from: dj */
    public void restoreBorrowedResources() {
    }

    /* JADX INFO: renamed from: dk */
    public boolean isImageSmoothingWhenZoomedIn() {
        return false;
    }

    /* JADX INFO: renamed from: dl */
    public boolean isLowHpFireDisabled() {
        return isBio();
    }

    /* JADX INFO: renamed from: dm */
    public boolean isLowHpSmokeDisabled() {
        return isBio();
    }

    /* JADX INFO: renamed from: dn */
    public final AttachmentSlotDefinition getAttachmentData() {
        return this.attachmentData;
    }

    public String toString() {
        return "unit(id=" + this.objectId + ",type=" + getUnitType().getUnitTypeDescriptionShort() + ")";
    }

    /* JADX INFO: renamed from: r */
    public void setBuildProgress(float f) {
        if (f >= 1.0f) {
            if (!(this.buildProgress >= 1.0f)) {
                PlayerTeam.restoreHiddenUnit(this);
                this.buildProgress = 1.0f;
                PlayerTeam.activateUnitForTeam(this);
                return;
            }
            return;
        }
        if (this.buildProgress >= 1.0f) {
            PlayerTeam.restoreHiddenUnit(this);
            this.buildProgress = f;
            PlayerTeam.activateUnitForTeam(this);
            return;
        }
        this.buildProgress = f;
    }

    /* JADX INFO: renamed from: a */
    public final void triggerUnitEvent(UnitEventType unitEventType) {
        triggerUnitEvent(unitEventType, (BaseUnit) null, (AnimationSet) null, (VariableScope) null);
    }

    /* JADX INFO: renamed from: a */
    public final void triggerUnitEvent(UnitEventType unitEventType, BaseUnit baseUnit) {
        triggerUnitEvent(unitEventType, baseUnit, (AnimationSet) null, (VariableScope) null);
    }

    /* JADX INFO: renamed from: a */
    public void triggerUnitEvent(UnitEventType unitEventType, BaseUnit baseUnit, AnimationSet animationSet, VariableScope variableScope) {
    }

    /* JADX INFO: renamed from: h */
    public void setRotation(float f) {
        this.rotationSpeed = f;
    }

    /* JADX INFO: renamed from: a */
    public int getQueuedActionCount(AnimationTag animationTag) {
        return 0;
    }

    /* JADX INFO: renamed from: e */
    public FastArrayList getAttachedUnitActions(boolean z) {
        return null;
    }

    /* JADX INFO: renamed from: a */
    public boolean drawOnMinimap(int i, int i2) {
        return false;
    }

    /* JADX INFO: renamed from: c */
    public void updateFogVisibility(boolean z) {
    }

    /* JADX INFO: renamed from: do, reason: not valid java name */
    public float mo145do() {
        return this.radius;
    }

    /* JADX INFO: renamed from: dp */
    public boolean shouldShowSelectionIndicator() {
        return true;
    }

    /* JADX INFO: renamed from: bC */
    public void updateUnitMovement() {
    }

    /* JADX INFO: renamed from: dq */
    public final UnitPrice getUnitCustomData() {
        return this.unitCustomData;
    }

    /* JADX INFO: renamed from: dr */
    public final BaseUnit getParentOrTransportUnit() {
        BaseUnit baseUnit = this.parentEntity;
        if (baseUnit == null && this.transportContainer != null) {
            baseUnit = this.transportContainer;
        }
        return baseUnit;
    }

    /* JADX INFO: renamed from: f */
    public void teleportTo(float f, float f2) {
        this.posX = f;
        this.posY = f2;
        updateFogVisibility(true);
    }
}
