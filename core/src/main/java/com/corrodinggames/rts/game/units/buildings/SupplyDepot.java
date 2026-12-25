package com.corrodinggames.rts.game.units.buildings;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.ActionDisplayType;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.game.units.actions.PopupQueueAction;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.local.Locale;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;

import java.io.IOException;
import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.d.v */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/d/v.class */
public class SupplyDepot extends FactoryWithQueue {

    /* JADX INFO: renamed from: f */
    int depotLevel;

    /* JADX INFO: renamed from: g */
    float animationTimer;

    /* JADX INFO: renamed from: h */
    int supplyCount;

    /* JADX INFO: renamed from: a */
    static Texture sharedBaseTexture = null;

    /* JADX INFO: renamed from: b */
    static Texture tier2Texture = null;

    /* JADX INFO: renamed from: c */
    static Texture[] baseTeamTextures = new Texture[10];

    /* JADX INFO: renamed from: d */
    static Texture[] tier2TeamTextures = new Texture[10];

    /* JADX INFO: renamed from: e */
    static Texture deadTexture = null;
    public static int i = 0;

    /* JADX INFO: renamed from: j */
    static AbstractUnitAction upgradeAction = new PopupQueueAction(102) { // from class: com.corrodinggames.rts.game.units.d.v.1
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: g */
        public boolean isHighPriority() {
            return false;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return Locale.get("units.supplyDepot.upgrade.description", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("units.supplyDepot.upgrade.name", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: c */
        public int getCostAmount() {
            return 1000;
        }

        @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
        /* JADX INFO: renamed from: K */
        public float getProgressPerTick() {
            return 4.0E-4f;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z) {
            SupplyDepot supplyDepot = (SupplyDepot) baseUnit;
            if (supplyDepot.depotLevel != 1 || supplyDepot.getQueuedActionCount(getActionId(), z) > 0) {
                return false;
            }
            return super.canAfford(baseUnit, z);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: L, reason: merged with bridge method [inline-methods] */
        public UnitTypeEnum getUnitType() {
            return null;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: f */
        public ActionDisplayType getActionDisplayType() {
            return ActionDisplayType.upgrade;
        }
    };

    /* JADX INFO: renamed from: k */
    static ArrayList availableActions = new ArrayList();

    static {
        availableActions.add(upgradeAction);
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeInt(this.depotLevel);
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        applyUpgradeState(gameInputStream.readInt());
        super.readFromInputStream(gameInputStream);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.supplyDepot;
    }

    public SupplyDepot(boolean z) {
        super(z);
        this.depotLevel = 1;
        this.animationTimer = 0.0f;
        this.supplyCount = 0;
        super.baseTexture = sharedBaseTexture;
        setSizeFromTextureFrames(super.baseTexture, 1);
        this.radius = 20.0f;
        this.displayRadius = this.radius;
        this.maxHealth = 800.0f;
        this.currentHealth = this.maxHealth;
        this.buildingTargetRect.a(-1, -1, 0, 0);
        this.buildingVelocityRect.a(this.buildingTargetRect);
    }

    /* JADX INFO: renamed from: K */
    public static void initTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        sharedBaseTexture = gameEngine.renderGraphicsEngine.a(R.drawable.supply_depot);
        tier2Texture = gameEngine.renderGraphicsEngine.a(R.drawable.supply_depot_t2);
        baseTeamTextures = PlayerTeam.getTeamColorTextures(sharedBaseTexture);
        tier2TeamTextures = PlayerTeam.getTeamColorTextures(tier2Texture);
        deadTexture = gameEngine.renderGraphicsEngine.a(R.drawable.supply_depot_dead);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getBaseTexture() {
        if (this.isDead) {
            return deadTexture;
        }
        if (this.team == null) {
            return baseTeamTextures[baseTeamTextures.length - 1];
        }
        if (this.depotLevel == 1) {
            return baseTeamTextures[this.team.getTeamColorIndex()];
        }
        return tier2TeamTextures[this.team.getTeamColorIndex()];
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: k */
    public Texture getShadowTexture() {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding
    /* JADX INFO: renamed from: L */
    public boolean onDeath() {
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.effectManager.createExplosion(this.posX, this.posY, this.posZ);
        super.baseTexture = deadTexture;
        setDrawLayer(0);
        this.isAlive = false;
        gameEngine.soundEngine.playSound(SoundEngine.buildingExplodeSound, 0.8f, this.posX, this.posY);
        return false;
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        super.update(f);
        if (!isAlive() || this.isDead) {
        }
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: a */
    public void onProjectileReady(Projectile projectile) {
        if (projectile.j.equals(upgradeAction.getActionId())) {
            upgradeToTier2();
            logUnitUpgraded();
        }
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void applyUpgradeState(int i2) {
        this.depotLevel = i2;
    }

    /* JADX INFO: renamed from: M */
    public void upgradeToTier2() {
        if (this.depotLevel == 1) {
            this.depotLevel = 2;
            reloadTextures();
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: cm */
    public ActionId getUpgradeActionId() {
        if (this.depotLevel == 1) {
            return upgradeAction.getActionId();
        }
        return AbstractUnitAction.NONE_ACTION_ID;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: N */
    public ArrayList getAvailableActions() {
        return availableActions;
    }
}
