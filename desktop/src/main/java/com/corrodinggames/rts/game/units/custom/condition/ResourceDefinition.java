package com.corrodinggames.rts.game.units.custom.condition;

import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfigParser;
import com.corrodinggames.rts.game.units.custom.LocaleString;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.e.d */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/e/d.class */
public class ResourceDefinition {
    /* JADX INFO: renamed from: a */
    public String name;
    /* JADX INFO: renamed from: b */
    public Resource resource;
    /* JADX INFO: renamed from: c */
    public float priority;
    /* JADX INFO: renamed from: d */
    public Integer displayColor;
    /* JADX INFO: renamed from: e */
    public boolean displayColorUseInText;
    /* JADX INFO: renamed from: f */
    public boolean global;
    /* JADX INFO: renamed from: g */
    public LocaleString displayName;
    /* JADX INFO: renamed from: h */
    public LocaleString displayNameShort;
    /* JADX INFO: renamed from: i */
    public boolean displayNameHideWhenIconShownInHUD;
    /* JADX INFO: renamed from: j */
    public boolean displayNameHideWhenIconShownInText;
    /* JADX INFO: renamed from: k */
    public boolean stackHorizontal;
    /* JADX INFO: renamed from: l */
    public boolean hidden;
    /* JADX INFO: renamed from: m */
    public float valueInStats;
    /* JADX INFO: renamed from: n */
    public boolean displayWithRounding;
    /* JADX INFO: renamed from: o */
    public boolean displayRoundedDown;
    /* JADX INFO: renamed from: p */
    public boolean displayWhenZero;
    /* JADX INFO: renamed from: q */
    public boolean displayInHud;
    /* JADX INFO: renamed from: r */
    public DigitGroupingStyle displayDigitGrouping = DigitGroupingStyle.none;
    /* JADX INFO: renamed from: s */
    public int displayPos;
    /* JADX INFO: renamed from: t */
    public LocaleString displayTextPrefix;
    /* JADX INFO: renamed from: u */
    public LocaleString displayTextPostfix;
    /* JADX INFO: renamed from: v */
    public String displayTextAppendResource;
    /* JADX INFO: renamed from: w */
    public Resource appendResource;
    /* JADX INFO: renamed from: x */
    public boolean displayTextAppendResourceWithGap;
    /* JADX INFO: renamed from: y */
    public boolean appendResourceWhenZero;
    /* JADX INFO: renamed from: z */
    public String equivalentGlobalResourceForAI;
    /* JADX INFO: renamed from: A */
    public Resource equivalentGlobalResource;
    /* JADX INFO: renamed from: B */
    public Texture iconImage;
    /* JADX INFO: renamed from: C */
    public boolean iconImageUseInText;

    public ResourceDefinition(boolean z) {
        this.global = z;
    }

    /* JADX INFO: renamed from: a */
    public void load(CustomUnitConfig customUnitConfig, IniFile iniFile, String str, String str2) throws ConfigParseException {
        this.name = str2;
        this.displayName = CustomUnitConfigParser.getLocaleString(iniFile, str, "displayName", (String) null);
        this.displayNameShort = CustomUnitConfigParser.getLocaleString(iniFile, str, "displayNameShort", (String) null);
        if (this.displayNameShort == null) {
            this.displayNameShort = this.displayName;
        }
        this.displayNameHideWhenIconShownInHUD = iniFile.getBoolean(str, "displayNameHideWhenIconShownInHUD", (Boolean) false).booleanValue();
        this.displayNameHideWhenIconShownInText = iniFile.getBoolean(str, "displayNameHideWhenIconShownInText", (Boolean) false).booleanValue();
        this.hidden = iniFile.getBoolean(str, "hidden", (Boolean) false).booleanValue();
        float f = 1.0f;
        boolean zBooleanValue = iniFile.getBoolean(str, "includeInStats", (Boolean) true).booleanValue();
        if (!zBooleanValue) {
            f = 0.0f;
        }
        if (this.hidden || !this.global) {
            f = 0.0f;
        }
        this.valueInStats = iniFile.getFloat(str, "valueInStats", Float.valueOf(f)).floatValue();
        if (!zBooleanValue && this.valueInStats != 0.0f) {
            throw new ConfigParseException("[" + str + "]includeInStats==false expects valueInStats==0");
        }
        if (this.valueInStats < 0.0f) {
            throw new ConfigParseException("[" + str + "]valueInStats cannot be < 0 (is:" + this.valueInStats + ")");
        }
        this.stackHorizontal = iniFile.getBoolean(str, "stackHorizontal", (Boolean) false).booleanValue();
        this.priority = iniFile.getFloat(str, "priority", Float.valueOf(0.0f)).floatValue();
        this.displayColor = iniFile.getColorAsInt(str, "displayColor", (Integer) null);
        this.displayColorUseInText = iniFile.getBoolean(str, "displayColorUseInText", (Boolean) true).booleanValue();
        this.displayWithRounding = iniFile.getBoolean(str, "displayWithRounding", (Boolean) true).booleanValue();
        this.displayRoundedDown = iniFile.getBoolean(str, "displayRoundedDown", (Boolean) false).booleanValue();
        this.displayWhenZero = iniFile.getBoolean(str, "displayWhenZero", (Boolean) false).booleanValue();
        this.displayInHud = iniFile.getBoolean(str, "displayInHud", Boolean.valueOf(!this.hidden && this.global)).booleanValue();
        if (this.displayInHud && !this.global) {
            throw new ConfigParseException("[" + str + "]displayInHud:true currently only supported on global resources");
        }
        if (this.displayInHud && this.hidden) {
            throw new ConfigParseException("[" + str + "]displayInHud:true only supported non-hidden resources");
        }
        this.displayPos = iniFile.getInt(str, "displayPos", (Integer) 0).intValue();
        this.displayDigitGrouping = (DigitGroupingStyle) iniFile.getEnum(str, "displayDigitGrouping", DigitGroupingStyle.none, DigitGroupingStyle.class);
        this.displayTextPrefix = CustomUnitConfigParser.getLocaleString(iniFile, str, "displayTextPrefix", (String) null);
        this.displayTextPostfix = CustomUnitConfigParser.getLocaleString(iniFile, str, "displayTextPostfix", (String) null);
        LocaleString localeStringHandleUnitLoadError = CustomUnitConfigParser.getLocaleString(iniFile, str, "displayPrefixInHUD", (String) null);
        if (localeStringHandleUnitLoadError != null) {
            if (this.displayTextPrefix != null) {
                throw new ConfigParseException("[" + str + "]displayPrefixInHUD and displayTextPrefix are aliases, don't use both");
            }
            this.displayTextPrefix = localeStringHandleUnitLoadError;
        }
        LocaleString localeStringHandleUnitLoadError2 = CustomUnitConfigParser.getLocaleString(iniFile, str, "displayPostfixInHUD", (String) null);
        if (localeStringHandleUnitLoadError2 != null) {
            if (this.displayTextPostfix != null) {
                throw new ConfigParseException("[" + str + "]displayPostfixInHUD and displayTextPostfix are aliases, don't use both");
            }
            this.displayTextPostfix = localeStringHandleUnitLoadError2;
        }
        this.displayTextAppendResource = iniFile.getString(str, "displayTextAppendResource", (String) null);
        String string = iniFile.getString(str, "appendResourceInHUD", (String) null);
        if (string != null) {
            if (this.displayTextAppendResource != null) {
                throw new ConfigParseException("[" + str + "]displayTextAppendResource and appendResourceInHUD are aliases, don't use both");
            }
            this.displayTextAppendResource = string;
        }
        this.displayTextAppendResourceWithGap = iniFile.getBoolean(str, "displayTextAppendResourceWithGap", (Boolean) false).booleanValue();
        this.appendResourceWhenZero = iniFile.getBoolean(str, "appendResourceInHUD_whenThisZero", (Boolean) true).booleanValue();
        this.iconImage = customUnitConfig.loadTexture(iniFile, str, "iconImage", true);
        if (this.iconImage != null && (this.iconImage.m() > 100 || this.iconImage.l() > 100)) {
            throw new ConfigParseException("[" + str + "]iconImage: Image is too big, keep under 100x100");
        }
        this.iconImageUseInText = iniFile.getBoolean(str, "iconImageUseInText", (Boolean) true).booleanValue();
        if (this.displayNameHideWhenIconShownInHUD && this.iconImage == null) {
            throw new ConfigParseException("[" + str + "]displayNameHideWhenIconShownInHUD: Cannot use without iconImage");
        }
        if (this.displayNameHideWhenIconShownInText && this.iconImage == null) {
            throw new ConfigParseException("[" + str + "]displayNameHideWhenIconShownInText: Cannot use without iconImage");
        }
        String str3 = (this.global ? "g_" : "l_") + this.name;
        this.resource = Resource.getOrCreate(str3, false, this.global);
        if (this.resource.builtIn) {
            throw new RuntimeException("Cannot define resource with a built-in name: " + str3);
        }
        if (!this.global) {
            this.equivalentGlobalResourceForAI = iniFile.getString(str, "equivalentGlobalResourceForAI", (String) null);
        }
    }

    /* JADX INFO: renamed from: a */
    public void resolveReferences(CustomUnitConfig customUnitConfig) throws ConfigParseException {
        if (this.equivalentGlobalResourceForAI != null) {
            this.equivalentGlobalResource = customUnitConfig.findCustomResourceInList(this.equivalentGlobalResourceForAI);
            if (this.equivalentGlobalResource == null) {
                throw new ConfigParseException("[resource]equivalentGlobalResourceForAI: Failed to find resource: " + this.equivalentGlobalResourceForAI);
            }
            if (!this.equivalentGlobalResource.global) {
                throw new ConfigParseException("[resource]equivalentGlobalResourceForAI: Expected global resource for: " + this.equivalentGlobalResourceForAI);
            }
        }
        if (this.displayTextAppendResource != null) {
            this.appendResource = customUnitConfig.findCustomResourceInList(this.displayTextAppendResource);
            if (this.appendResource == null) {
                throw new ConfigParseException("[resource]displayTextAppendResource: Failed to find resource: " + this.displayTextAppendResource);
            }
        }
    }
}
