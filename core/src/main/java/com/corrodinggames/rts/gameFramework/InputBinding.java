package com.corrodinggames.rts.gameFramework;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.af */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/af.class */
public abstract class InputBinding {
    public int a = -1;
    /* JADX INFO: renamed from: b */
    public int modifierFlags = 0;
    /* JADX INFO: renamed from: c */
    protected boolean isPressed;
    /* JADX INFO: renamed from: d */
    public boolean isUserDefined;

    /* JADX INFO: renamed from: a */
    public abstract boolean isJustPressed();

    /* JADX INFO: renamed from: b */
    public abstract boolean isPressed();

    /* JADX INFO: renamed from: c */
    public abstract String getDisplayName();

    /* JADX INFO: renamed from: d */
    public abstract boolean isCleared();

    /* JADX INFO: renamed from: a */
    public boolean matches(InputBinding inputBinding) {
        if (this.modifierFlags != inputBinding.modifierFlags || this.a != inputBinding.a) {
            return false;
        }
        return true;
    }
}
