package com.corrodinggames.rts.game.units.custom.hooks;

import android.graphics.PointF;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.buildings.LaserDefense;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.CustomProjectileTemplate;
import com.corrodinggames.rts.game.units.custom.CustomUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.TurretConfig;
import com.corrodinggames.rts.gameFramework.Utility;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.k */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/k.class */
public class ProjectileInterceptorHook extends CustomUnitRenderHook {
    /* JADX INFO: renamed from: a */
    public static final CustomUnitRenderHook INSTANCE = new ProjectileInterceptorHook();
    /* JADX INFO: renamed from: b */
    static final PointF targetPoint = new PointF();

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: b */
    public void onUpdateActive(CustomUnit customUnit, float f) {
        CustomUnitConfig customUnitConfig = customUnit.unitConfig;
        int techLevel = customUnit.getTechLevel();
        for (int i = 0; i < techLevel; i++) {
            TurretConfig turretConfig = customUnitConfig.turrets[i];
            if (turretConfig.laserDefenceEnergyUse != null && customUnit.currentEnergy > 0.0f && !customUnit.needsEnergyRecharge) {
                float fFloatValue = turretConfig.laserDefenceEnergyUse.floatValue();
                targetPoint.a(customUnit.getTurretBarrelPosition(i));
                float fM = customUnit.getBaseEngagementRange();
                if (turretConfig.limitingRange < 99999.0f) {
                    fM = turretConfig.limitingRange;
                }
                if (LaserDefense.attackTarget(customUnit, targetPoint.x, targetPoint.y, customUnit.posZ, fM, fFloatValue)) {
                }
                if (customUnit.currentEnergy < 0.0f) {
                    customUnit.currentEnergy = 0.0f;
                    customUnit.needsEnergyRecharge = true;
                }
            }
            if (turretConfig.interceptProjectilesWithTags != null) {
                interceptProjectiles(customUnit, turretConfig);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static void interceptProjectiles(CustomUnit customUnit, TurretConfig turretConfig) {
        if (!customUnit.canAffordTurret(turretConfig)) {
            return;
        }
        float f = turretConfig.interceptProjectilesAndTargetingGroundUnderDistance;
        float f2 = turretConfig.interceptProjectilesAndUnderDistance;
        float f3 = turretConfig.interceptProjectilesAndOverHeight;
        Projectile projectile = null;
        AnimationSet animationSet = turretConfig.interceptProjectilesWithTags;
        Object[] objArrA = Projectile.a.getElements();
        int i = Projectile.a.size;
        for (int i2 = 0; i2 < i; i2++) {
            Projectile projectile2 = (Projectile) objArrA[i2];
            if (projectile2.animationSet != null && projectile2.posZ > f3 && AnimationTag.intersects(projectile2.animationSet, animationSet) && Utility.distanceSq(customUnit.posX, customUnit.posY, projectile2.posX, projectile2.posY) < f2 * f2 && ((Utility.distanceSq(customUnit.posX, customUnit.posY, projectile2.targetX, projectile2.targetY) < f * f || f < 0.0f) && ((projectile2.sourceUnit == null || (!projectile2.sourceUnit.team.isAlliedTeam(customUnit.team) && projectile2.sourceUnit.team != customUnit.team)) && projectile2.lifeTimer > 0.0f && !hasInterceptor(projectile2)))) {
                projectile = projectile2;
            }
        }
        if (projectile != null) {
            customUnit.payTurretCost(turretConfig);
            Projectile projectileA = customUnit.fireTurretProjectile((BaseUnit) null, projectile.posX, projectile.posY, turretConfig.turretIndex, (CustomProjectileTemplate) null, 0);
            projectileA.fliesToPosition = true;
            projectileA.parentProjectile = projectile;
        }
    }

    /* JADX INFO: renamed from: a */
    public static boolean hasInterceptor(Projectile projectile) {
        Object[] objArrA = Projectile.a.getElements();
        int i = Projectile.a.size;
        for (int i2 = 0; i2 < i; i2++) {
            Projectile projectile2 = (Projectile) objArrA[i2];
            if (projectile2 != projectile && projectile2.parentProjectile == projectile) {
                return true;
            }
        }
        return false;
    }
}
