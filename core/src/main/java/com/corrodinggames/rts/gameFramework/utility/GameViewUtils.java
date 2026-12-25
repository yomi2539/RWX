package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitMovementType;
import com.corrodinggames.rts.game.units.air.AirUnit;
import com.corrodinggames.rts.game.units.sea.WaterUnit;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.path.PathEngine;
import com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.Paint;

import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.y */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/y.class */
public final class GameViewUtils {
    static final Paint a = new Paint();
    static final RectF b = new RectF();
    /* JADX INFO: renamed from: c */
    static ArrayList<DebugDrawItem> debugDrawItems = new ArrayList<>();
    /* JADX INFO: renamed from: d */
    static final Rect tempRect;
    /* JADX INFO: renamed from: e */
    static final RectF tempRectF;
    /* JADX INFO: renamed from: f */
    static Paint fallbackPaint;
    /* JADX INFO: renamed from: g */
    static PaintCache[] paintCache;
    /* JADX INFO: renamed from: h */
    static boolean paintCacheOverflowLogged;

    static {
        a.a(205, 255, 0, 0);
        a.a(Paint.Style.STROKE);
        tempRect = new Rect();
        tempRectF = new RectF();
        fallbackPaint = new Paint();
        paintCache = new PaintCache[30];
        paintCacheOverflowLogged = false;
    }

    /* JADX INFO: renamed from: a */
    public static void drawCircle(BaseUnit baseUnit, float f2) {
        drawCircleWithAltPaint(baseUnit, f2, false, false);
    }

    /* JADX INFO: renamed from: a */
    public static void drawCircleForced(BaseUnit baseUnit, float f2, boolean z) {
        drawCircleWithAltPaint(baseUnit, f2, z, false);
    }

    /* JADX INFO: renamed from: a */
    public static boolean isSingleSelected(BaseUnit baseUnit) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (baseUnit.isSelected && gameEngine.gameUI.getSelectedUnitCount() == 1 && !gameEngine.gameUI.interfaceRenderer.isSelecting) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public static void drawCircleWithAltPaint(BaseUnit baseUnit, float f2, boolean z, boolean z2) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (isSingleSelected(baseUnit) || z) {
            float f3 = baseUnit.posX - gameEngine.viewpointXSnapped;
            float f4 = baseUnit.posY - gameEngine.viewpointYSnapped;
            Paint paint = BaseUnit.dg;
            if (z2) {
                paint = BaseUnit.dh;
            }
            gameEngine.renderGraphicsEngine.a(f3, f4, f2, paint);
        }
    }

    /* JADX INFO: renamed from: a */
    public static void drawCircleWithColor(BaseUnit baseUnit, float f2, int i, int i2, boolean z) {
        GameEngine gameEngine = GameEngine.getInstance();
        if ((baseUnit.isSelected && gameEngine.gameUI.getSelectedUnitCount() < 10) || z) {
            float f3 = baseUnit.posX - gameEngine.viewpointXSnapped;
            float f4 = baseUnit.posY - gameEngine.viewpointYSnapped;
            Paint paint = BaseUnit.dk;
            paint.b(i);
            paint.a(i2);
            gameEngine.renderGraphicsEngine.a(f3, f4, f2, paint);
        }
    }

    /* JADX INFO: renamed from: b */
    public static void drawCircleWithDefaultPaint(BaseUnit baseUnit, float f2, boolean z) {
        drawCircleWithPaint(baseUnit, f2, z, BaseUnit.di);
    }

    /* JADX INFO: renamed from: a */
    public static void drawCircleWithPaint(BaseUnit baseUnit, float f2, boolean z, Paint paint) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (isSingleSelected(baseUnit) || z) {
            gameEngine.renderGraphicsEngine.a(baseUnit.posX - gameEngine.viewpointXSnapped, baseUnit.posY - gameEngine.viewpointYSnapped, f2, paint);
        }
    }

    /* JADX INFO: renamed from: a */
    public static void drawTextureQuad(Texture texture, float f2, float f3, float f4, float f5, float f6, Paint paint, int i, int i2, int i3) {
        GameEngine gameEngine = GameEngine.getInstance();
        int i4 = 0 + (i3 * i);
        tempRect.a(i4, 0, i4 + i, 0 + i2);
        float f7 = f6 * 0.5f;
        float f8 = f3 - f4;
        float f9 = i * f7;
        float f10 = i2 * f7;
        tempRectF.a(f2 - f9, f8 - f10, f2 + f9, f8 + f10);
        GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
        graphicsEngine.k();
        graphicsEngine.a(f5 + 90.0f, f2, f8);
        if (f6 != 1.0f) {
            graphicsEngine.a(f6, f6, f2, f8);
        }
        graphicsEngine.a(texture, tempRect, tempRectF, paint);
        graphicsEngine.l();
    }

    /* JADX INFO: renamed from: a */
    public static boolean canTransport(BaseUnit baseUnit, boolean z, boolean z2) {
        if (baseUnit.canTransportUnits() && z2) {
            return false;
        }
        if ((z && ((baseUnit instanceof AirUnit) || (baseUnit instanceof WaterUnit))) || baseUnit.isBuildingUnit()) {
            return false;
        }
        if ((z && (baseUnit.isWaterUnit() || baseUnit.isAirborne())) || baseUnit.isUntransportable() || baseUnit.transportContainer != null || baseUnit.parentEntity != null) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: a */
    public static Paint createRenderPaint() {
        GamePaint gamePaint = new GamePaint();
        if (GameEngine.getInstance().settingsEngine.renderAntiAlias) {
            gamePaint.a(true);
            gamePaint.d(true);
            gamePaint.b(true);
        } else {
            gamePaint.a(false);
            gamePaint.d(false);
            gamePaint.b(false);
        }
        return gamePaint;
    }

    /* JADX INFO: renamed from: b */
    public static GamePaint createBasicPaint() {
        GamePaint gamePaint = new GamePaint();
        gamePaint.a(false);
        gamePaint.d(false);
        gamePaint.b(false);
        return gamePaint;
    }

    /* JADX INFO: renamed from: a */
    public static void drawUnitEffects(OrderableUnit orderableUnit) {
        if (!orderableUnit.isDead) {
            int techLevel = orderableUnit.getTechLevel();
            for (int i = 0; i < techLevel; i++) {
                drawUnitEffect(orderableUnit, i);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static void drawUnitEffectTexture(OrderableUnit orderableUnit, Texture texture, float f2, int i) {
        if (!orderableUnit.isDead && f2 != 0.0f) {
            GameEngine gameEngine = GameEngine.getInstance();
            Vector3D vector3DD = orderableUnit.getTurretBarrelPosition3D(i);
            gameEngine.renderGraphicsEngine.k();
            gameEngine.renderGraphicsEngine.b(vector3DD.x - gameEngine.viewpointXSnapped, ((vector3DD.y - vector3DD.z) - orderableUnit.posZ) - gameEngine.viewpointYSnapped);
            gameEngine.renderGraphicsEngine.a(f2, f2);
            gameEngine.renderGraphicsEngine.a(texture, 0.0f, 0.0f, (Paint) null);
            gameEngine.renderGraphicsEngine.l();
        }
    }

    /* JADX INFO: renamed from: a */
    public static void drawUnitEffect(OrderableUnit orderableUnit, int i) {
        Texture textureD = orderableUnit.getTurretTexture(i);
        if (textureD == null) {
            return;
        }
        float fP = orderableUnit.getTurretImageScale(i);
        Paint renderPaint = orderableUnit.getRenderPaint();
        GameEngine gameEngine = GameEngine.getInstance();
        Vector3D vector3DF = orderableUnit.getTurretBasePosition3D(i);
        float f2 = vector3DF.x - GameEngine.getInstance().viewpointXSnapped;
        float f3 = ((vector3DF.y - GameEngine.getInstance().viewpointYSnapped) - orderableUnit.posZ) - vector3DF.z;
        GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
        graphicsEngine.k();
        if (fP != 1.0f) {
            graphicsEngine.a(fP, fP, f2, f3);
        }
        graphicsEngine.a(orderableUnit.movementLevels[i].targetX + 90.0f, f2, f3);
        graphicsEngine.b(textureD, (f2 - textureD.t) - orderableUnit.getTurretImageDrawOffsetX(i), (f3 - textureD.u) - orderableUnit.getTurretImageDrawOffsetY(i), renderPaint);
        graphicsEngine.l();
    }

    /* JADX INFO: renamed from: a */
    public static boolean isPositionBlockedForUnit(BaseUnit baseUnit, float f2, float f3) {
        return !isTileBlockedForMovement(f2, f3, baseUnit.getMovementType());
    }

    /* JADX INFO: renamed from: a */
    public static boolean isTileBlockedForMovement(float f2, float f3, UnitMovementType unitMovementType) {
        PathEngine pathEngine = GameEngine.getInstance().pathfindingEngine;
        TileMap tileMap = GameEngine.getInstance().tileMap;
        tileMap.setCursorTileIndexFromWorldPoint(f2, f3);
        return pathEngine.isTileBlockedForMovement(unitMovementType, tileMap.cursorTileX, tileMap.cursorTileY);
    }

    /* JADX INFO: renamed from: b */
    public static short getIsolatedGroupId(float f2, float f3, UnitMovementType unitMovementType) {
        PathEngine pathEngine = GameEngine.getInstance().pathfindingEngine;
        TileMap tileMap = GameEngine.getInstance().tileMap;
        PathCostMap pathCostMapA = pathEngine.getCostMap(unitMovementType);
        if (pathCostMapA.g == null) {
            return (short) -3;
        }
        tileMap.setCursorTileIndexFromWorldPoint(f2, f3);
        int i = tileMap.cursorTileX;
        int i2 = tileMap.cursorTileY;
        if (!tileMap.isInBounds(i, i2)) {
            return (short) -2;
        }
        return pathCostMapA.g[(i * pathCostMapA.height) + i2];
    }

    /* JADX INFO: renamed from: c */
    public static int getGroupSize(float f2, float f3, UnitMovementType unitMovementType) {
        short sB = getIsolatedGroupId(f2, f3, unitMovementType);
        if (sB == -3 || sB == -2 || sB == -1 || sB == 0) {
            return 0;
        }
        Integer num = (Integer) GameEngine.getInstance().pathfindingEngine.getCostMap(unitMovementType).h.get(Short.valueOf(sB));
        if (num == null) {
            GameEngine.logColored("Could not find groupSize for:" + ((int) sB) + " at X:" + f2 + " y:" + f3);
            return 0;
        }
        return num.intValue();
    }

    /* JADX INFO: renamed from: a */
    public static boolean isInMap(float f2, float f3) {
        TileMap tileMap = GameEngine.getInstance().tileMap;
        if (tileMap == null) {
            GameEngine.log("isInMap called without map loaded");
            return false;
        }
        return tileMap.isInBounds((int) (f2 * tileMap.tileScaleX), (int) (f3 * tileMap.tileScaleY));
    }

    /* JADX INFO: renamed from: b */
    public static boolean isOverCliff(float f2, float f3) {
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        if (tileMap == null) {
            GameEngine.log("isOverClift called without map loaded");
            return false;
        }
        return gameEngine.pathfindingEngine.b((int) (f2 * tileMap.tileScaleX), (int) (f3 * tileMap.tileScaleY));
    }

    /* JADX INFO: renamed from: c */
    public static boolean isOverWater(float f2, float f3) {
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        if (tileMap == null) {
            GameEngine.log("isOverWater called without map loaded");
            return false;
        }
        return gameEngine.pathfindingEngine.a((int) (f2 * tileMap.tileScaleX), (int) (f3 * tileMap.tileScaleY));
    }

    /* JADX INFO: renamed from: d */
    public static boolean isOverLiquid(float f2, float f3) {
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        if (tileMap == null) {
            GameEngine.log("isOverLiquid called without map loaded");
            return false;
        }
        MapTile tileAtWorldPoint = tileMap.getTileAtWorldPoint(f2, f3);
        if (tileAtWorldPoint == null) {
            return false;
        }
        if (tileAtWorldPoint.isWater || tileAtWorldPoint.isLava) {
            return true;
        }
        return gameEngine.pathfindingEngine.a((int) (f2 * tileMap.tileScaleX), (int) (f3 * tileMap.tileScaleY));
    }

    /* JADX INFO: renamed from: a */
    public static final Paint getPaintArgb(int i, int i2, int i3, int i4, Paint.Style style) {
        return getCachedPaint(Utility.packArgb(i, i2, i3, i4), style);
    }

    /* JADX INFO: renamed from: a */
    public static final Paint getCachedPaint(int i, Paint.Style style) {
        for (int i2 = 0; i2 < paintCache.length; i2++) {
            if (paintCache[i2] == null) {
                PaintCache paintCache = new PaintCache(i, style);
                GameViewUtils.paintCache[i2] = paintCache;
                return paintCache.paint;
            }
            PaintCache paintCache2 = paintCache[i2];
            if (paintCache2.color == i && paintCache2.style == style) {
                return paintCache2.paint;
            }
        }
        if (!paintCacheOverflowLogged) {
            paintCacheOverflowLogged = true;
            GameEngine.logColored("----- getCachingPaint --- Paint fallback was needed!!");
        }
        fallbackPaint.b(i);
        fallbackPaint.a(style);
        return fallbackPaint;
    }

    /* JADX INFO: renamed from: a */
    public static void updateDebugDrawItems(float f2) {
        if (debugDrawItems.size() == 0) {
            return;
        }
        Iterator it = debugDrawItems.iterator();
        while (it.hasNext()) {
            DebugDrawItem debugDrawItem = (DebugDrawItem) it.next();
            if (debugDrawItem.remainingTime <= 0.0f) {
                it.remove();
            } else {
                debugDrawItem.remainingTime -= f2;
                if (f2 == 0.0f && debugDrawItem.remainingTime < 1.0f) {
                    debugDrawItem.remainingTime = -1.0f;
                }
            }
        }
    }

    /* JADX INFO: renamed from: b */
    public static void renderDebugDrawItems(float f2) {
        if (debugDrawItems.size() == 0) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        for (DebugDrawItem debugDrawItem : debugDrawItems) {
            float f3 = debugDrawItem.rect.a;
            float f4 = debugDrawItem.rect.b;
            float f5 = debugDrawItem.rect.c;
            float f6 = debugDrawItem.rect.d;
            if (debugDrawItem.isWorldSpace) {
                f3 -= GameEngine.getInstance().viewpointXSnapped;
                f4 -= GameEngine.getInstance().viewpointYSnapped;
                f5 -= GameEngine.getInstance().viewpointXSnapped;
                f6 -= GameEngine.getInstance().viewpointYSnapped;
            }
            if (debugDrawItem.isExpired) {
                gameEngine.renderGraphicsEngine.a(f3, f4, f5, f6, debugDrawItem.paint);
            } else {
                if (debugDrawItem.isWorldSpace) {
                }
                gameEngine.renderGraphicsEngine.a(debugDrawItem.rect, debugDrawItem.paint);
            }
            if (debugDrawItem.text != null) {
                gameEngine.renderGraphicsEngine.i();
                gameEngine.restoreZoomTransform();
                float f7 = f5;
                float f8 = f6;
                if (debugDrawItem.isWorldSpace) {
                    f7 *= gameEngine.zoom;
                    f8 *= gameEngine.zoom;
                }
                gameEngine.renderGraphicsEngine.a(debugDrawItem.text, f7, f8, debugDrawItem.paint);
                gameEngine.renderGraphicsEngine.j();
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static final boolean hasElapsed(int i, int i2) {
        int i3 = GameEngine.getInstance().gameTimeMillis;
        if (i + i2 < i3 || i3 < i - 1000) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: b */
    public static final boolean isTimeActive(int i, int i2) {
        int i3 = GameEngine.getInstance().gameTimeMillis;
        if (i >= 0 && i + i2 >= i3 && i <= i3) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public static boolean isPathPossible(float f2, float f3, float f4, float f5, UnitMovementType unitMovementType) {
        if (unitMovementType == UnitMovementType.AIR || unitMovementType == UnitMovementType.NONE) {
            return true;
        }
        short sB = getIsolatedGroupId(f2, f3, unitMovementType);
        short sB2 = getIsolatedGroupId(f4, f5, unitMovementType);
        if (sB == -3 || sB2 == -3) {
            String strName = "null";
            if (unitMovementType != null) {
                strName = unitMovementType.name();
            }
            GameEngine.logWarningAndStack("pathPossible: no isolatedGroups found! (" + strName + ")");
        }
        if (sB != -1 && sB2 != -1 && sB != -2 && sB2 != -2 && sB == sB2) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: b */
    public static boolean isPathPossible(BaseUnit baseUnit, float f2, float f3) {
        return isPathPossible(baseUnit.posX, baseUnit.posY, f2, f3, baseUnit.getMovementType());
    }

    /* JADX INFO: renamed from: a */
    public static void findTeamSpawnPoint(PlayerTeam playerTeam, PointF pointF) {
        GameEngine gameEngine = GameEngine.getInstance();
        for (int i = 0; i <= 2; i++) {
            for (BaseUnit baseUnit : BaseUnit.getGlobalUnitList()) {
                if ((baseUnit instanceof BaseUnit) && !baseUnit.isDead && baseUnit.team == playerTeam) {
                    if (i == 0 && baseUnit.isBuilder) {
                        pointF.a(baseUnit.posX, baseUnit.posY);
                        return;
                    } else if (i == 1 && baseUnit.isTargetable) {
                        pointF.a(baseUnit.posX, baseUnit.posY);
                        return;
                    } else if (i == 2) {
                        pointF.a(baseUnit.posX, baseUnit.posY);
                        return;
                    }
                }
            }
        }
        pointF.a(gameEngine.tileMap.getWorldWidth() / 2.0f, gameEngine.tileMap.getWorldHeight() / 2.0f);
    }

    /* JADX INFO: renamed from: a */
    public static void clearTransport(BaseUnit baseUnit, OrderableUnit orderableUnit) {
        baseUnit.transportContainer = null;
        if (baseUnit instanceof OrderableUnit) {
            OrderableUnit orderableUnit2 = (OrderableUnit) baseUnit;
            if (orderableUnit2.parentEntity == orderableUnit) {
                if (orderableUnit2.getAttachmentData() == null) {
                    GameEngine.log("Unload, attachment data is null");
                }
                orderableUnit2.detachFromParent();
            }
        }
    }
}
