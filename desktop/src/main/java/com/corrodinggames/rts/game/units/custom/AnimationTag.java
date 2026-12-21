package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.g */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/g.class */
public final class AnimationTag {

    /* JADX INFO: renamed from: a */
    final String tagName;
    /* JADX INFO: renamed from: b */
    public static ArrayList<AnimationTag> allTags = new ArrayList();
    /* JADX INFO: renamed from: c */
    public static final AnimationTag[] EMPTY_TAGS = new AnimationTag[0];
    /* JADX INFO: renamed from: d */
    public static final AnimationSet EMPTY_SET = new AnimationSet(EMPTY_TAGS);

    private AnimationTag(String str) {
        this.tagName = str;
    }

    public String toString() {
        return this.tagName;
    }

    /* JADX INFO: renamed from: a */
    public static AnimationSet parse(String str) {
        return parse(str, (AnimationSet) null);
    }

    /* JADX INFO: renamed from: a */
    public static AnimationSet parse(String str, AnimationSet animationSet) {
        if (str == null) {
            return animationSet;
        }
        if (str.trim().equals(VariableScope.nullOrMissingString)) {
            return animationSet;
        }
        ArrayList arrayList = new ArrayList();
        for (String str2 : str.split(",")) {
            String strTrim = str2.trim();
            if (!strTrim.equals(VariableScope.nullOrMissingString)) {
                AnimationTag animationTagC = getOrCreate(strTrim);
                if (!arrayList.contains(animationTagC)) {
                    arrayList.add(animationTagC);
                }
            }
        }
        if (arrayList.size() == 0) {
            return animationSet;
        }
        return new AnimationSet((AnimationTag[]) arrayList.toArray(new AnimationTag[0]));
    }

    /* JADX INFO: renamed from: b */
    public static AnimationTag parseSingle(String str) throws ConfigParseException {
        String strTrim = str.trim();
        if (strTrim.contains(",")) {
            throw new ConfigParseException("Expected single tag, got:" + strTrim);
        }
        return getOrCreate(strTrim);
    }

    /* JADX INFO: renamed from: c */
    public static AnimationTag getOrCreate(String str) {
        String lowerCase = str.trim().toLowerCase(Locale.ROOT);
        for (AnimationTag animationTag : allTags) {
            if (animationTag.tagName.equals(lowerCase)) {
                return animationTag;
            }
        }
        AnimationTag animationTag2 = new AnimationTag(lowerCase);
        allTags.add(animationTag2);
        return animationTag2;
    }

    /* JADX INFO: renamed from: a */
    public static void write(AnimationSet animationSet, GameOutputStream gameOutputStream) throws IOException {
        if (animationSet == null) {
            gameOutputStream.writeStringNullable((String) null);
            return;
        }
        if (animationSet.tags.length == 0) {
            gameOutputStream.writeStringNullable(VariableScope.nullOrMissingString);
            return;
        }
        StringBuilder sb = new StringBuilder();
        boolean z = true;
        for (AnimationTag animationTag : animationSet.tags) {
            if (!z) {
                sb.append(",");
            }
            z = false;
            sb.append(animationTag.tagName);
        }
        gameOutputStream.writeStringNullable(sb.toString());
    }

    /* JADX INFO: renamed from: a */
    public static AnimationSet read(GameInputStream gameInputStream) throws IOException {
        String nullableString = gameInputStream.readNullableString();
        if (nullableString == null) {
            return null;
        }
        return parse(nullableString, EMPTY_SET);
    }

    /* JADX INFO: renamed from: a */
    public static boolean intersects(AnimationSet animationSet, AnimationSet animationSet2) {
        if (animationSet2 == null) {
            return false;
        }
        AnimationTag[] animationTagArr = animationSet.tags;
        AnimationTag[] animationTagArr2 = animationSet2.tags;
        for (AnimationTag animationTag : animationTagArr) {
            for (AnimationTag animationTag2 : animationTagArr2) {
                if (animationTag == animationTag2) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public static boolean containsTag(AnimationTag animationTag, AnimationSet animationSet) {
        if (animationSet == null) {
            return false;
        }
        for (AnimationTag animationTag2 : animationSet.tags) {
            if (animationTag2 == animationTag) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: b */
    public static boolean isSubsetOf(AnimationSet animationSet, AnimationSet animationSet2) {
        if (animationSet2 == null) {
            if (animationSet == null || animationSet.size() == 0) {
                return true;
            }
            return false;
        }
        AnimationTag[] animationTagArr = animationSet.tags;
        AnimationTag[] animationTagArr2 = animationSet2.tags;
        int length = animationTagArr2.length;
        for (AnimationTag animationTag : animationTagArr) {
            boolean z = false;
            int i = 0;
            while (true) {
                if (i >= length) {
                    break;
                }
                if (animationTag != animationTagArr2[i]) {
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
}
