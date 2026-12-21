package com.corrodinggames.rts.gameFramework.audio;

import android.content.Context;
import com.corrodinggames.rts.R;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.utility.AssetInputStream;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.a.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/a/f.class */
public class NullSound extends SoundFactory {
    @Override // com.corrodinggames.rts.gameFramework.audio.SoundFactory
    /* JADX INFO: renamed from: a */
    public void initialize(Context context) {
    }

    @Override // com.corrodinggames.rts.gameFramework.audio.SoundFactory
    /* JADX INFO: renamed from: a */
    public Sound loadSound(int i) {
        return new com.corrodinggames.rts.gameFramework.sound.NullSound(Utility.getFieldNameByValue(R.raw.class, i), this);
    }

    @Override // com.corrodinggames.rts.gameFramework.audio.SoundFactory
    /* JADX INFO: renamed from: a */
    public Sound loadSound(String str, AssetInputStream assetInputStream, boolean z) {
        return new com.corrodinggames.rts.gameFramework.sound.NullSound(str, this);
    }

    /* JADX INFO: renamed from: b */
    public static Sound createOutOfMemorySound() {
        return new com.corrodinggames.rts.gameFramework.sound.NullSound("Null (from out of memory)", null);
    }

    /* JADX INFO: renamed from: a */
    public static Sound createUnavailableSound(String str) {
        return new com.corrodinggames.rts.gameFramework.sound.NullSound("Null sound - " + str, null);
    }
}
