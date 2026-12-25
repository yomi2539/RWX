package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.units.buildings.BaseBuilding;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.BlendColorFilter;
import io.github.rwx.render.canvas.CanvasBlendMode;
import io.github.rwx.render.canvas.Paint;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/e.class */
public class CrystalResource extends BaseBuilding {

    /* JADX INFO: renamed from: b */
    float animationTimer;
    /* JADX INFO: renamed from: a */
    static Texture texture = null;
    static BlendColorFilter c = new BlendColorFilter(ArgbColor.a(200, 200, 200), CanvasBlendMode.Multiply);

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.crystalResource;
    }

    /* JADX INFO: renamed from: a_ */
    public static void initTextures() {
        texture = GameEngine.getInstance().renderGraphicsEngine.a(R.drawable.crystal);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: d */
    public Texture getBaseTexture() {
        return texture;
    }

    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: e */
    public boolean handleDeath() {
        return true;
    }

    @Override
    // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void applyUpgradeState(int i) {
    }

    public CrystalResource(boolean z) {
        super(z);
        this.baseTexture = texture;
        setSizeFromTexture(texture);
        this.radius = 11.0f;
        this.displayRadius = this.radius + 1.0f;
        this.maxHealth = 600.0f;
        this.currentHealth = this.maxHealth;
        setDrawLayer(1);
        this.buildingTargetRect.a(0, -1, 0, 0);
        this.buildingVelocityRect.a(this.buildingTargetRect);
    }

    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding
    /* JADX INFO: renamed from: f */
    public Paint getBuildingPaint() {
        return super.getBuildingPaint();
    }

    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        super.update(f);
        this.animationTimer += 0.01f * f;
        if (this.animationTimer > 1.0f) {
            this.animationTimer -= 1.0f;
            if (this.animationTimer > 1.0f) {
                this.animationTimer = 0.0f;
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: g */
    public float getResourceRate() {
        return 0.02f;
    }

    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.BaseUnit
    public UnitMovementType getMovementType() {
        return UnitMovementType.NONE;
    }

    @Override // com.corrodinggames.rts.game.units.buildings.BaseBuilding, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: i */
    public boolean isAirUnit() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: s_ */
    public boolean isVisibleOnScreen() {
        GameEngine gameEngine = GameEngine.getInstance();
        du.a(getVisibilityBounds());
        return RectF.a(gameEngine.visibleScreenRect, du);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: k */
    public Texture getShadowTexture() {
        return null;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: m */
    public float getBaseEngagementRange() {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: b */
    public float getAttackDelay(int i) {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: c */
    public float getTurretRestingRotationSpeed(int i) {
        return 0.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: a */
    public void fireTurretAt(BaseUnit baseUnit, int i) {
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: n */
    public void initializeAfterPlacement() {
        super.initializeAfterPlacement();
        this.animationTimer = ((this.posY * 5.0f) + (this.posX * 3.0f)) % 1.0f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: o */
    public boolean shouldStayNeutral() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: p */
    public boolean shouldCreateNeutral() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: q */
    public boolean isUnrepairable() {
        return true;
    }
}
