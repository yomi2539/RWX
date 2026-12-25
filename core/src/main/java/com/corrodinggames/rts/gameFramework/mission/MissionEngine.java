package com.corrodinggames.rts.gameFramework.mission;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.ai.AIController;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.map.MapObject;
import com.corrodinggames.rts.game.map.MapObjectLayer;
import com.corrodinggames.rts.game.units.*;
import com.corrodinggames.rts.game.units.buildings.CommandCenter;
import com.corrodinggames.rts.game.units.buildings.ResourceExtractor;
import com.corrodinggames.rts.game.units.buildings.turrets.TurretFactory;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.LocaleString;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Serializable;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.effects.EffectManager;
import com.corrodinggames.rts.gameFramework.effects.SpriteSheet;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import io.github.rwx.geometry.PointF;
import io.github.rwx.mod.impl.MissionHooks;
import io.github.rwx.render.canvas.Paint;
import io.github.rwx.render.canvas.Typeface;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/f.class */
public class MissionEngine extends Serializable {
    /* JADX INFO: renamed from: a */
    public static boolean mapDebug = false;
    /* JADX INFO: renamed from: b */
    int lastSaveTime;
    /* JADX INFO: renamed from: c */
    int lastAutosaveTime;
    /* JADX INFO: renamed from: d */
    PlayerTeam team3;
    /* JADX INFO: renamed from: e */
    WaveSpawnMode waveSpawnMode;
    /* JADX INFO: renamed from: h */
    public LocaleString introText;
    /* JADX INFO: renamed from: i */
    boolean hasMapText;
    /* JADX INFO: renamed from: j */
    boolean showIntro;
    /* JADX INFO: renamed from: k */
    public boolean isSurvival;
    /* JADX INFO: renamed from: l */
    public boolean survivalWavesClassic;
    /* JADX INFO: renamed from: m */
    boolean isDefeatWave;
    /* JADX INFO: renamed from: n */
    boolean isSkirmish;
    /* JADX INFO: renamed from: o */
    boolean shareFogWithAllies;
    /* JADX INFO: renamed from: p */
    boolean isTutorial;
    /* JADX INFO: renamed from: q */
    public boolean hasCameraStartMarker;
    /* JADX INFO: renamed from: E */
    public Paint waveBannerTitlePaint;
    /* JADX INFO: renamed from: F */
    public Paint waveBannerTextPaint;
    /* JADX INFO: renamed from: G */
    public Paint waveCountdownTitlePaint;
    /* JADX INFO: renamed from: H */
    public Paint waveCountdownTextPaint;
    /* JADX INFO: renamed from: N */
    public boolean usesWaveList;
    /* JADX INFO: renamed from: f */
    WaveSpawnMode defeatWaveMode = WaveSpawnMode.allUnitsAndBuildings;
    /* JADX INFO: renamed from: g */
    public ArrayList objectives = new ArrayList();
    /* JADX INFO: renamed from: r */
    public int waveNumber = 0;
    /* JADX INFO: renamed from: s */
    String waveBannerText = null;
    /* JADX INFO: renamed from: t */
    String nextWaveText = null;
    /* JADX INFO: renamed from: u */
    int waveStep = 0;
    /* JADX INFO: renamed from: v */
    int waveUnitCount = 2;
    /* JADX INFO: renamed from: w */
    int waveTier = 1;
    int x = 0;
    /* JADX INFO: renamed from: y */
    public int aiDifficulty = 0;
    /* JADX INFO: renamed from: z */
    float waveCountdown = 3000.0f;
    /* JADX INFO: renamed from: A */
    float waveBannerTimer = 0.0f;
    float B = 0.0f;
    MissionMode C = MissionMode.normal;
    /* JADX INFO: renamed from: D */
    ArrayList attackPoints = new ArrayList();
    final boolean I = true;
    /* JADX INFO: renamed from: J */
    public ArrayList<MapTrigger> triggers = new ArrayList();
    /* JADX INFO: renamed from: K */
    PointF foundPoint = new PointF();
    /* JADX INFO: renamed from: L */
    int cameraPanIndex = 0;
    /* JADX INFO: renamed from: M */
    float cameraPanTimer = 0.0f;
    /* JADX INFO: renamed from: O */
    public ArrayList waves = new ArrayList();
    /* JADX INFO: renamed from: P */
    PointF waveSpawnPoint = new PointF();
    /* JADX INFO: renamed from: Q */
    boolean spawnLocked = false;
    /* JADX INFO: renamed from: R */
    boolean hasSpawnPoint = false;
    /* JADX INFO: renamed from: S */
    ArrayList spawnerPool = new ArrayList();
    /* JADX INFO: renamed from: T */
    ArrayList bossSpawnerPool = new ArrayList();

    /* JADX INFO: renamed from: a */
    public void reportWarning(String str) {
        GameEngine.log("MissionEngine", "Map warning: " + str);
        NetworkEngine.a((String) null, "Map error: " + str);
    }

    @Override // com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeBoolean(this.showIntro);
        gameOutputStream.writeInt(this.waveNumber);
        gameOutputStream.writeInt(this.waveStep);
        gameOutputStream.writeInt(this.waveUnitCount);
        gameOutputStream.writeInt(this.waveTier);
        gameOutputStream.writeInt(this.x);
        gameOutputStream.writeFloat(this.waveCountdown);
        gameOutputStream.writeFloat(this.waveBannerTimer);
        gameOutputStream.writeFloat(this.B);
        gameOutputStream.writeBoolean(this.isDefeatWave);
        gameOutputStream.writeInt(6);
        gameOutputStream.writeInt(this.triggers.size());
        for (MapTrigger mapTrigger : this.triggers) {
            gameOutputStream.writeStringUTF(mapTrigger.uniqueId);
            gameOutputStream.writeBoolean(mapTrigger.isActive);
            gameOutputStream.writeInt(mapTrigger.activationTime);
            gameOutputStream.writeInt(mapTrigger.l);
            gameOutputStream.writeBoolean(mapTrigger.hasCompleted);
            gameOutputStream.writeInt(mapTrigger.warmupStartTime);
        }
        gameOutputStream.writeInt(this.aiDifficulty);
        gameOutputStream.writeBoolean(this.survivalWavesClassic);
        MissionHooks.writeState(this, gameOutputStream);
    }

    /* JADX INFO: renamed from: a */
    public void read(GameInputStream gameInputStream) throws IOException {
        this.showIntro = gameInputStream.readBoolean();
        this.waveNumber = gameInputStream.readInt();
        this.waveStep = gameInputStream.readInt();
        this.waveUnitCount = gameInputStream.readInt();
        this.waveTier = gameInputStream.readInt();
        this.x = gameInputStream.readInt();
        this.waveCountdown = gameInputStream.readFloat();
        this.waveBannerTimer = gameInputStream.readFloat();
        this.B = gameInputStream.readFloat();
        this.isDefeatWave = gameInputStream.readBoolean();
        int i = gameInputStream.readInt();
        if (i >= 1) {
            int i2 = gameInputStream.readInt();
            for (int i3 = 0; i3 < i2; i3++) {
                String utf = gameInputStream.readUTF();
                boolean z = gameInputStream.readBoolean();
                int i4 = 0;
                int i5 = 0;
                boolean z2 = false;
                int i6 = 0;
                if (i >= 2) {
                    i4 = gameInputStream.readInt();
                    i5 = gameInputStream.readInt();
                }
                if (i >= 3) {
                    z2 = gameInputStream.readBoolean();
                }
                if (i >= 4) {
                    i6 = gameInputStream.readInt();
                }
                MapTrigger mapTriggerE = findTriggerByUniqueId(utf);
                if (mapTriggerE == null) {
                    GameEngine.logColored("MissionEngine:readIn: Could not find saved trigger:" + utf + " for de/activation");
                } else {
                    mapTriggerE.isActive = z;
                    mapTriggerE.activationTime = i4;
                    mapTriggerE.l = i5;
                    mapTriggerE.hasCompleted = z2;
                    mapTriggerE.warmupStartTime = i6;
                }
            }
        }
        if (i >= 5) {
            this.aiDifficulty = gameInputStream.readInt();
        }
        if (i >= 6) {
            this.survivalWavesClassic = gameInputStream.readBoolean();
        } else {
            this.survivalWavesClassic = true;
        }
        MissionHooks.readState(this, gameInputStream);
    }

    /* JADX INFO: renamed from: b */
    public void logTrigger(String str) {
        GameEngine.log("MissionEngine:triggerLog", str);
    }

    /* JADX INFO: renamed from: a */
    public boolean isSkirmish() {
        return this.isSkirmish;
    }

    /* JADX INFO: renamed from: b */
    public boolean shareFogWithAllies() {
        return this.shareFogWithAllies;
    }

    /* JADX INFO: renamed from: c */
    public void updateObjectives() {
        for (MapTrigger mapTrigger : this.triggers) {
            if (mapTrigger.triggerType == TriggerType.objective) {
                boolean z = false;
                Iterator it = this.objectives.iterator();
                while (it.hasNext()) {
                    if (((TriggerWrapper) it.next()).trigger == mapTrigger) {
                        z = true;
                    }
                }
                if (!z) {
                    TriggerWrapper triggerWrapper = new TriggerWrapper();
                    triggerWrapper.trigger = mapTrigger;
                    this.objectives.add(triggerWrapper);
                    GameEngine.log("Found objective: " + triggerWrapper.getResolvedText());
                }
            }
        }
    }

    /* JADX INFO: renamed from: c */
    public static void reportError(String str) {
        GameEngine.getInstance();
        GameEngine.log("MissionEngine", str);
        NetworkEngine.reportDesync(str);
    }

    /* JADX INFO: renamed from: d */
    public MapTrigger findTriggerByRawId(String str) {
        String strTrim = str.trim();
        for (MapTrigger mapTrigger : this.triggers) {
            if (mapTrigger.rawId != null && mapTrigger.rawId.equalsIgnoreCase(strTrim)) {
                return mapTrigger;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: e */
    public MapTrigger findTriggerByUniqueId(String str) {
        String strTrim = str.trim();
        for (MapTrigger mapTrigger : this.triggers) {
            if (mapTrigger.uniqueId.equalsIgnoreCase(strTrim)) {
                return mapTrigger;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: f */
    public PointF findPoint(String str) {
        MapObjectLayer mapObjectLayer = GameEngine.getInstance().tileMap.objectsLayer;
        if (mapObjectLayer != null) {
            for (MapObject mapObject : mapObjectLayer.mapObjects) {
                if ("point".equalsIgnoreCase(mapObject.type) && mapObject.normalizedName != null && mapObject.normalizedName.equalsIgnoreCase(str)) {
                    this.foundPoint.a(mapObject.x, mapObject.y);
                    return this.foundPoint;
                }
            }
            return null;
        }
        return null;
    }

    private boolean hasActiveModMissionMode() {
        return MissionHooks.hasMode(this);
    }

    /* JADX INFO: renamed from: a */
    public void loadMap(final boolean boolean1) throws MapLoadException {
        final GameEngine instance = GameEngine.getInstance();
        MissionHooks.reset(this);
        this.hasCameraStartMarker = false;
        this.lastSaveTime = instance.gameTimeMillis - 1000;
        this.lastAutosaveTime = instance.gameTimeMillis - 1000;
        (this.waveBannerTitlePaint = new Paint()).a(255, 255, 255, 255);
        this.waveBannerTitlePaint.a(true);
        this.waveBannerTitlePaint.a(Paint.Align.CENTER);
        this.waveBannerTitlePaint.a(Typeface.a(Typeface.c, 1));
        instance.updatePaintTextSize(this.waveBannerTitlePaint, 24.0f);
        (this.waveCountdownTitlePaint = new Paint()).a(255, 255, 255, 255);
        this.waveCountdownTitlePaint.a(true);
        this.waveCountdownTitlePaint.a(Paint.Align.CENTER);
        instance.updatePaintTextSize(this.waveCountdownTitlePaint, 18.0f);
        (this.waveCountdownTextPaint = new Paint()).a(255, 255, 255, 255);
        this.waveCountdownTextPaint.a(true);
        this.waveCountdownTextPaint.a(Paint.Align.CENTER);
        instance.updatePaintTextSize(this.waveCountdownTextPaint, 14.0f);
        (this.waveBannerTextPaint = new Paint()).a(this.waveCountdownTextPaint);
        instance.updatePaintTextSize(this.waveBannerTextPaint, 18.0f);
        this.showIntro = true;
        boolean b = false;
        MapObject objectByName = null;
        if (instance.tileMap.objectsLayer == null) {
            GameEngine.log("MissionEngine", "Error: 'triggers' object layer is missing from this map");
            b = true;
        } else {
            objectByName = instance.tileMap.objectsLayer.findObjectByName("map_info");
        }
        if (objectByName == null) {
            GameEngine.log("MissionEngine", "Error: map_info is missing from this map");
            b = true;
        }
        if (objectByName != null && objectByName.getDescription("type") == null) {
            this.reportWarning("type is missing from map_info");
            b = true;
        }
        if (b) {
            GameEngine.log("MissionEngine", "Defaulting to skirmish");
            this.isSkirmish = true;
            this.waveSpawnMode = WaveSpawnMode.noConstructionOrTech;
            return;
        }
        final boolean modModeMap = MissionHooks.validateMap(objectByName);
        this.isSurvival = "survival".equalsIgnoreCase(objectByName.getDescription("type"));
        if (this.isSurvival) {
            this.survivalWavesClassic = "true".equalsIgnoreCase(objectByName.getDescription("survivalWavesClassic"));
            if (this.survivalWavesClassic) {
                GameEngine.log("Classic survial waves selected");
            }
            this.initDefaultSpawners();
            this.isTutorial = false;
            this.aiDifficulty = instance.settingsEngine.aiDifficulty;
            if (!this.survivalWavesClassic) {
                this.waveCountdown = 1200.0f;
                if (this.aiDifficulty < 0) {
                    this.waveCountdown = 3000.0f;
                }
            } else {
                this.waveCountdown = 3000.0f;
            }
        }
        final String description = objectByName.getDescription("survivalWaves");
        if (description != null) {
            this.loadSurvivalWaves(description);
        }
        final String description2 = objectByName.getDescription("startWithMusic");
        if (description2 != null) {
            instance.musicManager.playMusic(description2);
        }
        this.isSkirmish = "skirmish".equalsIgnoreCase(objectByName.getDescription("type"));
        if (this.isSkirmish) {
            this.waveSpawnMode = WaveSpawnMode.noConstructionOrTech;
        }
        this.shareFogWithAllies = "true".equalsIgnoreCase(objectByName.getDescription("shareFogWithAllies"));
        final String description3 = objectByName.getDescription("winCondition");
        if (description3 == null && !this.isSkirmish && !modModeMap) {
            throw new MapLoadException("win condition not set");
        }
        if (description3 != null) {
            if (description3.equalsIgnoreCase("none")) {
                this.waveSpawnMode = WaveSpawnMode.none;
            } else if (description3.equalsIgnoreCase("allUnitsAndBuildings")) {
                this.waveSpawnMode = WaveSpawnMode.allUnitsAndBuildings;
            } else if (description3.equalsIgnoreCase("allBuildings")) {
                this.waveSpawnMode = WaveSpawnMode.allBuildings;
            } else if (description3.equalsIgnoreCase("mainBuilings")) {
                this.waveSpawnMode = WaveSpawnMode.mainBuildings;
            } else if (description3.equalsIgnoreCase("mainBuildings")) {
                this.waveSpawnMode = WaveSpawnMode.mainBuildings;
            } else if (description3.equalsIgnoreCase("commandCenter")) {
                this.waveSpawnMode = WaveSpawnMode.commandCenter;
            } else {
                if (!description3.equalsIgnoreCase("requiredObjectives")) {
                    throw new MapLoadException("unknown win condition:" + description3);
                }
                this.waveSpawnMode = WaveSpawnMode.requiredObjectives;
            }
        }
        if (this.isSkirmish) {
            this.defeatWaveMode = this.waveSpawnMode;
        }
        if (modModeMap) {
            this.waveSpawnMode = WaveSpawnMode.none;
            this.defeatWaveMode = WaveSpawnMode.none;
        }
        this.introText = objectByName.createLocaleStringFromProperty("introText", null);
        if (this.introText != null) {
            this.introText.replaceAll("\\\\n", "\n");
            if (this.introText.isEmpty()) {
                this.introText = null;
            }
        }
        if (!instance.isInNetworkOrReplay() && !this.isSkirmish) {
            this.team3 = PlayerTeam.getTeamByIndex(3);
            if (this.team3 != null) {
                this.team3.teamColorId = 0;
            }
        }
        if (instance.isInNetworkOrReplay()) {
        }
        for (final MapObject mapObject : instance.tileMap.objectsLayer.mapObjects) {
            if ("team_info".equalsIgnoreCase(mapObject.type)) {
                final int int1 = Integer.parseInt(mapObject.getPropertyOrDefault("team", "-2"));
                if (int1 == -2) {
                    throw new RuntimeException("cannot find team for:" + mapObject.name);
                }
                final PlayerTeam k = PlayerTeam.getTeamByIndex(int1);
                if (k == null) {
                    GameEngine.logColored("No team loaded for:" + int1 + " skipping");
                    continue;
                }
                final Integer integerProperty = mapObject.getIntegerProperty("credits");
                if (integerProperty != null) {
                    k.credits = integerProperty;
                }
                if (mapObject.getDescription("basicAI") != null && instance.isSinglePlayerGame() && k instanceof AIController) {
                    GameEngine.logColored("Using basic AI:" + int1 + " by map request");
                    ((AIController) k).isAggressive = true;
                }
                final String description4 = mapObject.getDescription("lockAiDifficulty");
                if (description4 != null && k instanceof AIController) {
                    GameEngine.logColored("Locking lockAiDifficulty:" + int1 + " by map request to: " + description4);
                    final AIController aiController = (AIController) k;
                    aiController.teamPingTime = Integer.parseInt(description4);
                    aiController.isTeamLocked = true;
                    instance.networkEngine.updateAiTeamNames();
                }
                if (mapObject.getDescription("disabledAI") != null && instance.isSinglePlayerGame() && k instanceof AIController) {
                    GameEngine.logColored("Disabling AI:" + int1 + " by map request");
                    ((AIController) k).canBuild = true;
                }
                final String description5 = mapObject.getDescription("allyGroup");
                if (description5 != null && instance.isSinglePlayerGame()) {
                    k.teamColorId = Integer.parseInt(description5);
                }
                final String description6 = mapObject.getDescription("ai");
                if (description6 != null) {
                    k.isTeamObserver = description6.equalsIgnoreCase("survival");
                }
            }
            if ("camera_start".equalsIgnoreCase(mapObject.name) && !boolean1) {
                instance.centerViewpoint(mapObject.x, mapObject.y);
                this.hasCameraStartMarker = true;
                final Integer integerProperty2 = mapObject.getIntegerProperty("zoomTo");
                if (integerProperty2 != null) {
                    instance.targetZoom = integerProperty2;
                }
            }
            if ("attack_point".equalsIgnoreCase(mapObject.name)) {
                this.attackPoints.add(new PointF(mapObject.x, mapObject.y));
            }
            if ("rotate".equalsIgnoreCase(mapObject.type)) {
                final float float1 = Float.parseFloat(mapObject.getDescription("dir"));
                for (final BaseUnit am : BaseUnit.bE) {
                    if (am instanceof OrderableUnit && !am.isBuildingUnit() && mapObject.containsUnitPosition(am)) {
                        am.rotationSpeed = float1;
                    }
                }
            }
            if ("fall".equalsIgnoreCase(mapObject.type)) {
                for (final BaseUnit am2 : BaseUnit.bE) {
                    if (am2 instanceof OrderableUnit && !am2.isBuildingUnit() && mapObject.containsUnitPosition(am2)) {
                        am2.startFalling();
                    }
                }
            }
            if ("set_team".equalsIgnoreCase(mapObject.type)) {
                final int unitSelected = Integer.parseInt(mapObject.getDescription("team"));
                for (final BaseUnit am3 : BaseUnit.bE) {
                    if (am3 instanceof OrderableUnit && mapObject.containsUnitPosition(am3)) {
                        am3.setUnitSelected(unitSelected);
                    }
                }
            }
            if ("ai_allow_full_use".equalsIgnoreCase(mapObject.type)) {
                for (final BaseUnit am4 : BaseUnit.bE) {
                    if (am4 instanceof OrderableUnit && mapObject.containsUnitPosition(am4)) {
                        ((OrderableUnit) am4).isActive = false;
                    }
                }
            }
            if ("disable_unit_ai".equalsIgnoreCase(mapObject.type)) {
                for (final BaseUnit am5 : BaseUnit.bE) {
                    if (am5 instanceof OrderableUnit && mapObject.containsUnitPosition(am5)) {
                        am5.isAIUnit = true;
                    }
                }
            }
        }
        for (final BaseUnit baseUnit : BaseUnit.bE) {
            if (!baseUnit.isExcludedFromUnitLogic() && !(baseUnit instanceof Tree) && !baseUnit.isBuildingUnit() && baseUnit.transportContainer == null && baseUnit.parentEntity == null) {
                BaseUnit baseUnit2 = null;
                float float1 = 4900.0f;
                for (final BaseUnit baseUnit3 : BaseUnit.bE) {
                    if (baseUnit3.canTransportUnits() && baseUnit != baseUnit3 && (baseUnit.team == PlayerTeam.TEAM_ALL || baseUnit3.team.isAlliedTeam(baseUnit.team))) {
                        final float distanceSq = Utility.distanceSq(baseUnit3.posX, baseUnit3.posY, baseUnit.posX, baseUnit.posY);
                        if (distanceSq >= float1 || !baseUnit3.canLoadUnit(baseUnit, true)) {
                            continue;
                        }
                        baseUnit2 = baseUnit3;
                        float1 = distanceSq;
                    }
                }
                if (baseUnit2 == null) {
                    continue;
                }
                baseUnit2.loadUnit(baseUnit, true);
            }
        }
        if (modModeMap) {
            MissionHooks.start(this, objectByName);
        }
        this.triggers.clear();
        for (final MapObject a : instance.tileMap.objectsLayer.mapObjects) {
            if (!"team_info".equalsIgnoreCase(a.type) && !"point".equalsIgnoreCase(a.type) && !"camera_pan".equalsIgnoreCase(a.type) && !"camera_start".equalsIgnoreCase(a.name) && !"map_info".equalsIgnoreCase(a.name) && !"attack_point".equalsIgnoreCase(a.name) && !"rotate".equalsIgnoreCase(a.type) && !"fall".equalsIgnoreCase(a.type) && !"set_team".equalsIgnoreCase(a.type) && !"ai_allow_full_use".equalsIgnoreCase(a.type) && !"disable_unit_ai".equalsIgnoreCase(a.type) && !MissionHooks.ownsObject(a)) {
                if ("info".equalsIgnoreCase(a.type)) {
                    continue;
                }
                if (a.properties == null) {
                    reportError("Error: Skipping trigger:" + a.name + " - no properties found");
                } else {
                    final MapTrigger a2 = TriggerFactory.loadTrigger(this, a);
                    if (a2 == null) {
                        continue;
                    }
                    this.triggers.add(a2);
                }
            }
        }
        for (final MapTrigger a3 : this.triggers) {
            String s = a3.getDescription("activateIds");
            if (s == null) {
                s = a3.getDescription("alsoActivate");
            }
            if (s != null) {
                final String[] split = s.split(",");
                for (int length = split.length, i = 0; i < length; ++i) {
                    final MapTrigger d = this.findTriggerByRawId(split[i]);
                    if (d == null) {
                        a3.reportError("linkedTo target not found: " + s);
                        GameEngine.log("Possible IDs:");
                        for (final MapTrigger mapTrigger : this.triggers) {
                            if (mapTrigger.rawId != null) {
                                GameEngine.log(mapTrigger.rawId);
                            }
                        }
                        GameEngine.log("--------");
                    } else {
                        d.activationTriggers.addTrigger(a3);
                    }
                }
            }
            String s2 = a3.getDescription("whenActivatedIds");
            if (s2 == null) {
                s2 = a3.getDescription("activatedBy");
            }
            if (s2 != null) {
                for (final String string : s2.split(",")) {
                    final MapTrigger d2 = this.findTriggerByRawId(string);
                    if (d2 == null) {
                        a3.reportError("linkedFrom target not found: " + string);
                    } else {
                        a3.activationTriggers.addTrigger(d2);
                    }
                }
            }
            final String b2 = a3.getDescription("deactivatedBy");
            if (b2 != null) {
                for (final String string2 : b2.split(",")) {
                    final MapTrigger d3 = this.findTriggerByRawId(string2);
                    if (d3 == null) {
                        a3.reportError("deactivatedBy: target not found: " + string2);
                    } else {
                        a3.deactivationTriggers.addTrigger(d3);
                    }
                }
            }
        }
        GameEngine.log("Found " + this.triggers.size() + " map triggers");
        for (final MapTrigger mapTrigger2 : this.triggers) {
            final String[] unvisitedPropertyNames = mapTrigger2.mapObject.getUnvisitedPropertyNames();
            for (int unitSelected = unvisitedPropertyNames.length, l = 0; l < unitSelected; ++l) {
                mapTrigger2.reportError("Key was not used: " + unvisitedPropertyNames[l]);
            }
        }
        this.updateObjectives();
    }

    public void exportEditorMap(String targetPath) throws MapLoadException, IOException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine == null || gameEngine.tileMap == null || gameEngine.currentMapPath == null || gameEngine.currentMapPath.length() == 0) {
            throw new IOException("No source map loaded");
        }
        boolean hasModeEdits = MissionHooks.hasEditorChanges(this);
        gameEngine.tileMap.exportMapToPath(gameEngine.currentMapPath, targetPath);
        if (hasModeEdits) MissionHooks.exportEditorMap(this, targetPath);
    }

    /* JADX INFO: renamed from: a */
    public void draw(float f) {
        GameEngine.getInstance();
    }

    /* JADX INFO: renamed from: b */
    public void drawHud(final float float1) {
        final GameEngine instance = GameEngine.getInstance();
        if (this.hasMapText) {
            for (final MapTrigger mapTrigger : this.triggers) {
                if (mapTrigger.triggerType == TriggerType.mapText && mapTrigger.isActive) {
                    float n = mapTrigger.getCenterX() - instance.viewpointXSnapped;
                    float n2 = mapTrigger.getCenterY() - instance.viewpointYSnapped;
                    n *= instance.zoom;
                    n2 *= instance.zoom;
                    n += mapTrigger.textOffsetX;
                    n2 += mapTrigger.textOffsetY;
                    if (mapTrigger.hasArrowStyle) {
                        final SpriteSheet spriteSheet = EffectManager.effectTemplates[9];
                        spriteSheet.drawSprite(2, n, n2, mapTrigger.textPaint);
                        n2 -= spriteSheet.frameHeight - 2;
                    }
                    if (mapTrigger.text == null) {
                        continue;
                    }
                    final String resolveText = mapTrigger.text.resolveText();
                    if (resolveText == null) {
                        continue;
                    }
                    if (resolveText.equals("")) {
                        continue;
                    }
                    instance.renderGraphicsEngine.a(resolveText, n, n2, mapTrigger.textPaint);
                }
            }
        }
        MissionHooks.draw(this);
        if (this.isSurvival && !this.usesWaveList) {
            final boolean b = true;
            boolean b2 = false;
            this.B = Utility.moveTowardsZero(this.B, float1);
            if (this.B == 0.0f && this.waveBannerTimer != 0.0f) {
                this.waveBannerTimer = Utility.moveTowardsZero(this.waveBannerTimer, float1);
                b2 = true;
            }
            if (b) {
                if (b2) {
                    final int n3 = (int) (23.0f + this.waveBannerTitlePaint.k() / 2.0f);
                    instance.renderGraphicsEngine.a("- Wave " + this.waveNumber + " -", instance.currentScreenWidthPixels / 2.0f, (float) n3, this.waveBannerTitlePaint);
                    if (this.waveBannerText != null) {
                        instance.renderGraphicsEngine.a(this.waveBannerText, instance.currentScreenWidthPixels / 2.0f, n3 + this.waveBannerTitlePaint.k() + 2.0f, this.waveBannerTextPaint);
                    }
                } else {
                    final int n3 = (int) (23.0f + this.waveCountdownTitlePaint.k() / 2.0f);
                    String string = "Wave " + (this.waveNumber + 1) + " in " + Utility.padRight(String.valueOf((int) (this.waveCountdown / 60.0)), 3);
                    if (this.isDefeatWave) {
                        string = "Defeat - Wave " + this.waveNumber;
                    }
                    instance.renderGraphicsEngine.a(string, instance.currentScreenWidthPixels / 2.0f, (float) n3, this.waveCountdownTitlePaint);
                    if (this.nextWaveText == null) {
                        WaveUnitGroup waveunits;
                        if (!this.survivalWavesClassic) {
                            waveunits = this.createWave(false);
                        } else {
                            waveunits = this.createClassicWave(false);
                        }
                        this.nextWaveText = waveunits.toString();
                    }
                    instance.renderGraphicsEngine.a(this.nextWaveText, instance.currentScreenWidthPixels / 2.0f, n3 + this.waveCountdownTitlePaint.k() + 2.0f, this.waveCountdownTextPaint);
                }
            }
        }
        if (this.isSurvival && this.usesWaveList) {
            final MissionWave d = this.getCurrentWave();
            if (d != null) {
                final int n4 = d.startTimeSeconds - instance.gameTimeMillis / 1000;
                final int n3 = (int) (23.0f + this.waveCountdownTitlePaint.k() / 2.0f);
                String string2 = "Wave " + (this.waveNumber + 1) + " in " + Utility.padRight(String.valueOf(n4), 3);
                if (this.isDefeatWave) {
                    string2 = "Defeat - Wave " + this.waveNumber;
                }
                instance.renderGraphicsEngine.a(string2, instance.currentScreenWidthPixels / 2.0f, (float) n3, this.waveCountdownTitlePaint);
                final String f = d.messageText;
                if (f != null) {
                    instance.renderGraphicsEngine.a(f, instance.currentScreenWidthPixels / 2.0f, n3 + this.waveCountdownTitlePaint.k() + 2.0f, this.waveCountdownTextPaint);
                }
            }
        }
    }

    /* JADX INFO: renamed from: g */
    public void loadSurvivalWaves(String str) throws MapLoadException {
        GameEngine.log("Loading survival waves");
        this.usesWaveList = true;
        int i = 0;
        int i2 = 0;
        for (String str2 : str.split("\n")) {
            i2++;
            MissionWave waveVar = new MissionWave(this);
            if (waveVar.parse(str2)) {
                waveVar.startTimeSeconds = i + ((int) waveVar.timeSeconds);
                i = waveVar.startTimeSeconds;
                GameEngine.log("Adding wave " + i2 + " at " + waveVar.startTimeSeconds);
                this.waves.add(waveVar);
            }
        }
    }

    /* JADX INFO: renamed from: d */
    public MissionWave getCurrentWave() {
        if (this.waveNumber < this.waves.size()) {
            return (MissionWave) this.waves.get(this.waveNumber);
        }
        return null;
    }

    /* JADX INFO: renamed from: e */
    public void pickSpawnPoint() {
        this.hasSpawnPoint = true;
        this.waveSpawnPoint.a((PointF) this.attackPoints.get(Utility.getDeterministicRandomIntInRange(0, this.attackPoints.size() - 1, this.waveNumber)));
    }

    /* JADX INFO: renamed from: f */
    public void initDefaultSpawners() {
        this.spawnerPool.clear();
        addSpawner(this.spawnerPool, "scout", 0.7f);
        addSpawner(this.spawnerPool, UnitTypeEnum.tank, 2.1f);
        addSpawner(this.spawnerPool, "mechGun", 1.0f);
        addSpawner(this.spawnerPool, "lightGunship", 2.8f);
        addSpawner(this.spawnerPool, UnitTypeEnum.hoverTank, 1.9f);
        addSpawner(this.spawnerPool, UnitTypeEnum.helicopter, 0.8f);
        addSpawner(this.spawnerPool, UnitTypeEnum.heavyTank, 1.0f);
        addSpawner(this.spawnerPool, UnitTypeEnum.heavyHoverTank, 0.8f);
        addSpawner(this.spawnerPool, UnitTypeEnum.gunShip, 0.7f);
        addSpawner(this.spawnerPool, "plasmaTank", 0.6f);
        addSpawner(this.spawnerPool, "missileAirship", 0.4f);
        this.bossSpawnerPool.clear();
        addSpawner(this.bossSpawnerPool, UnitTypeEnum.experimentalTank, 1.0f);
        addSpawner(this.bossSpawnerPool, UnitTypeEnum.experimentalHoverTank, 0.5f);
    }

    /* JADX INFO: renamed from: a */
    public void addSpawner(ArrayList arrayList, String str, float f) {
        addSpawner(arrayList, CustomUnitConfig.getUnitTypeByName(str), f);
    }

    /* JADX INFO: renamed from: a */
    public void addSpawner(ArrayList arrayList, UnitType unitType, float f) {
        if (unitType == null) {
            unitType = UnitTypeEnum.tank;
        }
        UnitType unitTypeC = CustomUnitConfig.getUnitTypeOverride(unitType);
        if (unitTypeC != null) {
            unitType = unitTypeC;
        }
        WaveUnitSpawner waveUnitSpawner = new WaveUnitSpawner(this);
        waveUnitSpawner.unitType = unitType;
        waveUnitSpawner.difficultyMultiplier = f;
        arrayList.add(waveUnitSpawner);
    }

    /* JADX INFO: renamed from: a */
    public void addWaveUnits(WaveUnitGroup waveunitsVar, int i, float f) {
        if (i < 0) {
            i = 0;
        }
        int size = this.spawnerPool.size();
        if (size == 0) {
            GameEngine.logColored("error maxTypeNum: " + size);
            return;
        }
        WaveUnitSpawner waveUnitSpawner = (WaveUnitSpawner) this.spawnerPool.get(i % size);
        int waveUnitCount = (int) Utility.pow((int) (((double) (i + 3)) * 0.5d * ((double) waveUnitSpawner.difficultyMultiplier) * ((double) f)), 0.8f);
        if (waveUnitCount < 1) {
            waveUnitCount = 1;
        }
        waveunitsVar.addUnit(waveUnitSpawner.unitType, waveUnitCount);
    }

    /* JADX INFO: renamed from: b */
    public WaveUnitGroup createWave(boolean z) {
        WaveUnitGroup waveunitsVar = new WaveUnitGroup(this);
        boolean z2 = false;
        if (this.waveStep > 50 && (this.waveStep + 1) % 100 == 0) {
            int size = this.bossSpawnerPool.size();
            int i = this.waveStep / 100;
            if (size == 0) {
                GameEngine.logColored("error maxTypeNum: " + size);
            } else {
                WaveUnitSpawner waveUnitSpawner = (WaveUnitSpawner) this.bossSpawnerPool.get(i % size);
                int i2 = (int) (i * waveUnitSpawner.difficultyMultiplier);
                if (i2 < 1) {
                    i2 = 1;
                }
                waveunitsVar.addUnit(waveUnitSpawner.unitType, i2);
            }
            z2 = true;
        }
        int i3 = 0;
        if (this.aiDifficulty > 0) {
            i3 = this.aiDifficulty;
        }
        addWaveUnits(waveunitsVar, this.waveStep + i3, 1.0f);
        if (this.waveStep > 15 && !z2) {
            addWaveUnits(waveunitsVar, ((int) ((this.waveStep + i3) * 1.1f)) - 11, 0.5f);
        }
        if (z) {
            this.waveStep++;
            this.waveUnitCount++;
        }
        return waveunitsVar;
    }

    /* JADX INFO: renamed from: c */
    public WaveUnitGroup createClassicWave(boolean z) {
        WaveUnitGroup waveunitsVar = new WaveUnitGroup(this);
        waveunitsVar.isBossWave = false;
        int i = this.waveUnitCount;
        UnitTypeEnum unitTypeEnum = null;
        if (this.isTutorial) {
            unitTypeEnum = UnitTypeEnum.ladybug;
        } else {
            if (this.waveStep == 0) {
                i++;
                unitTypeEnum = UnitTypeEnum.tank;
            }
            if (this.waveStep == 1) {
                unitTypeEnum = UnitTypeEnum.hoverTank;
            }
            if (this.waveStep == 2) {
                unitTypeEnum = UnitTypeEnum.helicopter;
            }
            if (this.waveStep == 3) {
                i = this.waveTier;
                unitTypeEnum = UnitTypeEnum.heavyTank;
            }
            if (this.waveStep == 4) {
                i = this.waveTier;
                unitTypeEnum = UnitTypeEnum.heavyHoverTank;
                if (this.waveTier % 2 == 0) {
                    unitTypeEnum = UnitTypeEnum.gunShip;
                }
            }
            if (this.waveStep == 5) {
                waveunitsVar.isBossWave = true;
                i = 1;
                unitTypeEnum = UnitTypeEnum.experimentalTank;
            }
            if (z) {
                this.waveStep++;
                boolean z2 = false;
                if (this.waveTier == 1) {
                    if (this.waveStep > 2) {
                        z2 = true;
                    }
                } else if (this.waveTier < 5) {
                    if (this.waveStep > 4) {
                        z2 = true;
                    }
                } else {
                    if (this.waveStep > 5) {
                        z2 = true;
                    }
                    if (this.waveStep > 4 && this.waveTier % 2 == 0) {
                        z2 = true;
                    }
                }
                if (z2) {
                    this.waveStep = 0;
                    this.waveUnitCount += 2;
                    this.waveTier++;
                }
            }
        }
        waveunitsVar.addUnitResolved(unitTypeEnum, i);
        return waveunitsVar;
    }

    /* JADX INFO: renamed from: c */
    public void update(float f) {
        WaveUnitGroup waveunitsVarC;
        GameEngine gameEngine = GameEngine.getInstance();
        int i = gameEngine.gameTimeMillis;
        this.cameraPanTimer = Utility.moveTowardsZero(this.cameraPanTimer, f);
        if (gameEngine.isStopped && gameEngine.isMenuBackgroundMap) {
            MapObject mapObject = null;
            if (gameEngine.tileMap.objectsLayer != null) {
                for (MapObject mapObject2 : gameEngine.tileMap.objectsLayer.mapObjects) {
                    if ("camera_pan".equalsIgnoreCase(mapObject2.type) && this.cameraPanIndex == Integer.parseInt(mapObject2.getPropertyOrDefault("index", "-1"))) {
                        mapObject = mapObject2;
                    }
                }
            }
            if (mapObject == null) {
                this.cameraPanIndex = 0;
            } else {
                float worldWidth = mapObject.x;
                float worldHeight = mapObject.y;
                if (worldWidth < gameEngine.halfVisibleWorldWidth + 2.0f) {
                    worldWidth = gameEngine.halfVisibleWorldWidth + 2.0f;
                }
                if (worldHeight < gameEngine.halfVisibleWorldHeight + 2.0f) {
                    worldHeight = gameEngine.halfVisibleWorldHeight + 2.0f;
                }
                if (worldWidth > (gameEngine.tileMap.getWorldWidth() - gameEngine.halfVisibleWorldWidth) - 2.0f) {
                    worldWidth = (gameEngine.tileMap.getWorldWidth() - gameEngine.halfVisibleWorldWidth) - 2.0f;
                }
                if (worldHeight > (gameEngine.tileMap.getWorldHeight() - gameEngine.halfVisibleWorldHeight) - 2.0f) {
                    worldHeight = (gameEngine.tileMap.getWorldHeight() - gameEngine.halfVisibleWorldHeight) - 2.0f;
                }
                float angleBetweenPoints = Utility.getAngleBetweenPoints(gameEngine.viewpointX + gameEngine.halfVisibleWorldWidth, gameEngine.viewpointY + gameEngine.halfVisibleWorldHeight, worldWidth, worldHeight);
                float fDistanceSq = Utility.distanceSq(gameEngine.viewpointX + gameEngine.halfVisibleWorldWidth, gameEngine.viewpointY + gameEngine.halfVisibleWorldHeight, worldWidth, worldHeight);
                if (this.cameraPanTimer == 0.0f && (fDistanceSq < 225.0f || gameEngine.wasCameraClamped)) {
                    this.cameraPanIndex++;
                    this.cameraPanTimer = 50.0f;
                }
                float f2 = 0.45f * f;
                gameEngine.viewpointX += Utility.fastCos(angleBetweenPoints) * f2;
                gameEngine.viewpointY += Utility.fastSin(angleBetweenPoints) * f2;
                gameEngine.setViewpoint(gameEngine.viewpointX, gameEngine.viewpointY);
                gameEngine.clampCameraPosition();
            }
        }
        if (this.isSurvival) {
            if (!this.usesWaveList) {
                if (!this.isDefeatWave) {
                    this.waveCountdown = Utility.moveTowardsZero(this.waveCountdown, f);
                }
                if (this.waveCountdown == 0.0f && !this.isDefeatWave) {
                    this.waveNumber++;
                    this.waveBannerTimer = 180.0f;
                    PointF pointF = (PointF) this.attackPoints.get(Utility.getDeterministicRandomIntInRange(0, this.attackPoints.size() - 1, this.waveNumber));
                    if (!this.survivalWavesClassic) {
                        this.waveBannerText = createWave(false).toString();
                        waveunitsVarC = createWave(true);
                    } else {
                        this.waveBannerText = createClassicWave(false).toString();
                        waveunitsVarC = createClassicWave(true);
                    }
                    this.waveCountdown = 1800.0f;
                    if (!this.survivalWavesClassic) {
                        if (this.aiDifficulty > 0) {
                            this.waveCountdown -= (this.aiDifficulty * 3) * 60;
                        } else {
                            this.waveCountdown -= (this.aiDifficulty * 9) * 60;
                        }
                    }
                    waveunitsVarC.spawnUnits(pointF.x, pointF.y);
                    this.nextWaveText = null;
                }
            } else if (!this.isDefeatWave) {
                MissionWave waveVarD = getCurrentWave();
                if (waveVarD != null) {
                    if (waveVarD.startTimeSeconds * 1000 < gameEngine.gameTimeMillis) {
                        waveVarD.activate();
                        this.waveNumber++;
                    }
                } else if (!gameEngine.hasWonGame && !gameEngine.replayEngine.isReplaying()) {
                    gameEngine.gameUI.startGameEndSequence();
                }
            }
        }
        if (this.showIntro) {
            this.showIntro = false;
            if (this.introText != null) {
                gameEngine.showMessageBox("Briefing", this.introText);
            }
        }
        MissionHooks.update(this, f);
        if (i > this.lastSaveTime + 250) {
            this.lastSaveTime = i;
            updateTriggers(i);
        }
        if (i > this.lastAutosaveTime + 1000) {
            this.lastAutosaveTime = i;
            if (convertNeutralUnits()) {
                convertNeutralUnits();
                convertNeutralUnits();
            }
            boolean z = false;
            if (gameEngine.playerTeam != null) {
                if (gameEngine.playerTeam.hasTeamVictory()) {
                }
                if (gameEngine.playerTeam.isSpectatorTeamColor()) {
                    z = true;
                }
            }
            if (!gameEngine.hasWonGame && !gameEngine.hasLostGame && !gameEngine.replayEngine.isReplaying() && !z && !hasActiveModMissionMode()) {
                boolean z2 = true;
                boolean z3 = true;
                if (this.waveSpawnMode == WaveSpawnMode.none) {
                    z2 = false;
                } else if (this.waveSpawnMode == WaveSpawnMode.requiredObjectives) {
                    Iterator it = this.objectives.iterator();
                    while (it.hasNext()) {
                        if (!((TriggerWrapper) it.next()).isActive()) {
                            z2 = false;
                        }
                    }
                } else if (gameEngine.playerTeam != null) {
                    Iterator it2 = BaseUnit.bE.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        BaseUnit baseUnit = (BaseUnit) it2.next();
                        if (gameEngine.playerTeam.isEnemyTeam(baseUnit.team) && matchesWaveMode(this.waveSpawnMode, baseUnit)) {
                            z2 = false;
                            break;
                        }
                    }
                }
                if (this.defeatWaveMode == WaveSpawnMode.none || this.defeatWaveMode == WaveSpawnMode.requiredObjectives) {
                    z3 = false;
                } else if (gameEngine.playerTeam != null) {
                    Iterator it3 = BaseUnit.bE.iterator();
                    while (true) {
                        if (!it3.hasNext()) {
                            break;
                        }
                        BaseUnit baseUnit2 = (BaseUnit) it3.next();
                        if (gameEngine.playerTeam.isAlliedTeam(baseUnit2.team) && matchesWaveMode(this.defeatWaveMode, baseUnit2)) {
                            z3 = false;
                            break;
                        }
                    }
                }
                if (z3 && !z2) {
                    gameEngine.gameUI.endGameSequence();
                }
                if (z2) {
                    gameEngine.gameUI.startGameEndSequence();
                    if (gameEngine.gameTimeMillis > 1500) {
                        gameEngine.settingsEngine.numberOfWins++;
                        gameEngine.settingsEngine.save();
                    }
                }
            }
            if (!hasActiveModMissionMode() && this.isSurvival && !this.isDefeatWave) {
                boolean z4 = true;
                for (BaseUnit baseUnit3 : BaseUnit.bE) {
                    if ((baseUnit3 instanceof CommandCenter) || baseUnit3.isTargetable) {
                        if (!baseUnit3.isDead && !baseUnit3.isExcludedFromUnitLogic() && baseUnit3.team == gameEngine.playerTeam) {
                            z4 = false;
                        }
                    }
                }
                if (z4) {
                    this.isDefeatWave = true;
                    gameEngine.gameUI.endGameSequence();
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public boolean matchesWaveMode(WaveSpawnMode waveSpawnMode, BaseUnit baseUnit) {
        if (!(baseUnit instanceof OrderableUnit) || baseUnit.isDead || baseUnit.isExcludedFromDefeatCheck() || waveSpawnMode == WaveSpawnMode.none) {
            return false;
        }
        if (waveSpawnMode == WaveSpawnMode.allUnitsAndBuildings) {
            return true;
        }
        if (waveSpawnMode == WaveSpawnMode.allBuildings) {
            return baseUnit.isBuildingUnit();
        }
        if (waveSpawnMode == WaveSpawnMode.commandCenter) {
            return (baseUnit instanceof CommandCenter) || baseUnit.isTargetable;
        }
        if (waveSpawnMode == WaveSpawnMode.mainBuildings) {
            return baseUnit.isBuildingUnit() && baseUnit.canBuildUnits() && !(baseUnit instanceof TurretFactory) && !(baseUnit instanceof ResourceExtractor);
        }
        if (waveSpawnMode == WaveSpawnMode.noConstructionOrTech) {
            if (baseUnit.canBuildUnits() || baseUnit.canMove()) {
                return true;
            }
            return false;
        }
        if (waveSpawnMode == WaveSpawnMode.requiredObjectives) {
            return false;
        }
        return false;
    }

    /* JADX INFO: renamed from: h */
    public void logScript(String str) {
        GameEngine.log("Map Script: " + str);
    }

    /* JADX INFO: renamed from: a */
    public void logTriggerActivated(MapTrigger mapTrigger) {
        if (isDebugLoggingEnabled()) {
            logScript("Activiated trigger:" + mapTrigger.name + " (id:" + mapTrigger.rawId + ")");
        }
    }

    /* JADX INFO: renamed from: g */
    public boolean isDebugLoggingEnabled() {
        return mapDebug && GameEngine.getInstance().isDebugTempMode;
    }

    /* JADX INFO: renamed from: i */
    public static void reportScriptError(String str) {
        NetworkEngine.reportDesync("Map ScriptError: " + str);
    }

    /* JADX INFO: renamed from: a */
    public void updateTriggers(int i) {
        for (MapTrigger mapTrigger : this.triggers) {
            if (mapTrigger.isActive && mapTrigger.resetActivationAfter != -1 && i >= mapTrigger.activationTime + mapTrigger.resetActivationAfter) {
                mapTrigger.isActive = false;
                mapTrigger.pendingActivation = false;
            }
            if (!mapTrigger.isActive && !mapTrigger.pendingActivation && mapTrigger.shouldActivate()) {
                mapTrigger.pendingActivation = true;
            }
            if ((mapTrigger.isActive || mapTrigger.pendingActivation) && mapTrigger.deactivationTriggers.isSatisfied()) {
                mapTrigger.isActive = false;
                mapTrigger.pendingActivation = false;
                mapTrigger.hasCompleted = true;
            }
            if (mapTrigger.isActive && mapTrigger.repeatDelay > 0 && i >= mapTrigger.activationTime + mapTrigger.repeatDelay) {
                mapTrigger.pendingActivation = true;
            }
            if (mapTrigger.pendingActivation) {
                mapTrigger.pendingActivation = false;
                try {
                    TriggerExecutor.execute(this, mapTrigger);
                } catch (MapLoadException e) {
                    e.printStackTrace();
                    mapTrigger.reportError("Error activating trigger: " + e.getMessage());
                }
            }
        }
    }


    /* JADX INFO: renamed from: h */
    public boolean convertNeutralUnits() {
        boolean var1 = false;
        GameEngine var2 = GameEngine.getInstance();
        BaseUnit[] var3 = BaseUnit.bE.getElements();
        int var4 = 0;

        for (int var5 = BaseUnit.bE.size(); var4 < var5; var4++) {
            BaseUnit var6 = var3[var4];
            if (var6.team == PlayerTeam.TEAM_ALL && var6 instanceof OrderableUnit && var6.isAlive() && !var6.shouldStayNeutral()) {
                int var7 = 0;

                for (int var8 = BaseUnit.bE.size(); var7 < var8; var7++) {
                    BaseUnit var9 = var3[var7];
                    boolean var10;
                    if (!var2.isInNetworkOrReplay()) {
                        var10 = var9.team == var2.playerTeam;
                    } else {
                        var10 = !var9.team.isTeamSpectator;
                        if (var6.canBeCapturedByAI()) {
                            var10 = true;
                        }
                    }

                    if (var9.team != null && var9.team.teamId < 0) {
                        var10 = false;
                    }

                    if (var10
                            && var9.team != var6.team
                            && var9 instanceof OrderableUnit
                            && !var9.isAirUnit()
                            && var9.isAlive()
                            && Utility.distanceSq(var9.posX, var9.posY, var6.posX, var6.posY) < 28900.0F) {
                        var6.changeTeam(var9.team);
                        var6.selectionFlashTimer = 60.0F;
                        var1 = true;
                        break;
                    }
                }
            }
        }

        return var1;
    }
}
