package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;

import java.io.IOException;
import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.bg */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/bg.class */
public class GameStatistics {
    StatisticsData b = new StatisticsData();
    StatisticsData[] c = new StatisticsData[PlayerTeam.TEAM_ALLIES];
    int d;

    /* JADX INFO: renamed from: e */
    boolean isCollecting;
    public static boolean a = true;
    public static UnitEventManager f = new UnitEventManager();

    /* JADX INFO: renamed from: a */
    public void saveToStream(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.startBlock("stats");
        gameOutputStream.writeByte(0);
        int i = PlayerTeam.TEAM_NEUTRAL;
        gameOutputStream.writeInt(i);
        for (int i2 = 0; i2 < i; i2++) {
            this.c[i2].writeToStream(gameOutputStream);
        }
        gameOutputStream.endBlock("stats");
    }

    /* JADX INFO: renamed from: a */
    public void loadFromStream(GameInputStream gameInputStream, boolean z) throws IOException {
        gameInputStream.startBlockNamed("stats");
        gameInputStream.readByte();
        int i = gameInputStream.readInt();
        this.c = new StatisticsData[PlayerTeam.TEAM_ALLIES];
        for (int i2 = 0; i2 < i; i2++) {
            this.c[i2] = new StatisticsData();
            this.c[i2].readFromStream(gameInputStream);
        }
        gameInputStream.endBlock("stats");
    }

    /* JADX INFO: renamed from: a */
    public void reset() {
        this.b = new StatisticsData();
        this.c = new StatisticsData[PlayerTeam.TEAM_ALLIES];
        for (int i = 0; i < this.c.length; i++) {
            this.c[i] = new StatisticsData();
        }
        this.d = 0;
        this.isCollecting = a;
    }

    /* JADX INFO: renamed from: b */
    public void update() {
        int i = GameEngine.getInstance().gameTimeMillis;
        if (this.isCollecting && this.d <= i) {
            int i2 = 5000;
            if (i < 60000) {
                i2 = 1000;
            }
            if (i > 1800000) {
                i2 = 15000;
            }
            if (i > 3600000) {
                i2 = 30000;
            }
            int i3 = i2 + i2;
            recordAllTeams(i, false, false);
        }
    }

    /* JADX INFO: renamed from: a */
    private void recordAllTeams(int i, boolean z, boolean z2) {
        for (int i2 = 0; i2 < PlayerTeam.TEAM_NEUTRAL; i2++) {
            PlayerTeam playerTeamK = PlayerTeam.getTeamByIndex(i2);
            if (playerTeamK != null) {
                TeamHistory teamHistory = this.c[i2].teamHistory;
                if (!z || teamHistory.hasHistory()) {
                    teamHistory.recordStatistics(playerTeamK, i, z2);
                    teamHistory.setTeamId(i2);
                }
            }
        }
    }

    /* JADX INFO: renamed from: c */
    public void stopCollecting() {
        this.isCollecting = false;
        recordAllTeams(GameEngine.getInstance().gameTimeMillis, true, true);
    }

    /* JADX INFO: renamed from: d */
    public ArrayList getActiveTeamStatistics() {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < PlayerTeam.TEAM_NEUTRAL; i++) {
            if (this.c[i].teamHistory.hasHistory()) {
                arrayList.add(this.c[i]);
            }
        }
        return arrayList;
    }

    /* JADX INFO: renamed from: a */
    public StatisticsData getStatisticsForUnit(BaseUnit baseUnit) {
        return getStatisticsForTeam(baseUnit.team);
    }

    /* JADX INFO: renamed from: a */
    public StatisticsData getStatisticsForTeam(PlayerTeam playerTeam) {
        int i = playerTeam.teamId;
        if (i < 0 || i >= this.c.length) {
            return this.b;
        }
        StatisticsData statisticsData = this.c[i];
        if (statisticsData == null) {
            return this.b;
        }
        return statisticsData;
    }

    /* JADX INFO: renamed from: a */
    public void recordUnitDeath(BaseUnit baseUnit, BaseUnit baseUnit2, float f2) {
        if (baseUnit != null) {
            boolean z = baseUnit2.isDead;
            StatisticsData statisticsDataA = getStatisticsForUnit(baseUnit);
            StatisticsData statisticsDataA2 = getStatisticsForUnit(baseUnit2);
            if (z) {
                f.notifyUnitKilled(baseUnit, baseUnit2);
                if (baseUnit2.isBuildingUnit()) {
                    statisticsDataA.killedBuildings++;
                    statisticsDataA2.lostBuildings++;
                } else if (baseUnit2.isExperimental()) {
                    statisticsDataA.killedExperimental++;
                    statisticsDataA2.lostExperimental++;
                } else {
                    statisticsDataA.killedUnits++;
                    statisticsDataA2.lostUnits++;
                }
            }
        }
        GameEngine gameEngine = GameEngine.getInstance();
        if (baseUnit2.team == gameEngine.playerTeam) {
            gameEngine.pingMinimap(baseUnit2, f2);
        }
    }
}
