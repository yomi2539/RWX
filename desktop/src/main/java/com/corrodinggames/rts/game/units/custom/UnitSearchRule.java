package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.TeamRelation;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.bg */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/bg.class */
public final class UnitSearchRule {
    /* JADX INFO: renamed from: a */
    String name;
    /* JADX INFO: renamed from: b */
    AnimationTag groupTag;
    /* JADX INFO: renamed from: c */
    AnimationSet searchTags;
    /* JADX INFO: renamed from: d */
    TeamRelation searchTeam;
    /* JADX INFO: renamed from: e */
    float searchDistance;
    /* JADX INFO: renamed from: f */
    float searchDistanceSq;
    /* JADX INFO: renamed from: g */
    float searchOffsetX;
    /* JADX INFO: renamed from: h */
    float searchOffsetY;
    /* JADX INFO: renamed from: i */
    boolean excludeIncompleteBuildings;
    /* JADX INFO: renamed from: j */
    boolean excludeNonBuildings;
    /* JADX INFO: renamed from: k */
    int minCount;
    /* JADX INFO: renamed from: l */
    int maxCount;
    /* JADX INFO: renamed from: m */
    boolean aiSuggestionOnly;
    /* JADX INFO: renamed from: n */
    boolean blocksPlacement;
    /* JADX INFO: renamed from: o */
    LocaleString cannotPlaceMessage;
    /* JADX INFO: renamed from: p */
    boolean checkEachTile;

    /* JADX INFO: renamed from: a */
    public boolean isEnabled() {
        return this.blocksPlacement || this.aiSuggestionOnly;
    }

    /* JADX INFO: renamed from: a */
    public void parse(CustomUnitConfig customUnitConfig, IniFile iniFile, String str) throws ConfigParseException {
        this.groupTag = iniFile.getAnimationTag(str, "anyRuleInGroup", (AnimationTag) null);
        this.searchTags = iniFile.getAnimationSet(customUnitConfig, str, "searchTags", (AnimationSet) null);
        this.searchTeam = (TeamRelation) iniFile.getEnum(str, "searchTeam", TeamRelation.own, TeamRelation.class);
        this.searchDistance = iniFile.getFloatStrictRaw(str, "searchDistance");
        this.searchDistanceSq = this.searchDistance * this.searchDistance;
        this.searchOffsetX = iniFile.getFloat(str, "searchOffsetX", Float.valueOf(0.0f)).floatValue();
        this.searchOffsetY = iniFile.getFloat(str, "searchOffsetY", Float.valueOf(0.0f)).floatValue();
        this.excludeIncompleteBuildings = iniFile.getBoolean(str, "excludeIncompleteBuildings", (Boolean) false).booleanValue();
        this.excludeNonBuildings = iniFile.getBoolean(str, "excludeNonBuildings", (Boolean) false).booleanValue();
        this.minCount = iniFile.getInt(str, "minCount", (Integer) Integer.MIN_VALUE).intValue();
        this.maxCount = iniFile.getInt(str, "maxCount", (Integer) Integer.MAX_VALUE).intValue();
        this.checkEachTile = iniFile.getBoolean(str, "checkEachTile", (Boolean) true).booleanValue();
        this.aiSuggestionOnly = iniFile.getBoolean(str, "aiSuggestionOnly", (Boolean) false).booleanValue();
        this.blocksPlacement = iniFile.getBoolean(str, "blocksPlacement", Boolean.valueOf(!this.aiSuggestionOnly)).booleanValue();
        if (this.aiSuggestionOnly && this.blocksPlacement) {
            throw new ConfigParseException("[" + str + "]: Cannot use aiSuggestionOnly and blocksPlacement at the same time");
        }
        this.cannotPlaceMessage = CustomUnitConfigParser.getLocaleString(iniFile, str, "cannotPlaceMessage", (String) null);
    }
}
