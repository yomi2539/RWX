package com.corrodinggames.rts.gameFramework;

/* Core music track retained for legacy callers. */
public class AndroidMusicTrack extends MusicTrack {

    /* JADX INFO: renamed from: a */
    AndroidMusic music;

    /* JADX INFO: renamed from: b */
    AndroidMusicFactory factory;
    boolean playing;
    float volume;

    public AndroidMusicTrack(AndroidMusicFactory androidMusicFactory) {
        this.factory = androidMusicFactory;
        androidMusicFactory.playingPlayers.add(this);
    }

    @Override
    /* JADX INFO: renamed from: a */
    public void setMusic(Music music) {
        this.music = (AndroidMusic) music;
    }

    @Override
    /* JADX INFO: renamed from: a */
    public void prepare(boolean z) {
        this.playing = true;
    }

    @Override
    /* JADX INFO: renamed from: a */
    public void pause() {
        this.playing = false;
    }

    @Override
    /* JADX INFO: renamed from: b */
    public void resume() {
        this.playing = true;
    }

    @Override
    /* JADX INFO: renamed from: c */
    public boolean isPlaying() {
        return this.playing;
    }

    @Override
    /* JADX INFO: renamed from: d */
    public void stop() {
        this.playing = false;
    }

    @Override
    /* JADX INFO: renamed from: e */
    public void release() {
        this.playing = false;
        this.factory.playingPlayers.remove(this);
    }

    @Override
    /* JADX INFO: renamed from: a */
    public void setVolume(float f) {
        this.volume = f;
    }
}
