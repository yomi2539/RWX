package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.ColorMode;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.*;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.game.units.actions.SelectUnitTypeAction;
import com.corrodinggames.rts.game.units.custom.condition.ResourceDefinition;
import com.corrodinggames.rts.game.units.custom.condition.StoredResources;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.hooks.AttachmentSlotDefinition;
import com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook;
import com.corrodinggames.rts.game.units.custom.hooks.DecalDefinition;
import com.corrodinggames.rts.game.units.custom.logic.CustomAction;
import com.corrodinggames.rts.game.units.custom.logic.CustomActionDef;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.game.units.custom.tracking.AnimationTrackingEntry;
import com.corrodinggames.rts.game.units.land.HovercraftUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.mod.ModInfo;
import com.corrodinggames.rts.gameFramework.mod.ModManager;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import com.corrodinggames.rts.gameFramework.utility.RwmodFileLoader;
import io.github.rwx.geometry.Point;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/l.class */
public final class CustomUnitConfig implements UnitType {

    /* JADX INFO: renamed from: b */
    public static CustomUnitConfig instance;

    /* JADX INFO: renamed from: s */
    public boolean teamColorsOnTurret;

    /* JADX INFO: renamed from: t */
    public boolean showHealthBar;

    /* JADX INFO: renamed from: u */
    public boolean showHealthBarChanges;

    /* JADX INFO: renamed from: v */
    public boolean showEnergyBar;

    /* JADX INFO: renamed from: w */
    public boolean showShotDelayBar;

    /* JADX INFO: renamed from: x */
    public boolean showTransportBar;

    /* JADX INFO: renamed from: y */
    public boolean showShieldBar;

    /* JADX INFO: renamed from: z */
    public boolean showQueueBar;

    /* JADX INFO: renamed from: B */
    public boolean isHover;

    /* JADX INFO: renamed from: C */
    public Rect largeImageBounds;

    /* JADX INFO: renamed from: D */
    public String configPath;

    /* JADX INFO: renamed from: E */
    public String sourceFilePath;

    /* JADX INFO: renamed from: F */
    public String resourceLoadPath;

    /* JADX INFO: renamed from: H */
    public int configHash;

    /* JADX INFO: renamed from: I */
    public String overrideAndReplace;

    /* JADX INFO: renamed from: J */
    public ModInfo modInfo;

    /* JADX INFO: renamed from: K */
    public String onNewMapSpawn_ifUnitIsMissing;

    /* JADX INFO: renamed from: L */
    public String onNewMapSpawn_ifUnitIsPresent;

    /* JADX INFO: renamed from: M */
    public String name;

    /* JADX INFO: renamed from: O */
    public AnimationSet tags;

    /* JADX INFO: renamed from: P */
    public AnimationSet trackingTags;

    /* JADX INFO: renamed from: Q */
    public String image_shadow;

    /* JADX INFO: renamed from: R */
    public int strictLevel;

    public int S;

    /* JADX INFO: renamed from: T */
    public SpawnPointType onNewMapSpawn;

    /* JADX INFO: renamed from: Y */
    public int default_frame;

    /* JADX INFO: renamed from: Z */
    public LogicBoolean isVisible;

    /* JADX INFO: renamed from: aa */
    public boolean imageSmoothingWhenZoomedIn;

    /* JADX INFO: renamed from: ab */
    public boolean imageSmoothing;

    /* JADX INFO: renamed from: ac */
    public ColorMode teamColoringMode;

    /* JADX INFO: renamed from: af */
    public int frameWidth;

    /* JADX INFO: renamed from: ag */
    public int frameHeight;

    /* JADX INFO: renamed from: ah */
    public int image_offsetX;

    /* JADX INFO: renamed from: ai */
    public int image_offsetY;

    /* JADX INFO: renamed from: aj */
    public float image_offsetH;

    /* JADX INFO: renamed from: ak */
    public boolean hasImageOffset;

    /* JADX INFO: renamed from: am */
    public boolean image_back_always_use_full_image;

    /* JADX INFO: renamed from: aq */
    public boolean hasShadowFrames;

    /* JADX INFO: renamed from: as */
    public Texture[] teamColoredIconTextures;

    /* JADX INFO: renamed from: aw */
    public Texture icon_build;

    /* JADX INFO: renamed from: aB */
    public boolean attachmentBool;

    /* JADX INFO: renamed from: aC */
    public LocaleString displayText;

    /* JADX INFO: renamed from: aD */
    public LocaleString displayDescription;

    /* JADX INFO: renamed from: aE */
    public String displayLocaleKey;

    /* JADX INFO: renamed from: aF */
    public boolean showInEditor;

    /* JADX INFO: renamed from: aH */
    public boolean isBuildingUnit;

    /* JADX INFO: renamed from: aI */
    public boolean ignoreInUnitCapCalculation;

    /* JADX INFO: renamed from: aJ */
    public boolean placeOnlyOnResPool;

    /* JADX INFO: renamed from: aK */
    public boolean isUnrepairableUnit;

    /* JADX INFO: renamed from: aL */
    public float extraBuildRangeWhenBuildingThis;

    /* JADX INFO: renamed from: aM */
    public boolean isUnselectable;

    /* JADX INFO: renamed from: aN */
    public boolean isUnselectableAsTarget;

    /* JADX INFO: renamed from: aO */
    public boolean canNotBeDirectlyAttacked;

    /* JADX INFO: renamed from: aP */
    public boolean canNotBeDamaged;

    /* JADX INFO: renamed from: aQ */
    public boolean showOnMinimap;

    /* JADX INFO: renamed from: aR */
    public boolean showOnMinimapToEnemies;

    /* JADX INFO: renamed from: aS */
    public AnimationSet deathAnimation;

    /* JADX INFO: renamed from: aT */
    public boolean canNotBeGivenOrdersByPlayer;

    /* JADX INFO: renamed from: aU */
    public boolean canRepairBuildings;

    /* JADX INFO: renamed from: aV */
    public boolean canRepairUnits;

    /* JADX INFO: renamed from: aW */
    public boolean autoRepair;

    /* JADX INFO: renamed from: aY */
    public boolean nanoRangeForRepairIsMelee;

    /* JADX INFO: renamed from: ba */
    public boolean nanoRangeForReclaimIsMelee;

    /* JADX INFO: renamed from: bb */
    public float nanoRepairSpeed;

    /* JADX INFO: renamed from: bc */
    public float nanoReclaimSpeed;

    /* JADX INFO: renamed from: be */
    public float nanoUnbuildSpeed;

    /* JADX INFO: renamed from: bf */
    public float nanoBuildSpeed;

    /* JADX INFO: renamed from: bg */
    public boolean isFactory;

    /* JADX INFO: renamed from: bh */
    public float selfBuildRate;

    /* JADX INFO: renamed from: bi */
    public boolean dieOnConstruct;

    /* JADX INFO: renamed from: bj */
    public boolean dieOnAttack;

    /* JADX INFO: renamed from: bk */
    public boolean dieOnZeroEnergy;

    /* JADX INFO: renamed from: bl */
    public boolean removeOnAttack;

    /* JADX INFO: renamed from: bm */
    public int fireOnDeath;

    /* JADX INFO: renamed from: bn */
    public boolean nukeOnDeath;

    /* JADX INFO: renamed from: bo */
    public float nukeOnDeathRange;

    /* JADX INFO: renamed from: bp */
    public float nukeOnDeathDamage;

    /* JADX INFO: renamed from: bq */
    public int numBitsOnDeath;

    /* JADX INFO: renamed from: br */
    public boolean nukeOnDeathDisableWhenNoNuke;

    /* JADX INFO: renamed from: bs */
    public boolean disableDeathOnZeroHp;

    /* JADX INFO: renamed from: bt */
    public UnitSize explodeTypeOnDeath;

    /* JADX INFO: renamed from: bu */
    public boolean explodeOnDeath;

    /* JADX INFO: renamed from: bv */
    public boolean explodeOnDeathGroundCollision;

    /* JADX INFO: renamed from: bw */
    public CustomUnitSpawnList effectOnDeathGroundCollision;

    /* JADX INFO: renamed from: bx */
    public CustomUnitSpawnList effectOnDeathIfUnbuilt;

    /* JADX INFO: renamed from: by */
    public CustomUnitSpawnList effectOnDeath;

    /* JADX INFO: renamed from: bz */
    public SoundList soundOnDeath;

    /* JADX INFO: renamed from: bC */
    public UnitSpawner unitsSpawnedOnDeath;

    /* JADX INFO: renamed from: bD */
    public boolean unitsSpawnedOnDeath_setToTeamOfLastAttacker;

    /* JADX INFO: renamed from: bE */
    public boolean hasLaserDefenceTurret;

    /* JADX INFO: renamed from: bF */
    public boolean hasProjectileInterceptorTurret;

    /* JADX INFO: renamed from: bG */
    public boolean hasTurretWithLimitingAngle;
    /* JADX INFO: renamed from: cd */
    public boolean autoTriggerCheckWhileNotBuilt;
    /* JADX INFO: renamed from: ce */
    public boolean availableInDemo;
    /* JADX INFO: renamed from: cf */
    public boolean isLocked;
    /* JADX INFO: renamed from: cg */
    public boolean isLockedIfGameModeNoNuke;
    /* JADX INFO: renamed from: ch */
    public UnitPrice price;
    /* JADX INFO: renamed from: ci */
    public UnitPrice reclaimPrice;
    /* JADX INFO: renamed from: cj */
    public UnitPrice streamingCost;
    /* JADX INFO: renamed from: cl */
    public int techLevel;
    /* JADX INFO: renamed from: cm */
    public boolean experimental;

    /* JADX INFO: renamed from: bS */
    boolean showActionsAndWaypoints;
    /* JADX INFO: renamed from: cn */
    public boolean hasGenerationCondition;
    /* JADX INFO: renamed from: cr */
    public int generationDelay;
    /* JADX INFO: renamed from: cs */
    public float generationRate;
    /* JADX INFO: renamed from: cx */
    public LogicBoolean generationActive;
    /* JADX INFO: renamed from: cy */
    public boolean stayNeutral;

    /* JADX INFO: renamed from: bY */
    CustomUnitSpawnList reclaimEffect;

    /* JADX INFO: renamed from: bZ */
    CustomUnitSpawnList reclaimEffectAtTarget;

    /* JADX INFO: renamed from: cc */
    public boolean canBeBuiltBy;
    /* JADX INFO: renamed from: cz */
    public boolean createNeutral;
    /* JADX INFO: renamed from: cA */
    public boolean allowCaptureWhenNeutralByAI;
    /* JADX INFO: renamed from: cB */
    public boolean whileNeutralTransportAnyTeam;
    /* JADX INFO: renamed from: cC */
    public boolean whileNeutralConvertToTransportedTeam;
    /* JADX INFO: renamed from: cD */
    public boolean convertToNeutralIfNotTransporting;
    /* JADX INFO: renamed from: cE */
    public boolean createOnAggressiveTeam;
    /* JADX INFO: renamed from: cF */
    public float resourceRate;
    /* JADX INFO: renamed from: cG */
    public int resourceMaxConcurrentReclaimingThis;
    /* JADX INFO: renamed from: cH */
    public AnimationSet similarResourcesHaveTag;
    /* JADX INFO: renamed from: cJ */
    public float shadowOffsetX;
    /* JADX INFO: renamed from: cK */
    public float shadowOffsetY;
    /* JADX INFO: renamed from: cM */
    public boolean startShieldAtZero;
    /* JADX INFO: renamed from: cN */
    public float armourMinDamageToKeep;
    /* JADX INFO: renamed from: cO */
    public boolean startEnergyAtZero;
    /* JADX INFO: renamed from: cP */
    public float energyRegen;
    /* JADX INFO: renamed from: cQ */
    public float energyRegenWhenRecharging;
    /* JADX INFO: renamed from: cR */
    public boolean energyNeedsToRechargeToFull;
    /* JADX INFO: renamed from: cS */
    public float energyStartingPercentage;
    /* JADX INFO: renamed from: cT */
    public LocaleString energyDisplayName;
    /* JADX INFO: renamed from: cU */
    public boolean shieldDisplayOnlyDeflection;
    /* JADX INFO: renamed from: cV */
    public float shieldDeflectionDisplayRate;
    /* JADX INFO: renamed from: cW */
    public int radius;
    /* JADX INFO: renamed from: dd */
    public int displayRadius;
    /* JADX INFO: renamed from: de */
    public float uiTargetRadius;
    /* JADX INFO: renamed from: df */
    public int shieldRenderRadius;
    /* JADX INFO: renamed from: dg */
    public int buildingSelectionOffset;
    /* JADX INFO: renamed from: dh */
    public int fogOfWarSightRangeWhileNotBuilt;
    /* JADX INFO: renamed from: di */
    public float exit_x;
    /* JADX INFO: renamed from: dj */
    public float exit_y;
    /* JADX INFO: renamed from: dk */
    public Float exit_dirOffset;
    /* JADX INFO: renamed from: dl */
    public float exit_heightOffset;
    /* JADX INFO: renamed from: dm */
    public boolean exitHeightIgnoreParent;
    /* JADX INFO: renamed from: dn */
    public Float exit_moveAwayAmount;
    /* JADX INFO: renamed from: dp */
    public SoundList soundOnMoveOrder;
    /* JADX INFO: renamed from: dq */
    public SoundList soundOnNewSelection;
    /* JADX INFO: renamed from: dB */
    public boolean rotateWithDirection;

    /* JADX INFO: renamed from: da */
    public float buildingToFootprintOffsetX;

    /* JADX INFO: renamed from: db */
    public float buildingToFootprintOffsetY;

    /* JADX INFO: renamed from: dc */
    public boolean hasSetRallyAction;
    /* JADX INFO: renamed from: dC */
    public boolean lockBodyRotationWithMainTurret;
    /* JADX INFO: renamed from: dD */
    public boolean lockShadowRotationWithMainTurret;
    /* JADX INFO: renamed from: dE */
    public boolean lockLegRotationWithMainTurret;
    /* JADX INFO: renamed from: dF */
    public TurretConfig mainTurret;
    /* JADX INFO: renamed from: dG */
    public int mainTurretIndex;
    /* JADX INFO: renamed from: dH */
    public float whenBeingBuiltMakeTransparentTill;
    /* JADX INFO: renamed from: dJ */
    public float maxAttackRange;
    /* JADX INFO: renamed from: dK */
    public Boolean showRangeUIGuide;
    /* JADX INFO: renamed from: dL */
    public boolean turretRotateWithBody;
    /* JADX INFO: renamed from: dM */
    public float shootDelay;
    /* JADX INFO: renamed from: dN */
    public float moveAccelerationSpeed;

    /* JADX INFO: renamed from: do, reason: not valid java name */
    public SoundList soundOnAttackOrder;
    /* JADX INFO: renamed from: dO */
    public float moveDecelerationSpeed;
    /* JADX INFO: renamed from: dP */
    public boolean ignoreMoveOrders;
    /* JADX INFO: renamed from: dQ */
    public boolean landOnGround;
    /* JADX INFO: renamed from: dR */
    public boolean landOnGroundOnlyIdle;
    /* JADX INFO: renamed from: dT */
    public float targetHeightDrift;
    /* JADX INFO: renamed from: dX */
    public boolean moveSlidingMode;
    /* JADX INFO: renamed from: dY */
    public boolean moveIgnoringBody;
    /* JADX INFO: renamed from: dZ */
    public int moveSlidingDir;
    /* JADX INFO: renamed from: ea */
    public float turretSize;
    /* JADX INFO: renamed from: eb */
    public float turretTurnSpeed;
    /* JADX INFO: renamed from: ef */
    public boolean disablePassiveTargeting;
    /* JADX INFO: renamed from: eg */
    public boolean stopTargetingAfterFiring;
    /* JADX INFO: renamed from: eh */
    public boolean turretMultiTargeting;
    /* JADX INFO: renamed from: ei */
    public boolean joinsGroupFormations;
    /* JADX INFO: renamed from: ej */
    public float moveYAxisScaling;
    /* JADX INFO: renamed from: ek */
    public float inverseMoveYAxisScaling;
    /* JADX INFO: renamed from: el */
    public float reverseSpeedPercentage;
    /* JADX INFO: renamed from: eo */
    public float turnAcceleration;
    /* JADX INFO: renamed from: ep */
    public boolean canAttack;
    /* JADX INFO: renamed from: eq */
    public LogicBoolean canAttackFlyingUnits;
    /* JADX INFO: renamed from: er */
    public LogicBoolean canAttackLandUnits;
    /* JADX INFO: renamed from: es */
    public LogicBoolean canAttackUnderwaterUnits;
    /* JADX INFO: renamed from: et */
    public LogicBoolean canAttackNotTouchingWaterUnits;
    /* JADX INFO: renamed from: eu */
    public boolean hasAttackTagRestrictions;
    /* JADX INFO: renamed from: ev */
    public AnimationSet canOnlyAttackUnitsWithTags;
    /* JADX INFO: renamed from: ew */
    public AnimationSet canOnlyAttackUnitsWithoutTags;
    /* JADX INFO: renamed from: ex */
    public boolean allFiringTurretsHaveTagRestrictions;
    /* JADX INFO: renamed from: ey */
    public boolean isFixedFiring;
    /* JADX INFO: renamed from: ez */
    public float aimOffsetSpread;
    /* JADX INFO: renamed from: eA */
    public boolean moveYAxisScaleInverted;
    /* JADX INFO: renamed from: eB */
    public int softCollisionOnAll;

    /* JADX INFO: renamed from: ec */
    public UnitBehaviorType attackMovementType;

    /* JADX INFO: renamed from: ed */
    public float attackMovementSpeed;

    /* JADX INFO: renamed from: ee */
    public float attackMovementSpread;
    /* JADX INFO: renamed from: eC */
    public boolean disableAllUnitCollisions;
    /* JADX INFO: renamed from: eD */
    public boolean isBio;
    /* JADX INFO: renamed from: eE */
    public boolean isBug;
    /* JADX INFO: renamed from: eF */
    public boolean isMelee;
    /* JADX INFO: renamed from: eG */
    public float meleeAttackRange;
    /* JADX INFO: renamed from: eH */
    public boolean isPickableStartingUnit;
    /* JADX INFO: renamed from: eI */
    public boolean startFallingWhenStartingUnit;
    /* JADX INFO: renamed from: eN */
    public float transportUnitsUnloadDelayBetweenEachUnit;
    /* JADX INFO: renamed from: eO */
    public boolean transportUnitsEachUnitAlwaysUsesSingleSlot;
    /* JADX INFO: renamed from: eP */
    public AnimationSet transportUnitsRequireTag;
    /* JADX INFO: renamed from: eR */
    public boolean transportUnitsBlockAirAndWaterUnits;
    /* JADX INFO: renamed from: eS */
    public boolean transportUnitsBlockOtherTransports;
    /* JADX INFO: renamed from: eT */
    public boolean transportUnitsAddUnloadOption;
    /* JADX INFO: renamed from: eU */
    public LogicBoolean transportUnitsKeepBuiltUnits;
    /* JADX INFO: renamed from: eV */
    public LogicBoolean transportUnitsKillOnDeath;
    /* JADX INFO: renamed from: eW */
    public LogicBoolean transportUnitsKeepWaypoints;
    /* JADX INFO: renamed from: eX */
    public boolean transportUnitsOnTeamChangeKeepCurrentTeam;
    /* JADX INFO: renamed from: eY */
    public float transportUnitsHealBy;
    /* JADX INFO: renamed from: fc */
    public LogicBoolean transportUnitsCanUnloadUnits;
    /* JADX INFO: renamed from: fi */
    public boolean slowDeathFall;
    /* JADX INFO: renamed from: fj */
    public boolean slowDeathFallSmoke;
    /* JADX INFO: renamed from: fk */
    public boolean canReclaimResources;
    /* JADX INFO: renamed from: fl */
    public AnimationSet canReclaimResourcesOnlyWithTags;
    /* JADX INFO: renamed from: fm */
    public int canReclaimResourcesNextSearchRange;
    /* JADX INFO: renamed from: fn */
    public AnimationSet canReclaimUnitsOnlyWithTags;
    /* JADX INFO: renamed from: fo */
    public AnimationSet canRepairUnitsOnlyWithTags;
    /* JADX INFO: renamed from: fp */
    public boolean isBuilder;
    /* JADX INFO: renamed from: fq */
    public boolean useAsBuilder;
    /* JADX INFO: renamed from: fr */
    public boolean useAsHarvester;
    /* JADX INFO: renamed from: fs */
    public boolean useAsAttacker;
    /* JADX INFO: renamed from: ft */
    public boolean useAsTransport;
    /* JADX INFO: renamed from: fv */
    public AnimationSet aiTags;
    /* JADX INFO: renamed from: fw */
    public boolean disableUse;
    /* JADX INFO: renamed from: fx */
    public int maxGlobal;
    /* JADX INFO: renamed from: fy */
    public int maxEachBase;
    /* JADX INFO: renamed from: fz */
    public float buildPriority;
    /* JADX INFO: renamed from: fA */
    public int recommendedInEachBaseNum;
    /* JADX INFO: renamed from: fB */
    public float recommendedInEachBasePriorityIfUnmet;
    /* JADX INFO: renamed from: fC */
    public float nonInBaseExtraPriority;
    /* JADX INFO: renamed from: fD */
    public float nonGlobalExtraPriority;

    /* JADX INFO: renamed from: fd */
    public LogicBoolean transportUnitsCanUnloadCondition;

    /* JADX INFO: renamed from: ff */
    public PlacementRules customUnitMetadata;

    /* JADX INFO: renamed from: fg */
    public UnitMovementType movementType;

    /* JADX INFO: renamed from: fh */
    public UnitMovementType effectiveMovementType;
    /* JADX INFO: renamed from: fE */
    public int whenUsingAsHarvester_recommendedInEachBase;
    /* JADX INFO: renamed from: fF */
    public int whenUsingAsHarvester_recommendedGlobal;
    /* JADX INFO: renamed from: fG */
    public boolean whenUsingAsHarvester_includeOtherHarvesterCounts;
    /* JADX INFO: renamed from: fH */
    public AnimationSet onlyUseAsHarvester_ifBaseHasUnitTagged;
    /* JADX INFO: renamed from: fM */
    public boolean lowPriorityTargetForOtherUnits;
    /* JADX INFO: renamed from: fN */
    public boolean notPassivelyTargetedByOtherUnits;
    /* JADX INFO: renamed from: fO */
    public AnimationSet showActionsWithMixedSelectionIfOtherUnitsHaveTag;
    /* JADX INFO: renamed from: A */
    public boolean showSelectionIndicator = true;
    /* JADX INFO: renamed from: U */
    public int total_frames = 1;
    /* JADX INFO: renamed from: V */
    public int frameColumns = Integer.MAX_VALUE;
    /* JADX INFO: renamed from: W */
    public int frame_width = -1;
    public int frame_height = -1;

    /* JADX INFO: renamed from: fu */
    public boolean canBuildUnits;
    /* JADX INFO: renamed from: al */
    public Texture image_back = null;
    /* JADX INFO: renamed from: an */
    public Texture image_wreak = null;
    /* JADX INFO: renamed from: ao */
    public Texture image_turret = null;
    /* JADX INFO: renamed from: ar */
    public Texture[] teamColoredBaseTextures = new Texture[10];
    /* JADX INFO: renamed from: au */
    public Texture shieldTexture = null;
    /* JADX INFO: renamed from: av */
    public boolean hasCustomShieldImage = false;
    /* JADX INFO: renamed from: ax */
    public LegConfig[] legConfig = null;
    /* JADX INFO: renamed from: aG */
    public float globalScale = 1.0f;
    /* JADX INFO: renamed from: aX */
    public int nanoRangeForRepair = -1;
    /* JADX INFO: renamed from: aZ */
    public int nanoRangeForReclaim = -1;
    /* JADX INFO: renamed from: bd */
    public float resourceReclaimMultiplier = 1.0f;
    /* JADX INFO: renamed from: ck */
    public float buildSpeed = 0.001f;
    /* JADX INFO: renamed from: cv */
    public UnitPrice borrowResourcesWhileAlive = UnitPrice.ZERO;

    /* JADX INFO: renamed from: fI */
    public String aiUpgradedFrom;

    /* JADX INFO: renamed from: fJ */
    public boolean hasAiHighPriorityAction;
    /* JADX INFO: renamed from: cw */
    public UnitPrice borrowResourcesWhileBuilt = UnitPrice.ZERO;
    /* JADX INFO: renamed from: cI */
    public int drawLayer = -2;
    /* JADX INFO: renamed from: cL */
    public UnitStats unitStats = new UnitStats(true);

    /* JADX INFO: renamed from: fP */
    public boolean hasTurretChargeEffectImage;

    /* JADX INFO: renamed from: fR */
    public CustomProjectileTemplate[] projectileTemplatesById;

    /* JADX INFO: renamed from: fX */
    boolean hasAutoTriggerConditions;

    /* JADX INFO: renamed from: fY */
    CustomUnitCondition[] autoTriggerConditionsEveryFrame;

    /* JADX INFO: renamed from: fZ */
    CustomUnitCondition[] autoTriggerConditionsEvery4Frames;

    /* JADX INFO: renamed from: ga */
    CustomUnitCondition[] autoTriggerConditionsEvery8Frames;

    /* JADX INFO: renamed from: gi */
    public boolean hasBuildCostActions;

    /* JADX INFO: renamed from: gk */
    String cachedUnitName;

    /* JADX INFO: renamed from: gl */
    String cachedDescription;

    /* JADX INFO: renamed from: gm */
    HashMap actionIdCache;

    /* JADX INFO: renamed from: gn */
    UnitContainer[] specialActionLists;

    /* JADX INFO: renamed from: gr */
    public boolean hasCreditResourceCost;

    /* JADX INFO: renamed from: gs */
    public boolean debugCreditResourceUsage;

    /* JADX INFO: renamed from: a */
    public static final Rect tempRect = new Rect();

    /* JADX INFO: renamed from: c */
    public static final ArrayList<CustomUnitConfig> allConfigs = new ArrayList();

    /* JADX INFO: renamed from: d */
    public static ArrayList<CustomUnitConfig> activeConfigs = new ArrayList();

    /* JADX INFO: renamed from: e */
    public static ArrayList validUnitsForSync = null;

    /* JADX INFO: renamed from: f */
    public static final HashMap<UnitType, UnitType> unitTypeOverrides = new HashMap();

    /* JADX INFO: renamed from: g */
    public static ArrayList<CustomUnitConfig> configsById = new ArrayList();

    /* JADX INFO: renamed from: fa */
    public static LogicBoolean logic_notOverLiquidAndNotMoving = LogicBoolean.create(null, "if not self.isOverLiquid() and not self.isMoving()");

    /* JADX INFO: renamed from: fb */
    public static LogicBoolean logic_notOverLiquid = LogicBoolean.create(null, "if not self.isOverLiquid()");

    /* JADX INFO: renamed from: ge */
    static final EffectTemplate[] emptySpawnItems = new EffectTemplate[0];

    /* JADX INFO: renamed from: gf */
    static final EffectTemplate[] noneSpawnItems = new EffectTemplate[0];

    /* JADX INFO: renamed from: h */
    public final FastArrayList onCreateListeners = new FastArrayList();

    /* JADX INFO: renamed from: i */
    public final FastArrayList onDestroyListeners = new FastArrayList();

    /* JADX INFO: renamed from: j */
    public final FastArrayList<ResourceDefinition> customResourcesList = new FastArrayList();

    /* JADX INFO: renamed from: k */
    final FastArrayList<FileWatcher> fileWatchers = new FastArrayList();

    /* JADX INFO: renamed from: l */
    public final FastArrayList<AnimationTrackingEntry> animationChannels = new FastArrayList();

    /* JADX INFO: renamed from: m */
    public final FastArrayList customTurrets = new FastArrayList();

    /* JADX INFO: renamed from: n */
    public final FastArrayList customLegs = new FastArrayList();

    /* JADX INFO: renamed from: o */
    public final FastArrayList customArms = new FastArrayList();

    /* JADX INFO: renamed from: p */
    final FastArrayList unitTypeReferences = new FastArrayList();

    /* JADX INFO: renamed from: q */
    public final FastArrayList<DecalDefinition> customAttachments = new FastArrayList();

    /* JADX INFO: renamed from: r */
    public final VariableScope.VariableMapping variableMapping = new VariableScope.VariableMapping();
    /* JADX INFO: renamed from: cX */
    public Rect footprint = new Rect();

    /* JADX INFO: renamed from: G */
    public boolean generation_repeat = true;

    /* JADX INFO: renamed from: N */
    public FastArrayList autoTriggerAction = new FastArrayList();
    /* JADX INFO: renamed from: cY */
    public Rect constructionFootprint = new Rect();
    /* JADX INFO: renamed from: cZ */
    public Rect displayFootprint = new Rect();
    /* JADX INFO: renamed from: dS */
    public float startingHeightOffset = 0.0f;
    /* JADX INFO: renamed from: dU */
    public float heightChangeRate = -1.0f;

    /* JADX INFO: renamed from: ad */
    public Texture baseTexture = null;

    /* JADX INFO: renamed from: ae */
    public boolean imageFloatingPointSize = true;
    /* JADX INFO: renamed from: dV */
    public float fallingAcceleration = 0.03f;
    /* JADX INFO: renamed from: dW */
    public float fallingAccelerationDead = 0.06f;
    /* JADX INFO: renamed from: em */
    public int currentTurretIndex = -1;

    /* JADX INFO: renamed from: ap */
    public Texture shadowTexture = null;
    /* JADX INFO: renamed from: en */
    public int warmupBarTurretIndex = -1;

    /* JADX INFO: renamed from: at */
    public Texture[] teamColoredTurretTextures = null;
    /* JADX INFO: renamed from: eJ */
    public boolean hideScorchMark = false;
    /* JADX INFO: renamed from: eK */
    public boolean disableLowHpFire = false;
    /* JADX INFO: renamed from: eL */
    public boolean disableLowHpSmoke = false;

    /* JADX INFO: renamed from: ay */
    public boolean drawLegsOverBody = false;

    /* JADX INFO: renamed from: az */
    public boolean drawLegsUnderAllUnits = false;

    /* JADX INFO: renamed from: aA */
    public final FastArrayList<AttachmentSlotDefinition> attachmentSlotDefinitions = new FastArrayList();
    /* JADX INFO: renamed from: eM */
    public int maxTransportingUnits = 0;
    /* JADX INFO: renamed from: eQ */
    public FastArrayList transportUnitsRequireMovementType = new FastArrayList();
    /* JADX INFO: renamed from: eZ */
    public int transportSlotsNeeded = 1;
    /* JADX INFO: renamed from: bJ */
    boolean splashEffect;

    /* JADX INFO: renamed from: bA */
    public int canAttackLand = -1;

    /* JADX INFO: renamed from: bB */
    public int fireTurretAtSelfOnDeathIndex = -1;

    /* JADX INFO: renamed from: bH */
    public float imageScale = 1.0f;

    /* JADX INFO: renamed from: bI */
    public float turretImageScale = 1.0f;

    /* JADX INFO: renamed from: ca */
    public float autoTriggerCooldownTime = 60.0f;

    /* JADX INFO: renamed from: cb */
    public UpdateFrequency autoTriggerCheckRate = UpdateFrequency.everyFrame;
    /* JADX INFO: renamed from: bK */
    boolean splashEffectReverse;

    /* JADX INFO: renamed from: co */
    public UnitPrice generationTemplate = UnitPrice.ZERO;

    /* JADX INFO: renamed from: cp */
    public StoredResources generationCondition = StoredResources.EMPTY;

    /* JADX INFO: renamed from: cq */
    public StoredResources generationTagTemplate = StoredResources.EMPTY;

    /* JADX INFO: renamed from: ct */
    public VariableScope.CachedWriter updateUnitMemoryWriter = null;

    /* JADX INFO: renamed from: cu */
    public float updateUnitMemoryRate = 1.0f;
    /* JADX INFO: renamed from: bL */
    boolean hasMovementEffects;
    /* JADX INFO: renamed from: bM */
    boolean dustEffect;
    /* JADX INFO: renamed from: bN */
    boolean dustEffectReverse;
    /* JADX INFO: renamed from: bO */
    CustomUnitSpawnList movementEffect;
    /* JADX INFO: renamed from: bP */
    CustomUnitSpawnList movementEffectReverse;
    /* JADX INFO: renamed from: bQ */
    boolean movementEffectReverseFlipEffects;
    /* JADX INFO: renamed from: bR */
    float movementEffectRate;
    /* JADX INFO: renamed from: bT */
    float repairEffectRate;
    /* JADX INFO: renamed from: bU */
    CustomUnitSpawnList repairEffect;
    /* JADX INFO: renamed from: bV */
    CustomUnitSpawnList repairEffectAtTarget;
    /* JADX INFO: renamed from: bW */
    boolean hasReclaimEffect;
    /* JADX INFO: renamed from: bX */
    float reclaimEffectRate;
    /* JADX INFO: renamed from: dv */
    AnimationConfig createdAnimation;
    /* JADX INFO: renamed from: dw */
    AnimationConfig underConstructionAnimation;
    /* JADX INFO: renamed from: dx */
    AnimationConfig underConstructionWithLinkedBuiltTimeAnimation;
    /* JADX INFO: renamed from: dy */
    AnimationConfig queuedUnitsAnimation;
    /* JADX INFO: renamed from: dz */
    AnimationConfig repairAnimation;
    /* JADX INFO: renamed from: dA */
    AnimationConfig reclaimAnimation;
    /* JADX INFO: renamed from: dI */
    CustomUnitDirectionConfig directionConfig;
    /* JADX INFO: renamed from: dr */
    FastArrayList<AnimationConfig> animations = new FastArrayList();
    /* JADX INFO: renamed from: ds */
    AnimationConfig movingAnimation = new AnimationConfig("moving");
    /* JADX INFO: renamed from: dt */
    AnimationConfig idleAnimation = new AnimationConfig("idle");
    /* JADX INFO: renamed from: du */
    AnimationConfig attackAnimation = new AnimationConfig("attack");

    public boolean fe = true;

    /* JADX INFO: renamed from: fK */
    public float aiUpgradePriority = -1.0f;

    /* JADX INFO: renamed from: fL */
    public FastArrayList<UnitType> relatedUnits = new FastArrayList();

    /* JADX INFO: renamed from: fQ */
    public TurretConfig[] turrets = null;

    /* JADX INFO: renamed from: fS */
    ArrayList<TurretConfig> projectileConfigs = new ArrayList();

    /* JADX INFO: renamed from: fT */
    ArrayList<CustomProjectileTemplate> projectileTemplates = new ArrayList();

    /* JADX INFO: renamed from: fU */
    boolean hasAttachedTurrets = false;

    /* JADX INFO: renamed from: fV */
    TurretConfig mainNanoTurret = null;

    /* JADX INFO: renamed from: fW */
    FastArrayList<CustomUnitCondition> autoTriggerConditions = new FastArrayList();

    /* JADX INFO: renamed from: gb */
    FastArrayList configProcessors = new FastArrayList();

    /* JADX INFO: renamed from: gc */
    ArrayList spawnLists = new ArrayList();

    /* JADX INFO: renamed from: gd */
    ArrayList<EffectTemplate> customEffects = new ArrayList();

    /* JADX INFO: renamed from: gg */
    ArrayList<CustomUnitTrigger> customUnitTriggers = new ArrayList();

    /* JADX INFO: renamed from: gh */
    ArrayList<CustomActionDef> customActionDefs = new ArrayList();

    /* JADX INFO: renamed from: gj */
    int localeReloadCount = -1;

    /* JADX INFO: renamed from: go */
    SelectUnitTypeAction selectUnitTypeAction = new SelectUnitTypeAction(this);

    /* JADX INFO: renamed from: gp */
    FastArrayList<CustomUnitActionHandler> actionHandlers = new FastArrayList();

    /* JADX INFO: renamed from: gq */
    FastArrayList eventBindings = new FastArrayList();

    /* JADX INFO: renamed from: gt */
    FastArrayList warnings = new FastArrayList();

    /* JADX INFO: renamed from: b */
    public String getConfigDisplayPath() {
        String strSubstring = this.configPath;
        if (this.modInfo != null) {
            String str = this.modInfo.sourceFolder;
            if (strSubstring.startsWith(str)) {
                strSubstring = strSubstring.substring(str.length());
                if (strSubstring.startsWith("/")) {
                    strSubstring = strSubstring.substring(1);
                }
                if (strSubstring.startsWith("\\")) {
                    strSubstring = strSubstring.substring(1);
                }
            }
            strSubstring = strSubstring + " (in mod " + this.modInfo.getDisplayTitle() + ")";
        }
        return strSubstring;
    }

    /* JADX INFO: renamed from: a */
    public CustomUnitAnimationReference loadCore(String str, CustomUnitAnimationReference customUnitAnimationReference) {
        if (str != null) {
            CustomUnitAnimationReference customUnitAnimationReference2 = new CustomUnitAnimationReference(this);
            customUnitAnimationReference2.animationName = str;
            customUnitAnimationReference2.validate();
            return customUnitAnimationReference2;
        }
        if (customUnitAnimationReference != null) {
            CustomUnitAnimationReference customUnitAnimationReference3 = new CustomUnitAnimationReference(this);
            customUnitAnimationReference3.animationName = customUnitAnimationReference.animationName;
            customUnitAnimationReference3.validate();
            return customUnitAnimationReference3;
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    AnimationConfig resolveAnimationForAction(CustomUnitAction customUnitAction, AnimationConfig animationConfig, boolean z) throws ConfigParseException {
        AnimationConfig animationConfigFindAnimationForAction = findAnimationForAction(customUnitAction);
        if (animationConfigFindAnimationForAction != null) {
            if (z && animationConfig != null && animationConfig.hasKeyframes()) {
                throw new ConfigParseException("Cannot define animation " + customUnitAction.name() + " on graphics and with onAction at same time");
            }
            return animationConfigFindAnimationForAction;
        }
        return animationConfig;
    }

    /* JADX INFO: renamed from: a */
    public static String normalizeLimbName(String str) {
        String strTrim = str.toLowerCase(Locale.ROOT).trim();
        if (strTrim.startsWith("arm_")) {
            strTrim = "arm" + strTrim.substring("arm_".length());
        }
        if (strTrim.startsWith("leg_")) {
            strTrim = "leg" + strTrim.substring("leg_".length());
        }
        return strTrim;
    }

    /* JADX INFO: renamed from: a */
    public static void saveAll(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.startBlock("customUnits");
        gameOutputStream.writeInt(1);
        gameOutputStream.writeInt(activeConfigs.size());
        for (CustomUnitConfig customUnitConfig : activeConfigs) {
            gameOutputStream.writeStringUTF(customUnitConfig.name);
            gameOutputStream.writeInt(customUnitConfig.configHash);
            gameOutputStream.writeBoolean(true);
            gameOutputStream.writeStringNullable(customUnitConfig.getOwningModDisplayTitle());
            long j = 0;
            if (customUnitConfig.modInfo != null && customUnitConfig.modInfo.steamId != 0) {
                j = customUnitConfig.modInfo.steamId;
            }
            gameOutputStream.writeLong(j);
            gameOutputStream.writeLong(0L);
        }
        gameOutputStream.endBlock("customUnits");
    }

    /* JADX INFO: renamed from: a */
    public static void loadAndValidateCustomUnits(GameInputStream inputStream) throws IOException, ConfigValidationException {
        inputStream.startBlockNamed("customUnits");
        try {
            ArrayList arrayList = new ArrayList();
            ArrayList<UnitCompatibilityReport> arrayList2 = new ArrayList();
            HashMap<String, LanguageValue> map = new HashMap();
            boolean z = false;
            if (inputStream.readInt() >= 2) {
                z = inputStream.readBoolean();
                inputStream.readBoolean();
            }
            int i = inputStream.readInt();
            for (int i2 = 0; i2 < i; i2++) {
                String utf = inputStream.readUTF();
                int i3 = inputStream.readInt();
                inputStream.readBoolean();
                String nullableString = inputStream.readNullableString();
                inputStream.readLong();
                inputStream.readLong();
                String nullableString2 = null;
                if (z) {
                    nullableString2 = inputStream.readNullableString();
                }
                CustomUnitConfig customUnitConfig = null;
                int i4 = -1;
                CustomUnitConfig customUnitConfig2 = null;
                synchronized (allConfigs) {
                    for (CustomUnitConfig customUnitConfig3 : allConfigs) {
                        if (utf.equals(customUnitConfig3.name)) {
                            if (i3 == customUnitConfig3.configHash) {
                                customUnitConfig = customUnitConfig3;
                            } else {
                                customUnitConfig2 = customUnitConfig3;
                                i4 = customUnitConfig3.configHash;
                            }
                        }
                    }
                }
                LanguageValue languageValue = (LanguageValue) map.get(nullableString);
                if (languageValue == null) {
                    languageValue = new LanguageValue(nullableString);
                    map.put(nullableString, languageValue);
                }
                if (customUnitConfig == null) {
                    if (customUnitConfig2 != null) {
                        languageValue.mismatchCount++;
                    } else {
                        languageValue.missingCount++;
                    }
                    UnitCompatibilityReport unitCompatibilityReport = new UnitCompatibilityReport();
                    unitCompatibilityReport.modIdentifier = nullableString;
                    unitCompatibilityReport.unitName = utf;
                    unitCompatibilityReport.clientChecksum = i4;
                    unitCompatibilityReport.serverChecksum = i3;
                    unitCompatibilityReport.serverUnitConfig = customUnitConfig2;
                    unitCompatibilityReport.clientUnitConfig = nullableString2;
                    arrayList2.add(unitCompatibilityReport);
                    GameEngine.logColored(unitCompatibilityReport.generateErrorMessage());
                } else {
                    languageValue.matchedCount++;
                    arrayList.add(customUnitConfig);
                }
            }
            if (arrayList2.size() > 0) {
                for (UnitCompatibilityReport unitCompatibilityReport2 : arrayList2) {
                    if (unitCompatibilityReport2.modIdentifier == null) {
                        validateUnitCompatibility(unitCompatibilityReport2, map);
                    }
                }
                validateUnitCompatibility((UnitCompatibilityReport) arrayList2.get(0), map);
            }
            validUnitsForSync = arrayList;
            inputStream.endBlock("customUnits");
        } catch (Throwable th) {
            inputStream.endBlock("customUnits");
            throw th;
        }
    }

    /* JADX INFO: renamed from: a */
    public void registerConfigProcessor(CustomUnitConfigProcessor customUnitConfigProcessor) {
        this.configProcessors.add(customUnitConfigProcessor);
    }

    /* JADX INFO: renamed from: a */
    public CustomUnitSpawnList addConfigExtension(String str, CustomUnitSpawnList customUnitSpawnList) throws ConfigParseException {
        if (str == null && customUnitSpawnList != null) {
            return customUnitSpawnList;
        }
        CustomUnitSpawnList customUnitSpawnList2 = new CustomUnitSpawnList(this, str);
        customUnitSpawnList2.resolve();
        return customUnitSpawnList2;
    }

    /* JADX INFO: renamed from: c */
    public CustomUnitSpawnList createSpawnList(String str) {
        return new CustomUnitSpawnList(this, str);
    }

    /* JADX INFO: renamed from: d */
    public EffectTemplate resolveEffect(String str) throws ConfigParseException {
        boolean z = false;
        boolean z2 = false;
        String upperCase = str.toUpperCase();
        if (upperCase.startsWith("CUSTOM:")) {
            str = str.substring("CUSTOM:".length()).trim();
            z = true;
        }
        if (upperCase.startsWith("CUSTOM|")) {
            str = str.substring("CUSTOM|".length()).trim();
            z = true;
        }
        if (upperCase.startsWith("BUILTIN:") || upperCase.startsWith("BUILTIN|")) {
            str = str.substring("BUILTIN:".length()).trim();
            z2 = true;
        }
        if (z) {
            for (EffectTemplate effectTemplate : this.customEffects) {
                if (str.equalsIgnoreCase(effectTemplate.name)) {
                    return effectTemplate;
                }
            }
            throw new ConfigParseException("Failed to find custom effect with the name:" + str);
        }
        if (str.contains(":")) {
            throw new ConfigParseException("Unknown effect format:" + str + " expected built-in effect or CUSTOM:");
        }
        if (str.contains("|")) {
            throw new ConfigParseException("Unknown effect format:" + str + " expected built-in effect or CUSTOM|");
        }
        if (!z2) {
            for (EffectTemplate effectTemplate2 : this.customEffects) {
                if (str.equalsIgnoreCase(effectTemplate2.name)) {
                    return effectTemplate2;
                }
            }
        }
        if ("small".equalsIgnoreCase(str)) {
            return new EffectTemplate(BuiltInEffectType.small);
        }
        if ("medium".equalsIgnoreCase(str)) {
            return new EffectTemplate(BuiltInEffectType.medium);
        }
        if ("large".equalsIgnoreCase(str)) {
            return new EffectTemplate(BuiltInEffectType.large);
        }
        if ("smoke".equalsIgnoreCase(str)) {
            return new EffectTemplate(BuiltInEffectType.smoke);
        }
        if ("shockwave".equalsIgnoreCase(str)) {
            return new EffectTemplate(BuiltInEffectType.shockwave);
        }
        if ("largeExplosion".equalsIgnoreCase(str)) {
            return new EffectTemplate(BuiltInEffectType.largeExplosion);
        }
        if ("smallExplosion".equalsIgnoreCase(str)) {
            return new EffectTemplate(BuiltInEffectType.smallExplosion);
        }
        if ("resourcePoolSmoke".equalsIgnoreCase(str)) {
            return new EffectTemplate(BuiltInEffectType.resourcePoolSmoke);
        }
        if ("none".equalsIgnoreCase(str)) {
            return new EffectTemplate(BuiltInEffectType.noneExplosion);
        }
        throw new ConfigParseException("Failed to find built-in or custom effect with the name:" + str);
    }

    /* JADX INFO: renamed from: a */
    public static CustomUnitConfig findActiveConfig(CustomUnitConfig customUnitConfig) {
        for (CustomUnitConfig customUnitConfig2 : activeConfigs) {
            if (customUnitConfig.configPath.equals(customUnitConfig2.configPath)) {
                return customUnitConfig2;
            }
        }
        for (CustomUnitConfig customUnitConfig3 : activeConfigs) {
            if (customUnitConfig.name.equals(customUnitConfig3.name)) {
                return customUnitConfig3;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: n */
    public static CustomUnitConfig findConfigByName(String str) {
        for (CustomUnitConfig customUnitConfig : activeConfigs) {
            if (str.equals(customUnitConfig.name)) {
                return customUnitConfig;
            }
        }
        for (CustomUnitConfig customUnitConfig2 : activeConfigs) {
            if (customUnitConfig2.autoTriggerAction.contains(str)) {
                return customUnitConfig2;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: E */
    public static String getAllUnitAndTriggerNames() {
        String str = VariableScope.nullOrMissingString;
        Iterator it = activeConfigs.iterator();
        while (it.hasNext()) {
            str = str + ((CustomUnitConfig) it.next()).name + ", ";
        }
        Iterator it2 = activeConfigs.iterator();
        while (it2.hasNext()) {
            Iterator it3 = ((CustomUnitConfig) it2.next()).autoTriggerAction.iterator();
            while (it3.hasNext()) {
                str = str + ((String) it3.next()) + ", ";
            }
        }
        return str;
    }

    /* JADX INFO: renamed from: F */
    public static void spawnOnNewMapAccordingToTeamColors() {
        GameEngine gameEngine = GameEngine.getInstance();
        for (CustomUnitConfig customUnitConfig : activeConfigs) {
            SpawnPointType spawnPointType = customUnitConfig.onNewMapSpawn;
            if (spawnPointType != null) {
                if (spawnPointType == SpawnPointType.emptyResourcePools_asNeutral || spawnPointType == SpawnPointType.emptyOrOccupiedResourcePools_asNeutral) {
                    for (Point point : gameEngine.tileMap.unitObjects) {
                        BaseUnit baseUnitA = customUnitConfig.createUnitInstance();
                        baseUnitA.setUnitTeam(PlayerTeam.TEAM_ALL);
                        gameEngine.tileMap.setCursorTileIndexFromTileIndex(point.worldX, point.worldY);
                        baseUnitA.posX = gameEngine.tileMap.cursorTileX;
                        baseUnitA.posY = gameEngine.tileMap.cursorTileY;
                        baseUnitA.posX += baseUnitA.getTileOffsetX();
                        baseUnitA.posY += baseUnitA.getTileOffsetY();
                        if (spawnPointType == SpawnPointType.emptyResourcePools_asNeutral && (baseUnitA instanceof OrderableUnit) && ((OrderableUnit) baseUnitA).hasBlockingUnitNearby((BaseUnit) null, (PlayerTeam) null)) {
                            baseUnitA.removeFromGame();
                        } else {
                            PlayerTeam.activateUnitForTeam(baseUnitA);
                        }
                    }
                } else if (spawnPointType == SpawnPointType.mapCenter_asNeutral || spawnPointType == SpawnPointType.mapCenter_eachActiveTeam) {
                    if (spawnPointType == SpawnPointType.mapCenter_asNeutral) {
                        BaseUnit baseUnitA2 = customUnitConfig.createUnitInstance();
                        baseUnitA2.setUnitTeam(PlayerTeam.TEAM_ALL);
                        gameEngine.tileMap.updateCursorTileIndexFromWorldPoint(gameEngine.tileMap.getWorldWidth() / 2.0f, gameEngine.tileMap.getWorldHeight() / 2.0f);
                        baseUnitA2.posX = gameEngine.tileMap.cursorTileX;
                        baseUnitA2.posY = gameEngine.tileMap.cursorTileY;
                        baseUnitA2.posX += baseUnitA2.getTileOffsetX();
                        baseUnitA2.posY += baseUnitA2.getTileOffsetY();
                        PlayerTeam.activateUnitForTeam(baseUnitA2);
                    }
                    if (spawnPointType == SpawnPointType.mapCenter_eachActiveTeam) {
                        for (PlayerTeam playerTeam : PlayerTeam.getTeams()) {
                            if (playerTeam.getUnitCount(true, false) > 0) {
                                BaseUnit baseUnitA3 = customUnitConfig.createUnitInstance();
                                baseUnitA3.setUnitTeam(playerTeam);
                                gameEngine.tileMap.updateCursorTileIndexFromWorldPoint(gameEngine.tileMap.getWorldWidth() / 2.0f, gameEngine.tileMap.getWorldHeight() / 2.0f);
                                baseUnitA3.posX = gameEngine.tileMap.cursorTileX;
                                baseUnitA3.posY = gameEngine.tileMap.cursorTileY;
                                baseUnitA3.posX += baseUnitA3.getTileOffsetX();
                                baseUnitA3.posY += baseUnitA3.getTileOffsetY();
                                PlayerTeam.activateUnitForTeam(baseUnitA3);
                            }
                        }
                    }
                } else if (spawnPointType == SpawnPointType.spawnPoint_eachActiveTeam) {
                    for (PlayerTeam playerTeam2 : PlayerTeam.getTeams()) {
                        if (playerTeam2.getUnitCount(true, false) > 0) {
                            PointF pointF = new PointF();
                            GameViewUtils.findTeamSpawnPoint(playerTeam2, pointF);
                            BaseUnit baseUnitA4 = customUnitConfig.createUnitInstance();
                            baseUnitA4.setUnitTeam(playerTeam2);
                            gameEngine.tileMap.updateCursorTileIndexFromWorldPoint(pointF.x, pointF.y);
                            baseUnitA4.posX = gameEngine.tileMap.cursorTileX;
                            baseUnitA4.posY = gameEngine.tileMap.cursorTileY;
                            baseUnitA4.posX += baseUnitA4.getTileOffsetX();
                            baseUnitA4.posY += baseUnitA4.getTileOffsetY();
                            PlayerTeam.activateUnitForTeam(baseUnitA4);
                        }
                    }
                } else {
                    GameEngine.logColored("onNewMapSpawn unhandled: " + customUnitConfig.onNewMapSpawn);
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static void validateUnitCompatibility(UnitCompatibilityReport report, HashMap<String, LanguageValue> map) throws ConfigValidationException {
        String str;
        ArrayList<LanguageValue> arrayList = new ArrayList();
        ArrayList<LanguageValue> arrayList2 = new ArrayList();
        if (!(report.modIdentifier == null)) {
            for (LanguageValue languageValue : map.values()) {
                if (languageValue.matchedCount == 0 && languageValue.mismatchCount == 0 && languageValue.missingCount > 0) {
                    arrayList.add(languageValue);
                } else if (languageValue.missingCount > 0 || languageValue.mismatchCount > 0) {
                    arrayList2.add(languageValue);
                }
            }
            String str2 = null;
            String str3 = VariableScope.nullOrMissingString;
            if (arrayList.size() > 0) {
                String str4 = VariableScope.nullOrMissingString;
                boolean z = true;
                for (LanguageValue languageValue2 : arrayList) {
                    if (z) {
                        z = false;
                    } else {
                        str4 = str4 + ", \n";
                    }
                    str4 = str4 + "'" + languageValue2.modIdentifier + "'";
                }
                String strTruncateWithEllipsis = Utility.truncateWithEllipsis(str4, 200);
                if (arrayList.size() == 1) {
                    str2 = "Missing 1 mod.";
                    str = "Missing mod: '" + ((LanguageValue) arrayList.get(0)).modIdentifier + "'";
                } else {
                    str2 = "Missing " + arrayList.size() + " mods";
                    str = "missing mods: " + strTruncateWithEllipsis;
                }
                str3 = str + "\n Required by this server.";
                if (arrayList2.size() > 0) {
                    str3 = str3 + "\n and " + arrayList2.size() + " mods are different.";
                }
            } else if (arrayList2.size() > 0) {
                String str5 = VariableScope.nullOrMissingString;
                boolean z2 = true;
                for (LanguageValue languageValue3 : arrayList2) {
                    if (z2) {
                        z2 = false;
                    } else {
                        str5 = str5 + ", \n";
                    }
                    str5 = str5 + "'" + languageValue3.modIdentifier + "'";
                }
                str2 = "Different mod data.";
                str3 = "Different mod data for: " + Utility.truncateWithEllipsis(str5, 200) + " \n Check these mods are the same version as the server you are connecting to.";
            } else {
                GameEngine.log("Skipping nice message: completelyMissedMods:" + arrayList.size() + " differentMods:" + arrayList2.size());
            }
            if (str2 != null) {
                ConfigValidationException configValidationException = new ConfigValidationException(str3, VariableScope.nullOrMissingString);
                configValidationException.a = str2;
                throw configValidationException;
            }
        }
        String str6 = "from internal units";
        if (report.modIdentifier != null) {
            str6 = "from mod:'" + report.modIdentifier + "'";
        }
        ModInfo modByName = GameEngine.getInstance().modManager.getModByName(report.modIdentifier);
        if (modByName != null) {
            if (!modByName.isEnabled()) {
                str6 = str6 + " (You seem to have this mod but it is not enabled)";
            } else {
                str6 = str6 + " (You seem to have this mod but it might be a different version)";
            }
        }
        if (report.clientChecksum == -1) {
            throw new ConfigValidationException("The server requires the unit:" + report.unitName + " that was not found " + str6, VariableScope.nullOrMissingString);
        }
        throw new ConfigValidationException("Found unit:" + report.unitName + " but it does not match the server's copy " + str6, "checksum c:" + report.clientChecksum + " s:" + report.serverChecksum);
    }

    /* JADX INFO: renamed from: a */
    AnimationConfig findAnimationForAction(CustomUnitAction customUnitAction) {
        for (AnimationConfig animationConfig : this.animations) {
            if (animationConfig.containsAction(customUnitAction)) {
                return animationConfig;
            }
        }
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    public boolean isAvailableInDemo() {
        return this.availableInDemo;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: w */
    public boolean isLocked() {
        if (this.isLockedIfGameModeNoNuke) {
            GameEngine gameEngine = GameEngine.getInstance();
            if (gameEngine.isInGameOrLobby() && gameEngine.networkEngine.roomSettings.noNukes) {
                return true;
            }
        }
        return this.isLocked;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: a */
    public BaseUnit createUnitInstance() {
        return createCustomUnit(false, this);
    }

    /* JADX INFO: renamed from: a */
    public BaseUnit createCustomUnit(boolean z) {
        return createCustomUnit(z, this);
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: c */
    public int getPriceCredits() {
        return this.price.getCredits();
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: u */
    public UnitPrice getPrice() {
        return this.price;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    public boolean isBuildingUnit() {
        return this.isBuildingUnit;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: B */
    public UnitPrice getStreamingCost() {
        return this.streamingCost;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: d */
    public UnitPrice getPriceForLevel(int i) {
        return this.price;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: D */
    public float getBuildSpeed() {
        return this.buildSpeed;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: g */
    public int getTechLevel() {
        return this.techLevel;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: o */
    public UnitMovementType getMovementType() {
        return this.movementType;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: e */
    public String getUnitName() {
        if (this.localeReloadCount != com.corrodinggames.rts.gameFramework.local.Locale.reloadCount || this.cachedUnitName == null) {
            this.localeReloadCount = com.corrodinggames.rts.gameFramework.local.Locale.reloadCount;
            String strResolveText = this.displayText != null ? this.displayText.resolveText() : this.name;
            String str = this.name;
            if (this.displayLocaleKey != null) {
                str = this.displayLocaleKey;
            }
            this.cachedUnitName = com.corrodinggames.rts.gameFramework.local.Locale.getFormattedString("units." + str + ".name", strResolveText, new Object[0]);
        }
        return this.cachedUnitName;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: q */
    public PlacementRules getPlacementRules() {
        return this.customUnitMetadata;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: f */
    public String getUnitDescription() {
        if (this.localeReloadCount != com.corrodinggames.rts.gameFramework.local.Locale.reloadCount || this.cachedDescription == null) {
            this.localeReloadCount = com.corrodinggames.rts.gameFramework.local.Locale.reloadCount;
            String strResolveText = this.displayDescription != null ? this.displayDescription.resolveText() : this.name;
            String str = this.name;
            if (this.displayLocaleKey != null) {
                str = this.displayLocaleKey;
            }
            this.cachedDescription = com.corrodinggames.rts.gameFramework.local.Locale.getFormattedString("units." + str + ".description", strResolveText, new Object[0]);
        }
        return this.cachedDescription;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: h */
    public void rebuildActionLists() {
        this.actionIdCache = null;
        this.specialActionLists = new UnitContainer[3];
        for (int i = 1; i <= 3; i++) {
            UnitContainer unitContainer = new UnitContainer();
            addEditorActionsForUnit(unitContainer.a, i);
            this.specialActionLists[i - 1] = unitContainer;
        }
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: k */
    public boolean isIgnoredInUnitCount() {
        return this.ignoreInUnitCapCalculation;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: m */
    public boolean canUnitAttack() {
        return this.useAsBuilder;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: n */
    public boolean isHarvester() {
        return this.useAsHarvester;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: l */
    public boolean canMove() {
        return this.isBuilder;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: p */
    public boolean placeOnlyOnResourcePool() {
        return this.placeOnlyOnResPool;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: b */
    public int getPriceCreditsForLevel(int i) {
        return getPriceCredits();
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: d */
    public SelectUnitTypeAction getSelectUnitTypeAction() {
        return this.selectUnitTypeAction;
    }

    /* JADX INFO: renamed from: a */
    public UnitTypeReference createUnitTypeReference(String str, String str2, String str3) {
        if (str == null) {
            return null;
        }
        UnitTypeReference unitTypeReference = new UnitTypeReference();
        unitTypeReference.configKey = str2;
        unitTypeReference.sectionName = str3;
        unitTypeReference.unitTypeName = str;
        this.unitTypeReferences.add(unitTypeReference);
        return unitTypeReference;
    }

    /* JADX INFO: renamed from: b */
    public CustomUnitProjectileReference createProjectileReference(String str, String str2, String str3) {
        CustomUnitProjectileReference customUnitProjectileReference = new CustomUnitProjectileReference();
        customUnitProjectileReference.configKey = str2;
        customUnitProjectileReference.sectionName = str3;
        customUnitProjectileReference.unitTypeName = "(known unit:)" + getUnitTypeDescriptionShort();
        customUnitProjectileReference.unitType = this;
        customUnitProjectileReference.presetUnitType = true;
        customUnitProjectileReference.projectileName = str;
        this.unitTypeReferences.add(customUnitProjectileReference);
        return customUnitProjectileReference;
    }

    /* JADX INFO: renamed from: c */
    public CustomUnitActionHandler addActionHandler(String str, String str2, String str3) {
        if (str == null || str.trim().equals(VariableScope.nullOrMissingString)) {
            return null;
        }
        CustomUnitActionHandler customUnitActionHandler = new CustomUnitActionHandler();
        customUnitActionHandler.actionName = str2;
        customUnitActionHandler.actionDescription = str3;
        for (String str4 : Utility.splitByChar(str, ',')) {
            customUnitActionHandler.actionNames.add(str4.trim());
        }
        this.actionHandlers.add(customUnitActionHandler);
        return customUnitActionHandler;
    }

    /* JADX INFO: renamed from: a */
    public static UnitTypeReference createReferenceForUnitType(UnitType unitType) {
        if (unitType == null) {
            return null;
        }
        UnitTypeReference unitTypeReference = new UnitTypeReference();
        unitTypeReference.configKey = "known";
        unitTypeReference.unitType = unitType;
        unitTypeReference.presetUnitType = true;
        return unitTypeReference;
    }

    /* JADX INFO: renamed from: c */
    public static CustomUnitConfig getConfigByUnitTypeId(int i) {
        int i2;
        if (i >= 100 && (i2 = i - 100) < configsById.size()) {
            return (CustomUnitConfig) configsById.get(i2);
        }
        return null;
    }

    /* JADX INFO: renamed from: s */
    public static ArrayList getAllCustomUnitTypeIds() {
        ArrayList arrayList = new ArrayList();
        int i = 100;
        for (CustomUnitConfig customUnitConfig : configsById) {
            arrayList.add(Integer.valueOf(i));
            i++;
        }
        return arrayList;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: x */
    public AnimationSet getAnimationSet() {
        return this.tags;
    }

    /* JADX INFO: renamed from: e */
    public TurretConfig findProjectileConfigByName(String str) {
        for (TurretConfig turretConfig : this.projectileConfigs) {
            if (turretConfig.name.equalsIgnoreCase(str)) {
                return turretConfig;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: f */
    public CustomProjectileTemplate findProjectileTemplateByName(String str) {
        for (CustomProjectileTemplate customProjectileTemplate : this.projectileTemplates) {
            if (customProjectileTemplate.projectileName.equalsIgnoreCase(str)) {
                return customProjectileTemplate;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: g */
    public CustomActionDef findCustomActionDefByDisplayName(String str) {
        for (CustomActionDef customActionDef : this.customActionDefs) {
            if (customActionDef.displayName != null && customActionDef.displayName.equalsIgnoreCase(str)) {
                return customActionDef;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public void addEditorActionsForUnit(ArrayList arrayList, int i) {
        if (this.maxTransportingUnits != 0 && this.transportUnitsAddUnloadOption) {
            arrayList.add(HovercraftUnit.i);
            arrayList.add(HovercraftUnit.j);
        }
    }

    /* JADX INFO: renamed from: a */
    public void addOnCreateListener(CustomUnitRenderHook customUnitRenderHook) {
        if (!this.onCreateListeners.contains(customUnitRenderHook)) {
            this.onCreateListeners.add(customUnitRenderHook);
        }
    }

    /* JADX INFO: renamed from: b */
    public void addOnDestroyListener(CustomUnitRenderHook customUnitRenderHook) {
        if (!this.onDestroyListeners.contains(customUnitRenderHook)) {
            this.onDestroyListeners.add(customUnitRenderHook);
        }
    }

    /* JADX INFO: renamed from: a */
    public void recordCreditResourceUsage(UnitPrice unitPrice) {
        if (unitPrice != null && unitPrice.credits != 0) {
            if (this.debugCreditResourceUsage) {
                GameEngine.logWarningAndStack("usesCreditResources:" + unitPrice);
            }
            this.hasCreditResourceCost = true;
        }
    }

    /* JADX INFO: renamed from: i */
    public AttachmentSlotDefinition findEnergyTransferRuleByName(String str) {
        for (AttachmentSlotDefinition attachmentSlotDefinition : this.attachmentSlotDefinitions) {
            if (attachmentSlotDefinition.getSlotName().equalsIgnoreCase(str)) {
                return attachmentSlotDefinition;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: j */
    public Resource findOrCreateCustomResource(String str) {
        Resource resourceA = Resource.getByName(str);
        if (resourceA != null) {
            return resourceA;
        }
        return findCustomResourceInList(str);
    }

    /* JADX INFO: renamed from: k */
    public Resource findCustomResourceInList(String str) {
        for (ResourceDefinition resourceDefinition : this.customResourcesList) {
            if (resourceDefinition.name.equalsIgnoreCase(str)) {
                return resourceDefinition.resource;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public ResourceDefinition findResourceDefinition(Resource resource) {
        for (ResourceDefinition resourceDefinition : this.customResourcesList) {
            if (resourceDefinition.resource == resource) {
                return resourceDefinition;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public AnimationTrackingEntry findAnimationChannel(AnimationTag animationTag) {
        for (AnimationTrackingEntry animationTrackingEntry : this.animationChannels) {
            if (animationTrackingEntry.animationTag == animationTag) {
                return animationTrackingEntry;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: l */
    public AnimationTrackingEntry findAnimationChannelByTagName(String str) {
        for (AnimationTrackingEntry animationTrackingEntry : this.animationChannels) {
            if (animationTrackingEntry.animationTag.tagName.equals(str)) {
                return animationTrackingEntry;
            }
        }
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: y */
    public boolean hasCreditResourceCost() {
        return this.hasCreditResourceCost;
    }

    /* JADX INFO: renamed from: t */
    public String getOwningModDisplayTitle() {
        if (this.modInfo != null) {
            return this.modInfo.getDisplayTitle();
        }
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: a */
    public ArrayList<AbstractUnitAction> getActionsForLevel(int i) {
        if (this.specialActionLists == null) {
            GameEngine gameEngine = GameEngine.getInstance();
            throw new RuntimeException("specialActionLists==null for:" + this.name + " t:" + i + " networked:" + gameEngine.isNetworkConnected() + " replay:" + gameEngine.replayEngine.isReplaying() + " sandbox:" + gameEngine.isGameStarted + " active: " + activeConfigs.contains(this));
        }
        return this.specialActionLists[i - 1].a;
    }

    /* JADX INFO: renamed from: b */
    public int findLegConfigIndex(String str) {
        String strLoadData = normalizeLimbName(str);
        GameEngine.log("name:" + strLoadData);
        for (int i = 0; i < this.legConfig.length; i++) {
            GameEngine.log("checking:" + this.legConfig[i].legName);
            if (strLoadData.equals(this.legConfig[i].legName)) {
                GameEngine.log("got");
                return i;
            }
        }
        return -1;
    }

    /* JADX INFO: renamed from: r */
    public void rebuildActionIdCache() {
        ArrayList arrayListA = getActionsForLevel(this.techLevel);
        if (arrayListA.size() > 4) {
            this.actionIdCache = new HashMap();
            int size = arrayListA.size();
            for (int i = 0; i < size; i++) {
                AbstractUnitAction abstractUnitAction = (AbstractUnitAction) arrayListA.get(i);
                if (this.actionIdCache.get(abstractUnitAction.getActionId()) == null) {
                    this.actionIdCache.put(abstractUnitAction.getActionId(), abstractUnitAction);
                }
            }
        }
    }

    /* JADX INFO: renamed from: b */
    public void addRelatedUnit(UnitType unitType) {
        if (!this.relatedUnits.contains(unitType) && unitType != this) {
            this.relatedUnits.add(unitType);
        }
        if (unitType instanceof CustomUnitConfig) {
            for (UnitType unitType2 : ((CustomUnitConfig) unitType).relatedUnits) {
                if (!this.relatedUnits.contains(unitType2) && unitType != this) {
                    this.relatedUnits.add(unitType2);
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public AbstractUnitAction findActionById(ActionId actionId) {
        if (this.actionIdCache != null) {
            return (AbstractUnitAction) this.actionIdCache.get(actionId);
        }
        ArrayList arrayListA = getActionsForLevel(this.techLevel);
        int size = arrayListA.size();
        for (int i = 0; i < size; i++) {
            AbstractUnitAction abstractUnitAction = (AbstractUnitAction) arrayListA.get(i);
            if (abstractUnitAction.matchesActionId(actionId)) {
                return abstractUnitAction;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: A */
    public static void load() {
        for (BaseUnit baseUnit : BaseUnit.getGlobalUnitList()) {
            if (baseUnit instanceof CustomUnit) {
                CustomUnit customUnit = (CustomUnit) baseUnit;
                CustomUnitConfig customUnitConfig = customUnit.unitConfig;
                if (!activeConfigs.contains(customUnitConfig)) {
                    CustomUnitConfig customUnitConfigA = findActiveConfig(customUnitConfig);
                    if (customUnitConfigA == null) {
                        customUnitConfigA = instance;
                    }
                    if (customUnitConfigA != null) {
                        customUnit.changeUnitConfig(customUnitConfigA, false, true);
                    }
                }
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: i */
    public String getUnitTypeDescriptionShort() {
        return this.name;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: v */
    public String getUnitTypeId() {
        return this.name;
    }

    /* JADX INFO: renamed from: a */
    public Texture loadTexture(IniFile iniFile, String str, String str2, boolean z) {
        return loadTexture(this.resourceLoadPath, iniFile.getString(str, str2, (String) null), z, str, str2);
    }

    /* JADX INFO: renamed from: a */
    public Texture loadTexture(String str, String str2, boolean z, String str3, String str4) {
        return CustomUnitConfigParser.cacheTexture(str, str2, z, this, str3, str4);
    }

    /* JADX INFO: renamed from: m */
    public static UnitType findUnitTypeByShortName(String str) {
        for (UnitType unitType : unitTypeOverrides.keySet()) {
            if (unitType.getUnitTypeDescriptionShort().equals(str)) {
                return (UnitType) unitTypeOverrides.get(unitType);
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: c */
    public static UnitType getUnitTypeOverride(UnitType unitType) {
        return (UnitType) unitTypeOverrides.get(unitType);
    }

    /* JADX INFO: renamed from: h */
    public AbstractUnitAction findCustomActionByDisplayName(String str) {
        for (AbstractUnitAction abstractUnitAction : getActionsForLevel(this.techLevel)) {
            if (abstractUnitAction instanceof CustomAction) {
                CustomAction customAction = (CustomAction) abstractUnitAction;
                if (customAction.actionDef.displayName.equalsIgnoreCase(str)) {
                    return customAction;
                }
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public Texture[] createTeamColoredTextures(Texture texture, ColorMode colorMode) {
        boolean z = false;
        if ((this.modInfo != null || this.isBug) && !GameEngine.getInstance().settingsEngine.disableModLazyLoad) {
            z = true;
        }
        if ((this.stayNeutral && this.createNeutral) || this.createOnAggressiveTeam) {
            z = true;
        }
        Texture[] teamColorTextures = PlayerTeam.getTeamColorTextures(texture, colorMode, z);
        for (int i = 0; i < teamColorTextures.length; i++) {
            if (z && this.modInfo != null && this.isBug && i == 1) {
                teamColorTextures[i].w();
            }
        }
        CustomUnitConfigParser.trackImageMemoryForTextures(teamColorTextures);
        return teamColorTextures;
    }

    /* JADX INFO: renamed from: a */
    public static CustomUnit createCustomUnit(boolean z, CustomUnitConfig customUnitConfig) {
        return new CustomUnit(z, customUnitConfig);
    }

    /* JADX INFO: renamed from: o */
    public void registerConfigWatcher(String str) {
        if (RwmodFileLoader.isRwmodPath(str)) {
            return;
        }
        this.fileWatchers.add(new FileWatcher(str));
    }

    /* JADX INFO: renamed from: p */
    public void throwConfigError(String str) {
        CustomUnitConfigParser.reportUnitLoadErrorForType(getUnitTypeDescriptionShort(), new ConfigParseException(str), this);
    }

    /* JADX INFO: renamed from: q */
    public void logWarning(String str) {
        String str2 = "Warning (on " + getConfigDisplayPath() + "): " + str;
        GameEngine.logColored(str2);
        this.warnings.add(str);
        if (this.modInfo == null) {
            GameEngine.getInstance().alert(str2, 1);
            if (GameEngine.isAutomatedTestMode) {
                GameEngine.log("Crashing on allowed unit warning because automated testing is active");
                throw new RuntimeException(str2);
            }
        }
    }

    /* JADX INFO: renamed from: r */
    public void logWarningToMod(String str) {
        String str2 = "Warning (on " + getConfigDisplayPath() + "): " + str;
        GameEngine.logColored(str2);
        this.warnings.add(str);
        if (this.modInfo == null) {
            GameEngine.getInstance().alert(str2, 1);
            if (GameEngine.isAutomatedTestMode) {
                GameEngine.log("Crashing on allowed unit warning because automated testing is active");
                throw new RuntimeException(str2);
            }
            return;
        }
        this.modInfo.addWarning(str2);
    }

    /* JADX INFO: renamed from: a */
    public Texture loadTexture(IniFile iniFile, String str, String str2) {
        return loadTexture(iniFile, str, str2, this.imageSmoothing);
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: z */
    public Texture getBuildIconTexture() {
        return this.icon_build;
    }

    @Override // com.corrodinggames.rts.game.units.UnitType
    /* JADX INFO: renamed from: a */
    public int getExtraBuildRange(BaseUnit baseUnit) {
        int i = 0;
        if (this.extraBuildRangeWhenBuildingThis > 0.0f) {
            return (int) this.extraBuildRangeWhenBuildingThis;
        }
        if (this.placeOnlyOnResPool && this.isBuildingUnit && baseUnit.getBaseBuildRange() < 20) {
            i = 0 + 17;
        }
        return i;
    }

    /* JADX INFO: renamed from: a */
    public void checkModMinVersion(String str, int i, String str2, String str3) throws ConfigParseException {
        if (this.modInfo == null || this.modInfo.customUnitCount >= i || !this.modInfo.dataRefreshed) {
            return;
        }
        if (this.modInfo.minVersion == null) {
            throw new ConfigParseException("[" + str2 + "] minVersion of " + str + " is required to be set in mod-info.txt at the root of this mod to use " + str3);
        }
        try {
            ModManager.checkVersion(str, this.modInfo.minVersion);
            this.modInfo.customUnitCount = i;
        } catch (ConfigParseException e) {
            throw new ConfigParseException("[" + str2 + "]" + str3 + " " + e.getMessage() + " to be set as minVersion in mod-info.txt");
        }
    }

    /* JADX INFO: renamed from: s */
    public static UnitType getUnitTypeByName(String str) {
        return getUnitTypeByName(str, true);
    }

    /* JADX INFO: renamed from: a */
    public static UnitType getUnitTypeByName(String str, boolean z) {
        UnitType unitTypeByNameWithBoolean = UnitTypeEnum.getUnitTypeByNameWithBoolean(str, z);
        if (unitTypeByNameWithBoolean == UnitTypeEnum.editorOrBuilder) {
            return UnitTypeEnum.builder;
        }
        return unitTypeByNameWithBoolean;
    }
}
