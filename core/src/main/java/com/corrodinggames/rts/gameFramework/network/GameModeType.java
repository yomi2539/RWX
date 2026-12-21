package com.corrodinggames.rts.gameFramework.network;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.j.ai */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/j/ai.class */
public enum GameModeType {
    skirmishMap { // from class: com.corrodinggames.rts.gameFramework.j.ai.1

        @Override // com.corrodinggames.rts.gameFramework.network.GameModeType
        /* JADX INFO: renamed from: a */
        public String getDisplayName() {
            return "Skirmish Map";
        }
    },
    customMap { // from class: com.corrodinggames.rts.gameFramework.j.ai.2

        @Override // com.corrodinggames.rts.gameFramework.network.GameModeType
        /* JADX INFO: renamed from: a */
        public String getDisplayName() {
            return "Custom Map";
        }
    },
    savedGame { // from class: com.corrodinggames.rts.gameFramework.j.ai.3

        @Override // com.corrodinggames.rts.gameFramework.network.GameModeType
        /* JADX INFO: renamed from: a */
        public String getDisplayName() {
            return "Saved Game";
        }
    };

    /* JADX INFO: renamed from: a */
    public abstract String getDisplayName();
}
