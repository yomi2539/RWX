package com.corrodinggames.rts.gameFramework.pathfinding;

import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.k.p */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/k/p.class */
public final class PathPoint {

    /* JADX INFO: renamed from: a */
    public short tileX;

    /* JADX INFO: renamed from: b */
    public short tileY;

    public PathPoint() {
    }

    public PathPoint(short s, short s2) {
        setTile(s, s2);
    }

    /* JADX INFO: renamed from: a */
    public final PathPoint setTile(short s, short s2) {
        this.tileX = s;
        this.tileY = s2;
        return this;
    }

    /* JADX INFO: renamed from: a */
    public final PathPoint copyFrom(PathPoint pathPoint) {
        this.tileX = pathPoint.tileX;
        this.tileY = pathPoint.tileY;
        return this;
    }

    /* JADX INFO: renamed from: a */
    public final PathPoint setFromOpenListNode(PathOpenListNode pathOpenListNode) {
        this.tileX = pathOpenListNode.x;
        this.tileY = pathOpenListNode.y;
        return this;
    }

    /* JADX INFO: renamed from: a */
    public final int getPathScore(PathSolver pathSolver) {
        short s = this.tileX;
        short s2 = this.tileY;
        if (pathSolver.b[(s * pathSolver.h) + s2] == -1 || pathSolver.c[(s * pathSolver.h) + s2] == -1 || pathSolver.d[(s * pathSolver.h) + s2] == -1) {
            return -1;
        }
        return pathSolver.b[(s * pathSolver.h) + s2] + pathSolver.c[(s * pathSolver.h) + s2] + (pathSolver.d[(s * pathSolver.h) + s2] * 10);
    }

    /* JADX INFO: renamed from: a */
    public final int getDistance(PathSolver pathSolver, byte b) {
        return pathSolver.l[b][(this.tileX * pathSolver.h) + this.tileY];
    }

    /* JADX INFO: renamed from: a */
    public final void setDistance(PathSolver pathSolver, byte b, int i) {
        pathSolver.l[b][(this.tileX * pathSolver.h) + this.tileY] = i;
    }

    /* JADX INFO: renamed from: a */
    public final void setVisited(PathSolver pathSolver, byte b, boolean z) {
        if (z) {
            byte[] bArr = pathSolver.m[b];
            int i = (this.tileX * pathSolver.h) + this.tileY;
            bArr[i] = (byte) (bArr[i] | 16);
        } else {
            byte[] bArr2 = pathSolver.m[b];
            int i2 = (this.tileX * pathSolver.h) + this.tileY;
            bArr2[i2] = (byte) (bArr2[i2] & (-17));
        }
    }

    /* JADX INFO: renamed from: b */
    public final boolean isVisited(PathSolver pathSolver, byte b) {
        return pathSolver.l[b][(this.tileX * pathSolver.h) + this.tileY] >= pathSolver.i && (pathSolver.m[b][(this.tileX * pathSolver.h) + this.tileY] & 16) != 0;
    }

    /* JADX INFO: renamed from: c */
    public final byte getDirection(PathSolver pathSolver, byte b) {
        return (byte) (pathSolver.m[b][(this.tileX * pathSolver.h) + this.tileY] & 7);
    }

    /* JADX INFO: renamed from: d */
    public final boolean isClosed(PathSolver pathSolver, byte b) {
        return (pathSolver.m[b][(this.tileX * pathSolver.h) + this.tileY] & 8) != 0;
    }

    /* JADX INFO: renamed from: b */
    public final void setClosed(PathSolver pathSolver, byte b, boolean z) {
        if (z) {
            byte[] bArr = pathSolver.m[b];
            int i = (this.tileX * pathSolver.h) + this.tileY;
            bArr[i] = (byte) (bArr[i] | 8);
        } else {
            byte[] bArr2 = pathSolver.m[b];
            int i2 = (this.tileX * pathSolver.h) + this.tileY;
            bArr2[i2] = (byte) (bArr2[i2] & (-9));
        }
    }

    /* JADX INFO: renamed from: a */
    public final void setDirection(PathSolver pathSolver, byte b, byte b2) {
        byte[] bArr = pathSolver.m[b];
        int i = (this.tileX * pathSolver.h) + this.tileY;
        bArr[i] = (byte) (bArr[i] & (-16));
        byte[] bArr2 = pathSolver.m[b];
        int i2 = (this.tileX * pathSolver.h) + this.tileY;
        bArr2[i2] = (byte) (bArr2[i2] | (b2 & 15));
    }

    /* JADX INFO: renamed from: a */
    public final void setDirectionFromAngle(PathSolver pathSolver, byte b, float f) {
        int i = (int) (((f / 360.0f) * 8.0f) + 0.5f);
        if (i < 0) {
            i += 8;
        }
        if (i > 7) {
            i -= 8;
        }
        if (i < 0) {
            i += 8;
        }
        if (i > 7) {
            i -= 8;
        }
        if (i < 0 || i > 7) {
            GameEngine.log("setCurrentDirectionFromAngle: dir:" + i + " direction:" + f);
            i = 0;
        }
        setDirection(pathSolver, b, (byte) i);
    }

    /* JADX INFO: renamed from: e */
    public final boolean isReached(PathSolver pathSolver, byte b) {
        if (pathSolver.l[b][(this.tileX * pathSolver.h) + this.tileY] >= pathSolver.i) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: f */
    public final PathPoint getNextPoint(PathSolver pathSolver, byte b) {
        PathPoint pathPoint = new PathPoint();
        if (fillNextPoint(pathSolver, b, pathPoint)) {
            return pathPoint;
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public final boolean fillNextPoint(PathSolver pathSolver, byte b, PathPoint pathPoint) {
        if (!isReached(pathSolver, b)) {
            pathPoint.setTile((short) -1, (short) -1);
            return false;
        }
        byte bC = getDirection(pathSolver, b);
        if (isClosed(pathSolver, b)) {
            pathPoint.setTile((short) -1, (short) -1);
            return false;
        }
        int i = 0;
        int i2 = 0;
        if (bC == 0) {
            i = 0 + 1;
        }
        if (bC == 1) {
            i++;
            i2 = 0 + 1;
        }
        if (bC == 2) {
            i2++;
        }
        if (bC == 3) {
            i2++;
            i--;
        }
        if (bC == 4) {
            i--;
        }
        if (bC == 5) {
            i--;
            i2--;
        }
        if (bC == 6) {
            i2--;
        }
        if (bC == 7) {
            i2--;
            i++;
        }
        pathPoint.setTile((short) (this.tileX - i), (short) (this.tileY - i2));
        return true;
    }
}
