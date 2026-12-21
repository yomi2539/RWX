package com.corrodinggames.rts.game.units.custom.variables;

import java.util.HashMap;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.f.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/f/d.class */
public class VariableMap {
    /* JADX INFO: renamed from: a */
    HashMap values = new HashMap();

    /* JADX INFO: renamed from: a */
    public void put(String str, String str2) {
        this.values.put(str, str2);
    }

    /* JADX INFO: renamed from: a */
    public String get(String str) {
        return (String) this.values.get(str);
    }

    /* JADX INFO: renamed from: a */
    public void clear() {
        this.values.clear();
    }
}
