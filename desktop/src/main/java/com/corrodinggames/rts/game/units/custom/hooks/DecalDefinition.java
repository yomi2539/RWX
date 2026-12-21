package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.TeamRelation;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.Texture;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/d.class */
public class DecalDefinition implements Comparable<DecalDefinition> {
    /* JADX INFO: renamed from: a */
    String name;
    /* JADX INFO: renamed from: c */
    boolean onlyWhenSelectedByOwnPlayer;
    /* JADX INFO: renamed from: d */
    boolean onlyWhenSelectedByEnemyPlayer;
    /* JADX INFO: renamed from: e */
    boolean onlyWhenSelectedByAllyNotOwnPlayer;
    /* JADX INFO: renamed from: f */
    boolean onlyWhenSelectedByAnyPlayer;
    /* JADX INFO: renamed from: g */
    boolean includeParentsSelection;
    /* JADX INFO: renamed from: i */
    boolean onlyPlayersWithUnitControl;
    /* JADX INFO: renamed from: j */
    public float onlyWithZoomLevelOrMore;
    /* JADX INFO: renamed from: k */
    public boolean onlyWhileActive;
    /* JADX INFO: renamed from: l */
    public boolean onlyWhileAlive;
    /* JADX INFO: renamed from: m */
    public boolean onlyInPreview;
    /* JADX INFO: renamed from: n */
    public boolean onlyOnNonPreview;
    /* JADX INFO: renamed from: q */
    public boolean dynamicScale;
    /* JADX INFO: renamed from: r */
    public LogicBoolean imageScaleLogic;
    /* JADX INFO: renamed from: s */
    public LogicBoolean imageScaleXLogic;
    /* JADX INFO: renamed from: t */
    public LogicBoolean imageScaleYLogic;
    /* JADX INFO: renamed from: u */
    public boolean hasImage;
    /* JADX INFO: renamed from: v */
    public DecalImageSlice image;
    /* JADX INFO: renamed from: w */
    public DecalImageSlice[] imageStack;
    /* JADX INFO: renamed from: x */
    public float stackHeightOffset;
    /* JADX INFO: renamed from: y */
    public int stackFrameOffset;
    /* JADX INFO: renamed from: z */
    public boolean stackDrawInReverseOrder;
    /* JADX INFO: renamed from: A */
    LogicBoolean stackIndexStart;
    /* JADX INFO: renamed from: B */
    LogicBoolean stackIndexCount;
    /* JADX INFO: renamed from: C */
    public Texture shadowImage;
    /* JADX INFO: renamed from: D */
    public float shadowOffsetX;
    /* JADX INFO: renamed from: E */
    public float shadowOffsetY;
    /* JADX INFO: renamed from: F */
    public LogicBoolean isVisible;
    /* JADX INFO: renamed from: G */
    public DecalLayer layer;
    /* JADX INFO: renamed from: H */
    public float order;
    /* JADX INFO: renamed from: I */
    public boolean hasFrameConfig;
    /* JADX INFO: renamed from: M */
    public boolean frameVerticalOrdering;
    /* JADX INFO: renamed from: N */
    public LogicBoolean frameLogic;
    /* JADX INFO: renamed from: O */
    public int addBodyFrameMultipliedBy;
    /* JADX INFO: renamed from: P */
    public int color;
    /* JADX INFO: renamed from: Q */
    public float lineWidth;
    /* JADX INFO: renamed from: R */
    public float xOffsetRelative;
    /* JADX INFO: renamed from: S */
    public float yOffsetRelative;
    /* JADX INFO: renamed from: T */
    public float xOffsetAbsolute;
    /* JADX INFO: renamed from: U */
    public float yOffsetAbsolute;
    /* JADX INFO: renamed from: V */
    public float heightOffset;
    /* JADX INFO: renamed from: W */
    public LogicBoolean xOffsetAbsoluteLogic;
    /* JADX INFO: renamed from: X */
    public LogicBoolean yOffsetAbsoluteLogic;
    /* JADX INFO: renamed from: Y */
    public boolean alwaysStartDirAtZero;
    /* JADX INFO: renamed from: Z */
    public boolean alwaysStartHeightAtZero;
    /* JADX INFO: renamed from: aa */
    public float dirOffset;
    /* JADX INFO: renamed from: ab */
    public float pivotOffset;
    /* JADX INFO: renamed from: ac */
    public LogicBoolean basePosition;
    /* JADX INFO: renamed from: ad */
    public LogicBoolean drawLineTo;
    /* JADX INFO: renamed from: af */
    public boolean basePositionFromLegMiddle;
    /* JADX INFO: renamed from: ah */
    public GamePaint paint;
    /* JADX INFO: renamed from: ai */
    public LogicBoolean alpha;
    /* JADX INFO: renamed from: b */
    boolean onlyWhenSelected = false;
    /* JADX INFO: renamed from: h */
    TeamRelation onlyTeam = TeamRelation.any;
    /* JADX INFO: renamed from: o */
    public int onlyOnBodyFrameOf = -1;
    /* JADX INFO: renamed from: p */
    public float imageScale = 1.0f;
    /* JADX INFO: renamed from: J */
    public int totalFrames = -1;
    /* JADX INFO: renamed from: K */
    public int frameWidth = -1;
    /* JADX INFO: renamed from: L */
    public int frameHeight = -1;
    /* JADX INFO: renamed from: ae */
    public int basePositionFromLegIndex = -1;
    /* JADX INFO: renamed from: ag */
    public int basePositionFromTurretIndex = -1;

    @Override // java.lang.Comparable
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compareTo(DecalDefinition decalDefinition) {
        if (decalDefinition == null) {
            return 0;
        }
        float f = this.order - decalDefinition.order;
        if (f < 0.0f) {
            return -1;
        }
        return f > 0.0f ? 1 : 0;
    }
}
