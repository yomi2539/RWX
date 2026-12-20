package com.corrodinggames.rts.gameFramework.mission;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/e.class */
public enum TriggerType {
    objective { // from class: com.corrodinggames.rts.gameFramework.n.e.1

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "objective";
        }
    },
    event_move { // from class: com.corrodinggames.rts.gameFramework.n.e.4

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "move";
        }
    },
    event_changeCredits { // from class: com.corrodinggames.rts.gameFramework.n.e.5

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "changeCredits";
        }
    },
    event_teamTags { // from class: com.corrodinggames.rts.gameFramework.n.e.6

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "teamTags";
        }
    },
    event_unitAdd { // from class: com.corrodinggames.rts.gameFramework.n.e.7

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "unitAdd";
        }
    },
    event_unitRemove { // from class: com.corrodinggames.rts.gameFramework.n.e.8

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "unitRemove";
        }
    },
    mapText { // from class: com.corrodinggames.rts.gameFramework.n.e.9

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "mapText";
        }
    },
    moveCamera { // from class: com.corrodinggames.rts.gameFramework.n.e.10

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "moveCamera";
        }
    },
    trigger_unitDetect { // from class: com.corrodinggames.rts.gameFramework.n.e.11

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "unitDetect";
        }
    },
    trigger_teamTagDetect { // from class: com.corrodinggames.rts.gameFramework.n.e.2

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "teamTagDetect";
        }
    },
    trigger_basic { // from class: com.corrodinggames.rts.gameFramework.n.e.3

        @Override // com.corrodinggames.rts.gameFramework.mission.TriggerType
        public String getTypeName() {
            return "basic";
        }
    };

    /* JADX INFO: renamed from: a */
    public abstract String getTypeName();

    /* JADX INFO: renamed from: a */
    public static TriggerType fromTypeName(String str) {
        for (TriggerType triggerType : values()) {
            if (triggerType.getTypeName().equalsIgnoreCase(str)) {
                return triggerType;
            }
        }
        return null;
    }
}
