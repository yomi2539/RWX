package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.hooks.LegInstance;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e.class */
public final class CustomUnitAnimationController {

    /* JADX INFO: renamed from: a */
    public AnimationConfig currentAnimation;

    /* JADX INFO: renamed from: b */
    float currentTime;

    /* JADX INFO: renamed from: c */
    float previousTime;

    /* JADX INFO: renamed from: g */
    boolean forceVisible;

    /* JADX INFO: renamed from: h */
    boolean forceInvisible;

    /* JADX INFO: renamed from: i */
    boolean animationActive;

    /* JADX INFO: renamed from: j */
    int animationId;

    /* JADX INFO: renamed from: m */
    CustomUnit unitInstance;

    /* JADX INFO: renamed from: n */
    float[] baseBlendValues;

    /* JADX INFO: renamed from: d */
    float speedMultiplier = 1.0f;

    /* JADX INFO: renamed from: e */
    boolean animationPlaying = false;

    /* JADX INFO: renamed from: f */
    boolean forceLoop = false;

    /* JADX INFO: renamed from: k */
    float fadeMultiplier = 0.0f;

    /* JADX INFO: renamed from: l */
    float fadeSpeed = 0.05f;

    public CustomUnitAnimationController(CustomUnit customUnit) {
        this.unitInstance = customUnit;
    }

    /* JADX INFO: renamed from: a */
    public void play(AnimationConfig animationConfig, int i) {
        play(animationConfig, i, false);
    }

    /* JADX INFO: renamed from: a */
    public void play(AnimationConfig animationConfig, int i, boolean z) {
        if (animationConfig == null || !animationConfig.hasKeyframes()) {
            return;
        }
        if ((this.animationActive || (this.forceLoop && this.animationPlaying)) && i <= this.animationId && (!z || animationConfig != this.currentAnimation)) {
            return;
        }
        this.animationActive = true;
        if (animationConfig != this.currentAnimation || z || this.forceVisible) {
            float f = 0.0f;
            if (this.currentAnimation != null && this.animationPlaying) {
                f = this.currentAnimation.blendOut;
            }
            this.currentAnimation = animationConfig;
            this.animationId = i;
            captureBaseValues();
            this.forceLoop = z;
            if (z) {
                this.forceInvisible = false;
            } else {
                this.forceInvisible = true;
            }
            this.currentTime = -1.0f;
            this.previousTime = -1.0f;
            this.speedMultiplier = 1.0f;
            this.forceVisible = false;
            float f2 = animationConfig.blendIn;
            if (f > f2) {
                f2 = f;
            }
            if (f2 > 0.0f) {
                this.fadeMultiplier = 1.0f;
                this.fadeSpeed = f2;
            } else {
                this.fadeMultiplier = 0.0f;
            }
        }
        this.animationPlaying = true;
    }

    /* JADX INFO: renamed from: a */
    public void stopAnimation() {
        if (this.currentAnimation != null) {
            applyAnimationValues(true);
        }
        this.animationPlaying = false;
        this.currentAnimation = null;
        this.animationId = -1;
    }

    /* JADX INFO: renamed from: b */
    public void finishAnimation() {
        if (this.currentAnimation != null) {
            if (!this.forceVisible) {
                float f = this.currentAnimation.blendOut;
                if (f > 0.0f) {
                    this.forceVisible = true;
                    captureBaseValues();
                    this.forceInvisible = false;
                    this.animationId = -1;
                    this.fadeMultiplier = 1.0f;
                    this.fadeSpeed = f;
                    return;
                }
            }
            applyAnimationValues(true);
        }
        this.animationPlaying = false;
        this.currentAnimation = null;
        this.animationId = -1;
    }

    /* JADX INFO: renamed from: a */
    public void update(float f) {
        if (!this.animationPlaying) {
            return;
        }
        this.previousTime = this.currentTime;
        if (this.currentTime < 0.0f) {
            this.currentTime = 0.0f;
        }
        float number = this.speedMultiplier;
        if (this.currentAnimation != null && this.currentAnimation.playbackRate != null) {
            number *= this.currentAnimation.playbackRate.readNumber(this.unitInstance);
        }
        this.currentTime += number * f;
        if (this.forceInvisible && !this.animationActive) {
            finishAnimation();
        }
        this.animationActive = false;
        if (this.animationPlaying) {
            if (this.fadeMultiplier > 0.0f) {
                this.fadeMultiplier -= this.fadeSpeed * f;
            } else if (this.forceVisible) {
                finishAnimation();
                return;
            }
            if (!this.forceVisible && this.currentAnimation != null) {
                if (!this.currentAnimation.pingPong) {
                    if (this.currentTime > this.currentAnimation.maxTime) {
                        if (this.forceLoop) {
                            triggerEvents(false);
                            finishAnimation();
                            if (!this.forceVisible) {
                                return;
                            }
                        } else {
                            triggerEvents(false);
                            this.currentTime = 0.0f;
                            this.speedMultiplier = 1.0f;
                        }
                    }
                    if (this.currentTime < 0.0f && !this.forceLoop && number < 0.0f) {
                        this.currentTime = this.currentAnimation.maxTime;
                    }
                } else if (this.currentTime > this.currentAnimation.maxTime) {
                    triggerEvents(false);
                    this.currentTime = this.currentAnimation.maxTime;
                    this.speedMultiplier = -1.0f;
                } else if (this.currentTime < 0.0f) {
                    this.currentTime = 0.0f;
                    this.speedMultiplier = 1.0f;
                    if (this.forceLoop) {
                        finishAnimation();
                        if (!this.forceVisible) {
                            return;
                        }
                    }
                }
            }
            boolean z = false;
            if (this.forceVisible) {
                z = true;
            }
            applyAnimationValues(z);
        }
    }

    /* JADX INFO: renamed from: c */
    void captureBaseValues() {
        FastArrayList fastArrayList = this.currentAnimation.animationSets;
        if (this.baseBlendValues == null || this.baseBlendValues.length < fastArrayList.size()) {
            this.baseBlendValues = new float[fastArrayList.size()];
        }
        for (int i = 0; i < fastArrayList.size(); i++) {
            CustomUnitAnimationSet customUnitAnimationSet = (CustomUnitAnimationSet) fastArrayList.get(i);
            CustomUnitAnimationType customUnitAnimationType = customUnitAnimationSet.animationType;
            if (customUnitAnimationType == CustomUnitAnimationType.scale) {
                this.baseBlendValues[i] = this.unitInstance.currentFrameTime;
            } else if (customUnitAnimationType == CustomUnitAnimationType.frame) {
                this.baseBlendValues[i] = -99.0f;
            } else if (customUnitAnimationType == CustomUnitAnimationType.legX) {
                if (this.unitInstance.legInstances != null && customUnitAnimationSet.animationId < this.unitInstance.legInstances.length) {
                    this.baseBlendValues[i] = this.unitInstance.legInstances[customUnitAnimationSet.animationId].animationOffsetX;
                } else {
                    this.baseBlendValues[i] = 0.0f;
                    GameEngine.logColored("setBaseBlendValues: Target leg out of range for: " + this.unitInstance.getUnitType().getUnitTypeDescriptionShort());
                }
            } else if (customUnitAnimationType == CustomUnitAnimationType.legY) {
                if (this.unitInstance.legInstances != null && customUnitAnimationSet.animationId < this.unitInstance.legInstances.length) {
                    this.baseBlendValues[i] = this.unitInstance.legInstances[customUnitAnimationSet.animationId].animationOffsetY;
                }
            } else if (customUnitAnimationType == CustomUnitAnimationType.legDir) {
                if (this.unitInstance.legInstances != null && customUnitAnimationSet.animationId < this.unitInstance.legInstances.length) {
                    this.unitInstance.legInstances[customUnitAnimationSet.animationId].animationRotation = Utility.normalizeAngle(this.unitInstance.legInstances[customUnitAnimationSet.animationId].animationRotation, false);
                    this.baseBlendValues[i] = this.unitInstance.legInstances[customUnitAnimationSet.animationId].animationRotation;
                }
            } else if (customUnitAnimationType == CustomUnitAnimationType.legHeight) {
                if (this.unitInstance.legInstances != null && customUnitAnimationSet.animationId < this.unitInstance.legInstances.length) {
                    this.baseBlendValues[i] = this.unitInstance.legInstances[customUnitAnimationSet.animationId].height;
                }
            } else if (customUnitAnimationType == CustomUnitAnimationType.legAlpha) {
                if (this.unitInstance.legInstances != null && customUnitAnimationSet.animationId < this.unitInstance.legInstances.length) {
                    this.baseBlendValues[i] = this.unitInstance.legInstances[customUnitAnimationSet.animationId].alpha;
                }
            } else if (customUnitAnimationType != CustomUnitAnimationType.event) {
                this.baseBlendValues[i] = 0.0f;
                GameEngine.logColored("Unsupported blend type:" + customUnitAnimationType);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    void triggerEvents(boolean z) {
        FastArrayList fastArrayList = this.currentAnimation.animationSets;
        for (int i = 0; i < fastArrayList.size(); i++) {
            CustomUnitAnimationSet customUnitAnimationSet = (CustomUnitAnimationSet) fastArrayList.get(i);
            if (customUnitAnimationSet.animationType == CustomUnitAnimationType.event) {
                customUnitAnimationSet.fireEvents(this.unitInstance, this.previousTime, this.currentTime, z);
            }
        }
    }

    /* JADX INFO: renamed from: b */
    void applyAnimationValues(boolean z) {
        float fB;
        FastArrayList fastArrayList = this.currentAnimation.animationSets;
        for (int i = 0; i < fastArrayList.size(); i++) {
            CustomUnitAnimationSet customUnitAnimationSet = (CustomUnitAnimationSet) fastArrayList.get(i);
            CustomUnitAnimationType customUnitAnimationType = customUnitAnimationSet.animationType;
            if (customUnitAnimationType != CustomUnitAnimationType.frame || this.unitInstance.shouldDraw || z) {
                if (z) {
                    fB = 0.0f;
                    if (customUnitAnimationType == CustomUnitAnimationType.scale) {
                        fB = 1.0f;
                    } else if (customUnitAnimationType == CustomUnitAnimationType.frame) {
                        fB = this.unitInstance.unitConfig.default_frame;
                    } else if (customUnitAnimationType == CustomUnitAnimationType.legAlpha) {
                        fB = 1.0f;
                        LegConfig[] legConfigArr = this.unitInstance.unitConfig.legConfig;
                        if (legConfigArr != null && customUnitAnimationSet.animationId < legConfigArr.length) {
                            fB = legConfigArr[customUnitAnimationSet.animationId].alpha;
                        }
                    }
                } else {
                    fB = customUnitAnimationSet.getValue(this.currentTime);
                }
                if (this.fadeMultiplier > 0.0f && customUnitAnimationType != CustomUnitAnimationType.frame) {
                    fB = (fB * (1.0f - this.fadeMultiplier)) + (this.baseBlendValues[i] * this.fadeMultiplier);
                }
                if (customUnitAnimationType == CustomUnitAnimationType.frame) {
                    this.unitInstance.animationFrameIndex = (int) fB;
                } else if (customUnitAnimationType == CustomUnitAnimationType.scale) {
                    this.unitInstance.currentFrameTime = fB;
                } else if (customUnitAnimationType == CustomUnitAnimationType.legX) {
                    if (this.unitInstance.legInstances != null && customUnitAnimationSet.animationId < this.unitInstance.legInstances.length) {
                        LegInstance legInstance = this.unitInstance.legInstances[customUnitAnimationSet.animationId];
                        legInstance.animationOffsetX = fB;
                        legInstance.moving = true;
                        legInstance.needsTargetUpdate = true;
                    }
                } else if (customUnitAnimationType == CustomUnitAnimationType.legY) {
                    if (this.unitInstance.legInstances != null && customUnitAnimationSet.animationId < this.unitInstance.legInstances.length) {
                        LegInstance legInstance2 = this.unitInstance.legInstances[customUnitAnimationSet.animationId];
                        legInstance2.animationOffsetY = fB;
                        legInstance2.moving = true;
                        legInstance2.needsTargetUpdate = true;
                    }
                } else if (customUnitAnimationType == CustomUnitAnimationType.legDir) {
                    if (this.unitInstance.legInstances != null && customUnitAnimationSet.animationId < this.unitInstance.legInstances.length) {
                        this.unitInstance.legInstances[customUnitAnimationSet.animationId].animationRotation = fB;
                    }
                } else if (customUnitAnimationType == CustomUnitAnimationType.legHeight) {
                    if (this.unitInstance.legInstances != null && customUnitAnimationSet.animationId < this.unitInstance.legInstances.length) {
                        this.unitInstance.legInstances[customUnitAnimationSet.animationId].height = fB;
                    }
                } else if (customUnitAnimationType == CustomUnitAnimationType.legAlpha) {
                    LegInstance[] legInstanceArr = this.unitInstance.legInstances;
                    if (legInstanceArr != null && customUnitAnimationSet.animationId < legInstanceArr.length) {
                        legInstanceArr[customUnitAnimationSet.animationId].alpha = fB;
                    }
                } else if (customUnitAnimationType != CustomUnitAnimationType.turretX && customUnitAnimationType == CustomUnitAnimationType.event) {
                    customUnitAnimationSet.fireEvents(this.unitInstance, this.previousTime, this.currentTime, z);
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public boolean isPlaying(AnimationConfig animationConfig) {
        return this.animationPlaying && this.currentAnimation == animationConfig;
    }
}
