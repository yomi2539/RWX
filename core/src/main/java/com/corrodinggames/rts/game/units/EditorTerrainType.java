package com.corrodinggames.rts.game.units;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.r */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/r.class */
public enum EditorTerrainType {
    grass { // from class: com.corrodinggames.rts.game.units.r.1

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        /* JADX INFO: renamed from: b */
        public String getTerrainTileset() {
            return "terrain/Long Grass.tsx";
        }

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        /* JADX INFO: renamed from: a */
        public String getRidgeTileset() {
            return null;
        }
    },
    sea { // from class: com.corrodinggames.rts.game.units.r.2

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        /* JADX INFO: renamed from: b */
        public String getTerrainTileset() {
            return "terrain/Water.tsx";
        }

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        /* JADX INFO: renamed from: a */
        public String getRidgeTileset() {
            return null;
        }
    },
    sand { // from class: com.corrodinggames.rts.game.units.r.3

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        /* JADX INFO: renamed from: b */
        public String getTerrainTileset() {
            return "terrain/Sand.tsx";
        }

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        /* JADX INFO: renamed from: a */
        public String getRidgeTileset() {
            return "ridges/Sand Nothing - Flat.tsx";
        }
    },
    dust { // from class: com.corrodinggames.rts.game.units.r.4

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        /* JADX INFO: renamed from: b */
        public String getTerrainTileset() {
            return "terrain/Dust.tsx";
        }

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        /* JADX INFO: renamed from: a */
        public String getRidgeTileset() {
            return "ridges/Nothing Dust - Flat.tsx";
        }
    };

    /* JADX INFO: renamed from: a */
    public abstract String getRidgeTileset();

    /* JADX INFO: renamed from: b */
    public abstract String getTerrainTileset();
}
