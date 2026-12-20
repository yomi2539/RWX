package com.corrodinggames.rts.gameFramework.audio;

import android.content.Context;
import com.corrodinggames.rts.gameFramework.utility.AssetInputStream;
import java.util.HashMap;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.a.h */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/a/h.class */
public abstract class SoundFactory {
    /* JADX INFO: renamed from: h */
    HashMap sounds = new HashMap();

    /* JADX INFO: renamed from: a */
    public abstract Sound loadSound(int i);

    /* JADX INFO: renamed from: a */
    public abstract Sound loadSound(String str, AssetInputStream assetInputStream, boolean z);

    /* JADX INFO: renamed from: a */
    public abstract void initialize(Context context);

    /* JADX INFO: renamed from: a */
    public void start() {
    }
}
