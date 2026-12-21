package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.gameFramework.utility.FastArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.i */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/i.class */
public class CustomUnitAnimationTags {

    /* JADX INFO: renamed from: a */
    public FastArrayList activeTags = new FastArrayList();

    public CustomUnitAnimationTags() {
    }

    public CustomUnitAnimationTags(AnimationSet animationSet) {
        if (animationSet == null) {
            return;
        }
        for (AnimationTag animationTag : animationSet.tags) {
            this.activeTags.add(animationTag);
        }
    }

    /* JADX INFO: renamed from: a */
    public boolean addTags(AnimationSet animationSet) {
        if (animationSet == null) {
            return false;
        }
        boolean z = false;
        for (AnimationTag animationTag : animationSet.tags) {
            if (addTag(animationTag)) {
                z = true;
            }
        }
        return z;
    }

    /* JADX INFO: renamed from: a */
    public boolean addTag(AnimationTag animationTag) {
        if (!this.activeTags.contains(animationTag)) {
            this.activeTags.add(animationTag);
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: b */
    public boolean removeTags(AnimationSet animationSet) {
        if (animationSet == null) {
            return false;
        }
        boolean z = false;
        for (AnimationTag animationTag : animationSet.tags) {
            if (this.activeTags.remove(animationTag)) {
                z = true;
            }
        }
        return z;
    }

    /* JADX INFO: renamed from: a */
    public AnimationSet getAnimationSet() {
        if (this.activeTags.size() == 0) {
            return AnimationTag.EMPTY_SET;
        }
        return new AnimationSet((AnimationTag[]) this.activeTags.toArray(AnimationTag.EMPTY_TAGS));
    }
}
