package com.corrodinggames.rts.gameFramework;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.ak */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/ak.class */
public class NullInputBinding extends InputBinding {
    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: a */
    public boolean matches(InputBinding inputBinding) {
        return false;
    }

    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: a */
    public boolean isJustPressed() {
        return false;
    }

    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: b */
    public boolean isPressed() {
        return false;
    }

    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: c */
    public String getDisplayName() {
        return "None";
    }

    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: d */
    public boolean isCleared() {
        return false;
    }
}
