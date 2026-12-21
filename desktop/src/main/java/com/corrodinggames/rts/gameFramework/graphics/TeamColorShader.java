package com.corrodinggames.rts.gameFramework.graphics;

import android.graphics.Paint;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.m.i */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/m/i.class */
public class TeamColorShader extends ShaderProgram {
    /* JADX INFO: renamed from: a */
    int lastAppliedColor;
    /* JADX INFO: renamed from: b */
    boolean isEnabled;

    public TeamColorShader(String str, boolean z) throws IOException {
        super(str);
        this.lastAppliedColor = -99;
    }

    @Override // com.corrodinggames.rts.gameFramework.graphics.ShaderProgram
    /* JADX INFO: renamed from: a */
    public boolean isEnabled() {
        return this.isEnabled;
    }

    @Override // com.corrodinggames.rts.gameFramework.graphics.ShaderProgram
    /* JADX INFO: renamed from: b */
    public boolean applyDefaultUniforms() {
        boolean z = false;
        if (-16711936 != this.lastAppliedColor) {
            setUniformColor("teamColor", -16711936);
            z = true;
            this.lastAppliedColor = -16711936;
        }
        return z;
    }

    @Override // com.corrodinggames.rts.gameFramework.graphics.ShaderProgram
    /* JADX INFO: renamed from: a */
    public boolean applyUniforms(Paint paint, Texture texture) {
        boolean z = false;
        if (texture instanceof TeamColorTexture) {
            TeamColorTexture teamColorTexture = (TeamColorTexture) texture;
            if (teamColorTexture.D != this.lastAppliedColor) {
                setUniformColor("teamColor", teamColorTexture.D);
                z = true;
                this.lastAppliedColor = teamColorTexture.D;
            }
        }
        super.applyUniforms(paint, texture);
        return z;
    }

    @Override // com.corrodinggames.rts.gameFramework.graphics.ShaderProgram
    /* JADX INFO: renamed from: c */
    public void disable() {
        super.disable();
    }
}
