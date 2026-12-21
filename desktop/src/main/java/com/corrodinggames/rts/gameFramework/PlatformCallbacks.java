package com.corrodinggames.rts.gameFramework;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n.class */
public abstract class PlatformCallbacks {
    /* JADX INFO: renamed from: a */
    public abstract void showAlert(String str, int i);

    /* JADX INFO: renamed from: a */
    public abstract void showMessageBox(String str, String str2);

    /* JADX INFO: renamed from: a */
    public abstract void updateLoadingStatus(String str, boolean z);

    /* JADX INFO: renamed from: a */
    public abstract void onGameCrash(Throwable th);

    public boolean a() {
        return false;
    }

    public boolean b() {
        return false;
    }

    /* JADX INFO: renamed from: c */
    public boolean isDebugSocketEnabled() {
        return false;
    }

    /* JADX INFO: renamed from: d */
    public void refreshModList() {
    }
}
