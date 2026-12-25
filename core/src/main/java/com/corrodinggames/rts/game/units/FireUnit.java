package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.map.MapTile;
import com.corrodinggames.rts.game.map.TileMap;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.GameObject;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import io.github.rwx.geometry.Point;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.ai */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/ai.class */
public class FireUnit extends NaturalUnit {
    /* JADX INFO: renamed from: b */
    Texture texture;
    /* JADX INFO: renamed from: c */
    int fireType;
    /* JADX INFO: renamed from: d */
    int frameIndex;
    /* JADX INFO: renamed from: e */
    float frameTimer;
    float f;
    /* JADX INFO: renamed from: g */
    int textureOffsetX;
    /* JADX INFO: renamed from: h */
    int textureOffsetY;
    float i;
    float j;
    /* JADX INFO: renamed from: k */
    boolean isInitialized;
    /* JADX INFO: renamed from: l */
    float growthRate;
    /* JADX INFO: renamed from: m */
    float maxGrowth;
    /* JADX INFO: renamed from: n */
    float spreadThreshold;
    /* JADX INFO: renamed from: o */
    float growth;
    float p;
    /* JADX INFO: renamed from: q */
    float spreadTimer;
    /* JADX INFO: renamed from: r */
    boolean isSpreading;
    /* JADX INFO: renamed from: u */
    Rect renderRect;
    static Texture[] a = new Texture[2];
    static Point s = new Point();
    public static FireUnitFinder t = new FireUnitFinder();

    /* JADX INFO: renamed from: b */
    public static void initTextures() {
        a[0] = GameEngine.getInstance().renderGraphicsEngine.a(R.drawable.fire);
    }

    @Override
    // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeInt(this.fireType);
        gameOutputStream.writeInt(this.frameIndex);
        gameOutputStream.writeFloat(this.frameTimer);
        gameOutputStream.writeByte(0);
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        this.fireType = gameInputStream.readInt();
        this.frameIndex = gameInputStream.readInt();
        this.frameTimer = gameInputStream.readFloat();
        gameInputStream.readByte();
        super.readFromInputStream(gameInputStream);
    }

    /* JADX INFO: renamed from: d */
    public Texture getTexture() {
        return this.texture;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        return false;
    }

    public FireUnit(boolean z) {
        super(z);
        this.frameIndex = 0;
        this.textureOffsetX = 0;
        this.textureOffsetY = 0;
        this.isInitialized = false;
        this.renderRect = new Rect();
        setFireType(0);
        this.radius = 20.0f;
        this.displayRadius = this.radius + 1.0f;
        this.maxHealth = 100.0f;
        this.currentHealth = this.maxHealth;
        this.rotationSpeed = -90.0f;
        this.isAlive = false;
        this.growth = 0.05f;
        this.p = 120.0f;
        setDrawLayer(3);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: f_ */
    public void updateAliveState() {
        this.isAlive = false;
    }

    /* JADX INFO: renamed from: a */
    public void setFireType(int i) {
        this.fireType = i;
        if (this.fireType == 0) {
            setWidth(20);
            setHeight(20);
            this.textureOffsetX = 0;
            this.textureOffsetY = 0;
            this.texture = a[0];
            return;
        }
        throw new RuntimeException("Fire type:" + this.fireType + " is not supported");
    }

    /* JADX INFO: renamed from: f */
    public void initialize() {
        this.isInitialized = true;
        this.i = Utility.getDeterministicRandomInt((GameObject) this, -5, 5, 1);
        this.j = Utility.getDeterministicRandomInt((GameObject) this, -5, 5, 2);
        this.frameTimer = Utility.getDeterministicRandomInt((GameObject) this, 1, 10, 3);
        this.frameIndex = Utility.getDeterministicRandomInt((GameObject) this, 0, 2, 4);
        this.f = Utility.getDeterministicRandomInt((GameObject) this, 7, 13, 5);
        GameEngine gameEngine = GameEngine.getInstance();
        TileMap tileMap = gameEngine.tileMap;
        gameEngine.tileMap.setCursorTileIndexFromWorldPoint(this.posX, this.posY);
        int i = gameEngine.tileMap.cursorTileX;
        int i2 = gameEngine.tileMap.cursorTileY;
        if (!tileMap.isInBounds(i, i2)) {
            this.growthRate = 0.0f;
            this.maxGrowth = 0.0f;
            this.spreadThreshold = 2.0f;
            return;
        }
        MapTile tileAt = gameEngine.tileMap.groundLayer.getTileAt(i, i2);
        boolean z = false;
        if (tileAt.isWater || tileAt.isCliff || tileAt.hasLargeObject || tileAt.isWaterBridge) {
            z = true;
        }
        if (z) {
            this.growthRate = 0.0f;
            this.maxGrowth = 0.0f;
            this.spreadThreshold = 2.0f;
        } else {
            this.growthRate = 5.0E-4f;
            this.maxGrowth = 1.0f;
            this.spreadThreshold = 0.3f;
            this.growth += Utility.getDeterministicRandomInt((GameObject) this, 0, 10, 10) / 1000.0f;
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        super.update(f);
        if (!this.isInitialized) {
            initialize();
        }
        if (this.growth < this.maxGrowth) {
            this.growth += this.growthRate * f;
            if (this.growth > this.maxGrowth) {
                this.growth = this.maxGrowth;
            }
        }
        if (this.growth > this.spreadThreshold) {
            this.spreadTimer = (float) (((double) this.spreadTimer) + (0.01d * ((double) f)));
            if ((!this.isSpreading && this.spreadTimer > 1.0f) || this.spreadTimer > 8.0f) {
                this.spreadTimer = Utility.getDeterministicRandomInt((GameObject) this, 0, 10, 10) / 1000.0f;
                startSpreading();
            }
        }
        this.frameTimer += f;
        if (this.frameTimer > 10.0f) {
            this.frameTimer = 0.0f;
            this.frameIndex++;
            if (this.frameIndex > 3) {
                this.frameIndex = 0;
            }
        }
        if (this.growth < 0.0f) {
            destroyUnit();
        }
    }

    /* JADX INFO: renamed from: k */
    public void startSpreading() {
        this.isSpreading = true;
        spreadToNeighbor(-1, -1);
        spreadToNeighbor(0, -1);
        spreadToNeighbor(1, -1);
        spreadToNeighbor(-1, 0);
        spreadToNeighbor(1, 0);
        spreadToNeighbor(-1, 1);
        spreadToNeighbor(0, 1);
        spreadToNeighbor(1, 1);
    }

    /* JADX INFO: renamed from: b */
    public void spreadToNeighbor(int i, int i2) {
        GameEngine gameEngine = GameEngine.getInstance();
        float f = (int) (this.posX + (i * gameEngine.tileMap.tileWorldSizeX));
        float f2 = (int) (this.posY + (i2 * gameEngine.tileMap.tileWorldSizeY));
        if (findNearbyFire(f, f2) == null) {
            FireUnit fireUnit = new FireUnit(false);
            fireUnit.posX = f;
            fireUnit.posY = f2;
            fireUnit.setUnitTeam(this.team);
            gameEngine.unitSpatialIndex.updateUnitIndex(fireUnit);
            PlayerTeam.activateUnitForTeam(fireUnit);
            this.isSpreading = false;
        }
    }

    /* JADX INFO: renamed from: a */
    public static FireUnit findNearbyFire(float f, float f2) {
        GameEngine gameEngine = GameEngine.getInstance();
        t.setQueryPosition(f, f2);
        gameEngine.unitSpatialIndex.queryCircleWithFilter(f, f2, 30.0f, null, 1.0f, t);
        return t.foundFireUnit;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a_ */
    public Rect getTextureRect(boolean z) {
        int i = this.textureOffsetX;
        int i2 = this.textureOffsetY;
        int i3 = i + (this.frameIndex * this.es);
        dC.a(i3, i2, i3 + this.es, i2 + this.et);
        return dC;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: c */
    public boolean drawUnit(float f) {
        Texture textureD = getTexture();
        GameEngine gameEngine = GameEngine.getInstance();
        du.a(getUnitBounds());
        du.a(0.0f, (int) (-this.posZ));
        du.a(this.i, this.j);
        dv.a(getTextureRect(false));
        gameEngine.renderGraphicsEngine.k();
        float fD = du.d();
        float fE = du.e();
        gameEngine.renderGraphicsEngine.a(getRenderRotation(false), fD, fE);
        gameEngine.renderGraphicsEngine.a(this.growth * 2.7f, this.growth * 2.7f, fD, fE);
        gameEngine.renderGraphicsEngine.a(textureD, dv, du, (Paint) null);
        gameEngine.renderGraphicsEngine.l();
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    public UnitMovementType getMovementType() {
        return UnitMovementType.NONE;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: i */
    public boolean isAirUnit() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: Q */
    public boolean isSubmerged() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: ak */
    public boolean canMove() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: aj */
    public boolean canUnitAttack() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: s_ */
    public boolean isVisibleOnScreen() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: c_ */
    public boolean shouldShowOnMinimap() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: s, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.spreadingFire;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: n */
    public void initializeAfterPlacement() {
        super.initializeAfterPlacement();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: x */
    public float getHealthFraction() {
        return -1.0f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: P */
    public boolean isUntransportable() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a */
    public float applyDamage(BaseUnit baseUnit, float f, Projectile projectile) {
        this.growth -= f / 100.0f;
        return super.applyDamage(baseUnit, 0.0f, projectile);
    }
}
