package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.CustomUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfigProcessor;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.g */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/g.class */
public class DecalListProcessor extends CustomUnitConfigProcessor {
    /* JADX INFO: renamed from: a */
    String names;
    /* JADX INFO: renamed from: b */
    FastArrayList decals = new FastArrayList();

    public DecalListProcessor(String str) {
        this.names = str;
    }

    @Override // com.corrodinggames.rts.game.units.custom.CustomUnitConfigProcessor
    /* JADX INFO: renamed from: a */
    public void process(CustomUnitConfig customUnitConfig) throws ConfigParseException {
        if (this.names != null) {
            for (String str : this.names.split(",")) {
                String strTrim = str.trim();
                DecalDefinition decalDefinitionC = CustomUnitDecalRenderer.findDecalByName(customUnitConfig, strTrim);
                if (decalDefinitionC == null) {
                    throw new ConfigParseException("Failed to find decal: " + strTrim);
                }
                this.decals.add(decalDefinitionC);
            }
            this.names = null;
        }
    }

    /* JADX INFO: renamed from: a */
    public void render(CustomUnit customUnit, float f, float f2) {
        CustomUnitDecalRenderer.scratchPoint.a(f, f2);
        CustomUnitDecalRenderer.renderDecals(customUnit, 0.0f, DecalLayer.inactive, this.decals, CustomUnitDecalRenderer.scratchPoint);
    }
}
