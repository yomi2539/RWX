package com.corrodinggames.rts.gameFramework.stats;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.g.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/g/d.class */
public abstract class GameObjectComparator implements Comparable<GameObjectComparator> {

    /* JADX INFO: renamed from: a */
    public int cachedStat;

    /* JADX INFO: renamed from: b */
    public abstract String getName();

    /* JADX INFO: renamed from: a */
    public abstract boolean isGroupHeader();

    /* JADX INFO: renamed from: c */
    public abstract int getColor();

    /* JADX INFO: renamed from: d */
    public abstract int getLabelColor();

    /* JADX INFO: renamed from: a */
    public abstract int getStatValue(StatType statType);

    /* JADX INFO: renamed from: b */
    public void updateCachedStat(StatType statType) {
        this.cachedStat = getStatValue(statType);
    }

    @Override // java.lang.Comparable
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compareTo(GameObjectComparator gameObjectComparator) {
        if (this.cachedStat == gameObjectComparator.cachedStat) {
            return getName().compareTo(gameObjectComparator.getName());
        }
        return gameObjectComparator.cachedStat - this.cachedStat;
    }
}
