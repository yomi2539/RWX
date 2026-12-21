package com.corrodinggames.rts.game.units.custom.tracking;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.CustomUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.ConnectionStatus;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.c.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/c/c.class */
public class AnimationTrackingManager {
    /* JADX INFO: renamed from: d */
    FastArrayList trackingGroups = new FastArrayList();
    /* JADX INFO: renamed from: f */
    public static TrackingSpatialCallback spatialCallback;
    /* JADX INFO: renamed from: a */
    static final Rect sourceRect = new Rect();
    /* JADX INFO: renamed from: b */
    static final RectF destRect = new RectF();
    /* JADX INFO: renamed from: c */
    static final Paint fadePaint = new Paint();
    static Paint e = new Paint();

    static {
        e.a(255, 0, 0, 200);
        spatialCallback = new TrackingSpatialCallback();
    }

    /* JADX INFO: renamed from: a */
    public void refreshTrackingGroups(CustomUnitConfig customUnitConfig) {
        Object[] objArrA = this.trackingGroups.getElements();
        for (int i = this.trackingGroups.size - 1; i >= 0; i--) {
            TrackingGroup trackingGroup = (TrackingGroup) objArrA[i];
            AnimationTrackingEntry animationTrackingEntryA = customUnitConfig.findAnimationChannel(trackingGroup.entry.animationTag);
            if (animationTrackingEntryA != null) {
                trackingGroup.entry = animationTrackingEntryA;
                while (trackingGroup.connections.size() > trackingGroup.entry.maxConnections) {
                    trackingGroup.connections.remove(trackingGroup.connections.size() - 1);
                }
            } else {
                this.trackingGroups.remove(i);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public TrackingGroup getOrCreateGroup(AnimationTrackingEntry animationTrackingEntry, boolean z) {
        int i = this.trackingGroups.size;
        Object[] objArrA = this.trackingGroups.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            TrackingGroup trackingGroup = (TrackingGroup) objArrA[i2];
            if (trackingGroup.entry == animationTrackingEntry) {
                return trackingGroup;
            }
        }
        if (z) {
            TrackingGroup trackingGroup2 = new TrackingGroup(animationTrackingEntry);
            this.trackingGroups.add(trackingGroup2);
            return trackingGroup2;
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public int getConnectionCount(AnimationTrackingEntry animationTrackingEntry) {
        TrackingGroup trackingGroupA = getOrCreateGroup(animationTrackingEntry, false);
        if (trackingGroupA == null) {
            return 0;
        }
        return trackingGroupA.connections.size;
    }

    /* JADX INFO: renamed from: a */
    public void renderConnections(float f2, BaseUnit baseUnit) {
        GameEngine gameEngine = GameEngine.getInstance();
        int i = this.trackingGroups.size;
        if (i == 0) {
            return;
        }
        Object[] objArrA = this.trackingGroups.getElements();
        for (int i2 = 0; i2 < i; i2++) {
            TrackingGroup trackingGroup = (TrackingGroup) objArrA[i2];
            AnimationTrackingEntry animationTrackingEntry = trackingGroup.entry;
            int i3 = trackingGroup.connections.size;
            Object[] objArrA2 = trackingGroup.connections.getElements();
            for (int i4 = i3 - 1; i4 >= 0; i4--) {
                TrackingData trackingData = (TrackingData) objArrA2[i4];
                if (trackingData.drawConnection) {
                    BaseUnit baseUnit2 = trackingData.unit;
                    if (animationTrackingEntry.connectionTexture != null) {
                        Texture texture = animationTrackingEntry.connectionTexture;
                        float f3 = baseUnit.posX - GameEngine.getInstance().viewpointXSnapped;
                        float f4 = ((baseUnit.posY - GameEngine.getInstance().viewpointYSnapped) - baseUnit.posZ) - 10.0f;
                        float fSqrt = texture.u;
                        float angleBetweenPoints = Utility.getAngleBetweenPoints(baseUnit.posX, baseUnit.posY - baseUnit.posZ, baseUnit2.posX, baseUnit2.posY - baseUnit2.posZ);
                        float fDistanceSq = Utility.distanceSq(baseUnit.posX, baseUnit.posY - baseUnit.posZ, baseUnit2.posX, baseUnit2.posY - baseUnit2.posZ);
                        if (fDistanceSq < (texture.q - 2) * (texture.q - 2)) {
                            fSqrt = Utility.fastSquareRootInt((int) fDistanceSq);
                        }
                        gameEngine.renderGraphicsEngine.k();
                        gameEngine.renderGraphicsEngine.a(angleBetweenPoints + 90.0f, f3, f4);
                        sourceRect.a(0, (int) (texture.q - fSqrt), texture.p, texture.q);
                        destRect.a(f3 - texture.r, f4 - fSqrt, f3 + texture.r, f4);
                        Paint paint = GamePaint.r;
                        if (trackingData.d != 0.0f) {
                            paint = fadePaint;
                            int iAbs = (int) Math.abs(trackingData.d * 5.0f);
                            if (iAbs > 250) {
                                iAbs = 250;
                            }
                            paint.a(255, 255, 255 - iAbs, 255 - iAbs);
                        }
                        gameEngine.renderGraphicsEngine.a(texture, sourceRect, destRect, paint);
                        gameEngine.renderGraphicsEngine.l();
                    }
                    if (animationTrackingEntry.connectionPaint != null) {
                        gameEngine.renderGraphicsEngine.a(baseUnit.posX - gameEngine.viewpointXSnapped, (baseUnit.posY - gameEngine.viewpointYSnapped) - baseUnit.posZ, baseUnit2.posX - gameEngine.viewpointXSnapped, (baseUnit2.posY - gameEngine.viewpointYSnapped) - baseUnit2.posZ, animationTrackingEntry.connectionPaint);
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void writeState(GameOutputStream gameOutputStream) throws IOException {
        if (this.trackingGroups.size == 0) {
            gameOutputStream.writeByte(-1);
            return;
        }
        gameOutputStream.writeByte(0);
        short size = (short) this.trackingGroups.size();
        gameOutputStream.writeShort(size);
        Object[] objArrA = this.trackingGroups.getElements();
        for (int i = 0; i < size; i++) {
            TrackingGroup trackingGroup = (TrackingGroup) objArrA[i];
            gameOutputStream.writeAnimationTag(trackingGroup.entry.animationTag);
            gameOutputStream.writeShort((short) trackingGroup.connections.size());
            for (TrackingData trackingData : trackingGroup.connections) {
                gameOutputStream.writeUnitIdOrNullBaseUnit(trackingData.unit);
                gameOutputStream.writeBoolean(trackingData.b);
                gameOutputStream.writeBoolean(trackingData.drawConnection);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void readState(BaseUnit baseUnit, GameInputStream gameInputStream) throws IOException {
        if (gameInputStream.readByte() == -1) {
            return;
        }
        short shortValue = gameInputStream.readShortValue();
        this.trackingGroups.clear();
        for (int i = 0; i < shortValue; i++) {
            AnimationTag animationTag = gameInputStream.readAnimationTag();
            AnimationTrackingEntry animationTrackingEntryA = null;
            if (baseUnit instanceof CustomUnit) {
                animationTrackingEntryA = ((CustomUnit) baseUnit).unitConfig.findAnimationChannel(animationTag);
            }
            TrackingGroup trackingGroup = null;
            if (animationTrackingEntryA != null) {
                trackingGroup = new TrackingGroup(animationTrackingEntryA);
                this.trackingGroups.add(trackingGroup);
            }
            short shortValue2 = gameInputStream.readShortValue();
            for (int i2 = 0; i2 < shortValue2; i2++) {
                TrackingData trackingData = new TrackingData();
                trackingData.unit = gameInputStream.readBaseUnit(ConnectionStatus.EXPECTED);
                trackingData.b = gameInputStream.readBoolean();
                trackingData.drawConnection = gameInputStream.readBoolean();
                if (trackingData.unit != null && trackingGroup != null) {
                    trackingGroup.connections.add(trackingData);
                }
            }
        }
    }
}
