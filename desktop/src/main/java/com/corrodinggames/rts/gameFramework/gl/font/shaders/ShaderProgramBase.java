package com.corrodinggames.rts.gameFramework.gl.font.shaders;

import com.corrodinggames.rts.gameFramework.gl.font.ShaderAttributeType;
import com.corrodinggames.rts.gameFramework.gl.font.ShaderUtils;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.b.a.a.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/b/a/a/b.class */
public abstract class ShaderProgramBase {
    /* JADX INFO: renamed from: a */
    private int programId;
    /* JADX INFO: renamed from: b */
    private int vertexShaderId;
    /* JADX INFO: renamed from: c */
    private int fragmentShaderId;
    /* JADX INFO: renamed from: d */
    private boolean initialized = false;

    /* JADX INFO: renamed from: a */
    public void init() {
        init(null, null, null);
    }

    /* JADX INFO: renamed from: a */
    public void init(String str, String str2, ShaderAttributeType[] shaderAttributeTypeArr) {
        this.vertexShaderId = ShaderUtils.compileShader(35633, str);
        this.fragmentShaderId = ShaderUtils.compileShader(35632, str2);
        this.programId = ShaderUtils.createProgram(this.vertexShaderId, this.fragmentShaderId, shaderAttributeTypeArr);
        this.initialized = true;
    }

    /* JADX INFO: renamed from: b */
    public int getProgramId() {
        return this.programId;
    }
}
