package com.corrodinggames.rts.gameFramework.steam;

import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.mod.ModInfo;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.o.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/o/a.class */
public class DisabledSteamEngine {
    /* JADX INFO: renamed from: a */
    public static DisabledSteamEngine instance = new DisabledSteamEngine();

    /* JADX INFO: renamed from: a */
    public static DisabledSteamEngine getInstance() {
        return instance;
    }

    /* JADX INFO: renamed from: b */
    public void init() {
        GameEngine.log("SteamEngine - blank init");
    }

    /* JADX INFO: renamed from: a */
    public void update(float f) {
    }

    /* JADX INFO: renamed from: c */
    public String getPersonaName() {
        return null;
    }

    /* JADX INFO: renamed from: d */
    public void disableSteam() {
        GameEngine.log("SteamEngine - disableSteam - already disabled");
    }

    /* JADX INFO: renamed from: e */
    public boolean isSteamAvailable() {
        return !isSteamDisabled();
    }

    /* JADX INFO: renamed from: f */
    public boolean isSteamDisabled() {
        return true;
    }

    /* JADX INFO: renamed from: g */
    public void showInviteDialog() {
        GameEngine.log("disabledSteam - showInviteDialog");
        GameEngine.getInstance().alert("steam API not connected");
    }

    /* JADX INFO: renamed from: h */
    public void alertNotEnabled() {
        GameEngine.log("Steam: alertNotEnabled");
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine != null) {
            gameEngine.alert("steam API not connected");
        }
    }

    /* JADX INFO: renamed from: i */
    public void createLobby() {
    }

    /* JADX INFO: renamed from: j */
    public void stopLobby() {
    }

    /* JADX INFO: renamed from: k */
    public void updateWorkshopSubscriptions() {
    }

    /* JADX INFO: renamed from: l */
    public void loadWorkshopMods() {
        GameEngine.log("disabledSteam - loadWorkshopMods");
    }

    /* JADX INFO: renamed from: m */
    public void showWorkshop() {
        GameEngine.log("disabledSteam - showWorkshop");
    }

    /* JADX INFO: renamed from: a */
    public void showWorkshopMod(ModInfo modInfo) {
        GameEngine.log("disabledSteam - showWorkshopMod");
    }

    /* JADX INFO: renamed from: b */
    public void publishWorkshopMod(ModInfo modInfo) {
        GameEngine.log("disabledSteam - publishWorkshopMod");
    }

    /* JADX INFO: renamed from: a */
    public void uploadWorkshopMod(ModInfo modInfo, boolean z, String str) {
        GameEngine.log("disabledSteam - uploadWorkshopMod");
    }
}
