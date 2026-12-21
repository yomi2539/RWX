package com.corrodinggames.rts.game.units;

import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.SelectUnitTypeAction;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.PlacementRules;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.gameFramework.graphics.Texture;

import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.as */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/as.class */
public interface UnitType {
    boolean isAvailableInDemo();

    /* JADX INFO: renamed from: w */
    boolean isLocked();

    /* JADX INFO: renamed from: a */
    BaseUnit createUnitInstance();

    /* JADX INFO: renamed from: d */
    SelectUnitTypeAction getSelectUnitTypeAction();

    /* JADX INFO: renamed from: c */
    int getPriceCredits();

    /* JADX INFO: renamed from: b */
    int getPriceCreditsForLevel(int i);

    /* JADX INFO: renamed from: u */
    UnitPrice getPrice();

    /* JADX INFO: renamed from: d */
    UnitPrice getPriceForLevel(int i);

    /* JADX INFO: renamed from: B */
    UnitPrice getStreamingCost();

    /* JADX INFO: renamed from: z */
    Texture getBuildIconTexture();

    /* JADX INFO: renamed from: y */
    boolean hasCreditResourceCost();

    /* JADX INFO: renamed from: D */
    float getBuildSpeed();

    /* JADX INFO: renamed from: g */
    int getTechLevel();

    boolean isBuildingUnit();

    /* JADX INFO: renamed from: l */
    boolean canMove();

    /* JADX INFO: renamed from: k */
    boolean isIgnoredInUnitCount();

    /* JADX INFO: renamed from: m */
    boolean canUnitAttack();

    /* JADX INFO: renamed from: n */
    boolean isHarvester();

    /* JADX INFO: renamed from: o */
    UnitMovementType getMovementType();

    /* JADX INFO: renamed from: p */
    boolean placeOnlyOnResourcePool();

    /* JADX INFO: renamed from: q */
    PlacementRules getPlacementRules();

    /* JADX INFO: renamed from: e */
    String getUnitName();

    /* JADX INFO: renamed from: f */
    String getUnitDescription();

    /* JADX INFO: renamed from: i */
    String getUnitTypeDescriptionShort();

    /* JADX INFO: renamed from: h */
    void rebuildActionLists();

    /* JADX INFO: renamed from: a */
    ArrayList<AbstractUnitAction> getActionsForLevel(int i);

    /* JADX INFO: renamed from: v */
    String getUnitTypeId();

    /* JADX INFO: renamed from: x */
    AnimationSet getAnimationSet();

    /* JADX INFO: renamed from: a */
    int getExtraBuildRange(BaseUnit baseUnit);
}
