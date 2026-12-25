package com.corrodinggames.rts.gameFramework.audio;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.gameFramework.AssetType;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.SettingsEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.utility.AssetInputStream;

import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.a.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/a/e.class */
public class SoundEngine {

    /* JADX INFO: renamed from: a */
    ArrayList playingSounds = new ArrayList();

    /* JADX INFO: renamed from: b */
    public boolean soundDisabled;

    /* JADX INFO: renamed from: c */
    public static SoundFactory soundFactory = new AndroidSoundFactory();

    /* JADX INFO: renamed from: d */
    public static Sound attack2Sound;

    /* JADX INFO: renamed from: e */
    public static Sound attackSound;

    /* JADX INFO: renamed from: f */
    public static Sound moveSound;

    /* JADX INFO: renamed from: g */
    public static Sound clickSound;

    /* JADX INFO: renamed from: h */
    public static Sound clickAddSound;

    /* JADX INFO: renamed from: i */
    public static Sound clickRemoveSound;

    /* JADX INFO: renamed from: j */
    public static Sound warningSound;

    /* JADX INFO: renamed from: k */
    public static Sound messageSound;

    /* JADX INFO: renamed from: l */
    public static Sound interfaceErrorSound;

    /* JADX INFO: renamed from: m */
    public static Sound missileFireSound;

    /* JADX INFO: renamed from: n */
    public static Sound missileHitSound;

    /* JADX INFO: renamed from: o */
    public static Sound unitExplodeSound;

    /* JADX INFO: renamed from: p */
    public static Sound buildingExplodeSound;

    /* JADX INFO: renamed from: q */
    public static Sound tankFiringSound;

    /* JADX INFO: renamed from: r */
    public static Sound cannonFiringSound;

    /* JADX INFO: renamed from: s */
    public static Sound gunFireSound;

    /* JADX INFO: renamed from: t */
    public static Sound gunFire3Sound;

    /* JADX INFO: renamed from: u */
    public static Sound gunFire4Sound;

    /* JADX INFO: renamed from: v */
    public static Sound largeGunFire1Sound;

    /* JADX INFO: renamed from: w */
    public static Sound largeGunFire2Sound;

    /* JADX INFO: renamed from: x */
    public static Sound lightingBurstSound;

    /* JADX INFO: renamed from: y */
    public static Sound plasmaFireSound;

    /* JADX INFO: renamed from: z */
    public static Sound plasmaFire2Sound;

    /* JADX INFO: renamed from: A */
    public static Sound bugDieSound;

    /* JADX INFO: renamed from: B */
    public static Sound bugAttackSound;

    /* JADX INFO: renamed from: C */
    public static Sound nukeExplodeSound;

    /* JADX INFO: renamed from: D */
    public static Sound nukeLaunchSound;

    /* JADX INFO: renamed from: E */
    public static Sound laserDeflectSound;

    /* JADX INFO: renamed from: F */
    public static Sound laserDeflect2Sound;

    /* JADX INFO: renamed from: a */
    public boolean trackSound(Sound sound, float f) {
        if (this.playingSounds.contains(sound)) {
            return false;
        }
        this.playingSounds.add(sound);
        return true;
    }

    /* JADX INFO: renamed from: a */
    public boolean isSoundEnabled() {
        GameEngine gameEngine = GameEngine.getInstance();
        return isVolumeEnabled(gameEngine.settingsEngine.masterVolume * gameEngine.settingsEngine.gameVolume);
    }

    /* JADX INFO: renamed from: a */
    public boolean isVolumeEnabled(float f) {
        if (f < 0.01f || this.soundDisabled) {
            return false;
        }
        return areGameSoundsEnabled();
    }

    public static boolean areGameSoundsEnabled() {
        GameEngine gameEngine = GameEngine.getInstance();
        SettingsEngine settings = gameEngine != null ? gameEngine.settingsEngine : null;
        if (settings == null) {
            settings = SettingsEngine.getInstance();
        }
        return settings.enableSounds;
    }

    /* JADX INFO: renamed from: b */
    public static void noop() {
    }

    /* JADX INFO: renamed from: a */
    public void loadSounds() {
        soundFactory.initialize();
        attackSound = soundFactory.loadSound(R.raw.attack);
        attackSound.volume = 0.2f;
        attack2Sound = soundFactory.loadSound(R.raw.attack2);
        moveSound = soundFactory.loadSound(R.raw.move);
        clickSound = soundFactory.loadSound(R.raw.click);
        clickAddSound = soundFactory.loadSound(R.raw.click_add);
        clickRemoveSound = soundFactory.loadSound(R.raw.click_remove);
        warningSound = soundFactory.loadSound(R.raw.warning);
        messageSound = soundFactory.loadSound(R.raw.message);
        missileFireSound = soundFactory.loadSound(R.raw.missile_fire);
        missileHitSound = soundFactory.loadSound(R.raw.missile_hit);
        unitExplodeSound = soundFactory.loadSound(R.raw.unit_explode);
        buildingExplodeSound = soundFactory.loadSound(R.raw.buiding_explode);
        tankFiringSound = soundFactory.loadSound(R.raw.tank_firing);
        cannonFiringSound = soundFactory.loadSound(R.raw.cannon_firing);
        gunFireSound = soundFactory.loadSound(R.raw.gun_fire);
        lightingBurstSound = soundFactory.loadSound(R.raw.lighting_burst);
        plasmaFireSound = soundFactory.loadSound(R.raw.plasma_fire);
        plasmaFire2Sound = soundFactory.loadSound(R.raw.plasma_fire2);
        gunFire3Sound = soundFactory.loadSound(R.raw.firing3);
        gunFire4Sound = soundFactory.loadSound(R.raw.firing4);
        largeGunFire1Sound = soundFactory.loadSound(R.raw.large_gun_fire1);
        largeGunFire2Sound = soundFactory.loadSound(R.raw.large_gun_fire2);
        bugDieSound = soundFactory.loadSound(R.raw.bug_die);
        bugAttackSound = soundFactory.loadSound(R.raw.bug_attack);
        interfaceErrorSound = soundFactory.loadSound(R.raw.interface_error);
        nukeExplodeSound = soundFactory.loadSound(R.raw.nuke_explode);
        nukeLaunchSound = soundFactory.loadSound(R.raw.nuke_launch);
        laserDeflectSound = soundFactory.loadSound(R.raw.laser_deflect);
        laserDeflect2Sound = soundFactory.loadSound(R.raw.laser_deflect2);
        soundFactory.start();
    }

    /* JADX INFO: renamed from: a */
    public Sound getSound(String str) {
        Sound sound = (Sound) soundFactory.sounds.get(str);
        if (sound == null) {
            throw new RuntimeException("Could not find sound:" + str);
        }
        return sound;
    }

    /* JADX INFO: renamed from: b */
    public void playInterfaceSound(Sound sound, float f) {
        GameEngine gameEngine = GameEngine.getInstance();
        float f2 = f * gameEngine.settingsEngine.masterVolume * gameEngine.settingsEngine.interfaceVolume * sound.volume;
        if (!isVolumeEnabled(f2) || f2 < 0.01d || !trackSound(sound, f2)) {
            return;
        }
        if (gameEngine.isStopped) {
            f2 /= 20.0f;
        }
        sound.play(f2, f2, 1, 0, 1.0f);
    }

    /* JADX INFO: renamed from: c */
    public void playGameSound(Sound sound, float f) {
        GameEngine gameEngine = GameEngine.getInstance();
        float f2 = f * gameEngine.settingsEngine.masterVolume * gameEngine.settingsEngine.gameVolume * sound.volume;
        if (isVolumeEnabled(f2)) {
            if (gameEngine.isStopped) {
                f2 /= 20.0f;
            }
            if (!trackSound(sound, f2)) {
                return;
            }
            sound.play(f2, f2, 1, 0, 1.0f);
        }
    }

    /* JADX INFO: renamed from: a */
    public void playSound(Sound sound, float f, float f2, float f3) {
        playSoundAt(sound, f, 1.0f, f2, f3);
    }

    /* JADX INFO: renamed from: a */
    public void playSoundAt(Sound sound, float f, float f2, float f3, float f4) {
        if (isSoundEnabled()) {
            GameEngine gameEngine = GameEngine.getInstance();
            if (gameEngine.isStopped) {
                f /= 20.0f;
            }
            if (gameEngine.replayEngine.isReplaying() && gameEngine.gameSpeed > 1.5d) {
                f /= gameEngine.gameSpeed;
            }
            float fDistanceSq = Utility.distanceSq((int) (gameEngine.viewpointXSnapped + gameEngine.halfVisibleWorldWidth), (int) (gameEngine.viewpointYSnapped + gameEngine.halfVisibleWorldHeight), f3, f4);
            float f5 = gameEngine.halfVisibleWorldWidth * 1.72f;
            if (gameEngine.zoom < 0.5d) {
                f = f * 4.0f * gameEngine.zoom * gameEngine.zoom;
            }
            if (f <= 1.0f && !sound.isLooping && fDistanceSq > f5 * f5) {
                return;
            }
            float fSqrt = (float) Math.sqrt(fDistanceSq);
            float f6 = 1.0f;
            if (fSqrt > gameEngine.halfVisibleWorldWidth) {
                f6 = 1.0f - ((fSqrt - gameEngine.halfVisibleWorldWidth) / gameEngine.halfVisibleWorldWidth);
            }
            float f7 = f6 * f;
            if (f7 <= 0.05d && !sound.isLooping) {
                return;
            }
            if (f7 > 1.0f) {
                f7 = 1.0f;
            }
            float f8 = f7 * gameEngine.settingsEngine.masterVolume * gameEngine.settingsEngine.gameVolume * sound.volume;
            if (!trackSound(sound, f8)) {
                return;
            }
            sound.play(f8, f8, 1, 0, f2);
        }
    }

    /* JADX INFO: renamed from: a */
    public Sound loadSound(String str, AssetInputStream assetInputStream, boolean z) {
        try {
            return soundFactory.loadSound(str, assetInputStream, z);
        } catch (OutOfMemoryError e) {
            GameEngine.reportOOM(AssetType.gameSound, e);
            return NullSound.createOutOfMemorySound();
        }
    }

    /* JADX INFO: renamed from: b */
    public Sound getNullSound(String str) {
        return NullSound.createUnavailableSound(str);
    }

    /* JADX INFO: renamed from: b */
    public void clearPlayingSounds(float f) {
        this.playingSounds.clear();
    }
}
