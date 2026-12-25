package com.corrodinggames.rts.game.units.buildings;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitSize;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.actions.*;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.local.Locale;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;

import java.io.IOException;
import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.d.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/d/f.class */
public class ExperimentalLandFactory extends FactoryWithQueue {

    /* JADX INFO: renamed from: f */
    boolean isUpgraded;

    /* JADX INFO: renamed from: a */
    static Texture sharedBaseTexture = null;

    /* JADX INFO: renamed from: b */
    static Texture backgroundTexture = null;

    /* JADX INFO: renamed from: c */
    static Texture[] teamTextures = new Texture[10];

    /* JADX INFO: renamed from: d */
    static Texture[] upgradedTeamTextures = new Texture[10];

    /* JADX INFO: renamed from: e */
    static Texture deadTexture = null;

    /* JADX INFO: renamed from: g */
    static AbstractUnitAction upgradeAction = new PopupQueueAction(110) { // from class: com.corrodinggames.rts.game.units.d.f.1
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: g */
        public boolean isHighPriority() {
            return false;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Allows factory to build Tech 2 units";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return Locale.get("gui.actions.upgradeT2", new Object[0]);
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: c */
        public int getCostAmount() {
            return 1500;
        }

        @Override // com.corrodinggames.rts.game.units.actions.PopupQueueAction
        /* JADX INFO: renamed from: K */
        public float getProgressPerTick() {
            return 5.0E-4f;
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z) {
            ExperimentalLandFactory experimentalLandFactory = (ExperimentalLandFactory) baseUnit;
            if (experimentalLandFactory.isUpgraded || experimentalLandFactory.getQueuedActionCount(getActionId(), z) > 0) {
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

    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    /* JADX INFO: renamed from: a */
    public void writeTo(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeBoolean(this.isUpgraded);
        gameOutputStream.writeByte(0);
        super.writeTo(gameOutputStream);
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void readFromInputStream(GameInputStream gameInputStream) throws IOException {
        if (gameInputStream.readBoolean()) {
            applyUpgrade();
        }
        gameInputStream.readByte();
        super.readFromInputStream(gameInputStream);
    }

    public ExperimentalLandFactory(boolean z) {
        super(z);
        super.baseTexture = sharedBaseTexture;
        this.overlayTexture = backgroundTexture;
        setSizeFromTexture(super.baseTexture);
        this.radius = 55.0f;
        this.displayRadius = this.radius;
        this.maxHealth = 3200.0f;
        this.currentHealth = this.maxHealth;
        setDrawLayer(4);
        this.buildingTargetRect.a(-2, -2, 2, 2);
        this.buildingVelocityRect.a(-2, -2, 2, 4);
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: K, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.experimentalLandFactory;
    }

    /* JADX INFO: renamed from: b */
    public static void initTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        sharedBaseTexture = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_unit_factory_front);
        backgroundTexture = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_unit_factory_base);
        deadTexture = gameEngine.renderGraphicsEngine.a(R.drawable.experimental_unit_factory_dead);
        teamTextures = PlayerTeam.getTeamColorTextures(sharedBaseTexture);
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void applyUpgradeState(int i) {
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getBaseTexture() {
        if (this.isDead) {
            return deadTexture;
        }
        if (this.team == null) {
            return teamTextures[teamTextures.length - 1];
        }
        if (!this.isUpgraded) {
            return teamTextures[this.team.getTeamColorIndex()];
        }
        return upgradedTeamTextures[this.team.getTeamColorIndex()];
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: S */
    public void reloadTextures() {
        super.reloadTextures();
        if (this.isDead) {
            this.overlayTexture = null;
        } else {
            this.overlayTexture = backgroundTexture;
        }
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: k */
    public Texture getShadowTexture() {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding
    /* JADX INFO: renamed from: L */
    public boolean onDeath() {
        GameEngine.getInstance();
        this.overlayTexture = null;
        super.baseTexture = deadTexture;
        setDrawLayer(0);
        this.isAlive = false;
        playExplosionEffect(UnitSize.verylargeBuilding);
        return true;
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.FactoryWithQueue, com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface
    /* JADX INFO: renamed from: a */
    public void onProjectileReady(Projectile projectile) {
        if (projectile.j.equals(upgradeAction.getActionId())) {
            applyUpgrade();
        } else {
            super.onProjectileReady(projectile);
        }
    }

    /* JADX INFO: renamed from: M */
    public void applyUpgrade() {
        if (!this.isUpgraded) {
            this.isUpgraded = true;
            reloadTextures();
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: cm */
    public ActionId getUpgradeActionId() {
        return AbstractUnitAction.NONE_ACTION_ID;
    }

    /* JADX INFO: renamed from: a */
    public static void populateFactoryActions(ArrayList arrayList, int i) {
        arrayList.add(new SetRallyAction());
        arrayList.add(new QueueUnitAction(UnitTypeEnum.experimentalTank, 2.0f));
        arrayList.add(new QueueUnitAction(UnitTypeEnum.experimentalHoverTank, 3.0f));
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: N */
    public ArrayList getAvailableActions() {
        return getUnitType().getActionsForLevel(getUpgradeLevel());
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bJ */
    public boolean canBuildUnits() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: V */
    public int getUpgradeLevel() {
        return 2;
    }
}
