package com.corrodinggames.rts.gameFramework.stats;

import com.corrodinggames.rts.game.PlayerTeam;

import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.g.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/g/b.class */
public class TeamObjectComparator extends GameObjectComparator {

    /* JADX INFO: renamed from: a */
    private final String name;

    /* JADX INFO: renamed from: b */
    private final int teamColorId;

    /* JADX INFO: renamed from: c */
    private final ArrayList teams;

    public TeamObjectComparator(int i, ArrayList arrayList) {
        this.teamColorId = i;
        this.teams = arrayList;
        this.name = "Team " + PlayerTeam.getTeamSlotLabel(i);
    }

    @Override // com.corrodinggames.rts.gameFramework.stats.GameObjectComparator
    /* JADX INFO: renamed from: a */
    public boolean isGroupHeader() {
        return true;
    }

    @Override // com.corrodinggames.rts.gameFramework.stats.GameObjectComparator
    /* JADX INFO: renamed from: b */
    public String getName() {
        return this.name;
    }

    @Override // com.corrodinggames.rts.gameFramework.stats.GameObjectComparator
    /* JADX INFO: renamed from: c */
    public int getColor() {
        return PlayerTeam.getTeamColorArgbByIndex(this.teamColorId);
    }

    @Override // com.corrodinggames.rts.gameFramework.stats.GameObjectComparator
    /* JADX INFO: renamed from: d */
    public int getLabelColor() {
        return PlayerTeam.getTeamColorArgbByIndex(this.teamColorId);
    }

    @Override // com.corrodinggames.rts.gameFramework.stats.GameObjectComparator
    /* JADX INFO: renamed from: a */
    public int getStatValue(StatType statType) {
        int iCalculate = 0;
        Iterator it = this.teams.iterator();
        while (it.hasNext()) {
            iCalculate += statType.calculate((PlayerTeam) it.next());
        }
        return iCalculate;
    }
}
