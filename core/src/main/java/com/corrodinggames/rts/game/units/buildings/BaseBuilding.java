package com.corrodinggames.rts.game.units.buildings;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.*;
import com.corrodinggames.rts.game.units.custom.PlacementRules;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.effects.BuildPreview;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.BlendColorFilter;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.d.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/d/d.class */
public abstract class BaseBuilding extends OrderableUnit {

    /* JADX INFO: renamed from: m */
    Texture overlayTexture;

    /* JADX INFO: renamed from: n */
    public Rect buildingTargetRect;

    /* JADX INFO: renamed from: o */
    public Rect buildingVelocityRect;

    /* JADX INFO: renamed from: p */
    public static Texture buildingIconTexture = null;

    /* JADX INFO: renamed from: q */
    public static Texture[] teamColoredIconTextures = new Texture[10];

    /* JADX INFO: renamed from: r */
    int buildingAnimationState;

    /* JADX INFO: renamed from: s */
    int currentAnimationFrame;

    /* JADX INFO: renamed from: ds */
    public boolean isBuildingActive() {
        return false;
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeInt(this.buildingAnimationState);
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        if (gameInputStream.getProtocolVersion() >= 15) {
            setBuildingAnimationState(gameInputStream.readInt());
        }
        super.readFromInputStream(gameInputStream);
    }

    /* JADX INFO: renamed from: a */
    public static boolean canBuildingBePlacedAt(UnitType unitType, float f, float f2, PlayerTeam playerTeam) {
        GameEngine gameEngine = GameEngine.getInstance();
        OrderableUnit orderableUnit = (OrderableUnit) BaseUnit.findTurretPosition(unitType);
        gameEngine.tileMap.updateCursorTileIndexFromWorldPoint(f, f2);
        orderableUnit.posX = gameEngine.tileMap.cursorTileX + orderableUnit.getTileOffsetX();
        orderableUnit.posY = gameEngine.tileMap.cursorTileY + orderableUnit.getTileOffsetX();
        orderableUnit.setUnitTeam(playerTeam);
        return orderableUnit.canPlaceAtCurrentPosition((PlayerTeam) null);
    }

    /* JADX INFO: renamed from: R */
    public void setBuildingAnimationState(int i) {
        this.buildingAnimationState = i;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getTurretTexture(int i) {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: v */
    public Texture getUnitIconTexture() {
        if (this.team.teamId == -1) {
            return null;
        }
        return teamColoredIconTextures[this.team.getTeamColorIndex()];
    }

    /* JADX INFO: renamed from: dt */
    public static void initBuildingIconTextures() {
        buildingIconTexture = GameEngine.getInstance().renderGraphicsEngine.a(R.drawable.unit_icon_building);
        teamColoredIconTextures = PlayerTeam.getTeamColorTextures(buildingIconTexture);
    }

    public BaseBuilding(boolean z) {
        super(z);
        this.buildingTargetRect = new Rect();
        this.buildingVelocityRect = new Rect();
        this.buildingAnimationState = 1;
        this.currentAnimationFrame = 0;
        this.rotationSpeed = -90.0f;
        this.isAlive = false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: f_ */
    public void updateAliveState() {
        this.isAlive = false;
    }

    /* JADX INFO: renamed from: L */
    public boolean onDeath() {
        playExplosionEffect(UnitSize.large);
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        GameEngine.getInstance().pathfindingEngine.updateCostsForUnit(this);
        if (this.buildProgress < 1.0f) {
            playExplosionEffect(UnitSize.verysmall);
            return false;
        }
        this.currentAnimationFrame = 0;
        return onDeath();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: cd */
    public Rect getConstructionFootprint() {
        return this.buildingVelocityRect;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: cc */
    public Rect getFootprint() {
        return this.buildingTargetRect;
    }

    /* JADX INFO: renamed from: a */
    public static boolean canPlaceBuildingAtTile(OrderableUnit orderableUnit, UnitType unitType, UnitMovementType unitMovementType, int i, int i2, int i3) {
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        if (!tileMap.isInBounds(i, i2)) {
            return false;
        }
        boolean z = false;
        if (tileMap.fogEnabled && gameEngine.playerTeam.fogOfWarData != null) {
            if (!tileMap.fogRenderActive && gameEngine.playerTeam.fogOfWarData[i][i2] == 10) {
                return false;
            }
            z = gameEngine.playerTeam.fogOfWarData[i][i2] >= 5;
        }
        if (canPlaceBuildingAtTile(orderableUnit, unitType, unitMovementType, i, i2, z)) {
            if (unitType.placeOnlyOnResourcePool()) {
                MapTile pathingOverrideTileAt = tileMap.getPathingOverrideTileAt(i, i2);
                if (pathingOverrideTileAt != null && pathingOverrideTileAt.isResourcePool) {
                    return true;
                }
                return false;
            }
            if (BuildPreview.isTileOverBlueprint(gameEngine.playerTeam, i, i2, i3)) {
                return false;
            }
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public static boolean canPlaceBuildingAtTile(OrderableUnit orderableUnit, UnitType unitType, UnitMovementType unitMovementType, int i, int i2, boolean z) {
        return getBuildingPlacementError(orderableUnit, unitType, unitMovementType, i, i2, z, null) == null;
    }

    /* JADX INFO: renamed from: a */
    public static String getBuildingPlacementError(OrderableUnit orderableUnit, UnitType unitType, UnitMovementType unitMovementType, int i, int i2, boolean z, PlayerTeam playerTeam) {
        String strA;
        GameEngine gameEngine = GameEngine.getInstance();
        if (!gameEngine.tileMap.isInBounds(i, i2)) {
            return "{0}";
        }
        PlacementRules placementRulesQ = unitType.getPlacementRules();
        if (placementRulesQ != null && (strA = placementRulesQ.checkTile(orderableUnit, i, i2)) != null) {
            return strA;
        }
        if (unitType == UnitTypeEnum.seaFactory || unitMovementType == UnitMovementType.WATER) {
            if (!gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.airCostMap, i, i2)) {
                return null;
            }
            return "{3}";
        }
        MapTile pathingOverrideTileAt = gameEngine.tileMap.getPathingOverrideTileAt(i, i2);
        if (pathingOverrideTileAt != null && pathingOverrideTileAt.isResourcePool) {
            if (unitType.placeOnlyOnResourcePool()) {
                return null;
            }
            return "{0}";
        }
        if (unitMovementType == UnitMovementType.AIR) {
            return null;
        }
        if (unitMovementType == UnitMovementType.HOVER) {
            if (!gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.C, i, i2)) {
                return null;
            }
            return "{0}";
        }
        if (unitMovementType == UnitMovementType.OVER_CLIFF) {
            if (!gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.D, i, i2)) {
                return null;
            }
            return "{0}";
        }
        if (unitMovementType == UnitMovementType.OVER_CLIFF_WATER) {
            if (!gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.E, i, i2)) {
                return null;
            }
            return "{0}";
        }
        if (gameEngine.pathfindingEngine.isTileBlocked(gameEngine.pathfindingEngine.buildingCostMap, i, i2, z)) {
            boolean z2 = false;
            if (playerTeam != null && !gameEngine.tileMap.isTileVisibleForTeam(i, i2, playerTeam)) {
                z2 = true;
            }
            if (!z2) {
                return "{0}";
            }
            return null;
        }
        return null;
    }

    /* JADX INFO: renamed from: b */
    public static BaseUnit findBuildingAtTile(int i, int i2) {
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.tileMap.setCursorTileIndexFromTileIndex(i, i2);
        float f = gameEngine.tileMap.cursorTileX + gameEngine.tileMap.halfTileWorldSizeX;
        float f2 = gameEngine.tileMap.cursorTileY + gameEngine.tileMap.halfTileWorldSizeY;
        for (BaseUnit baseUnit : gameEngine.unitSpatialIndex.queryUnitsIntersectingCircle(f, f2, 0.0f)) {
            if (baseUnit.isBuildingUnit() && !baseUnit.isDead && baseUnit.isWithinRange(f, f2, 0.0f)) {
                return baseUnit;
            }
        }
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void applyUpgradeState(int i) {
    }

    /* JADX INFO: renamed from: g */
    public static BaseUnit createUnitInstance(UnitType unitType) {
        if (unitType == null) {
            throw new RuntimeException("type is null");
        }
        return unitType.createUnitInstance();
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: I */
    public boolean isMovableUnit() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public UnitMovementType getMovementType() {
        return UnitMovementType.NONE;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: i */
    public boolean isAirUnit() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: Q */
    public boolean isSubmerged() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: z */
    public float getMoveSpeed() {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: A */
    public float getMaxTurnSpeed() {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b_ */
    public boolean requiresFacingForActions() {
        return false;
    }

    /* JADX INFO: renamed from: f */
    public Paint getBuildingPaint() {
        int iA;
        GameEngine gameEngine = GameEngine.getInstance();
        BlendColorFilter blendColorFilter = null;
        if (this.buildProgress < 1.0f) {
            iA = ArgbColor.a((int) (40.0f + (this.buildProgress * 200.0f)), 140, 255, 140);
            blendColorFilter = overlayFilterLightGreen;
        } else {
            iA = ArgbColor.a(255, 255, 255, 255);
        }
        if (this.isUnitParalyzed) {
            if (this.isUnitDisabled) {
                iA = ArgbColor.a(200, 20, 255, 20);
                blendColorFilter = overlayFilterGreen;
            }
            if (this.isUnitCapturable) {
                iA = ArgbColor.a(200, 255, 20, 20);
                blendColorFilter = overlayFilterRed;
            }
            if (this.isUnitInvulnerable) {
                iA = ArgbColor.a(70, 70, 70, 245);
                blendColorFilter = overlayFilterBlue;
                if (this.isUnitCapturable) {
                    iA = ArgbColor.a(70, 255, 20, 20);
                    blendColorFilter = overlayFilterRed;
                }
            }
            if (this.isUnitUntargetable) {
                iA = ArgbColor.a(150, 100, 100, 100);
            }
        }
        boolean z = gameEngine.settingsEngine.renderAntiAlias;
        if (!isImageSmoothingWhenZoomedIn()) {
            z = false;
            if (gameEngine.zoom < 1.0f) {
                z = true;
            }
        }
        if (this.isUnitStunned) {
            z = UnitTypeEnum.ag;
        }
        return getTeamPaint(iA, blendColorFilter, z);
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: c */
    public boolean drawUnit(float f) {
        GameEngine gameEngine = GameEngine.getInstance();
        int i = this.currentAnimationFrame * this.es;
        RectF rectFCF = getUnitBounds();
        dv.a(i, 0, i + this.es, 0 + this.et);
        gameEngine.renderGraphicsEngine.a(this.baseTexture, dv, rectFCF, getBuildingPaint());
        return true;
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: d */
    public void drawOverlay(float f) {
        super.drawOverlay(f);
        if (this.overlayTexture == null) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        if (isBuildingActive()) {
            gameEngine.renderGraphicsEngine.b(this.overlayTexture, (this.posX - ((int) (this.overlayTexture.t + 0.1f))) - gameEngine.viewpointXSnapped, (this.posY - ((int) (this.overlayTexture.u + 0.1f))) - gameEngine.viewpointYSnapped, getBuildingPaint());
            return;
        }
        RectF rectFCF = getUnitBounds();
        dv.a(0, 0, 0 + this.es, 0 + this.et);
        gameEngine.renderGraphicsEngine.a(this.overlayTexture, dv, rectFCF, getBuildingPaint());
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bI */
    public boolean isBuildingUnit() {
        return true;
    }
}
