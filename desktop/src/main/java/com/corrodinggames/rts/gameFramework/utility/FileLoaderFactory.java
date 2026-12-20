package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.utility.saf.SafFileLoader;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.ae */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/ae.class */
public class FileLoaderFactory {

    /* JADX INFO: renamed from: a */
    static Object zipFileLoaderLock = new Object();

    /* JADX INFO: renamed from: b */
    static RwmodFileLoader modFileLoader = new RwmodFileLoader();

    /* JADX INFO: renamed from: c */
    static IFileLoader zipFileLoader;

    /* JADX INFO: renamed from: a */
    public static boolean isZipFSEnabled() {
        if (GameEngine.isAndroidPlatform()) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public static IFileLoader getFileLoaderForPath(String str) {
        if (RwmodFileLoader.isRwmodPath(str)) {
            return modFileLoader;
        }
        if (isZipFSEnabled() && SafFileLoader.isSafLinkPath(str)) {
            if (zipFileLoader == null) {
                synchronized (zipFileLoaderLock) {
                    if (zipFileLoader == null) {
                        zipFileLoader = new SafFileLoader();
                    }
                }
            }
            return zipFileLoader;
        }
        return null;
    }

    /* JADX INFO: renamed from: b */
    public static IFileLoader getZipFileLoaderForPath(String str) {
        if (isZipFSEnabled() && SafFileLoader.isSafLinkPath(str)) {
            if (zipFileLoader == null) {
                synchronized (zipFileLoaderLock) {
                    if (zipFileLoader == null) {
                        zipFileLoader = new SafFileLoader();
                    }
                }
            }
            return zipFileLoader;
        }
        return null;
    }

    /* JADX INFO: renamed from: c */
    public static void closeModFile(String str) {
        if (modFileLoader != null && RwmodFileLoader.isRwmodPath(str)) {
            modFileLoader.closeModFile(str);
        }
    }

    /* JADX INFO: renamed from: b */
    public static void closeAll() {
        if (modFileLoader != null) {
            modFileLoader.closeAll();
        }
        if (zipFileLoader != null) {
            zipFileLoader.closeAll();
        }
    }
}
