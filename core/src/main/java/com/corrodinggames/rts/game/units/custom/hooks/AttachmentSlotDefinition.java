package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.units.custom.UnitSpawner;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.n */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/n.class */
public class AttachmentSlotDefinition {
    /* JADX INFO: renamed from: a */
    short slotIndex;
    /* JADX INFO: renamed from: b */
    String slotName;
    /* JADX INFO: renamed from: c */
    float offsetX;
    /* JADX INFO: renamed from: d */
    float offsetY;
    /* JADX INFO: renamed from: e */
    float height;
    /* JADX INFO: renamed from: f */
    public float idleDir;
    /* JADX INFO: renamed from: h */
    public boolean resetRotationWhenNotAttacking;
    /* JADX INFO: renamed from: i */
    boolean lockDir;
    /* JADX INFO: renamed from: j */
    public boolean redirectDamageToParent;
    /* JADX INFO: renamed from: k */
    public boolean redirectDamageToParentShieldOnly;
    /* JADX INFO: renamed from: u */
    public boolean lockRotation;
    /* JADX INFO: renamed from: w */
    UnitSpawner spawnUnit;
    /* JADX INFO: renamed from: y */
    boolean onConvertKeepExistingUnitInSameSlot;
    /* JADX INFO: renamed from: z */
    public boolean onParentTeamChangeKeepCurrentTeam;
    /* JADX INFO: renamed from: E */
    public boolean unloadInCurrentPosition;
    /* JADX INFO: renamed from: G */
    public float smoothBlendPositionTimeMillis;
    /* JADX INFO: renamed from: H */
    public boolean detachIfWantingToMove;
    /* JADX INFO: renamed from: K */
    public boolean onlyAttackParentsMainTarget;
    /* JADX INFO: renamed from: L */
    public boolean alwaysAllowedToAttackParentsMainTarget;
    /* JADX INFO: renamed from: N */
    public LogicBoolean showAllActionsFrom;
    /* JADX INFO: renamed from: O */
    public boolean keepWaypointsNeedingMovement;
    /* JADX INFO: renamed from: g */
    public float idleDirReversing = 0.0f;
    /* JADX INFO: renamed from: l */
    public boolean canBeAttackedAndDamaged = false;
    /* JADX INFO: renamed from: m */
    public boolean isUnselectable = true;
    /* JADX INFO: renamed from: n */
    public boolean isUnselectableAsTarget = true;
    /* JADX INFO: renamed from: o */
    public boolean isVisible = true;
    /* JADX INFO: renamed from: p */
    public boolean showMiniHp = true;
    /* JADX INFO: renamed from: q */
    public boolean hideHp = false;
    /* JADX INFO: renamed from: r */
    boolean rotateWithParent = true;
    /* JADX INFO: renamed from: s */
    boolean lockLegMovement = true;
    /* JADX INFO: renamed from: t */
    boolean freezeLegMovement = false;
    /* JADX INFO: renamed from: v */
    boolean keepAliveWhenParentDies = false;
    /* JADX INFO: renamed from: x */
    boolean createIncompleteIfParentIs = true;
    /* JADX INFO: renamed from: A */
    boolean setDrawLayerOnTop = true;
    /* JADX INFO: renamed from: B */
    boolean setDrawLayerOnBottom = false;
    public boolean C = false;
    /* JADX INFO: renamed from: D */
    public boolean addTransportedUnits = false;
    /* JADX INFO: renamed from: F */
    public boolean smoothlyBlendPositionWhenExistingUnitAdded = true;
    /* JADX INFO: renamed from: I */
    public boolean hidden = false;
    /* JADX INFO: renamed from: J */
    public boolean prioritizeParentsMainTarget = true;
    /* JADX INFO: renamed from: M */
    public boolean canAttack = true;

    /* JADX INFO: renamed from: a */
    public short getSlotIndex() {
        return this.slotIndex;
    }

    /* JADX INFO: renamed from: b */
    public String getSlotName() {
        return this.slotName;
    }
}
