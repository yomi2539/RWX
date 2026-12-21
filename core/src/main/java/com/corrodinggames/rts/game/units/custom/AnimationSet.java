package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.h */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/h.class */
public final class AnimationSet {
    /* JADX INFO: renamed from: a */
    public final AnimationTag[] tags;

    public AnimationSet(AnimationTag[] animationTagArr) {
        this.tags = animationTagArr;
    }

    /* JADX INFO: renamed from: a */
    public boolean isEmpty() {
        return this.tags.length == 0;
    }

    /* JADX INFO: renamed from: a */
    public boolean sameTags(AnimationSet animationSet) {
        if (animationSet == null) {
            if (isEmpty()) {
                return true;
            }
            return false;
        }
        if (this.tags.length != animationSet.tags.length) {
            return false;
        }
        for (AnimationTag animationTag : this.tags) {
            boolean z = false;
            AnimationTag[] animationTagArr = animationSet.tags;
            int length = animationTagArr.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    break;
                }
                if (animationTag != animationTagArr[i]) {
                    i++;
                } else {
                    z = true;
                    break;
                }
            }
            if (!z) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: renamed from: b */
    public int size() {
        return this.tags.length;
    }

    public String toString() {
        String str = VariableScope.nullOrMissingString;
        boolean z = true;
        for (AnimationTag animationTag : this.tags) {
            if (!z) {
                str = str + ", ";
            }
            z = false;
            str = str + animationTag.tagName;
        }
        return "{" + str + "}";
    }
}
