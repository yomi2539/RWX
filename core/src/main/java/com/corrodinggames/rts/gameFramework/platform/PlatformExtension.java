package com.corrodinggames.rts.gameFramework.platform;

import java.io.File;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.l.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/l/a.class */
public class PlatformExtension {
    /* JADX INFO: renamed from: a */
    static PlatformExtensionBackend backend = new PlatformExtensionBackend();

    /* JADX INFO: renamed from: a */
    public static String getOsVersion() {
        return backend.getOsVersion();
    }

    /* JADX INFO: renamed from: b */
    public static boolean isShareSupported() {
        return backend.isShareSupported();
    }

    /* JADX INFO: renamed from: a */
    public static void shareFile(File file) {
        backend.shareFile(file);
    }

    /* JADX INFO: renamed from: a */
    public static void pickFile(FileSelectionCallback fileSelectionCallback) {
        backend.pickFile(fileSelectionCallback);
    }

    /* JADX INFO: renamed from: c */
    public static float getTopInset() {
        return backend.getTopInset();
    }
}
