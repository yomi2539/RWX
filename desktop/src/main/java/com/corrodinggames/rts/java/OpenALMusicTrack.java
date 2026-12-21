package com.corrodinggames.rts.java;

import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.MusicTrack;
import com.corrodinggames.rts.java.audio.Music;

/* JADX INFO: renamed from: com.corrodinggames.rts.java.n */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/java/n.class */
public class OpenALMusicTrack extends MusicTrack {
    OpenALMusic a;
    OpenALMusicFactory b;
    Music c;
    boolean d = false;
    boolean e = false;
    boolean f = false;

    public OpenALMusicTrack(OpenALMusicFactory openALMusicFactory) {
        this.b = openALMusicFactory;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: a */
    public void setMusic(com.corrodinggames.rts.gameFramework.Music music) {
        this.a = (OpenALMusic) music;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: a */
    public void prepare(boolean z) {
        synchronized (this.b.f()) {
            this.d = true;
            this.e = z;
            this.f = false;
            GameEngine.log("Queued:" + this.a.path);
            if (this.c != null) {
                GameEngine.log("startPlaying: Stopping old music");
                this.c.stop();
            }
            this.c = this.a.c;
        }
    }

    public void f() {
        if (this.f) {
            return;
        }
        synchronized (this.b.f()) {
            if (this.c != null) {
                GameEngine.log("Now playing:" + this.a.path);
                if (this.e) {
                    this.c.setVolume(this.c.getVolume());
                    this.c.setLooping(true);
                    this.c.play();
                } else {
                    this.c.setVolume(this.c.getVolume());
                    this.c.play();
                }
                this.f = true;
            } else {
                GameEngine.log("realPlay: playingMusic==null");
            }
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: a */
    public void pause() {
        synchronized (this.b.f()) {
            if (this.c != null) {
                this.c.pause();
            }
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: b */
    public void resume() {
        synchronized (this.b.f()) {
            if (this.c != null && !this.c.isPlaying()) {
                this.c.play();
            }
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: d */
    public void stop() {
        synchronized (this.b.f()) {
            if (this.c != null) {
                this.c.stop();
                this.f = false;
                this.d = false;
                this.c = null;
            }
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: e */
    public void release() {
        synchronized (this.b.f()) {
            if (this.c != null) {
                this.c.stop();
            }
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: c */
    public boolean isPlaying() {
        synchronized (this.b.f()) {
            if (this.f && this.c != null) {
                return this.c.isPlaying();
            }
            return false;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: a */
    public void setVolume(float f) {
        synchronized (this.b.f()) {
            if (this.c != null) {
                if (f > 0.05f && !this.f && this.d) {
                    f();
                }
                this.c.setVolume(f);
            } else {
                GameEngine.log("setVolume: playingMusic==null");
            }
        }
    }
}
