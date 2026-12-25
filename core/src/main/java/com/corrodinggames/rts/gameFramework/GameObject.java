package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.utility.GameObjectArrayList;
import com.corrodinggames.rts.gameFramework.utility.TransactionalArrayList;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.w */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/w.class */
public abstract class GameObject extends Serializable {

    /* JADX INFO: renamed from: eh */
    public long objectId;

    /* JADX INFO: renamed from: ej */
    public boolean isDestroyed;

    /* JADX INFO: renamed from: ek */
    public boolean isStatic;

    /* JADX INFO: renamed from: el */
    public boolean shouldDraw;

    /* JADX INFO: renamed from: em */
    public int drawLayer;

    /* JADX INFO: renamed from: en */
    public int drawOrder;

    /* JADX INFO: renamed from: eo */
    public float posX;

    /* JADX INFO: renamed from: ep */
    public float posY;

    /* JADX INFO: renamed from: eq */
    public float posZ;
    public static GameObjectComparator ei = new GameObjectComparator();
    private static final TransactionalArrayList a = new TransactionalArrayList();

    /* JADX INFO: renamed from: er */
    public static final GameObjectArrayList fastGameObjectList = new GameObjectArrayList("fastGameObjectList");

    /* JADX INFO: renamed from: a */
    public abstract void update(float delta);

    public abstract void drawStatusBars(float f, boolean z);

    public abstract void drawOverlay(float f);

    public abstract void drawSelectionIndicator(float f);

    public abstract boolean drawUnit(float f);

    public abstract boolean drawUnitIcon(float f);

    /* JADX INFO: renamed from: S */
    public void setDrawLayer(int i) {
        this.drawLayer = i;
    }

    @Override // com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeBoolean(this.isDestroyed);
        gameOutputStream.writeBoolean(this.isStatic);
        gameOutputStream.writeInt(this.drawLayer);
    }

    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        this.isDestroyed = gameInputStream.readBoolean();
        this.isStatic = gameInputStream.readBoolean();
        this.drawLayer = gameInputStream.readInt();
    }

    public GameObject() {
        this(false);
    }

    public GameObject(boolean z) {
        this.isDestroyed = false;
        this.isStatic = false;
        this.drawLayer = 2;
        this.drawOrder = 0;
        this.posZ = 0.0f;
        if (!z) {
            GameEngine gameEngine = GameEngine.getInstance();
            if (this.objectId != 0) {
                throw new RuntimeException("ID for GameObject is already set at:" + this.objectId);
            }
            this.objectId = gameEngine.networkEngine.y();
            if (this.objectId == 0) {
                throw new RuntimeException("Adding object with id:0 class:" + getClass().getSimpleName());
            }
            a.queueAdd(this);
            fastGameObjectList.add(this);
            return;
        }
        this.objectId = 0L;
    }

    /* JADX INFO: renamed from: p */
    public void drawSelectionOverlays(float f) {
    }

    /* JADX INFO: renamed from: a */
    public boolean shouldDraw(GameEngine gameEngine) {
        return true;
    }

    /* JADX INFO: renamed from: a */
    public void remove() {
        if (this.objectId != 0) {
            a.queueRemove(this);
            fastGameObjectList.remove(this);
        }
        this.isDestroyed = true;
    }

    /* JADX INFO: renamed from: a */
    public static GameObject getObjectById(long j, Class cls, boolean z) {
        if (j == -1) {
            return null;
        }
        GameObject[] gameObjectArrA = fastGameObjectList.getElements();
        int size = fastGameObjectList.size();
        for (int i = 0; i < size; i++) {
            GameObject gameObject = gameObjectArrA[i];
            if (gameObject.objectId == j) {
                if (cls.isInstance(gameObject)) {
                    return gameObject;
                }
                String name = gameObject.getClass().getName();
                String name2 = cls.getName();
                NetworkEngine.reportDesync("object id:" + j + " was found, but with type " + name.replace("com.corrodinggames.rts.", VariableScope.nullOrMissingString) + " instead of " + name2.replace("com.corrodinggames.rts.", VariableScope.nullOrMissingString));
            }
        }
        if (!z) {
            NetworkEngine.reportDesync("getFromId:" + j + " was not found");
            return null;
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public static BaseUnit getUnitById(long j, boolean z) {
        return (BaseUnit) getObjectById(j, BaseUnit.class, z);
    }

    /* JADX INFO: renamed from: b */
    public static OrderableUnit getOrderableUnitById(long j, boolean z) {
        return (OrderableUnit) getObjectById(j, OrderableUnit.class, z);
    }

    /* JADX INFO: renamed from: dK */
    public static TransactionalArrayList<GameObject> commitAndGetGameObjects() {
        a.commit();
        return a;
    }

    /* JADX INFO: renamed from: dL */
    public static void commitAllPendingChanges() {
        a.commit();
        BaseUnit.commitPendingUnitChanges();
    }
}
