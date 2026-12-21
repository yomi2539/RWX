package com.corrodinggames.rts.gameFramework.gl.font;

import android.content.res.AssetManager;
import android.graphics.Paint;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.util.Log;
import com.corrodinggames.rts.gameFramework.gl.font.shaders.FontShader;
import com.corrodinggames.rts.gameFramework.gl.font.shaders.ShaderProgramBase;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import java.util.ArrayList;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.b.a.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/b/a/b.class */
public class FontRenderer {
    AssetManager a;
    TextRenderer b;
    int c;
    int d;
    float e;
    float f;
    float g;
    float h;
    float i;
    int j;
    int k;
    int l;
    int m;
    float n;
    float o;
    float p;
    boolean q;
    /* JADX INFO: renamed from: x */
    private ShaderProgramBase shaderProgram;
    /* JADX INFO: renamed from: y */
    private int colorUniformLocation;
    /* JADX INFO: renamed from: z */
    private int textureUniformLocation;
    /* JADX INFO: renamed from: r */
    public Paint paint;
    /* JADX INFO: renamed from: s */
    public ArrayList pages;
    GlyphInfo[][] t;
    boolean u;
    int v;
    /* JADX INFO: renamed from: w */
    public static boolean checkGlErrors = true;

    /* JADX INFO: renamed from: a */
    public GlyphInfo getGlyph(char c) {
        GlyphInfo glyphInfoB = getCachedGlyph(c);
        if (glyphInfoB == null && this.u) {
            debug("Loading glyph:" + c);
            loadGlyph(c);
            uploadCurrentPage();
        }
        return glyphInfoB;
    }

    /* JADX INFO: renamed from: b */
    public GlyphInfo getCachedGlyph(char c) {
        GlyphInfo[] glyphInfoArr;
        if (c <= 65535 && (glyphInfoArr = this.t[c / SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_CONTENTS_MENU]) != null) {
            return glyphInfoArr[c & 255];
        }
        return null;
    }

    /* JADX INFO: renamed from: a */
    public void putGlyph(char c, GlyphInfo glyphInfo) {
        GlyphInfo[] glyphInfoArr = this.t[c / SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_CONTENTS_MENU];
        if (glyphInfoArr == null) {
            glyphInfoArr = new GlyphInfo[SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_MEDIA_CONTEXT_MENU];
            this.t[c / SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_CONTENTS_MENU] = glyphInfoArr;
        }
        glyphInfoArr[c & 255] = glyphInfo;
    }

    /* JADX INFO: renamed from: c */
    public void loadGlyph(char c) {
        if (c > 65535) {
            return;
        }
        if (this.pages.size() == 0) {
            newPage();
        }
        if (!((FontPage) this.pages.get(this.pages.size() - 1)).hasCapacity()) {
            if (this.pages.size() < this.v) {
                newPage();
            } else {
                return;
            }
        }
        putGlyph(c, ((FontPage) this.pages.get(this.pages.size() - 1)).createGlyph(c, this.paint));
    }

    /* JADX INFO: renamed from: a */
    public void uploadCurrentPage() {
        if (this.pages.size() > 0) {
            ((FontPage) this.pages.get(this.pages.size() - 1)).uploadTexture();
        }
    }

    /* JADX INFO: renamed from: b */
    public void newPage() {
        uploadCurrentPage();
        this.pages.add(new FontPage(512, this.pages.size(), this.j, this.k, this.c, this.d));
    }

    /* JADX WARN: Type inference failed for: r1v3, types: [com.corrodinggames.rts.gameFramework.b.a.c[], com.corrodinggames.rts.gameFramework.b.a.c[][]] */
    public FontRenderer(ShaderProgramBase shaderProgramBase, AssetManager assetManager) {
        this.q = true;
        this.pages = new ArrayList();
        this.t = new GlyphInfo[SlickToAndroidKeycodes.AndroidCodes.KEYCODE_TV_CONTENTS_MENU][];
        this.v = Integer.MAX_VALUE;
        if (shaderProgramBase == null) {
            shaderProgramBase = new FontShader();
            shaderProgramBase.init();
        }
        this.a = assetManager;
        this.b = new TextRenderer(24, shaderProgramBase, this);
        this.c = 0;
        this.d = 0;
        this.e = 0.0f;
        this.f = 0.0f;
        this.g = 0.0f;
        this.h = 0.0f;
        this.i = 0.0f;
        this.j = 0;
        this.k = 0;
        this.l = 0;
        this.m = 0;
        this.n = 1.0f;
        this.o = 1.0f;
        this.p = 0.0f;
        this.shaderProgram = shaderProgramBase;
        this.colorUniformLocation = GLES20.glGetUniformLocation(this.shaderProgram.getProgramId(), "u_Color");
        this.textureUniformLocation = GLES20.glGetUniformLocation(this.shaderProgram.getProgramId(), "u_Texture");
    }

    /* JADX INFO: renamed from: a */
    public void setLazyLoading(boolean z) {
        this.u = z;
    }

    /* JADX INFO: renamed from: a */
    public void setMaxPages(int i) {
        this.v = i;
    }

    public FontRenderer(AssetManager assetManager) {
        this(null, assetManager);
    }

    /* JADX INFO: renamed from: a */
    public boolean init(Paint paint, int i, int i2, int i3) {
        if (this.paint != null) {
            throw new RuntimeException("Already loaded");
        }
        this.c = i2;
        this.d = i3;
        this.paint = paint;
        this.paint.a(true);
        this.paint.b(i);
        this.paint.b(-1);
        Paint.FontMetrics fontMetricsN = this.paint.n();
        this.e = (float) Math.ceil(Math.abs(fontMetricsN.d) + Math.abs(fontMetricsN.a));
        this.f = (float) Math.ceil(Math.abs(fontMetricsN.b));
        this.g = (float) Math.ceil(Math.abs(fontMetricsN.c));
        char[] cArr = new char[2];
        this.i = 0.0f;
        this.h = 0.0f;
        float[] fArr = new float[2];
        int i4 = 0;
        char c = ' ';
        while (true) {
            char c2 = c;
            if (c2 > '~') {
                break;
            }
            cArr[0] = c2;
            paint.a(cArr, 0, 1, fArr);
            float f = fArr[0];
            if (f > this.h) {
                this.h = f;
            }
            i4++;
            c = (char) (c2 + 1);
        }
        this.i = this.e;
        this.j = ((int) this.h) + (2 * this.c);
        this.k = ((int) this.i) + (2 * this.d);
        char c3 = ' ';
        while (true) {
            char c4 = c3;
            if (c4 <= '~') {
                loadGlyph(c4);
                c3 = (char) (c4 + 1);
            } else {
                uploadCurrentPage();
                return true;
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void begin(float f, float f2, float f3, float f4, float[] fArr) {
        a(f, f2, f3, f4);
        this.b.begin(fArr);
    }

    /* JADX INFO: renamed from: c */
    public static void checkGlError() {
        int iGlGetError;
        if (checkGlErrors && (iGlGetError = GLES20.glGetError()) != 0) {
            Log.b("GLTEXT", "GL error: " + iGlGetError, new Throwable());
        }
    }

    void a(float f, float f2, float f3, float f4) {
        GLES20.glUseProgram(this.shaderProgram.getProgramId());
        GLES20.glUniform4fv(this.colorUniformLocation, 1, new float[]{f, f2, f3, f4}, 0);
        GLES20.glActiveTexture(33984);
        GLES20.glUniform1i(this.textureUniformLocation, 0);
        checkGlError();
    }

    /* JADX INFO: renamed from: d */
    public void flush() {
        this.b.flush();
    }

    /* JADX INFO: renamed from: a */
    public void drawText(String str, float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = this.k * this.o;
        float f8 = this.j * this.n;
        int length = str.length();
        float f9 = (f8 / 2.0f) - (this.c * this.n);
        float f10 = ((f7 / 2.0f) - (this.d * this.o)) - (this.g * this.o);
        if (this.q) {
            f9 = (int) f9;
            f10 = (int) f10;
        }
        float f11 = f + f9;
        float f12 = f2 + f10;
        boolean z = false;
        if (f3 == 0.0f && f6 == 0.0f && f4 == 0.0f && f5 == 0.0f) {
            z = true;
        } else {
            float[] fArr = new float[16];
            Matrix.setIdentityM(fArr, 0);
            Matrix.translateM(fArr, 0, f11, f12, f3);
            if (f6 != 0.0f || f4 != 0.0f || f5 != 0.0f) {
                Matrix.rotateM(fArr, 0, f6, 0.0f, 0.0f, 1.0f);
                Matrix.rotateM(fArr, 0, f4, 1.0f, 0.0f, 0.0f);
                Matrix.rotateM(fArr, 0, f5, 0.0f, 1.0f, 0.0f);
            }
        }
        float f13 = 0.0f;
        for (int i = 0; i < length; i++) {
            char cCharAt = str.charAt(i);
            int i2 = cCharAt - ' ';
            if (i2 < 0 || i2 >= 96) {
            }
            float f14 = f13;
            float f15 = 0.0f;
            if (z) {
                f14 += f11;
                f15 = 0.0f + f12;
            }
            GlyphInfo glyphInfoA = getGlyph(cCharAt);
            if (glyphInfoA != null) {
                this.b.addGlyph(f14, f15, f8, f7, glyphInfoA);
                float f16 = (glyphInfoA.width + this.p) * this.n;
                if (this.q) {
                    f16 = (int) (f16 + 0.95f);
                }
                f13 += f16;
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void drawText(String str, float f, float f2, float f3, float f4) {
        drawText(str, f, f2, f3, 0.0f, 0.0f, f4);
    }

    /* JADX INFO: renamed from: a */
    public void drawText(String str, float f, float f2, float f3) {
        drawText(str, f, f2, 0.0f, f3);
    }

    /* JADX INFO: renamed from: a */
    public void drawText(String str, float f, float f2) {
        drawText(str, f, f2, 0.0f, 0.0f);
    }

    /* JADX INFO: renamed from: a */
    public void setScale(float f) {
        this.o = f;
        this.n = f;
    }

    /* JADX INFO: renamed from: a */
    public float measureTextWidth(String str) {
        float f = 0.0f;
        int length = str.length();
        for (int i = 0; i < length; i++) {
            GlyphInfo glyphInfoB = getCachedGlyph(str.charAt(i));
            if (glyphInfoB != null) {
                f += glyphInfoB.width * this.n;
            }
        }
        return f + (length > 1 ? (length - 1) * this.p * this.n : 0.0f);
    }

    /* JADX INFO: renamed from: b */
    public static void debug(String str) {
        Log.b("GLTEXT", "debug:" + str);
    }
}
