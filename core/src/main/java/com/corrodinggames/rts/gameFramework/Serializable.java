package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.gameFramework.network.GameOutputStream;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.bq */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/bq.class */
public abstract class Serializable {
    /* JADX INFO: renamed from: a */
    public abstract void writeTo(GameOutputStream gameOutputStream) throws IOException;
}
