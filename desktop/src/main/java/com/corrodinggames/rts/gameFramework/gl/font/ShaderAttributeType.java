package com.corrodinggames.rts.gameFramework.gl.font;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.b.a.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/b/a/a.class */
public enum ShaderAttributeType {
    A_Position(1, "a_Position"),
    A_TexCoordinate(2, "a_TexCoordinate");

    /* JADX INFO: renamed from: c */
    private int location;
    /* JADX INFO: renamed from: d */
    private String name;

    ShaderAttributeType(int i, String str) {
        this.location = i;
        this.name = str;
    }

    /* JADX INFO: renamed from: a */
    public int getLocation() {
        return this.location;
    }

    /* JADX INFO: renamed from: b */
    public String getName() {
        return this.name;
    }
}
