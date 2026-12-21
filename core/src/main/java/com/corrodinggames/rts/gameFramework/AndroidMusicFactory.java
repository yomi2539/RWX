package com.corrodinggames.rts.gameFramework;

import java.util.ArrayList;

public class AndroidMusicFactory extends MusicFactory {
    ArrayList playingPlayers = new ArrayList();
    boolean loaded = false;

    @Override
    /* JADX INFO: renamed from: a */
    public Music createMusic(String str) {
        return new AndroidMusic(str, this);
    }

    @Override
    /* JADX INFO: renamed from: a */
    public MusicTrack createTrack() {
        return new AndroidMusicTrack(this);
    }

    @Override
    /* JADX INFO: renamed from: a */
    public void initialize(MusicManager musicManager) {
        this.musicManager = musicManager;
        if (this.loaded) {
            GameEngine.log("AndroidMusicFactory already loaded");
        }
        GameEngine.log("AndroidMusicFactory - core no-op load");
        this.loaded = true;
    }

    @Override
    public void release() {
        this.playingPlayers.clear();
    }
}
