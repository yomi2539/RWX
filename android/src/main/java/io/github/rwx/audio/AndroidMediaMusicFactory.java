package io.github.rwx.audio;

import android.content.Context;
import android.media.MediaPlayer;
import com.corrodinggames.rts.gameFramework.*;

import java.util.ArrayList;

public final class AndroidMediaMusicFactory extends MusicFactory {
    final Context context;
    final ArrayList<MediaPlayer> allPlayers = new ArrayList<>();
    final ArrayList<MediaPlayer> idlePlayers = new ArrayList<>();
    final ArrayList<AndroidMediaMusicTrack> activePlayers = new ArrayList<>();
    final ArrayList<MediaPlayer> suspendedPlayers = new ArrayList<>();
    boolean loaded = false;
    private volatile boolean playbackSuspended = false;

    public AndroidMediaMusicFactory(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public Music createMusic(String path) {
        return new AndroidMediaMusic(path, this);
    }

    @Override
    public MusicTrack createTrack() {
        return new AndroidMediaMusicTrack(this);
    }

    @Override
    public void initialize(MusicManager musicManager) {
        this.musicManager = musicManager;
        if (this.loaded) {
            GameEngine.log("AndroidMusicFactory already loaded");
        }
        GameEngine.log("AndroidMusicFactory - load");
        this.loaded = true;
        this.allPlayers.add(new MediaPlayer());
        this.allPlayers.add(new MediaPlayer());
        this.idlePlayers.addAll(this.allPlayers);
    }

    public synchronized void suspendPlayback() {
        this.playbackSuspended = true;
        for (MediaPlayer player : this.allPlayers) {
            try {
                if (player.isPlaying()) {
                    player.pause();
                    this.suspendedPlayers.add(player);
                }
            } catch (IllegalStateException ignored) {
                // Player is not prepared yet, so it has nothing to pause.
            }
        }
    }

    synchronized void markSuspendedIfPaused(MediaPlayer player) {
        if (!this.playbackSuspended) {
            player.start();
            return;
        }
        this.suspendedPlayers.add(player);
    }

    public synchronized void resumePlayback() {
        this.playbackSuspended = false;
        for (MediaPlayer player : this.suspendedPlayers) {
            try {
                player.start();
            } catch (IllegalStateException ignored) {
                // Track was stopped or released while the app was in the background.
            }
        }
        this.suspendedPlayers.clear();
    }

    @Override
    public void release() {
        for (AndroidMediaMusicTrack track : new ArrayList<>(this.activePlayers)) {
            track.release();
        }
        for (MediaPlayer player : this.allPlayers) {
            player.release();
        }
        this.activePlayers.clear();
        this.idlePlayers.clear();
        this.allPlayers.clear();
        this.suspendedPlayers.clear();
        this.playbackSuspended = false;
        this.loaded = false;
    }
}
