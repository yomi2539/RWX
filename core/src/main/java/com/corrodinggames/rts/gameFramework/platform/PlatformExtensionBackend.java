package com.corrodinggames.rts.gameFramework.platform;

import com.corrodinggames.rts.gameFramework.GameEngine;

import java.io.File;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.l.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/l/c.class */
public class PlatformExtensionBackend {
    /* JADX INFO: renamed from: a */
    public String getOsVersion() {
        return null;
    }

    /* JADX INFO: renamed from: b */
    public boolean isShareSupported() {
        return true;
    }

    /* JADX INFO: renamed from: a */
    public void shareFile(File file) {
        GameEngine.log("PlatformExtensionBackend:shareFile");
        GameEngine.log("abstract shareFile:" + file.getPath());
    }

    /* JADX INFO: renamed from: a */
    public void pickFile(FileSelectionCallback fileSelectionCallback) {
    }

    /* JADX INFO: renamed from: c */
    public float getTopInset() {
        return 0.0f;
    }
}
