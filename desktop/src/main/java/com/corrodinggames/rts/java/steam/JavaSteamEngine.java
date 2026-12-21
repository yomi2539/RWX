package com.corrodinggames.rts.java.steam;

import com.codedisaster.steamworks.*;
import com.corrodinggames.librocket.scripts.Root;
import com.corrodinggames.librocket.scripts.ScriptEngine;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.mod.ModInfo;
import com.corrodinggames.rts.gameFramework.network.NetworkConnection;
import com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.java.c.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/java/c/b.class */
public class JavaSteamEngine extends DisabledSteamEngine {
    SteamFriendsCallbackHandler b;
    SteamFriends c;
    SteamMatchmaking d;
    SteamMatchmakingCallbackHandler e;
    SteamNetworkingCallbackHandler f;
    SteamWorkshopManager g;
    SteamNetworking h;
    SteamUtilsCallbackHandler i;
    SteamUtils j;
    boolean k = false;
    HashMap l = new HashMap();
    ByteBuffer m;
    SteamID n;
    boolean o;
    SteamID p;

    /* JADX INFO: renamed from: n */
    public SteamWorkshopManager getWorkshopManager() {
        return this.g;
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: b */
    public void init() {
        if (this.k) {
            GameEngine.log("SteamEngine - init already called");
            return;
        }
        this.k = true;
        GameEngine.log("SteamEngine - java steamEngine init()");
        try {
            if (!SteamAPI.init()) {
                GameEngine.logColored("steamAPI init failed");
                disableSteam();
                return;
            }
            this.m = ByteBuffer.allocateDirect(100000);
            this.b = new SteamFriendsCallbackHandler(this);
            this.c = new SteamFriends(this.b);
            this.e = new SteamMatchmakingCallbackHandler(this);
            this.d = new SteamMatchmaking(this.e);
            this.f = new SteamNetworkingCallbackHandler(this);
            this.h = new SteamNetworking(this.f, SteamNetworking.API.Client);
            this.g = new SteamWorkshopManager(this);
            try {
                this.g.setSteamUGC(new SteamUGC(this.g.getUgcCallback()));
                this.i = new SteamUtilsCallbackHandler(this);
                this.j = new SteamUtils(this.i);
            } catch (RuntimeException e) {
                e.printStackTrace();
                throw new SteamException("Failed to create workshop");
            }
        } catch (SteamException e2) {
            e2.printStackTrace();
            disableSteam();
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        SteamAPI.runCallbacks();
        if (this.h != null) {
            if (GameEngine.pendingSteamLobbyId != null) {
                GameEngine.log("Joining game from commandline invite:" + GameEngine.pendingSteamLobbyId);
                long j = Long.parseLong(GameEngine.pendingSteamLobbyId);
                GameEngine.pendingSteamLobbyId = null;
                this.d.joinLobby(SteamID.createFromNativeHandle(j));
            }
            while (true) {
                int iIsP2PPacketAvailable = this.h.isP2PPacketAvailable(0);
                if (iIsP2PPacketAvailable != 0) {
                    if (iIsP2PPacketAvailable > this.m.capacity()) {
                        GameEngine.logColored("nextPacketSize:" + iIsP2PPacketAvailable + " larger then byteBuffer:" + this.m.capacity() + " resizing");
                        this.m = ByteBuffer.allocateDirect(iIsP2PPacketAvailable);
                    }
                    SteamID steamID = new SteamID();
                    try {
                        this.m.clear();
                        int p2PPacket = this.h.readP2PPacket(steamID, this.m, 0);
                        if (p2PPacket == 0) {
                            GameEngine.logColored("readP2PPacket with rtn==" + p2PPacket);
                        }
                        SteamSocket steamSocket = (SteamSocket) this.l.get(steamID);
                        if (steamSocket != null && steamSocket.isClosed()) {
                            GameEngine.logColored("Removing stale steam socket");
                            this.l.remove(steamID);
                            steamSocket = null;
                        }
                        if (steamSocket == null) {
                            addPeer(steamID);
                            steamSocket = (SteamSocket) this.l.get(steamID);
                        }
                        if (steamSocket == null) {
                            GameEngine.log("Could not find remote ID steamSocket: " + steamID);
                        } else {
                            byte[] bArr = new byte[this.m.limit()];
                            this.m.get(bArr);
                            steamSocket.c.receiveData(bArr);
                        }
                    } catch (Exception/*SteamException*/ e) {
                        e.printStackTrace();
                    }
                } else {
                    return;
                }
            }
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: d */
    public void disableSteam() {
        GameEngine.logColored("JavaSteamEngine: disableSteam");
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine != null) {
            gameEngine.alert("Steam connection failed.");
        } else {
            GameEngine.log("cannot show alert game has not been created");
        }
        DisabledSteamEngine.instance = new DisabledSteamEngine();
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: c */
    public String getPersonaName() {
        return this.c.getPersonaName();
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: f */
    public boolean isSteamDisabled() {
        return false;
    }

    /* JADX INFO: renamed from: a */
    public void log(String str) {
        GameEngine.log("Steam: " + str);
    }

    /* JADX INFO: renamed from: b */
    public void logColored(String str) {
        GameEngine.logColored("Steam: " + str);
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: i */
    public void createLobby() {
        log("createLobby");
        if (this.n != null) {
            logColored("createLobby: activeLobby!=null");
        }
        this.d.createLobby(SteamMatchmaking.LobbyType.FriendsOnly, 10);
    }

    /* JADX INFO: renamed from: a */
    public synchronized void setActiveLobby(SteamID steamID) {
        GameEngine.getInstance();
        this.n = steamID;
    }

    /* JADX INFO: renamed from: b */
    public NetworkConnection addPeer(SteamID steamID) {
        GameEngine.log("addPeer: " + steamID);
        GameEngine gameEngine = GameEngine.getInstance();
        SteamSocket steamSocket = (SteamSocket) this.l.get(steamID);
        if (steamSocket != null) {
            if (steamSocket.isClosed()) {
                this.l.remove(steamID);
            } else {
                logColored("addPeer, user already exists");
                steamSocket.close();
            }
        }
        SteamSocket steamSocket2 = new SteamSocket(this, steamID);
        NetworkConnection networkConnection = new NetworkConnection(gameEngine.networkEngine, steamSocket2);
        try {
            networkConnection.isSteam = true;
            networkConnection.startWorkers();
            gameEngine.networkEngine.sendQueue.add(networkConnection);
            this.l.put(steamID, steamSocket2);
            gameEngine.networkEngine.sendPlayerUpdateNow();
            return networkConnection;
        } catch (IOException e2) {
            e2.printStackTrace();
            networkConnection.sendPacket("crash");
            return null;
        }
    }

    /* JADX INFO: renamed from: c */
    public void connectTo(final SteamID steamID) {
        GameEngine.log("connectTo: " + steamID);
        SteamSocket steamSocket = (SteamSocket) this.l.get(steamID);
        if (steamSocket != null) {
            if (steamSocket.isClosed()) {
                this.l.remove(steamID);
            } else {
                logColored("connectTo, user already exists");
                steamSocket.close();
            }
        }
        GameEngine.getInstance();
        if (!this.o) {
            ScriptEngine.getInstance().addRunnableToQueue(new Runnable() { // from class: com.corrodinggames.rts.java.c.b.1
                @Override // java.lang.Runnable
                public void run() {
                    GameEngine gameEngine = GameEngine.getInstance();
                    try {
                        JavaSteamEngine.this.log("connectTo runnable start");
                        Root root = ScriptEngine.getInstance().getRoot();
                        gameEngine.networkEngine.disconnectNetworking("starting new");
                        JavaSteamEngine.this.n = steamID;
                        JavaSteamEngine.this.p = JavaSteamEngine.this.d.getLobbyOwner(JavaSteamEngine.this.n);
                        String strPadLeft = gameEngine.settingsEngine.lastNetworkPlayerName;
                        String strC = DisabledSteamEngine.getInstance().getPersonaName();
                        if (strC != null && strPadLeft == null) {
                            strPadLeft = Utility.truncateToLength(strC.replace(" ", "_"), 20);
                        }
                        gameEngine.networkEngine.playerName = strPadLeft;
                        SteamSocket steamSocket2 = new SteamSocket(JavaSteamEngine.this, JavaSteamEngine.this.p);
                        JavaSteamEngine.this.l.put(JavaSteamEngine.this.p, steamSocket2);
                        gameEngine.networkEngine.a(steamSocket2);
                        Iterator it = gameEngine.networkEngine.sendQueue.iterator();
                        while (it.hasNext()) {
                            ((NetworkConnection) it.next()).isSteam = true;
                        }
                        JavaSteamEngine.this.log("connected");
                        root.showBattleroom();
                        JavaSteamEngine.this.log("connectTo runnable end");
                    } catch (IOException e2) {
                        gameEngine.showMessageBox(e2.getMessage(), "Connection failed");
                        e2.printStackTrace();
                    }
                }
            });
        } else {
            log("connectTo as server?");
            addPeer(steamID);
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: j */
    public void stopLobby() {
        log("stopLobby");
        if (this.n == null) {
            logColored("stopLobby: activeLobby==null");
        } else {
            this.d.leaveLobby(this.n);
        }
        log("stopLobby: activeSteamSockets:" + this.l.size());
        Iterator it = this.l.values().iterator();
        while (it.hasNext()) {
            ((SteamSocket) it.next()).close();
        }
        this.l.clear();
        this.n = null;
        this.p = null;
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: g */
    public void showInviteDialog() {
        if (this.n == null) {
        }
        if (this.n == null) {
            GameEngine.getInstance().alert("Error: No steam lobby has been started");
        } else {
            this.c.activateGameOverlayInviteDialog(this.n);
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: k */
    public void updateWorkshopSubscriptions() {
        try {
            this.g.refreshSubscribedItems();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: l */
    public void loadWorkshopMods() {
        try {
            this.g.loadWorkshopMods();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: m */
    public void showWorkshop() {
        getWorkshopManager().showWorkshop();
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: a */
    public void showWorkshopMod(ModInfo modInfo) {
        getWorkshopManager().showWorkshopMod(modInfo);
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: b */
    public void publishWorkshopMod(ModInfo modInfo) {
        getWorkshopManager().publishMod(modInfo);
    }

    @Override // com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
    /* JADX INFO: renamed from: a */
    public void uploadWorkshopMod(ModInfo modInfo, boolean z, String str) {
        getWorkshopManager().uploadMod(modInfo, z, str);
    }
}
