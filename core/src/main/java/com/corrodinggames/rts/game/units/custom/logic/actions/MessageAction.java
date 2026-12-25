package com.corrodinggames.rts.game.units.custom.logic.actions;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.custom.*;
import com.corrodinggames.rts.game.units.custom.logic.CustomActionDef;
import com.corrodinggames.rts.game.units.custom.logic.LogicAction;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import io.github.rwx.geometry.PointF;

import java.util.regex.Pattern;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.a.a.f */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/a/a/f.class */
public class MessageAction extends LogicAction {

    /* JADX INFO: renamed from: a */
    LocalizedText showMessageToPlayer;

    /* JADX INFO: renamed from: b */
    LocalizedText showMessageToAllPlayers;

    /* JADX INFO: renamed from: c */
    LocalizedText showMessageToAllEnemyPlayers;

    /* JADX INFO: renamed from: d */
    LocalizedText showQuickWarLogToPlayer;

    /* JADX INFO: renamed from: e */
    LocalizedText showQuickWarLogToAllPlayers;

    /* JADX INFO: renamed from: f */
    LocalizedText debugMessage;
    /* JADX INFO: renamed from: g */
    static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("%\\{([^\\]]*?)\\}");

    /* JADX INFO: renamed from: a */
    public static void loadAction(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2, CustomActionDef customActionDef, String str3, boolean z) throws ConfigParseException {
        LocalizedText localizedTextLoadUnitConfigFile = CustomUnitConfigParser.getUnitReference(customUnitConfig, iniFile, str, "showMessageToPlayer", (String) null);
        LocalizedText localizedTextLoadUnitConfigFile2 = CustomUnitConfigParser.getUnitReference(customUnitConfig, iniFile, str, "showMessageToAllPlayers", (String) null);
        LocalizedText localizedTextLoadUnitConfigFile3 = CustomUnitConfigParser.getUnitReference(customUnitConfig, iniFile, str, "showMessageToAllEnemyPlayers", (String) null);
        LocalizedText localizedTextLoadUnitConfigFile4 = CustomUnitConfigParser.getUnitReference(customUnitConfig, iniFile, str, "showQuickWarLogToPlayer", (String) null);
        LocalizedText localizedTextLoadUnitConfigFile5 = CustomUnitConfigParser.getUnitReference(customUnitConfig, iniFile, str, "showQuickWarLogToAllPlayers", (String) null);
        LocalizedText localizedTextLoadUnitConfigFile6 = CustomUnitConfigParser.getUnitReference(customUnitConfig, iniFile, str, "debugMessage", (String) null);
        if (localizedTextLoadUnitConfigFile != null || localizedTextLoadUnitConfigFile2 != null || localizedTextLoadUnitConfigFile3 != null || localizedTextLoadUnitConfigFile4 != null || localizedTextLoadUnitConfigFile5 != null || localizedTextLoadUnitConfigFile6 != null) {
            MessageAction messageAction = new MessageAction();
            messageAction.showMessageToPlayer = localizedTextLoadUnitConfigFile;
            messageAction.showMessageToAllPlayers = localizedTextLoadUnitConfigFile2;
            messageAction.showMessageToAllEnemyPlayers = localizedTextLoadUnitConfigFile3;
            messageAction.showQuickWarLogToPlayer = localizedTextLoadUnitConfigFile4;
            messageAction.showQuickWarLogToAllPlayers = localizedTextLoadUnitConfigFile5;
            messageAction.debugMessage = localizedTextLoadUnitConfigFile6;
            customActionDef.logicActions.add(messageAction);
        }
    }

    /* JADX INFO: renamed from: a */
    public String formatMessageForUnit(CustomUnit customUnit, String str) {
        if (str == null) {
            str = null;
        }
        return str;
    }

    @Override // com.corrodinggames.rts.game.units.custom.logic.LogicAction
    /* JADX INFO: renamed from: a */
    public boolean doAction(CustomUnit customUnit, AbstractUnitAction abstractUnitAction, PointF pointF, BaseUnit baseUnit, int i) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (this.showMessageToPlayer != null && customUnit.team == gameEngine.playerTeam) {
            NetworkEngine.a((String) null, formatMessageForUnit(customUnit, this.showMessageToPlayer.formatForUnit(customUnit)));
        }
        if (this.showMessageToAllPlayers != null) {
            NetworkEngine.a((String) null, formatMessageForUnit(customUnit, this.showMessageToAllPlayers.formatForUnit(customUnit)));
        }
        if (this.showMessageToAllEnemyPlayers != null && gameEngine.playerTeam != null && customUnit.team.isEnemyTeam(gameEngine.playerTeam)) {
            NetworkEngine.a((String) null, formatMessageForUnit(customUnit, this.showMessageToAllEnemyPlayers.formatForUnit(customUnit)));
        }
        if (this.showQuickWarLogToPlayer != null && customUnit.team == gameEngine.playerTeam) {
            gameEngine.gameUI.warLogDisplay.logMessage(formatMessageForUnit(customUnit, this.showQuickWarLogToPlayer.formatForUnit(customUnit)));
        }
        if (this.showQuickWarLogToAllPlayers != null) {
            gameEngine.gameUI.warLogDisplay.logMessage(formatMessageForUnit(customUnit, this.showQuickWarLogToAllPlayers.formatForUnit(customUnit)));
        }
        if (this.debugMessage != null && gameEngine.isGameStarted && gameEngine.isDebugTempMode) {
            NetworkEngine.a((String) null, customUnit.getUnitType().getUnitTypeDescriptionShort() + "(" + customUnit.objectId + ") Debug: " + formatMessageForUnit(customUnit, this.debugMessage.formatForUnit(customUnit)));
            return true;
        }
        return true;
    }
}
