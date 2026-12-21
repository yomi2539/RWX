package com.corrodinggames.rts.gameFramework.graphics;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.m.af */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/m/af.class */
public class ShaderUniform {
    /* JADX INFO: renamed from: a */
    public String name;
    /* JADX INFO: renamed from: c */
    public boolean isDirty;
    public boolean d;
    /* JADX INFO: renamed from: f */
    public Texture texture;
    public boolean g;
    public int b = -1;
    /* JADX INFO: renamed from: e */
    public float[] floatValues = new float[1];

    /* JADX INFO: renamed from: a */
    public void setFloat(float f) {
        if (this.floatValues.length != 1) {
            this.floatValues = new float[1];
        }
        if (this.floatValues[0] == f) {
            return;
        }
        this.floatValues[0] = f;
        this.isDirty = true;
    }

    /* JADX INFO: renamed from: a */
    public void setFloat2(float f, float f2) {
        if (this.floatValues.length != 2) {
            this.floatValues = new float[2];
        }
        if (this.floatValues[0] == f && this.floatValues[1] == f2) {
            return;
        }
        this.floatValues[0] = f;
        this.floatValues[1] = f2;
        this.isDirty = true;
    }

    /* JADX INFO: renamed from: a */
    public void setFloat4(float f, float f2, float f3, float f4) {
        if (this.floatValues.length != 4) {
            this.floatValues = new float[4];
        }
        if (this.floatValues[0] == f && this.floatValues[1] == f2 && this.floatValues[2] == f3 && this.floatValues[3] == f4) {
            return;
        }
        this.floatValues[0] = f;
        this.floatValues[1] = f2;
        this.floatValues[2] = f3;
        this.floatValues[3] = f4;
        this.isDirty = true;
    }

    /* JADX INFO: renamed from: a */
    public void setTexture(Texture texture) {
        if (this.texture != texture) {
            this.texture = texture;
            this.isDirty = true;
        }
    }

    /* JADX INFO: renamed from: b */
    public void setTextureSize(Texture texture) {
        this.g = true;
        if (this.texture != texture) {
            this.texture = texture;
            this.isDirty = true;
        }
    }
}
