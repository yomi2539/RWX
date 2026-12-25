package com.corrodinggames.rts.game.units.actions;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.ui.TextRenderQueue;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.Paint;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.a.h */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/a/h.class */
public class FilteredUnitAction extends AbstractUnitAction {
    /* JADX INFO: renamed from: a */
    AbstractUnitAction wrappedAction;
    /* JADX INFO: renamed from: b */
    ActionFilter actionFilter;
    /* JADX INFO: renamed from: c */
    boolean useWrappedChecks;
    /* JADX INFO: renamed from: d */
    public int cachedSelectionCounter;
    /* JADX INFO: renamed from: e */
    public boolean cachedIsAvailable;
    /* JADX INFO: renamed from: f */
    public final int modHighlightColor;

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: m_ */
    public float getSortOrder() {
        return this.wrappedAction.getSortOrder();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction, java.lang.Comparable
    /* JADX INFO: renamed from: a */
    public int compareTo(AbstractUnitAction abstractUnitAction) {
        return this.wrappedAction.compareTo(abstractUnitAction);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: b */
    public String getDisplayName() {
        return this.wrappedAction.getDisplayName();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: d */
    public String getDisplayName(BaseUnit baseUnit) {
        return this.wrappedAction.getDisplayName(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: a */
    public String getDescription() {
        return this.wrappedAction.getDescription();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: e */
    public String getDescriptionForUnit(BaseUnit baseUnit) {
        return this.wrappedAction.getDescriptionForUnit(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: c */
    public int getCostAmount() {
        return 0;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: b */
    public int getActiveCount(BaseUnit baseUnit, boolean z) {
        return this.wrappedAction.getActiveCount(baseUnit, z);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: n_ */
    public boolean isQueuable() {
        return this.wrappedAction.isQueuable();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: a */
    public boolean canAfford(BaseUnit baseUnit, boolean z) {
        if (this.useWrappedChecks) {
            return this.wrappedAction.canAfford(baseUnit, z);
        }
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: t */
    public int getQueueSize() {
        return this.wrappedAction.getQueueSize();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: f */
    public void onConfirmed(BaseUnit baseUnit) {
        this.wrappedAction.onConfirmed(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    public boolean equals(Object obj) {
        if (obj instanceof FilteredUnitAction) {
            return this.wrappedAction.equals(((FilteredUnitAction) obj).wrappedAction);
        }
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: g */
    public boolean isNotAvailable(BaseUnit baseUnit) {
        return this.wrappedAction.isNotAvailable(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: b */
    public boolean isEnabled(BaseUnit baseUnit) {
        if (!this.actionFilter.isAvailable(this, baseUnit)) {
            return false;
        }
        return this.wrappedAction.isEnabled(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: u */
    public boolean isGuiBlinking() {
        return this.wrappedAction.isGuiBlinking();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: h */
    public boolean alwaysShowsTooltip() {
        return this.wrappedAction.alwaysShowsTooltip();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: i */
    public UnitType getUnitType() {
        return this.wrappedAction.getUnitType();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: g */
    public boolean isHighPriority() {
        return this.wrappedAction.isHighPriority();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    public ActionType getActionType() {
        return this.wrappedAction.getActionType();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: f */
    public ActionDisplayType getActionDisplayType() {
        return this.wrappedAction.getActionDisplayType();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: d */
    public String getSelectionDisplayText() {
        return this.wrappedAction.getSelectionDisplayText();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: h_ */
    public boolean shouldShowDisplayText() {
        return this.wrappedAction.shouldShowDisplayText();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: a */
    public void renderDisplayText(BaseUnit baseUnit, TextRenderQueue textRenderQueue, Paint paint, Paint paint2) {
        this.wrappedAction.renderDisplayText(baseUnit, textRenderQueue, paint, paint2);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: a */
    public void onPurchase(BaseUnit baseUnit, TextRenderQueue textRenderQueue) {
        this.wrappedAction.onPurchase(baseUnit, textRenderQueue);
        UnitType unitType = this.wrappedAction.getUnitType();
        if (unitType != null && (unitType instanceof CustomUnitConfig)) {
            CustomUnitConfig customUnitConfig = (CustomUnitConfig) unitType;
            if (customUnitConfig.modInfo != null) {
                textRenderQueue.addColoredTextWithHighlightPaint("\n(mod: " + Utility.truncateToLength(customUnitConfig.modInfo.getDisplayTitle(), 30) + ")", this.modHighlightColor, true);
            }
        }
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: j */
    public Texture getIconTexture() {
        return this.wrappedAction.getIconTexture();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: h */
    public Texture getExtraIconTexture(BaseUnit baseUnit) {
        return this.wrappedAction.getExtraIconTexture(baseUnit);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: v */
    public Rect getIconRect() {
        return this.wrappedAction.getIconRect();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: i */
    public BaseUnit getUnitShownInUI(BaseUnit baseUnit) {
        return this.wrappedAction.getUnitShownInUI(baseUnit);
    }

    public int hashCode() {
        return this.wrappedAction.hashCode();
    }

    public String toString() {
        return this.wrappedAction.toString();
    }

    public FilteredUnitAction(AbstractUnitAction abstractUnitAction, ActionFilter actionFilter) {
        this(abstractUnitAction, actionFilter, false);
    }

    public FilteredUnitAction(AbstractUnitAction abstractUnitAction, ActionFilter actionFilter, boolean z) {
        super(abstractUnitAction.getActionId());
        this.actionFilter = ActionFilter.emptyActionFilter;
        this.cachedSelectionCounter = 0;
        this.modHighlightColor = ArgbColor.a(255, 50, 50, 50);
        this.wrappedAction = abstractUnitAction;
        this.actionFilter = actionFilter;
        setActionId(this.wrappedAction.getActionId());
        this.sortOrder = this.wrappedAction.sortOrder;
        this.useWrappedChecks = z;
    }

    /* JADX INFO: renamed from: q_ */
    public AbstractUnitAction getWrappedAction() {
        return this.wrappedAction;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: x */
    public boolean isRightClickAction() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: s */
    public boolean isWaitingForTarget() {
        if (!this.actionFilter.isAvailable(this, null)) {
            return false;
        }
        if (this.useWrappedChecks) {
            return this.wrappedAction.isWaitingForTarget();
        }
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: y */
    public UnitType getAttachedUnitType() {
        return this.wrappedAction.getAttachedUnitType();
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: c */
    public boolean onClicked(BaseUnit baseUnit, boolean z) {
        return this.wrappedAction.onClicked(baseUnit, z);
    }

    @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
    /* JADX INFO: renamed from: a */
    public boolean isTargetingGround(BaseUnit baseUnit) {
        return this.wrappedAction.isTargetingGround(baseUnit);
    }
}
