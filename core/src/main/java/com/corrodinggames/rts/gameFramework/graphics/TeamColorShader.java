package com.corrodinggames.rts.gameFramework.graphics;

import io.github.rwx.render.canvas.Paint;

import java.io.IOException;

public class TeamColorShader extends ShaderProgram {
    /* JADX INFO: renamed from: a */
    int lastAppliedColor;
    /* JADX INFO: renamed from: b */
    boolean isEnabled;

    public TeamColorShader(String str, boolean z) throws IOException {
        super(str);
        this.lastAppliedColor = -99;
        this.isEnabled = z;
    }

    @Override
    /* JADX INFO: renamed from: a */
    public boolean isEnabled() {
        return this.isEnabled;
    }

    @Override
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

    @Override
    /* JADX INFO: renamed from: a */
    public boolean applyUniforms(Paint paint, Texture texture) {
        boolean z = false;
        if (texture instanceof TeamColorTexture) {
            TeamColorTexture teamColorTexture = (TeamColorTexture) texture;
            if (teamColorTexture.getTeamColor() != this.lastAppliedColor) {
                setUniformColor("teamColor", teamColorTexture.getTeamColor());
                z = true;
                this.lastAppliedColor = teamColorTexture.getTeamColor();
            }
        }
        super.applyUniforms(paint, texture);
        return z;
    }
}
