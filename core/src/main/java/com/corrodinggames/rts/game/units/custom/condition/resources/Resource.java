package com.corrodinggames.rts.game.units.custom.condition.resources;

import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.LocaleString;
import com.corrodinggames.rts.game.units.custom.condition.DigitGroupingStyle;
import com.corrodinggames.rts.game.units.custom.condition.ResourceDefinition;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.Texture;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/a.class */
public class Resource {
    /* JADX INFO: renamed from: a */
    public boolean active;
    /* JADX INFO: renamed from: b */
    public String name;
    /* JADX INFO: renamed from: c */
    protected LocaleString displayName;
    /* JADX INFO: renamed from: d */
    protected LocaleString displayNameShort;
    /* JADX INFO: renamed from: e */
    protected boolean displayNameHideWhenIconShownInHUD;
    /* JADX INFO: renamed from: f */
    protected boolean displayNameHideWhenIconShownInText;
    /* JADX INFO: renamed from: g */
    protected LocaleString displayTextPrefix;
    /* JADX INFO: renamed from: h */
    protected LocaleString displayTextPostfix;
    /* JADX INFO: renamed from: i */
    public Resource appendResource;
    /* JADX INFO: renamed from: j */
    public boolean appendResourceWhenZero;
    /* JADX INFO: renamed from: k */
    public boolean displayTextAppendResourceWithGap;
    /* JADX INFO: renamed from: m */
    public Integer displayColor;
    /* JADX INFO: renamed from: n */
    public boolean displayColorUseInText;
    /* JADX INFO: renamed from: o */
    public boolean displayRoundedDown;
    /* JADX INFO: renamed from: p */
    public boolean displayWhenZero;
    /* JADX INFO: renamed from: r */
    boolean hidden;
    /* JADX INFO: renamed from: s */
    float valueInStats;
    /* JADX INFO: renamed from: t */
    public boolean global;
    /* JADX INFO: renamed from: u */
    public boolean builtIn;
    /* JADX INFO: renamed from: v */
    public Resource equivalentGlobalResource;
    /* JADX INFO: renamed from: w */
    public boolean stackHorizontal;
    /* JADX INFO: renamed from: x */
    public float displayPos;
    /* JADX INFO: renamed from: y */
    public Texture iconImage;
    /* JADX INFO: renamed from: z */
    public boolean iconImageUseInText;
    /* JADX INFO: renamed from: A */
    static ArrayList<Resource> ALL_RESOURCES = new ArrayList();
    /* JADX INFO: renamed from: B */
    static ArrayList ACTIVE_RESOURCES = new ArrayList();
    /* JADX INFO: renamed from: C */
    public static ArrayList<Resource> LOOKUP_RESOURCES = new ArrayList();
    /* JADX INFO: renamed from: D */
    public static final Resource CREDITS = registerBuiltIn(new CreditsResource());
    /* JADX INFO: renamed from: E */
    public static final Resource ENERGY = registerBuiltIn(new EnergyResource());
    /* JADX INFO: renamed from: F */
    public static final Resource AMMO = registerBuiltIn(new AmmoResource());
    /* JADX INFO: renamed from: H */
    public static final Resource SHIELD = registerBuiltIn(new ShieldResource());
    /* JADX INFO: renamed from: G */
    public static final Resource HP = registerBuiltIn(new HpResource());
    /* JADX INFO: renamed from: l */
    public boolean displayInHud = true;
    /* JADX INFO: renamed from: q */
    public DigitGroupingStyle displayDigitGrouping = DigitGroupingStyle.none;

    /* JADX INFO: renamed from: a */
    public boolean isHidden() {
        return this.hidden;
    }

    /* JADX INFO: renamed from: b */
    public float getValueInStats() {
        return this.valueInStats;
    }

    /* JADX INFO: renamed from: c */
    public boolean isBuiltIn() {
        return this.builtIn;
    }

    /* JADX INFO: renamed from: d */
    public boolean isGlobal() {
        return this.global;
    }

    /* JADX INFO: renamed from: e */
    public static void refresh() {
        Iterator it = ALL_RESOURCES.iterator();
        while (it.hasNext()) {
            ((Resource) it.next()).updateDefinition();
        }
        ArrayList arrayList = new ArrayList();
        for (Resource resource : ALL_RESOURCES) {
            if (resource.active) {
                arrayList.add(resource);
            }
        }
        ACTIVE_RESOURCES = arrayList;
    }

    /* JADX INFO: renamed from: f */
    public static ArrayList<Resource> getActiveResources() {
        return ACTIVE_RESOURCES;
    }

    /* JADX INFO: renamed from: g */
    public void updateDefinition() {
        if (this.builtIn) {
            this.active = true;
            return;
        }
        ResourceDefinition resourceDefinition = null;
        Iterator it = CustomUnitConfig.activeConfigs.iterator();
        while (it.hasNext()) {
            ResourceDefinition resourceDefinitionA = ((CustomUnitConfig) it.next()).findResourceDefinition(this);
            if (resourceDefinitionA != null && (resourceDefinition == null || resourceDefinition.priority < resourceDefinitionA.priority)) {
                resourceDefinition = resourceDefinitionA;
            }
        }
        this.active = resourceDefinition != null;
        if (resourceDefinition != null) {
            this.displayName = resourceDefinition.displayName;
            this.displayNameShort = resourceDefinition.displayNameShort;
            this.displayNameHideWhenIconShownInHUD = resourceDefinition.displayNameHideWhenIconShownInHUD;
            this.displayNameHideWhenIconShownInText = resourceDefinition.displayNameHideWhenIconShownInText;
            this.displayColor = resourceDefinition.displayColor;
            this.displayColorUseInText = resourceDefinition.displayColorUseInText;
            this.displayRoundedDown = resourceDefinition.displayRoundedDown;
            this.displayWhenZero = resourceDefinition.displayWhenZero;
            this.displayDigitGrouping = resourceDefinition.displayDigitGrouping;
            this.displayTextPrefix = resourceDefinition.displayTextPrefix;
            this.displayTextPostfix = resourceDefinition.displayTextPostfix;
            this.appendResource = resourceDefinition.appendResource;
            this.appendResourceWhenZero = resourceDefinition.appendResourceWhenZero;
            this.displayInHud = resourceDefinition.displayInHud;
            this.displayTextAppendResourceWithGap = resourceDefinition.displayTextAppendResourceWithGap;
            this.hidden = resourceDefinition.hidden;
            this.valueInStats = resourceDefinition.valueInStats;
            this.equivalentGlobalResource = resourceDefinition.equivalentGlobalResource;
            this.stackHorizontal = resourceDefinition.stackHorizontal;
            this.displayPos = resourceDefinition.displayPos;
            this.iconImage = resourceDefinition.iconImage;
            this.iconImageUseInText = resourceDefinition.iconImageUseInText;
        }
    }

    /* JADX INFO: renamed from: h */
    public Integer getDisplayColor() {
        return this.displayColor;
    }

    /* JADX INFO: renamed from: i */
    public String getDisplayName() {
        if (this.displayName == null) {
            return this.name;
        }
        return this.displayName.resolveText();
    }

    /* JADX INFO: renamed from: j */
    public String getDisplayNameShort() {
        if (this.displayNameShort != null) {
            return this.displayNameShort.resolveText();
        }
        return getDisplayName();
    }

    /* JADX INFO: renamed from: a */
    public String formatAmount(double d, boolean z) {
        String strMd5;
        if (this.displayRoundedDown) {
            strMd5 = VariableScope.nullOrMissingString + ((int) d);
        } else {
            strMd5 = Utility.formatNumberWithTwoDecimals(d);
        }
        return getPrefix(z) + formatDigitGrouping(strMd5, this.displayDigitGrouping) + getPostfix(z);
    }

    /* JADX INFO: renamed from: a */
    public static String formatDigitGrouping(String str, DigitGroupingStyle digitGroupingStyle) {
        String str2;
        if (digitGroupingStyle == DigitGroupingStyle.none) {
            return str;
        }
        if (GameEngine.getInstance().settingsEngine.disableDigitGrouping) {
            return str;
        }
        String strSubstring = str;
        String strSubstring2 = VariableScope.nullOrMissingString;
        int iIndexOf = strSubstring.indexOf(".");
        if (iIndexOf != -1) {
            strSubstring2 = strSubstring.substring(iIndexOf);
            strSubstring = strSubstring.substring(0, iIndexOf);
        }
        if (strSubstring.length() <= 3) {
            return str;
        }
        if (digitGroupingStyle == DigitGroupingStyle.space) {
            str2 = " ";
        } else if (digitGroupingStyle == DigitGroupingStyle.comma) {
            str2 = ",";
        } else {
            throw new RuntimeException("Unhandled grouping style: " + digitGroupingStyle);
        }
        StringBuilder sb = new StringBuilder();
        int length = strSubstring.length() % 3;
        if (length != 0) {
            sb.append(strSubstring.substring(0, length));
        }
        for (int i = length; i < strSubstring.length(); i += 3) {
            if (i != 0) {
                sb.append(str2);
            }
            sb.append(strSubstring.substring(i, i + 3));
        }
        if (strSubstring2 == VariableScope.nullOrMissingString) {
            return sb.toString();
        }
        return sb.toString() + strSubstring2;
    }

    /* JADX INFO: renamed from: a */
    public static String formatDigitGrouping(long j, DigitGroupingStyle digitGroupingStyle) {
        if (digitGroupingStyle == DigitGroupingStyle.none) {
            return VariableScope.nullOrMissingString + j;
        }
        if (digitGroupingStyle == DigitGroupingStyle.space) {
            return String.format(Locale.US, "%,d", Long.valueOf(j)).replace(",", " ");
        }
        if (digitGroupingStyle == DigitGroupingStyle.comma) {
            return String.format(Locale.US, "%,d", Long.valueOf(j));
        }
        throw new RuntimeException("Unhandled grouping style: " + digitGroupingStyle);
    }

    /* JADX INFO: renamed from: a */
    public String getPrefix(boolean z) {
        if (this.displayTextPrefix != null) {
            return this.displayTextPrefix.resolveText();
        }
        if (z && this.displayNameHideWhenIconShownInHUD) {
            return VariableScope.nullOrMissingString;
        }
        return getDisplayName() + ": ";
    }

    /* JADX INFO: renamed from: b */
    public String getPostfix(boolean z) {
        if (this.displayTextPostfix != null) {
            return this.displayTextPostfix.resolveText();
        }
        return VariableScope.nullOrMissingString;
    }

    /* JADX INFO: renamed from: k */
    public Texture getIcon() {
        return this.iconImage;
    }

    protected Resource() {
    }

    /* JADX INFO: renamed from: a */
    public static Resource getByName(String str) {
        String lowerCase = str.toLowerCase(Locale.ENGLISH);
        for (Resource resource : LOOKUP_RESOURCES) {
            if (resource.name.equalsIgnoreCase(lowerCase)) {
                return resource;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public static Resource registerBuiltIn(Resource resource) {
        Iterator it = ALL_RESOURCES.iterator();
        while (it.hasNext()) {
            if (((Resource) it.next()).name.equals(resource.name)) {
                throw new RuntimeException("Built in resource already exists:" + resource.name);
            }
        }
        ALL_RESOURCES.add(resource);
        LOOKUP_RESOURCES.add(resource);
        return resource;
    }

    /* JADX INFO: renamed from: a */
    public static Resource getOrCreate(String str, boolean z, boolean z2) {
        for (Resource resource : ALL_RESOURCES) {
            if (resource.name.equals(str)) {
                return resource;
            }
        }
        Resource resource2 = new Resource();
        resource2.name = str;
        resource2.builtIn = z;
        resource2.global = z2;
        ALL_RESOURCES.add(resource2);
        return resource2;
    }

    /* JADX INFO: renamed from: b */
    public static Resource findByName(String str) {
        for (Resource resource : ALL_RESOURCES) {
            if (resource.name.equals(str)) {
                return resource;
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    private String formatNumber(double d) {
        return formatDigitGrouping(Utility.padString(d, 1), this.displayDigitGrouping);
    }

    /* JADX INFO: renamed from: a */
    public String formatValue(double d, boolean z, boolean z2) {
        String str;
        if (z2 && this.displayNameHideWhenIconShownInText) {
            str = VariableScope.nullOrMissingString;
        } else {
            str = getDisplayNameShort() + ": ";
        }
        if (this == CREDITS) {
            str = "$";
        }
        if (z) {
            if (d > 0.0d) {
                return "+" + str + formatNumber(d);
            }
            return "-" + str + formatNumber(-d);
        }
        if (d > 0.0d) {
            return str + formatNumber(d);
        }
        return str + formatNumber(d);
    }

    public String toString() {
        return "resource(" + this.name + ")";
    }

    /* JADX INFO: renamed from: a */
    public double getAmount(BaseUnit baseUnit) {
        if (this.global) {
            return baseUnit.team.getCustomResourceAmount(this);
        }
        return baseUnit.getCustomResourceAmount(this);
    }

    /* JADX INFO: renamed from: a */
    public void setAmount(BaseUnit baseUnit, double d) {
        if (this.global) {
            baseUnit.team.getCustomResources().setAmount(this, d);
        } else {
            baseUnit.getCustomResources().setAmount(this, d);
        }
    }

    /* JADX INFO: renamed from: b */
    public void addAmount(BaseUnit baseUnit, double d) {
        if (this.global) {
            baseUnit.team.getCustomResources().addAmount(this, d);
        } else {
            baseUnit.getCustomResources().addAmount(this, d);
        }
    }
}
