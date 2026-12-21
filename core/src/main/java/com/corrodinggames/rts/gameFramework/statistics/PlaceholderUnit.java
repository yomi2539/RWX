package com.corrodinggames.rts.gameFramework.statistics;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.DummyUnit;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.custom.condition.StoredResources;
import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.f.x */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/f/x.class */
public class PlaceholderUnit extends DummyUnit {
    /* JADX INFO: renamed from: a */
    StoredResources customResources;

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: b, reason: merged with bridge method [inline-methods] */
    /* JADX INFO: renamed from: r */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.fogRevealer;
    }

    public PlaceholderUnit() {
        super(true);
        this.customResources = new StoredResources();
        this.team = PlayerTeam.TEAM_ALL;
    }

    @Override
    // com.corrodinggames.rts.game.units.DummyUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float f) {
        super.update(f);
        GameEngine.logErrorColored("PlaceholderUnit was updated");
        removeFromGame();
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: t */
    public boolean isUnselectable() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.DummyUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: u */
    public boolean isExcludedFromUnitLogic() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: df */
    public StoredResources getCustomResources() {
        return this.customResources;
    }

    /* JADX INFO: renamed from: a */
    public void setCustomResources(StoredResources storedResources) {
        this.customResources = storedResources;
    }
}
