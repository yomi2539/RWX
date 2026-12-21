package com.corrodinggames.rts.gameFramework.audio;

import com.corrodinggames.rts.gameFramework.Utility;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.a.i */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/a/i.class */
public abstract class Sound {

    /* JADX INFO: renamed from: d */
    public float volume = 1.0f;

    /* JADX INFO: renamed from: e */
    public String name;
    public boolean g;

    /* JADX INFO: renamed from: f */
    public boolean isLooping = false;

    /* JADX INFO: renamed from: a */
    public abstract void play(float f, float f2, int i, int i2, float f3);

    /* JADX INFO: renamed from: a */
    public abstract int getBytesUsed();

    public Sound(String str, SoundFactory soundFactory) {
        this.name = Utility.getFileNameWithoutExtension(str);
        if (soundFactory != null) {
            soundFactory.sounds.put(this.name, this);
        }
    }
}
