package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.gameFramework.FileChangeEngine;
import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.aa */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/aa.class */
class FileWatcher {
    /* JADX INFO: renamed from: a */
    public long lastModified;
    /* JADX INFO: renamed from: b */
    public String path;

    public FileWatcher(String str) {
        this.path = str;
        this.lastModified = getLastModified(true);
    }

    /* JADX INFO: renamed from: a */
    public long getLastModified(boolean z) {
        if (GameEngine.isNonPCPlatform()) {
            return 0L;
        }
        long jA = FileChangeEngine.getFileTimestamp(this.path, z);
        if (z && jA == 0) {
            GameEngine.log("Failed to watch: " + this.path);
        }
        return jA;
    }
}
