package com.corrodinggames.rts.java.steam;

import com.codedisaster.steamworks.SteamPublishedFileID;
import com.codedisaster.steamworks.SteamResult;
import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.java.c.i */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/java/c/i.class */
public class WorkshopDownloadRequest {
    SteamPublishedFileID a;
    Runnable b;

    /* JADX INFO: renamed from: a */
    public void complete(SteamResult steamResult) {
        GameEngine.logColored("PendingDownload onFinish for: " + this.a);
        if (this.b != null) {
            this.b.run();
        }
    }
}
