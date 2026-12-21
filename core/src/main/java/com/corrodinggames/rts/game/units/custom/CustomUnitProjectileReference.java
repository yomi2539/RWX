package com.corrodinggames.rts.game.units.custom;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.x */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/x.class */
public class CustomUnitProjectileReference extends CustomUnitTypeReference {

    /* JADX INFO: renamed from: g */
    String projectileName;

    /* JADX INFO: renamed from: h */
    CustomProjectileTemplate projectile;

    @Override
    // com.corrodinggames.rts.game.units.custom.CustomUnitTypeReference, com.corrodinggames.rts.game.units.custom.UnitTypeReference
    /* JADX INFO: renamed from: a */
    public void validate() {
    }

    @Override // com.corrodinggames.rts.game.units.custom.UnitTypeReference
    /* JADX INFO: renamed from: b */
    public void resolveReferences() throws ConfigParseException {
        super.validate();
        this.projectile = getUnitType().findProjectileTemplateByName(this.projectileName);
        if (this.projectile == null) {
            throw new ConfigParseException("Could not find projectile:" + this.projectileName + " on unit target:" + getDisplayName() + " used on:" + this.configKey + " in section:" + this.sectionName);
        }
    }

    /* JADX INFO: renamed from: f */
    public CustomProjectileTemplate getProjectile() {
        return this.projectile;
    }
}
