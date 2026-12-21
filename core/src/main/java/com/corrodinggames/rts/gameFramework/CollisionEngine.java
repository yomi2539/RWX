package com.corrodinggames.rts.gameFramework;

import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/a.class */
public class CollisionEngine {
    ArrayList<CommandGroup> n = new ArrayList();
    public CommandGroup a = getOrCreateGroup((byte) 1);
    public CommandGroup b = getOrCreateGroup((byte) 2);
    public CommandGroup c = getOrCreateGroup((byte) 3);
    public CommandGroup d = getOrCreateGroup((byte) 4);
    public CommandGroup e = getOrCreateGroup((byte) 10);
    public CommandGroup f = getOrCreateGroup((byte) 11);
    public CommandGroup g = getOrCreateGroup((byte) 13);
    public CommandGroup h = getOrCreateGroup((byte) 21);
    public CommandGroup i = getOrCreateGroup((byte) 35);
    public CommandGroup j = getOrCreateGroup((byte) 40);
    public CommandGroup k = getOrCreateGroup((byte) 45);
    public CommandGroup l = getOrCreateGroup((byte) 52);
    public CommandGroup m = getOrCreateGroup((byte) 60);

    public CollisionEngine() {
        CommandGroup commandGroup = this.a;
        commandGroup.putGroup(commandGroup);
        commandGroup.putGroup(getOrCreateGroup((byte) 3));
        commandGroup.putGroup(getOrCreateGroup((byte) 4));
        commandGroup.putGroup(getOrCreateGroup((byte) 10));
        commandGroup.putGroup(getOrCreateGroup((byte) 11));
        commandGroup.putGroup(getOrCreateGroup((byte) 13));
        commandGroup.putGroup(getOrCreateGroup((byte) 21));
        this.k.putGroup(getOrCreateGroup((byte) 52));
        CommandGroup commandGroup2 = this.m;
        commandGroup2.putGroup(commandGroup2);
        commandGroup2.putGroup(getOrCreateGroup((byte) 3));
        commandGroup2.putGroup(getOrCreateGroup((byte) 4));
        commandGroup2.putGroup(getOrCreateGroup((byte) 10));
        commandGroup2.putGroup(getOrCreateGroup((byte) 11));
        commandGroup2.putGroup(getOrCreateGroup((byte) 13));
        commandGroup2.putGroup(getOrCreateGroup((byte) 21));
        CommandGroup commandGroupA = getOrCreateGroup((byte) 10);
        commandGroupA.putGroup(getOrCreateGroup((byte) 3));
        commandGroupA.putGroup(getOrCreateGroup((byte) 4));
        commandGroupA.putGroup(getOrCreateGroup((byte) 10));
        commandGroupA.putGroup(getOrCreateGroup((byte) 13));
        commandGroupA.putGroup(getOrCreateGroup((byte) 40));
        CommandGroup commandGroupA2 = getOrCreateGroup((byte) 11);
        commandGroupA2.putGroup(getOrCreateGroup((byte) 3));
        commandGroupA2.putGroup(getOrCreateGroup((byte) 10));
        commandGroupA2.putGroup(getOrCreateGroup((byte) 13));
        commandGroupA2.putGroup(getOrCreateGroup((byte) 40));
        CommandGroup commandGroupA3 = getOrCreateGroup((byte) 3);
        commandGroupA3.putGroup(getOrCreateGroup((byte) 3));
        commandGroupA3.putGroup(getOrCreateGroup((byte) 4));
        commandGroupA3.putGroup(getOrCreateGroup((byte) 10));
        commandGroupA3.putGroup(getOrCreateGroup((byte) 13));
        CommandGroup commandGroupA4 = getOrCreateGroup((byte) 4);
        commandGroupA4.putGroup(getOrCreateGroup((byte) 3));
        commandGroupA4.putGroup(getOrCreateGroup((byte) 4));
        commandGroupA4.putGroup(getOrCreateGroup((byte) 10));
        commandGroupA4.putGroup(getOrCreateGroup((byte) 13));
        CommandGroup commandGroupA5 = getOrCreateGroup((byte) 13);
        commandGroupA5.putGroup(getOrCreateGroup((byte) 3));
        commandGroupA5.putGroup(getOrCreateGroup((byte) 4));
        commandGroupA5.putGroup(getOrCreateGroup((byte) 10));
        commandGroupA5.putGroup(getOrCreateGroup((byte) 13));
        CommandGroup commandGroupA6 = getOrCreateGroup((byte) 21);
        commandGroupA6.putGroup(getOrCreateGroup((byte) 3));
        commandGroupA6.putGroup(getOrCreateGroup((byte) 4));
        commandGroupA6.putGroup(getOrCreateGroup((byte) 10));
        commandGroupA6.putGroup(getOrCreateGroup((byte) 13));
        CommandGroup commandGroup3 = this.i;
        commandGroup3.putGroup(getOrCreateGroup((byte) 10));
        commandGroup3.putGroup(getOrCreateGroup((byte) 13));
    }

    /* JADX INFO: renamed from: a */
    public CommandGroup getOrCreateGroup(byte b) {
        for (CommandGroup commandGroup : this.n) {
            if (commandGroup.groupId == b) {
                return commandGroup;
            }
        }
        CommandGroup commandGroup2 = new CommandGroup();
        commandGroup2.groupId = b;
        this.n.add(commandGroup2);
        return commandGroup2;
    }
}
