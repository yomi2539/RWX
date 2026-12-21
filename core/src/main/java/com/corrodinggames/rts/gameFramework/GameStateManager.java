package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.gameFramework.utility.CoreFileSystem;
import com.corrodinggames.rts.gameFramework.utility.Log;
import io.github.rwx.LegacyAssetBridge;

import java.io.*;
import java.util.HashMap;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.be */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/be.class */
public class GameStateManager {

    /* JADX INFO: renamed from: e */
    static GameStateManager instance = null;

    public boolean a = false;

    /* JADX INFO: renamed from: b */
    String saveFileName = "rtsSave";

    /* JADX INFO: renamed from: c */
    String backupFileName = "rtsSave.bak";

    public boolean d = false;

    /* JADX INFO: renamed from: f */
    HashMap<String, GameStateData> states = new HashMap();

    /* JADX INFO: renamed from: a */
    public void saveStatesToFile() {
        if (GameEngine.isNonAndroidVersion || this.a) {
            return;
        }
        try {
            try {
                FileOutputStream fileOutputStreamB = new FileOutputStream(localFile(this.saveFileName));
                DataOutputStream dataOutputStream = new DataOutputStream(fileOutputStreamB);
                writeStates(dataOutputStream);
                dataOutputStream.close();
                fileOutputStreamB.close();
            } catch (NullPointerException e2) {
                throw new IOException("openFileOutput NullPointerException", e2);
            }
        } catch (FileNotFoundException e3) {
            Log.b("RustedWarfare", "file save error:", e3);
        } catch (IOException e4) {
            Log.b("RustedWarfare", "file save error:", e4);
        }
        if (this.d) {
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(new File(CoreFileSystem.externalStorageDirectory(), this.backupFileName));
                DataOutputStream dataOutputStream2 = new DataOutputStream(fileOutputStream);
                writeStates(dataOutputStream2);
                dataOutputStream2.close();
                fileOutputStream.close();
            } catch (IOException e5) {
                Log.b("RustedWarfare", "file read error:", e5);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public boolean writeStates(DataOutputStream dataOutputStream) {
        if (GameEngine.isNonAndroidVersion) {
            return false;
        }
        try {
            dataOutputStream.writeInt(1);
            dataOutputStream.writeInt(0);
            dataOutputStream.writeInt(this.states.size());
            for (GameStateData gameStateData : this.states.values()) {
                dataOutputStream.writeInt(0);
                dataOutputStream.writeInt(gameStateData.a);
                dataOutputStream.writeUTF(gameStateData.mapPath);
                dataOutputStream.writeInt(gameStateData.c);
                dataOutputStream.writeBoolean(gameStateData.d);
                dataOutputStream.writeBoolean(gameStateData.isGameStarted);
                dataOutputStream.writeBoolean(gameStateData.f);
                dataOutputStream.writeLong(gameStateData.g);
                dataOutputStream.writeInt(gameStateData.h);
            }
            dataOutputStream.flush();
            return true;
        } catch (IOException e2) {
            Log.b("RustedWarfare", "file save error:", e2);
            return false;
        }
    }

    /* JADX INFO: renamed from: b */
    public void loadStatesFromFile() {
        if (this.a) {
            return;
        }
        boolean zA = false;
        Log.d("RustedWarfare", "Trying to load from internal memory");
        try {
            FileInputStream fileInputStreamA = new FileInputStream(localFile(this.saveFileName));
            zA = readStates(new DataInputStream(fileInputStreamA));
            if (zA) {
                Log.d("RustedWarfare", "loaded from internal memory");
            }
            fileInputStreamA.close();
        } catch (IOException e2) {
            Log.b("RustedWarfare", "file read error:", e2);
        }
        if (this.d && !zA) {
            Log.d("RustedWarfare", "Trying to load from SD");
            try {
                FileInputStream fileInputStream = new FileInputStream(new File(CoreFileSystem.externalStorageDirectory(), this.backupFileName));
                DataInputStream dataInputStream = new DataInputStream(fileInputStream);
                if (readStates(dataInputStream)) {
                    Log.d("RustedWarfare", "loaded from SD");
                }
                dataInputStream.close();
                fileInputStream.close();
            } catch (IOException e3) {
                Log.b("RustedWarfare", "file read error:", e3);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public boolean readStates(DataInputStream dataInputStream) {
        try {
            int i = dataInputStream.readInt();
            if (i > 1) {
                Log.d("RustedWarfare", "Warning file is at version:" + i);
                return false;
            }
            dataInputStream.readInt();
            int i2 = dataInputStream.readInt();
            this.states.clear();
            for (int i3 = 0; i3 < i2; i3++) {
                GameStateData gameStateData = new GameStateData(this);
                dataInputStream.readInt();
                gameStateData.a = dataInputStream.readInt();
                String utf = dataInputStream.readUTF();
                if (utf.equals("maps/challenge/l030;Level 5.tmx")) {
                    Log.d("RustedWarfare", "converting:" + utf);
                    utf = "maps/challenge/l090;Level 7.tmx";
                }
                gameStateData.mapPath = utf;
                gameStateData.c = dataInputStream.readInt();
                gameStateData.d = dataInputStream.readBoolean();
                gameStateData.isGameStarted = dataInputStream.readBoolean();
                gameStateData.f = dataInputStream.readBoolean();
                gameStateData.g = dataInputStream.readLong();
                gameStateData.h = dataInputStream.readInt();
                this.states.put(getStateKey(gameStateData.mapPath), gameStateData);
            }
            return true;
        } catch (IOException e2) {
            Log.b("RustedWarfare", "file read error:", e2);
            return false;
        }
    }

    /* JADX INFO: renamed from: c */
    public static GameStateManager getInstance() {
        if (instance == null) {
            instance = new GameStateManager();
            if (!GameEngine.isNonAndroidVersion) {
                instance.loadStatesFromFile();
            }
        }
        return instance;
    }

    private GameStateManager() {
    }

    private File localFile(String name) {
        return new File(LegacyAssetBridge.localDir(), name);
    }

    /* JADX INFO: renamed from: a */
    public String getStateKey(String str) {
        Integer mapLevel = GameEngine.getMapLevel(str);
        if (mapLevel != null) {
            return GameEngine.getParentDirectory(str) + "/l" + mapLevel;
        }
        return str;
    }

    /* JADX INFO: renamed from: b */
    public GameStateData getOrCreateState(String str) {
        String strA = getStateKey(str);
        GameStateData gameStateData = (GameStateData) this.states.get(strA);
        Log.d("RustedWarfare", "StateEngine: get(" + str + ")=" + gameStateData + "  (key=" + strA + ")");
        if (gameStateData == null) {
            gameStateData = new GameStateData(this);
            gameStateData.a = 1;
            gameStateData.mapPath = str;
            this.states.put(strA, gameStateData);
        }
        return gameStateData;
    }
}
