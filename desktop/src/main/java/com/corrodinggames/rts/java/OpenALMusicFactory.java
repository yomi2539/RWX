package com.corrodinggames.rts.java;

import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Music;
import com.corrodinggames.rts.gameFramework.MusicFactory;
import com.corrodinggames.rts.gameFramework.MusicManager;
import com.corrodinggames.rts.gameFramework.MusicTrack;
import com.corrodinggames.rts.gameFramework.PerformanceProfiler;
import com.corrodinggames.rts.java.audio.lwjgl.OpenALAudio;

/* JADX INFO: renamed from: com.corrodinggames.rts.java.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/java/l.class */
public class OpenALMusicFactory extends MusicFactory {
    volatile boolean a;
    public OpenALAudio b;
    boolean c = false;

    public Object f() {
        return this.b;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicFactory
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        synchronized (f()) {
            if (this.a) {
                return;
            }
            long jA = PerformanceProfiler.getCurrentTimeNanos();
            this.b.update();
            double dA = PerformanceProfiler.getElapsedMillisSince(jA);
            if (dA > 16.0d) {
                GameEngine.log("music poll took:" + PerformanceProfiler.formatMillis(dA));
            }
            super.update(f);
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicFactory
    /* JADX INFO: renamed from: a */
    public void poll(int i) {
    }

    public OpenALMusicFactory(OpenALAudio openALAudio) {
        this.b = openALAudio;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicFactory
    /* JADX INFO: renamed from: a */
    public Music createMusic(String str) {
        return new OpenALMusic(str, this);
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicFactory
    /* JADX INFO: renamed from: a */
    public MusicTrack createTrack() {
        return new OpenALMusicTrack(this);
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicFactory
    /* JADX INFO: renamed from: a */
    public void initialize(MusicManager musicManager) {
        this.musicManager = musicManager;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicFactory
    /* JADX INFO: renamed from: b */
    public void release() {
        synchronized (f()) {
            this.a = true;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicFactory
    /* JADX INFO: renamed from: c */
    public boolean requiresSequentialFade() {
        return true;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicFactory
    /* JADX INFO: renamed from: d */
    public boolean isThreaded() {
        return true;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicFactory
    /* JADX INFO: renamed from: e */
    public int getUpdateThreadWaitTimeoutMillis() {
        return 100;
    }
}
