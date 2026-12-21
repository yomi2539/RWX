package com.corrodinggames.rts.gameFramework;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.as */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/as.class */
public abstract class MusicTrack {
    /* JADX INFO: renamed from: a */
    public abstract void setMusic(Music music);

    /* JADX INFO: renamed from: a */
    public abstract void setVolume(float f);

    /* JADX INFO: renamed from: a */
    public abstract void prepare(boolean z);

    /* JADX INFO: renamed from: d */
    public abstract void stop();

    /* JADX INFO: renamed from: a */
    public abstract void pause();

    /* JADX INFO: renamed from: b */
    public abstract void resume();

    /* JADX INFO: renamed from: c */
    public abstract boolean isPlaying();

    /* JADX INFO: renamed from: a */
    public void setVolume(float f, float f2) {
        setVolume(f);
    }

    /* JADX INFO: renamed from: e */
    public void release() {
    }
}
