package com.corrodinggames.rts.gameFramework.path;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLayer;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitMovementType;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.pathfinding.DynamicUnitPath;
import com.corrodinggames.rts.gameFramework.pathfinding.Path;
import com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap;
import com.corrodinggames.rts.gameFramework.pathfinding.PathSolver;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.Paint;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.k.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/k/l.class */
public final class PathEngine {
    public static final boolean a = false;
    static boolean b;
    static boolean c;
    static boolean d;
    public static DynamicUnitPath e;
    static boolean f;
    static boolean g;
    static boolean h;
    static int i;
    static boolean j;
    static ArrayList<Path> k;
    public static boolean l;
    public static final boolean m;
    /* JADX INFO: renamed from: q */
    public TileMap tileMap;
    /* JADX INFO: renamed from: r */
    int mapSignature;
    /* JADX INFO: renamed from: s */
    public short widthTiles;
    /* JADX INFO: renamed from: t */
    public short heightTiles;
    /* JADX INFO: renamed from: x */
    public PathCostMap noneCostMap;
    /* JADX INFO: renamed from: y */
    public PathCostMap landCostMap;
    /* JADX INFO: renamed from: z */
    public PathCostMap buildingCostMap;
    /* JADX INFO: renamed from: A */
    public PathCostMap airCostMap;
    public PathCostMap B;
    public PathCostMap C;
    public PathCostMap D;
    public PathCostMap E;
    public boolean n = true;
    PathSolver o = new PathSolver(this);
    boolean p = true;
    public ArrayList u = new ArrayList();
    public PathCostMap[] v = new PathCostMap[0];
    public Paint w = new Paint();
    Paint F = new Paint();
    public Object G = new Object();
    LinkedList<Path> I = new LinkedList();
    LinkedList<Path> J = new LinkedList();
    Object K = new Object();
    ArrayList<PathSolver> H = new ArrayList();

    static {
        b = !GameEngine.isGameBeta;
        c = false;
        d = false;
        f = false;
        g = false;
        h = false;
        i = 20;
        j = false;
        k = new ArrayList();
        l = false;
        m = false;
    }

    /* JADX INFO: renamed from: a */
    public PathCostMap getCostMap(UnitMovementType unitMovementType) {
        for (PathCostMap pathCostMap : this.v) {
            if (pathCostMap.a == unitMovementType) {
                return pathCostMap;
            }
        }
        return null;
    }

    public boolean isTileBlockedForMovement(UnitMovementType unitMovementType, int i2, int i3) {
        return isTileBlocked(getCostMap(unitMovementType), i2, i3);
    }

    /* JADX INFO: renamed from: b */
    public boolean isTileBlockedIgnoringBuildings(UnitMovementType unitMovementType, int i2, int i3) {
        return isTileBlocked(getCostMap(unitMovementType), i2, i3, true);
    }

    /* JADX INFO: renamed from: a */
    public boolean isTileBlocked(PathCostMap pathCostMap, int i2, int i3) {
        return isTileBlocked(pathCostMap, i2, i3, false);
    }

    /* JADX INFO: renamed from: a */
    public boolean isTileBlocked(PathCostMap pathCostMap, int i2, int i3, boolean z) {
        if (!this.tileMap.isInBounds(i2, i3)) {
            return true;
        }
        if (pathCostMap.a == UnitMovementType.AIR) {
            return false;
        }
        int i4 = (i2 * this.heightTiles) + i3;
        if ((!z && pathCostMap.e[i4] == -1) || pathCostMap.d[i4] == -1 || pathCostMap.f[i4] == -1) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: b */
    public final int getTileCost(PathCostMap pathCostMap, int i2, int i3) {
        if (!this.tileMap.isInBounds(i2, i3)) {
            return -1;
        }
        if (pathCostMap.a == UnitMovementType.AIR) {
            return 0;
        }
        int i4 = (i2 * this.heightTiles) + i3;
        if (pathCostMap.d[i4] == -1 || pathCostMap.e[i4] == -1 || pathCostMap.f[i4] == -1) {
            return -1;
        }
        return pathCostMap.d[i4] + pathCostMap.e[i4] + (pathCostMap.f[i4] * 10);
    }

    /* JADX INFO: renamed from: c */
    public final int getClearanceAt(PathCostMap pathCostMap, int i2, int i3) {
        if (!this.tileMap.isInBounds(i2, i3)) {
            return -1;
        }
        if (pathCostMap.a == UnitMovementType.AIR) {
            return 4;
        }
        if (pathCostMap.j == null) {
            return -1;
        }
        return pathCostMap.j[(i2 * this.heightTiles) + i3];
    }

    public boolean a(int i2, int i3) {
        if (!this.tileMap.isInBounds(i2, i3)) {
            return true;
        }
        int i4 = (i2 * this.heightTiles) + i3;
        if (this.D.d[i4] != -1 || this.airCostMap.d[i4] == -1) {
            return false;
        }
        return true;
    }

    public boolean b(int i2, int i3) {
        if (!this.tileMap.isInBounds(i2, i3)) {
            return true;
        }
        int i4 = (i2 * this.heightTiles) + i3;
        if (this.C.d[i4] != -1 || this.E.d[i4] == -1) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: a */
    public synchronized void setupMapCosts(TileMap tileMap, boolean z) {
        finishQueuedPaths();
        GameEngine.log("PathEngine: Setting up map costs");
        boolean z2 = false;
        if (z && this.tileMap != null && this.tileMap == tileMap && this.widthTiles == tileMap.groundLayer.widthTiles && this.heightTiles == tileMap.groundLayer.heightTiles) {
            if (this.mapSignature == PathCostMap.calculateMapSignature(tileMap)) {
                GameEngine.log("PathEngine: Keeping existing map costs");
                z2 = true;
            } else {
                GameEngine.log("PathEngine: Error: Map checksum does not match!!!");
            }
        }
        if (z2) {
        }
        this.tileMap = tileMap;
        this.mapSignature = PathCostMap.calculateMapSignature(tileMap);
        this.widthTiles = (short) tileMap.groundLayer.widthTiles;
        this.heightTiles = (short) tileMap.groundLayer.heightTiles;
        e = null;
        this.u.clear();
        this.v = new PathCostMap[0];
        this.noneCostMap = new PathCostMap(this, UnitMovementType.NONE, this.widthTiles, this.heightTiles);
        this.landCostMap = new PathCostMap(this, UnitMovementType.LAND, this.widthTiles, this.heightTiles);
        this.landCostMap.buildIsolatedGroups();
        this.landCostMap.buildClearanceCost((OrderableUnit) null);
        this.buildingCostMap = new PathCostMap(this, UnitMovementType.BUILDING, this.widthTiles, this.heightTiles);
        this.airCostMap = new PathCostMap(this, UnitMovementType.WATER, this.widthTiles, this.heightTiles);
        this.airCostMap.buildIsolatedGroups();
        this.airCostMap.buildClearanceCost((OrderableUnit) null);
        this.B = new PathCostMap(this, UnitMovementType.AIR, this.widthTiles, this.heightTiles);
        this.C = new PathCostMap(this, UnitMovementType.HOVER, this.widthTiles, this.heightTiles);
        this.C.buildIsolatedGroups();
        this.C.buildClearanceCost((OrderableUnit) null);
        this.D = new PathCostMap(this, UnitMovementType.OVER_CLIFF, this.widthTiles, this.heightTiles);
        this.D.buildIsolatedGroups();
        this.D.buildClearanceCost((OrderableUnit) null);
        this.E = new PathCostMap(this, UnitMovementType.OVER_CLIFF_WATER, this.widthTiles, this.heightTiles);
        this.E.buildIsolatedGroups();
        this.E.buildClearanceCost((OrderableUnit) null);
        Iterator it = this.H.iterator();
        while (it.hasNext()) {
            ((PathSolver) it.next()).setupMap(tileMap);
        }
        this.o.setupMap(tileMap);
        GameEngine.log("PathEngine: Ready");
    }

    /* JADX INFO: renamed from: a */
    public void debugDrawCostMap() {
        int i2;
        int i3;
        int i4;
        GameEngine gameEngine = GameEngine.getInstance();
        PathCostMap pathCostMap = this.landCostMap;
        Rect rect = new Rect();
        float f2 = gameEngine.viewpointXSnapped;
        float f3 = gameEngine.viewpointYSnapped;
        float f4 = gameEngine.visibleWorldWidth;
        float f5 = gameEngine.visibleWorldHeight;
        MapLayer mapLayer = gameEngine.tileMap.groundLayer;
        int i5 = (int) ((f2 * this.tileMap.tileScaleX) - 1.0f);
        if (i5 < 0) {
            i5 = 0;
        }
        int i6 = (int) ((f3 * this.tileMap.tileScaleY) - 1.0f);
        if (i6 < 0) {
            i6 = 0;
        }
        int i7 = (int) (((f2 + f4) * this.tileMap.tileScaleX) + 1.0f);
        if (i7 > this.widthTiles - 1) {
            i7 = this.widthTiles - 1;
        }
        int i8 = (int) (((f3 + f5) * this.tileMap.tileScaleY) + 1.0f);
        if (i8 > this.heightTiles - 1) {
            i8 = this.heightTiles - 1;
        }
        for (int i9 = i5; i9 < i7 + 1; i9++) {
            for (int i10 = i6; i10 < i8 + 1; i10++) {
                if (mapLayer.getTileAt(i9, i10) != null) {
                    int i11 = i9 * this.tileMap.tileWorldSizeX;
                    int i12 = i10 * this.tileMap.tileWorldSizeY;
                    rect.a(i11, i12, i11 + this.tileMap.tileWorldSizeX, i12 + this.tileMap.tileWorldSizeY);
                    rect.a((int) (-f2), (int) (-f3));
                    boolean zB = rect.b((int) (gameEngine.gameUI.selectionBoxStartX / gameEngine.zoom), (int) (gameEngine.gameUI.selectionBoxStartY / gameEngine.zoom));
                    if (!g || zB) {
                        byte b2 = pathCostMap.d[(i9 * this.heightTiles) + i10];
                        byte b3 = pathCostMap.e[(i9 * this.heightTiles) + i10];
                        int i13 = pathCostMap.f[(i9 * this.heightTiles) + i10];
                        if (b2 == -1) {
                            i2 = 255;
                        } else {
                            i2 = b2 * 2;
                        }
                        if (b3 == -1) {
                            i3 = 255;
                        } else {
                            i3 = b3 * 2;
                        }
                        if (i13 == -1) {
                            i4 = 255;
                        } else {
                            if (i13 != 0) {
                                i13 += 30;
                            }
                            i4 = i13 * 2;
                        }
                        this.F.a(128, i2, i3, i4);
                        gameEngine.renderGraphicsEngine.b(rect, this.F);
                        if (zB && pathCostMap.f != null) {
                            gameEngine.renderGraphicsEngine.a("o:" + ((int) pathCostMap.f[(i9 * this.heightTiles) + i10]), rect.d(), rect.e(), gameEngine.loadingPaint);
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void updateCostsForUnit(OrderableUnit orderableUnit) {
        if (orderableUnit != null) {
            PlayerTeam.notifyAllTeamsUnitBuilt(orderableUnit);
        }
        for (PathCostMap pathCostMap : this.v) {
            pathCostMap.buildBuildingCost(orderableUnit);
        }
        this.landCostMap.buildClearanceCost(orderableUnit);
        this.C.buildClearanceCost(orderableUnit);
        this.D.buildClearanceCost(orderableUnit);
        this.E.buildClearanceCost(orderableUnit);
    }

    /* JADX INFO: renamed from: b */
    public void updateUnitProximityCosts() {
        for (PathCostMap pathCostMap : this.v) {
            pathCostMap.buildUnitProximityCost();
        }
    }

    public PathEngine() {
        this.H.add(new PathSolver(this));
        int iDoubleToString = Utility.getCpuCoreCount();
        if (iDoubleToString > 1) {
            GameEngine.log("PathEngine", "We have " + iDoubleToString + " cores, creating extra solvers");
            this.H.add(new PathSolver(this));
        } else {
            GameEngine.log("PathEngine", "We only have one core, using single solver");
        }
        Iterator it = this.H.iterator();
        while (it.hasNext()) {
            ((PathSolver) it.next()).startWorkerThread();
        }
    }

    /* JADX INFO: renamed from: c */
    public void cancelQueuedPaths() {
        Iterator it = this.I.iterator();
        while (it.hasNext()) {
            ((Path) it.next()).w = true;
        }
        this.I.clear();
        clearQueuedPathQueue();
    }

    /* JADX INFO: renamed from: d */
    public void finishQueuedPaths() {
        Iterator it = this.I.iterator();
        while (it.hasNext()) {
            waitForPath((Path) it.next());
        }
        this.I.clear();
        clearQueuedPathQueue();
    }

    /* JADX INFO: renamed from: a */
    public void updateCostMap(PathCostMap pathCostMap, boolean z) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (!z) {
            if (pathCostMap.k + 50 < gameEngine.currentTick) {
                pathCostMap.k = gameEngine.currentTick - 40;
                pathCostMap.buildUnitProximityCost();
            }
            pathCostMap.rebuildCostsIfDirty(z);
            return;
        }
        if (pathCostMap.k + 30 < gameEngine.currentTick) {
            pathCostMap.k = gameEngine.currentTick;
            pathCostMap.buildUnitProximityCost();
        }
        pathCostMap.rebuildCostsIfDirty(z);
    }

    /* JADX INFO: renamed from: a */
    public Path createPath(boolean z) {
        Path path;
        if (OrderableUnit.L) {
            path = new DynamicUnitPath(this, z);
        } else {
            path = new Path(this, z);
        }
        return path;
    }

    /* JADX INFO: renamed from: a */
    public void requestPath(Path path, boolean z) {
        requestPath(path, z, false);
    }

    /* JADX INFO: renamed from: a */
    public void requestPath(Path path, boolean z, boolean z2) {
        if (!this.p) {
            GameEngine.log("PathEngine", "Cannot start new path, not running");
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        updateCostMap(getCostMap(path.movementType), z);
        path.loadPathCostMap();
        path.remainingTimeMs = 300.0f;
        int iAbs = Utility.abs(path.startTileX - path.endTileX);
        int iAbs2 = Utility.abs(path.startTileY - path.endTileY);
        if (iAbs < 15 && iAbs2 < 15) {
            path.remainingTimeMs = 12.0f;
        } else if (iAbs < 50 && iAbs2 < 50) {
            path.remainingTimeMs = 16.0f;
        } else if (iAbs < 200 && iAbs2 < 200) {
            path.remainingTimeMs = 24.0f;
        } else if (iAbs < 400 && iAbs2 < 400) {
            path.remainingTimeMs = 50.0f;
        } else if (iAbs < 1000 && iAbs2 < 1000) {
            path.remainingTimeMs = 100.0f;
        } else if (iAbs < 2000 && iAbs2 < 2000) {
            path.remainingTimeMs = 200.0f;
        }
        if (!gameEngine.networkEngine.networkGameActive && !gameEngine.replayEngine.isActive()) {
            if (iAbs < 1000 && iAbs2 < 1000) {
                path.remainingTimeMs = 180.0f;
            } else {
                path.remainingTimeMs = 360.0f;
            }
        }
        if (path.isLowPriority) {
            path.remainingTimeMs *= 2.0f;
            path.remainingTimeMs += 50.0f;
        }
        path.allowedDelayMs = path.remainingTimeMs;
        if (!this.n || z2) {
            this.o.setupNewPath(path);
            this.o.completePendingPath();
            this.I.add(path);
        } else {
            enqueuePath(path);
            this.I.add(path);
        }
    }

    /* JADX INFO: renamed from: a */
    public void updateQueuedPaths(float f2) {
        dispatchQueuedPaths();
    }

    /* JADX INFO: renamed from: b */
    public void update(float f2) {
        for (PathCostMap pathCostMap : this.v) {
            pathCostMap.p = 0;
            if (pathCostMap.o) {
                pathCostMap.o = false;
                pathCostMap.buildBuildingCost(null);
            }
        }
        dispatchQueuedPaths();
        updateUnfinishedPaths(f2);
    }

    /* JADX INFO: renamed from: c */
    public void renderDebug(float f2) {
        if (j) {
            for (Path path : k) {
                path.debugDrawPath();
                path.debugDrawEndTile();
            }
        }
        if (d) {
            boolean z = true;
            GameEngine gameEngine = GameEngine.getInstance();
            if (gameEngine.gameUI.selectedUnitsList.size > 0) {
                BaseUnit baseUnitA = gameEngine.gameUI.selectedUnitsList.get(0);
                if (baseUnitA instanceof OrderableUnit) {
                    OrderableUnit orderableUnit = (OrderableUnit) baseUnitA;
                    if (orderableUnit.pathPositionProvider != null) {
                        orderableUnit.pathPositionProvider.debugDraw(orderableUnit);
                        z = false;
                    }
                }
            }
            if (z) {
            }
        }
        if (f) {
            debugDrawCostMap();
        }
        if (h) {
        }
    }

    /* JADX INFO: renamed from: e */
    public boolean isGoingToBlockThisFrame() {
        for (Path path : this.I) {
            if (path.remainingTimeMs <= 0.0f && !path.hasPathPoints()) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: f */
    public String getDelayedPathStatus() {
        String str = null;
        int i2 = 0;
        for (Path path : this.I) {
            if (path.remainingTimeMs <= 0.0f && !path.hasPathPoints()) {
                if (str == null) {
                    str = "[distance:" + Utility.distance(path.startTileX, path.startTileY, path.endTileX, path.endTileY) + ", allowedDelay:" + path.allowedDelayMs + " lowPriority:" + path.isLowPriority + "]";
                }
                i2++;
            }
        }
        String str2 = "(total:" + i2 + ") ";
        if (str != null) {
            str2 = str2 + str;
        }
        return str2;
    }

    /* JADX INFO: renamed from: d */
    private void updateUnfinishedPaths(float f2) {
        Iterator it = this.I.iterator();
        while (it.hasNext()) {
            Path path = (Path) it.next();
            if (path.remainingTimeMs <= 0.0f) {
                path.remainingTimeMs = 0.0f;
                path.isTimedOut = true;
                if (j) {
                    k.add(path);
                    if (k.size() > 10) {
                        k.remove(0);
                    }
                }
                if (!path.hasPathPoints()) {
                    if (GameEngine.getInstance().isInNetworkOrReplay()) {
                        GameEngine.log("PathEngine", "updateUnfinishedPaths: path wasn't solved, isGoingToBlockThisFrame did not protect");
                    }
                    waitForPath(path);
                }
                if (path.hasPathPoints()) {
                    it.remove();
                }
            } else {
                path.remainingTimeMs -= f2;
            }
        }
    }

    /* JADX INFO: renamed from: g */
    private Path pollQueuedPath() {
        Path path = null;
        for (Path path2 : this.J) {
            if (path == null || path.remainingTimeMs > path2.remainingTimeMs) {
                path = path2;
            }
        }
        if (path == null) {
            throw new RuntimeException("Failed to find any paths");
        }
        if (!this.J.remove(path)) {
            throw new RuntimeException("Failed remove found path");
        }
        return path;
    }

    /* JADX INFO: renamed from: b */
    private void enqueuePath(Path path) {
        synchronized (this.K) {
            this.J.add(path);
        }
    }

    /* JADX INFO: renamed from: h */
    private void clearQueuedPathQueue() {
        synchronized (this.K) {
            this.J.clear();
        }
    }

    /* JADX INFO: renamed from: i */
    private void dispatchQueuedPaths() {
        PathSolver pathSolverJ;
        LinkedList linkedList = this.J;
        if (linkedList.size() > 0) {
            synchronized (this.K) {
                while (linkedList.size() > 0 && (pathSolverJ = getAvailableSolver()) != null) {
                    Path pathG = pollQueuedPath();
                    if (!pathG.isSolved) {
                        dispatchPath(pathSolverJ, pathG);
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: j */
    private PathSolver getAvailableSolver() {
        for (PathSolver pathSolver : this.H) {
            if (pathSolver.s) {
                return pathSolver;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public void waitForPath(Path path) {
        PathSolver pathSolverJ;
        if (!path.isSolved) {
            while (true) {
                synchronized (this.G) {
                    pathSolverJ = getAvailableSolver();
                    if (pathSolverJ != null) {
                        break;
                    } else {
                        try {
                            this.G.wait(2000L);
                        } catch (InterruptedException e2) {
                        }
                    }
                }
            }
            dispatchPath(pathSolverJ, path);
        }
        boolean z = false;
        long currentTimeMillis = GameEngine.getCurrentTimeMillis();
        while (true) {
            synchronized (this.G) {
                if (path.hasPathPoints()) {
                    break;
                }
                z = true;
                dispatchQueuedPaths();
                try {
                    this.G.wait(2000L);
                } catch (InterruptedException e3) {
                }
            }
            if (!z && b) {
                GameEngine.log("PathEngine", "We were blocked path(" + path.pathId + ") for:" + (GameEngine.getCurrentTimeMillis() - currentTimeMillis));
                return;
            }
        }
        if (!z) {
        }
    }

    /* JADX INFO: renamed from: a */
    private void dispatchPath(PathSolver pathSolver, Path path) {
        synchronized (path) {
            if (!path.isSolved) {
                pathSolver.setupNewPath(path);
                pathSolver.notifyWorker();
            }
        }
    }
}
