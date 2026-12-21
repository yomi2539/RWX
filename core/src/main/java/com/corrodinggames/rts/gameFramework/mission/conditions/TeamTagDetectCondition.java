package com.corrodinggames.rts.gameFramework.mission.conditions;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.map.MapLoadException;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.mission.MapTrigger;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.n.a.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/n/a/b.class */
public class TeamTagDetectCondition extends TriggerCondition {

    /* JADX INFO: renamed from: a */
    PlayerTeam team;

    /* JADX INFO: renamed from: b */
    AnimationTag teamTag;

    /* JADX INFO: renamed from: d */
    public static TeamTagDetectCondition create(MapTrigger mapTrigger) throws MapLoadException {
        TeamTagDetectCondition teamTagDetectCondition = new TeamTagDetectCondition();
        teamTagDetectCondition.team = mapTrigger.getTeam();
        if (teamTagDetectCondition.team == null) {
            throw new MapLoadException("teamTagDetect requires a team set");
        }
        String strB = mapTrigger.getDescription("teamTag");
        if (strB != null && !strB.equals(VariableScope.nullOrMissingString)) {
            try {
                teamTagDetectCondition.teamTag = AnimationTag.parseSingle(strB);
                return teamTagDetectCondition;
            } catch (ConfigParseException e) {
                throw new MapLoadException(e.getMessage());
            }
        }
        throw new MapLoadException("teamTagDetect requires a teamTag set");
    }

    @Override // com.corrodinggames.rts.gameFramework.mission.conditions.TriggerCondition
    /* JADX INFO: renamed from: b */
    public boolean isMet(MapTrigger mapTrigger) {
        if (AnimationTag.containsTag(this.teamTag, this.team.getTeamAnimationSet())) {
            return true;
        }
        return false;
    }
}
