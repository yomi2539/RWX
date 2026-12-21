package com.corrodinggames.rts.gameFramework;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.ax */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/ax.class */
public class NullMusicTrack extends MusicTrack {

    /* JADX INFO: renamed from: a */
    NullMusic music;

    /* JADX INFO: renamed from: b */
    NullMusicFactory factory;

    public NullMusicTrack(NullMusicFactory nullMusicFactory) {
        this.factory = nullMusicFactory;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: a */
    public void setMusic(Music music) {
        this.music = (NullMusic) music;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: a */
    public void prepare(boolean z) {
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: a */
    public void pause() {
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: b */
    public void resume() {
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: d */
    public void stop() {
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: e */
    public void release() {
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: c */
    public boolean isPlaying() {
        return true;
    }

    @Override // com.corrodinggames.rts.gameFramework.MusicTrack
    /* JADX INFO: renamed from: a */
    public void setVolume(float f) {
    }
}
