package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.units.custom.CustomUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.LegConfig;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.effects.Effect;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.Paint;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.h */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/h.class */
public class CustomUnitLegController extends CustomUnitRenderHook {
    /* JADX INFO: renamed from: a */
    public static final CustomUnitRenderHook INSTANCE = new CustomUnitLegController();
    /* JADX INFO: renamed from: b */
    static final Rect sourceRect = new Rect();
    /* JADX INFO: renamed from: c */
    static final RectF destRect = new RectF();
    /* JADX INFO: renamed from: d */
    static final Paint fadePaint = new Paint();

    /* JADX INFO: renamed from: a */
    public static void renderLegs(CustomUnit customUnit, float f, boolean z, boolean z2) {
        LegInstance[] legInstanceArr = customUnit.legInstances;
        if (legInstanceArr == null) {
            return;
        }
        CustomUnitConfig customUnitConfig = customUnit.unitConfig;
        float f2 = customUnit.rotationSpeed;
        if (customUnitConfig.lockLegRotationWithMainTurret) {
            f2 = customUnit.movementLevels[customUnitConfig.mainTurretIndex].targetX;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        if (customUnit.isUnitInvulnerable || customUnit.isUnitParalyzed) {
            for (int i = 0; i < customUnitConfig.legConfig.length; i++) {
                legInstanceArr[i].needsReset = true;
            }
            customUnit.updateLegs();
        }
        float maxHealth = customUnit.getRenderScale();
        Paint renderPaint = null;
        boolean z3 = gameEngine.shouldDrawUnitLegDetails || customUnit.isUnitParalyzed;
        for (int i2 = 0; i2 < legInstanceArr.length; i2++) {
            LegConfig legConfig = customUnitConfig.legConfig[i2];
            if ((legConfig.drawOverBody == z || legConfig.shadowTexture != null) && legConfig.drawUnderAllUnits == z2 && !legConfig.hiddenStatic && (legConfig.hiddenLogic == null || !legConfig.hiddenLogic.read(customUnit))) {
                LegInstance legInstance = legInstanceArr[i2];
                if (legInstance.alpha > 0.0f) {
                    float f3 = customUnit.posZ + legInstance.height;
                    if (renderPaint == null) {
                        renderPaint = customUnit.getRenderPaint();
                    }
                    Paint paint = renderPaint;
                    float fL = 1.0f;
                    if (f3 < -0.3f) {
                        fL = customUnit.getSubmergedRenderAlpha(f3) * 0.003921569f;
                    }
                    if (legInstance.alpha < 1.0f) {
                        fL *= legInstance.alpha;
                    }
                    if (fL < 1.0f) {
                        int i3 = (int) (255.0f * fL);
                        if (paint.f() != i3) {
                            fadePaint.a(paint);
                            int iF = fadePaint.f();
                            if (iF < i3) {
                                i3 = iF;
                            }
                            fadePaint.c(i3);
                            paint = fadePaint;
                        }
                    }
                    float f4 = (customUnit.posX + legInstance.x) - gameEngine.viewpointXSnapped;
                    float f5 = (((customUnit.posY + legInstance.y) - gameEngine.viewpointYSnapped) - legInstance.height) - customUnit.posZ;
                    GraphicsEngine graphicsEngine = gameEngine.renderGraphicsEngine;
                    if (maxHealth != 1.0f) {
                        graphicsEngine.k();
                        graphicsEngine.a(maxHealth, maxHealth, f4, f5);
                    }
                    if (legConfig.shadowTexture != null && !z && gameEngine.shouldDrawUnitShadows && legInstance.height + customUnit.posZ > 0.0f) {
                        graphicsEngine.a(legConfig.shadowTexture, f4, f5 + legInstance.height + customUnit.posZ, legInstance.angle + legInstance.animationRotation + legConfig.drawDirOffset, customUnit.getSelectionPaint());
                    }
                    if (legConfig.drawOverBody == z) {
                        Texture texture = legConfig.footTexture;
                        if (legConfig.footTeamTextures != null) {
                            texture = legConfig.footTeamTextures[customUnit.team.getTeamColorIndex()];
                        }
                        if (!legConfig.drawFootOnTop && ((z3 || legConfig.drawFootWhenZoomedOut) && texture != null)) {
                            graphicsEngine.a(texture, f4, f5, legInstance.angle + legInstance.animationRotation + legConfig.drawDirOffset, paint);
                        }
                        Texture texture2 = legConfig.legTexture;
                        if (legConfig.legTeamTextures != null) {
                            texture2 = legConfig.legTeamTextures[customUnit.team.getTeamColorIndex()];
                        }
                        if (texture2 != null && (z3 || legConfig.drawLegWhenZoomedOut)) {
                            float f6 = texture2.u;
                            float fSqrt = f6;
                            float fFastCos = Utility.fastCos(f2);
                            float fFastSin = Utility.fastSin(f2);
                            float f7 = (fFastCos * legConfig.attachY) - (fFastSin * legConfig.attachX);
                            float f8 = (fFastSin * legConfig.attachY) + (fFastCos * legConfig.attachX);
                            float angleBetweenPoints = Utility.getAngleBetweenPoints(legInstance.x, legInstance.y, f7, f8);
                            float fDistanceSq = Utility.distanceSq(legInstance.x, legInstance.y, f7, f8);
                            if (fDistanceSq < (f6 - 2.0f) * (f6 - 2.0f)) {
                                fSqrt = Utility.fastSquareRootInt((int) fDistanceSq);
                            }
                            graphicsEngine.k();
                            graphicsEngine.a(angleBetweenPoints + 90.0f, f4, f5);
                            sourceRect.a(0, (int) (f6 - fSqrt), texture2.p, (int) (f6 + fSqrt));
                            destRect.a(f4 - texture2.r, f5 - fSqrt, f4 + texture2.r, f5 + fSqrt);
                            graphicsEngine.a(texture2, sourceRect, destRect, paint);
                            graphicsEngine.l();
                        }
                        if (legConfig.drawFootOnTop && ((z3 || legConfig.drawFootWhenZoomedOut) && texture != null)) {
                            graphicsEngine.a(texture, f4, f5, legInstance.angle + legInstance.animationRotation + legConfig.drawDirOffset, paint);
                        }
                    }
                    if (maxHealth != 1.0f) {
                        graphicsEngine.l();
                    }
                }
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: b */
    public void onUpdateActive(CustomUnit customUnit, float f) {
        Effect effectCreateMuzzleFlash;
        CustomUnitConfig customUnitConfig = customUnit.unitConfig;
        LegInstance[] legInstanceArr = customUnit.legInstances;
        if (legInstanceArr == null) {
            return;
        }
        if (f != 0.0f && customUnit.frameAnimationDelay > 0.3d) {
            return;
        }
        AttachmentSlotDefinition attachmentSlotDefinitionDn = customUnit.getAttachmentData();
        if (attachmentSlotDefinitionDn != null && attachmentSlotDefinitionDn.freezeLegMovement) {
            return;
        }
        if (customUnit.transportContainer != null && attachmentSlotDefinitionDn == null) {
            for (LegInstance legInstance : legInstanceArr) {
                legInstance.needsReset = true;
            }
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        float f2 = customUnit.rotationSpeed;
        if (customUnitConfig.lockLegRotationWithMainTurret) {
            f2 = customUnit.movementLevels[customUnitConfig.mainTurretIndex].targetX;
        }
        float f3 = customUnit.posX - customUnit.previousLegX;
        float f4 = customUnit.posY - customUnit.previousLegY;
        float f5 = customUnit.posZ - customUnit.previousLegZ;
        float f6 = f2 - customUnit.previousLegRotation;
        boolean z = (f3 == 0.0f && f4 == 0.0f && f6 == 0.0f) ? false : true;
        customUnit.previousLegX = customUnit.posX;
        customUnit.previousLegY = customUnit.posY;
        customUnit.previousLegZ = customUnit.posZ;
        customUnit.previousLegRotation = f2;
        PointF pointFN = customUnit.getMovementDeltaOffset(15.0f);
        float fFastCos = pointFN.x;
        float fFastSin = pointFN.y;
        if (fFastCos != 0.0f || fFastSin != 0.0f) {
            float fDistanceSq = Utility.distanceSq(0.0f, 0.0f, fFastCos, fFastSin);
            float angleBetweenPoints = Utility.getAngleBetweenPoints(0.0f, 0.0f, fFastCos, fFastSin);
            float f7 = fDistanceSq * 240.0f;
            if (f7 > 15.0f) {
                f7 = 15.0f;
            }
            fFastCos = Utility.fastCos(angleBetweenPoints) * f7;
            fFastSin = Utility.fastSin(angleBetweenPoints) * f7;
        }
        int i = 0;
        float f8 = 0.0f;
        int i2 = 0;
        for (int i3 = 0; i3 < legInstanceArr.length; i3++) {
            LegInstance legInstance2 = legInstanceArr[i3];
            LegConfig legConfig = customUnitConfig.legConfig[i3];
            boolean z2 = false;
            boolean z3 = false;
            if (legInstance2.needsReset) {
                z2 = true;
                legInstance2.needsReset = false;
                legInstance2.needsTargetUpdate = true;
                if (legInstance2.snapToTarget) {
                    z3 = true;
                }
                legInstance2.snapToTarget = false;
            }
            if (!legConfig.targetHeightRelative) {
                legInstance2.height -= f5;
            }
            if (!legConfig.lockMovement) {
                if (z) {
                    legInstance2.x -= f3;
                    legInstance2.y -= f4;
                    legInstance2.needsTargetUpdate = true;
                }
            } else if (z && f6 != 0.0f) {
                Utility.c.a(legInstance2.x, legInstance2.y);
                Utility.rotatePoint(0.0f, 0.0f, f6, Utility.c);
                legInstance2.x = Utility.c.x;
                legInstance2.y = Utility.c.y;
                legInstance2.angle += f6;
                legInstance2.needsTargetUpdate = true;
            }
            if (!legConfig.hiddenStatic) {
                if (legConfig.spinRate != 0.0f) {
                    legInstance2.animationRotation += legConfig.spinRate * f;
                    legInstance2.animationRotation %= 360.0f;
                }
                if (legInstance2.needsTargetUpdate) {
                    float fFastCos2 = Utility.fastCos(f2);
                    float fFastSin2 = Utility.fastSin(f2);
                    float f9 = legConfig.offsetX + legInstance2.animationOffsetX;
                    float f10 = legConfig.offsetY + legInstance2.animationOffsetY;
                    legInstance2.targetX = (fFastCos2 * f10) - (fFastSin2 * f9);
                    legInstance2.targetY = (fFastSin2 * f10) + (fFastCos2 * f9);
                    if (z2) {
                        legInstance2.x = legInstance2.targetX;
                        legInstance2.y = legInstance2.targetY;
                        legInstance2.angle = f2 + legConfig.endDirOffset;
                        legInstance2.needsTargetUpdate = true;
                        if (z3) {
                            legInstance2.x *= 0.6f;
                            legInstance2.y *= 0.6f;
                            legInstance2.height = -3.0f;
                        }
                    }
                    if (!legConfig.lockMovement) {
                        legInstance2.targetX += fFastCos * legConfig.estimatingPositionMultiplier;
                        legInstance2.targetY += fFastSin * legConfig.estimatingPositionMultiplier;
                    }
                    legInstance2.distanceSq = Utility.distanceSq(legInstance2.x, legInstance2.y, legInstance2.targetX, legInstance2.targetY);
                    if (legInstance2.distanceSq > f8) {
                        i2 = i3;
                        f8 = legInstance2.distanceSq;
                    }
                    if (legInstance2.moving && !legConfig.lockMovement) {
                        i++;
                    }
                }
            }
        }
        for (int i4 = 0; i4 < legInstanceArr.length; i4++) {
            LegInstance legInstance3 = legInstanceArr[i4];
            LegConfig legConfig2 = customUnitConfig.legConfig[i4];
            if (!legConfig2.hiddenStatic) {
                float f11 = legConfig2.targetHeight;
                if (!legConfig2.targetHeightRelative) {
                    f11 -= customUnit.posZ;
                }
                float f12 = f11 + legConfig2.liftingHeightOffset;
                if (legInstance3.distanceSq > 90000.0f) {
                    legInstance3.x = legConfig2.offsetX;
                    legInstance3.y = legConfig2.offsetY;
                } else if (legInstance3.distanceSq > legConfig2.hardLimit * legConfig2.hardLimit) {
                    float angleBetweenPoints2 = Utility.getAngleBetweenPoints(legInstance3.targetX, legInstance3.targetY, legInstance3.x, legInstance3.y);
                    legInstance3.x = legInstance3.targetX + (Utility.fastCos(angleBetweenPoints2) * legConfig2.hardLimit);
                    legInstance3.y = legInstance3.targetY + (Utility.fastSin(angleBetweenPoints2) * legConfig2.hardLimit);
                    legInstance3.moving = true;
                }
                if (!legInstance3.moving && legInstance3.height <= f11 + 0.1f && i < legConfig2.holdDisMinMaxMovingLegs && (i4 == i2 || !legConfig2.holdMoveOnlyIfFurthest)) {
                    boolean z4 = false;
                    if (legConfig2.holdDisMinCheckNeighbours) {
                        for (int i5 = 0; i5 < legConfig2.adjacentLegIndices.length; i5++) {
                            if (legInstanceArr[legConfig2.adjacentLegIndices[i5]].moving) {
                                z4 = true;
                            }
                        }
                    }
                    float f13 = legConfig2.holdDisMin;
                    if (z4) {
                        f13 = legConfig2.holdDisMax;
                    }
                    if (legInstance3.distanceSq > f13 * f13) {
                        legInstance3.moving = true;
                        i++;
                    }
                }
                if (legConfig2.lockMovement) {
                    legInstance3.moving = true;
                }
                if (!legInstance3.moving) {
                    legInstance3.stepTimer = 0.0f;
                    if (legInstance3.height > f11) {
                        legInstance3.height -= f * legConfig2.heightSpeed;
                        if (legInstance3.height <= f11) {
                            legInstance3.height = f11;
                            float f14 = customUnit.posX + legInstance3.x;
                            float f15 = customUnit.posY + legInstance3.y;
                            legInstance3.overWater = GameViewUtils.isOverWater(f14, f15);
                            if (legConfig2.dustEffect && !legInstance3.landed) {
                                legInstance3.landed = true;
                                if (legInstance3.overWater) {
                                    if (gameEngine.shouldDrawMediumDetailEffects && customUnit.shouldDraw) {
                                        gameEngine.effectManager.createRedLaserEffect(f14, f15, legInstance3.height, 0, 0.0f, 0.0f);
                                    }
                                } else if (gameEngine.shouldDrawHighDetailEffects && customUnit.shouldDraw && (effectCreateMuzzleFlash = gameEngine.effectManager.createMuzzleFlash(f14, f15, legInstance3.height, legInstance3.angle, 0)) != null) {
                                    effectCreateMuzzleFlash.velocityX = 0.0f;
                                    effectCreateMuzzleFlash.velocityY = 0.0f;
                                    effectCreateMuzzleFlash.scaleFrom = 1.6f;
                                    effectCreateMuzzleFlash.scaleTo = 2.8f;
                                }
                            }
                        }
                    } else if (legInstance3.overWater && legInstance3.height > (-3.0f) + f11) {
                        legInstance3.height -= f * 0.3f;
                    }
                } else if (legInstance3.height > f12 || legConfig2.lockMovement) {
                    float f16 = f * legConfig2.moveSpeed;
                    if (legInstance3.distanceSq <= f16 * f16) {
                        legInstance3.x = legInstance3.targetX;
                        legInstance3.y = legInstance3.targetY;
                        legInstance3.needsTargetUpdate = true;
                        legInstance3.moving = false;
                    } else {
                        float angleBetweenPoints3 = Utility.getAngleBetweenPoints(legInstance3.x, legInstance3.y, legInstance3.targetX, legInstance3.targetY);
                        legInstance3.x += Utility.fastCos(angleBetweenPoints3) * f16;
                        legInstance3.y += Utility.fastSin(angleBetweenPoints3) * f16;
                        legInstance3.needsTargetUpdate = true;
                    }
                    if (legConfig2.lockMovement && legInstance3.height > f11) {
                        legInstance3.height -= f * legConfig2.heightSpeed;
                        if (legInstance3.height <= f11) {
                            legInstance3.height = f11;
                        }
                    }
                    legInstance3.angle += Utility.rotateTowardsAngle(legInstance3.angle, f2 + legConfig2.endDirOffset, legConfig2.rotateSpeed * f);
                    legInstance3.landed = false;
                } else if (legInstance3.stepTimer < legConfig2.moveWarmUp) {
                    legInstance3.stepTimer += f;
                } else {
                    legInstance3.height += f * legConfig2.heightSpeed;
                }
            }
        }
    }
}
