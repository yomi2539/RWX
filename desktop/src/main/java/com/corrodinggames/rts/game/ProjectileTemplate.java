package com.corrodinggames.rts.game;

import android.graphics.Color;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.CustomProjectileTemplate;
import com.corrodinggames.rts.game.units.custom.CustomUnitSpawnList;
import com.corrodinggames.rts.game.units.custom.UnitSpawnList;
import com.corrodinggames.rts.game.units.custom.UnitSpawner;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.g */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/g.class */
public class ProjectileTemplate {
    /* JADX INFO: renamed from: a */
    public static final ProjectileTemplate defaultTemplate = new ProjectileTemplate();
    /* JADX INFO: renamed from: b */
    public int directDamage;
    /* JADX INFO: renamed from: c */
    public int areaDamage;
        /* JADX INFO: renamed from: d */
    public boolean killParentOnHit;
        /* JADX INFO: renamed from: e */
    public boolean hasSplashDamage;
        /* JADX INFO: renamed from: f */
    public boolean noExplosion;
        /* JADX INFO: renamed from: g */
    public boolean fullSplashDamage;
        /* JADX INFO: renamed from: h */
    public boolean splashRadiusBonus;
    /* JADX INFO: renamed from: u */
    public float delayedStartTimer;
    /* JADX INFO: renamed from: v */
    public float life;
    /* JADX INFO: renamed from: y */
    public short drawType;
    /* JADX INFO: renamed from: A */
    public boolean invisible;
    /* JADX INFO: renamed from: B */
    public Texture image;
    /* JADX INFO: renamed from: C */
    public Texture shadowImage;
    /* JADX INFO: renamed from: D */
    public float initialUnguidedSpeedHeight;
    /* JADX INFO: renamed from: E */
    public float initialUnguidedSpeedX;
    /* JADX INFO: renamed from: F */
    public float initialUnguidedSpeedY;
    /* JADX INFO: renamed from: G */
    public float gravity;
    /* JADX INFO: renamed from: H */
    public float trueGravity;
    /* JADX INFO: renamed from: Q */
    public float sweepSpeed;
    /* JADX INFO: renamed from: R */
    public float sweepOffset;
    /* JADX INFO: renamed from: S */
    public float sweepOffsetFromTargetRadius;
    /* JADX INFO: renamed from: T */
    public boolean moveWithParent;
    /* JADX INFO: renamed from: Y */
    public Texture beamImage;
    /* JADX INFO: renamed from: Z */
    public Texture beamImageStart;
    /* JADX INFO: renamed from: aa */
    public boolean beamImageStartRotated;
    /* JADX INFO: renamed from: ab */
    public Texture beamImageEnd;
    /* JADX INFO: renamed from: ac */
    public boolean beamImageEndRotated;
    /* JADX INFO: renamed from: ad */
    public float beamImageOffsetRate;
    /* JADX INFO: renamed from: ah */
    public CustomUnitSpawnList trailEffect;
    /* JADX INFO: renamed from: ai */
    public CustomUnitSpawnList effectOnCreate;
    /* JADX INFO: renamed from: aj */
    public UnitSpawnList spawnProjectilesOnExplode;
    /* JADX INFO: renamed from: ak */
    public UnitSpawnList spawnProjectilesOnEndOfLife;
    /* JADX INFO: renamed from: al */
    public UnitSpawnList spawnProjectilesOnCreate;
    /* JADX INFO: renamed from: am */
    public float wobbleAmplitude;
    /* JADX INFO: renamed from: aq */
    public boolean lightCastOnGround;
    /* JADX INFO: renamed from: az */
    public boolean retargetingInFlight;
    /* JADX INFO: renamed from: aD */
    public AnimationSet retargetingInFlightSearchOnlyTags;
    /* JADX INFO: renamed from: aI */
    public boolean flameWeapon;
    /* JADX INFO: renamed from: aK */
    public float targetGroundSpread;
    /* JADX INFO: renamed from: aL */
    public float targetGroundHeightOffset;
    /* JADX INFO: renamed from: aM */
    public float speedSpread;
    /* JADX INFO: renamed from: aN */
    public boolean ignoreParentShootDamageMultiplier;
    /* JADX INFO: renamed from: aO */
    public boolean explodeOnEndOfLife;
    /* JADX INFO: renamed from: aP */
    public float pushForce;
    /* JADX INFO: renamed from: aQ */
    public float pushVelocity;
    /* JADX INFO: renamed from: aV */
    public float armourIgnoreAmount;
    /* JADX INFO: renamed from: aX */
    public CustomUnitSpawnList explodeEffect;
    /* JADX INFO: renamed from: aY */
    public CustomUnitSpawnList explodeEffectOnShield;
    /* JADX INFO: renamed from: aZ */
    public UnitSpawner spawnUnit;
    /* JADX INFO: renamed from: ba */
    public int unloadUpToXUnitsFromSource;
    /* JADX INFO: renamed from: bb */
    public boolean teleportSource;
    /* JADX INFO: renamed from: bc */
    public boolean convertHitToSourceTeam;
    /* JADX INFO: renamed from: bd */
    public AnimationSet tags;
    /* JADX INFO: renamed from: i */
    public int areaRadius = 35;
    /* JADX INFO: renamed from: j */
    public float areaIgnoreUnitsCloserThan = -1.0f;
    /* JADX INFO: renamed from: k */
    public boolean friendlyFire = false;
    /* JADX INFO: renamed from: l */
    public boolean friendlyFireOnlyIgnoreEnemy = false;
    /* JADX INFO: renamed from: m */
    public boolean areaHitAirAndLandAtSameTime = false;
    /* JADX INFO: renamed from: n */
    public boolean areaHitUnderwaterAlways = false;
    /* JADX INFO: renamed from: o */
    public float deflectionPower = 1.0f;
    /* JADX INFO: renamed from: p */
    public boolean nukeWeapon = false;
    /* JADX INFO: renamed from: q */
    public boolean shouldRevealFog = false;
    /* JADX INFO: renamed from: r */
    public boolean alwaysVisibleInFog = false;
    /* JADX INFO: renamed from: s */
    public boolean targetGround = false;
    /* JADX INFO: renamed from: t */
    public boolean targetGroundIncludeTargetHeight = false;
    /* JADX INFO: renamed from: w */
    public float speed = 5.0f;
    /* JADX INFO: renamed from: x */
    public short frame = -1;
    /* JADX INFO: renamed from: z */
    public short shadowFrame = -1;
    /* JADX INFO: renamed from: I */
    public boolean instant = false;
    /* JADX INFO: renamed from: J */
    public boolean disableLeadTargeting = false;
    /* JADX INFO: renamed from: K */
    public float leadTargetingSpeedCalculation = -1.0f;
    /* JADX INFO: renamed from: L */
    public boolean instantReuseLast = false;
    /* JADX INFO: renamed from: M */
    public boolean instantReuseLastAlsoChangeTurretAim = false;
    /* JADX INFO: renamed from: N */
    public boolean instantReuseLastKeepAreaDamageList = false;
    /* JADX INFO: renamed from: O */
    public float turnSpeed = -1.0f;
    /* JADX INFO: renamed from: P */
    public float turnSpeedWhenNear = -1.0f;
    /* JADX INFO: renamed from: U */
    public boolean drawUnderUnits = false;
    /* JADX INFO: renamed from: V */
    public boolean lightingEffect = false;
    /* JADX INFO: renamed from: W */
    public boolean laserEffect = false;
    /* JADX INFO: renamed from: X */
    public boolean hasBeamImage = false;
    /* JADX INFO: renamed from: ae */
    public boolean ballistic = false;
    /* JADX INFO: renamed from: af */
    public boolean hasTrail = false;
    /* JADX INFO: renamed from: ag */
    public float trailEffectRate = 3.0f;
    /* JADX INFO: renamed from: an */
    public float wobbleFrequency = 5.0f;
    /* JADX INFO: renamed from: ao */
    public int lightColor = -1;
    /* JADX INFO: renamed from: ap */
    public float lightSize = 0.5f;
    /* JADX INFO: renamed from: ar */
    public boolean largeHitEffect = false;
    /* JADX INFO: renamed from: as */
    public float ballisticDelayMoveHeight = -1.0f;
    /* JADX INFO: renamed from: at */
    public float ballisticHeight = -1.0f;
    /* JADX INFO: renamed from: au */
    public float targetSpeed = -1.0f;
    /* JADX INFO: renamed from: av */
    public float targetSpeedAcceleration = 0.1f;
    /* JADX INFO: renamed from: aw */
    public boolean autoTargetingOnDeadTarget = false;
    /* JADX INFO: renamed from: ax */
    public float autoTargetingOnDeadTargetRange = 120.0f;
    /* JADX INFO: renamed from: ay */
    public float autoTargetingOnDeadTargetLead = 15.0f;
    /* JADX INFO: renamed from: aA */
    public float retargetingInFlightSearchDelay = 5.0f;
    /* JADX INFO: renamed from: aB */
    public float retargetingInFlightSearchRange = 120.0f;
    /* JADX INFO: renamed from: aC */
    public float retargetingInFlightSearchLead = 15.0f;
    /* JADX INFO: renamed from: aE */
    public int color = Color.a(255, 255, 255, 255);
    /* JADX INFO: renamed from: aF */
    public float drawSize = 1.0f;
    /* JADX INFO: renamed from: aG */
    public float teamColorRatio = 0.0f;
    /* JADX INFO: renamed from: aH */
    public float teamColorRatioSourceRatio = 1.0f;
    /* JADX INFO: renamed from: aJ */
    public boolean hitSound = true;
    /* JADX INFO: renamed from: aR */
    public float buildingDamageMultiplier = 1.0f;
    /* JADX INFO: renamed from: aS */
    public float shieldDamageMultiplier = 1.0f;
    /* JADX INFO: renamed from: aT */
    public float shieldDeflectionMultiplier = 1.0f;
    /* JADX INFO: renamed from: aU */
    public float hullDamageMultiplier = 1.0f;
    /* JADX INFO: renamed from: aW */
    public float areaExpandTime = -1.0f;
    /* JADX INFO: renamed from: be */
    public FastArrayList directHitFilters = null;
    /* JADX INFO: renamed from: bf */
    public FastArrayList areaHitFilters = null;
    /* JADX INFO: renamed from: bg */
    public FastArrayList spawnListFilters = null;

    /* JADX INFO: renamed from: a */
    public CustomUnitSpawnList getSpawnListForUnit(BaseUnit baseUnit) {
        FastArrayList<UnitFilter> fastArrayList = this.spawnListFilters;
        if (fastArrayList != null && fastArrayList.size > 0) {
            for (UnitFilter unitFilter : fastArrayList) {
                if (unitFilter.acceptsUnit(baseUnit) && unitFilter.spawnList != null) {
                    return unitFilter.spawnList;
                }
            }
            return null;
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public float applyUnitFilters(BaseUnit baseUnit, float f, boolean z) {
        FastArrayList<UnitFilter> fastArrayList;
        float f2;
        if (!z) {
            fastArrayList = this.directHitFilters;
        } else {
            fastArrayList = this.areaHitFilters;
        }
        if (fastArrayList != null && fastArrayList.size > 0) {
            for (UnitFilter unitFilter : fastArrayList) {
                if (unitFilter.acceptsUnit(baseUnit)) {
                    if (!z) {
                        if (unitFilter.e != null) {
                            unitFilter.e.addResources(baseUnit);
                        }
                        f2 = unitFilter.c;
                    } else {
                        if (unitFilter.f != null) {
                            unitFilter.f.addResources(baseUnit);
                        }
                        f2 = unitFilter.d;
                    }
                    f *= f2;
                }
            }
        }
        return f;
    }

    /* JADX INFO: renamed from: a */
    public static void save(ProjectileTemplate projectileTemplate, GameOutputStream gameOutputStream) throws IOException {
        if (projectileTemplate == defaultTemplate) {
            gameOutputStream.writeByte(0);
        } else if (projectileTemplate instanceof CustomProjectileTemplate) {
            gameOutputStream.writeByte(1);
            CustomProjectileTemplate.save((CustomProjectileTemplate) projectileTemplate, gameOutputStream);
        } else {
            GameEngine.logWarningAndStack("writeOutLink: Unhandled projectile type");
            gameOutputStream.writeByte(0);
        }
    }

    /* JADX INFO: renamed from: a */
    public static ProjectileTemplate load(GameInputStream gameInputStream) throws IOException {
        byte b = gameInputStream.readByte();
        if (b == 0) {
            return defaultTemplate;
        }
        if (b == 1) {
            ProjectileTemplate projectileTemplateB = CustomProjectileTemplate.loadFromStream(gameInputStream);
            if (projectileTemplateB == null) {
                return defaultTemplate;
            }
            return projectileTemplateB;
        }
        throw new IOException("Unknown projectile type:" + ((int) b));
    }
}
