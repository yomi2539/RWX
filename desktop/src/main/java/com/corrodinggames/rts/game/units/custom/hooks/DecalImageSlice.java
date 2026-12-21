package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.gameFramework.graphics.Texture;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/e.class */
public class DecalImageSlice {
    /* JADX INFO: renamed from: a */
    public Texture texture;
    /* JADX INFO: renamed from: b */
    public Texture[] teamTextures;
    /* JADX INFO: renamed from: c */
    public int frameWidth;
    /* JADX INFO: renamed from: d */
    public int frameHeight;
    /* JADX INFO: renamed from: e */
    public int frameCountY = 1;
    /* JADX INFO: renamed from: f */
    public int frameCountX = 1;

    /* JADX INFO: renamed from: a */
    public void updateFromDefinition(DecalDefinition decalDefinition) {
        int i = this.texture.p;
        int i2 = this.texture.q;
        this.frameWidth = i;
        this.frameHeight = i2;
        if (decalDefinition.frameWidth > 0) {
            this.frameWidth = decalDefinition.frameWidth;
        } else if (decalDefinition.totalFrames > 0) {
            this.frameWidth = i / decalDefinition.totalFrames;
        }
        if (decalDefinition.frameHeight > 0) {
            this.frameHeight = decalDefinition.frameHeight;
        }
        if (this.frameWidth > 0) {
            this.frameCountX = i / this.frameWidth;
        }
        if (this.frameHeight > 0) {
            this.frameCountY = i2 / this.frameHeight;
        }
        if (this.frameCountX <= 0) {
            this.frameCountX = 1;
        }
        if (this.frameCountY <= 0) {
            this.frameCountY = 1;
        }
    }
}
