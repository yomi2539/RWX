package com.corrodinggames.rts.game.units.actions;

import com.corrodinggames.rts.gameFramework.local.Locale;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.a.k */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/a/k.class */
public enum PingType {
    normal,
    attack,
    defend,
    nuke,
    build,
    upgrade,
    ok,
    no,
    happy,
    sad,
    retreat;

    /* JADX INFO: renamed from: a */
    public String getDescriptionSuffix() {
        return " - " + getDisplayName();
    }

    /* JADX INFO: renamed from: b */
    public String getDisplayName() {
        return Locale.get(getLocaleKey(), new Object[0]);
    }

    /* JADX INFO: renamed from: c */
    public String getLocaleKey() {
        return "menus.ingame.ping.type." + name();
    }
}
