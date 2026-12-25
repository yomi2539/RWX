package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.buildings.RepairBay;
import com.corrodinggames.rts.game.units.custom.CustomUnit;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/b.class */
public class AutoRepairRenderHook extends CustomUnitRenderHook {
    /* JADX INFO: renamed from: a */
    public static final CustomUnitRenderHook INSTANCE = new AutoRepairRenderHook();

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    /* JADX INFO: renamed from: b */
    public void onUpdateActive(CustomUnit customUnit, float f) {
        customUnit.autoRepairTimer += f;
        if (customUnit.autoRepairTimer > 40.0f && customUnit.hasNoCurrentWaypoint()) {
            customUnit.autoRepairTimer = 0.0f;
            RepairBay.queueRepairCommand((OrderableUnit) customUnit, f, 0.0f, false);
        }
    }
}
