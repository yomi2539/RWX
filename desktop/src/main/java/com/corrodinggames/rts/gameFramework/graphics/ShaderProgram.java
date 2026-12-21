package com.corrodinggames.rts.gameFramework.graphics;

import android.graphics.Paint;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.FileChangeEngine;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.file.FileHelper;
import com.corrodinggames.rts.gameFramework.utility.AssetInputStream;
import java.io.IOException;
import java.util.Arrays;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.m.ae */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/m/ae.class */
public class ShaderProgram {
    /* JADX INFO: renamed from: c */
    public String name;
    public String d;
    /* JADX INFO: renamed from: e */
    public String vertexSource;
    /* JADX INFO: renamed from: f */
    public String fragmentSource;
    /* JADX INFO: renamed from: g */
    public int vertexShaderId;
    /* JADX INFO: renamed from: h */
    public int fragmentShaderId;
    /* JADX INFO: renamed from: o */
    public int programStatus;
    /* JADX INFO: renamed from: p */
    public ShaderUniform[] uniforms;
    /* JADX INFO: renamed from: r */
    public int errorCount;
    /* JADX INFO: renamed from: i */
    String vertexPath;
    public boolean m;
    public int n;
    /* JADX INFO: renamed from: j */
    String fragmentPath;
    /* JADX INFO: renamed from: k */
    long vertexFileTimestamp;
    public Object q;
    /* JADX INFO: renamed from: l */
    long fragmentFileTimestamp;
    /* JADX INFO: renamed from: s */
    int compileCount;

    /* JADX INFO: renamed from: a */
    public void setUniformFloat(String str, float f) {
        getOrCreateUniform(str).setFloat(f);
    }

    /* JADX INFO: renamed from: a */
    public void setUniformFloat2(String str, float f, float f2) {
        getOrCreateUniform(str).setFloat2(f, f2);
    }

    /* JADX INFO: renamed from: a */
    public void setUniformColor(String str, int i) {
        getOrCreateUniform(str).setFloat4(((i >> 16) & 255) * 0.003921569f, ((i >> 8) & 255) * 0.003921569f, (i & 255) * 0.003921569f, (i >>> 24) * 0.003921569f);
    }

    /* JADX INFO: renamed from: a */
    public void setUniformTexture(String str, Texture texture) {
        getOrCreateUniform(str).setTexture(texture);
    }

    /* JADX INFO: renamed from: b */
    public void setUniformTextureSize(String str, Texture texture) {
        getOrCreateUniform(str).setTextureSize(texture);
    }

    public ShaderProgram(String str) throws IOException {
        this.d = VariableScope.nullOrMissingString;
        this.uniforms = new ShaderUniform[0];
        loadShader(GameEngine.isGDXVersion ? "assets/shaders/plainGDX.vert" : "assets/shaders/plain.vert", str);
    }

    public ShaderProgram() {
        this.d = VariableScope.nullOrMissingString;
        this.uniforms = new ShaderUniform[0];
        this.name = "Invalid";
        this.programStatus = 1;
    }

    /* JADX INFO: renamed from: a */
    public ShaderUniform getOrCreateUniform(String str) {
        for (ShaderUniform shaderUniform : this.uniforms) {
            if (shaderUniform.name.equals(str)) {
                return shaderUniform;
            }
        }
        ShaderUniform shaderUniform2 = new ShaderUniform();
        shaderUniform2.name = str;
        ShaderUniform[] shaderUniformArr = (ShaderUniform[]) Arrays.copyOf(this.uniforms, this.uniforms.length + 1);
        shaderUniformArr[shaderUniformArr.length - 1] = shaderUniform2;
        this.uniforms = shaderUniformArr;
        return shaderUniform2;
    }

    /* JADX INFO: renamed from: a */
    public void loadShader(String str, String str2) throws IOException {
        this.name = Utility.getFileNameWithoutExtension(str2);
        this.vertexPath = str;
        this.fragmentPath = str2;
        loadSourceFiles();
        checkSourceFilesChanged();
    }

    /* JADX INFO: renamed from: d */
    public void loadSourceFiles() throws IOException {
        AssetInputStream assetInputStreamOpenFileByPath = FileHelper.openFileByPath(this.vertexPath);
        if (assetInputStreamOpenFileByPath == null) {
            throw new IOException("Cannot find: " + this.vertexPath);
        }
        this.vertexSource = Utility.readStreamToString(assetInputStreamOpenFileByPath);
        AssetInputStream assetInputStreamOpenFileByPath2 = FileHelper.openFileByPath(this.fragmentPath);
        if (assetInputStreamOpenFileByPath2 == null) {
            throw new IOException("Cannot find: " + this.fragmentPath);
        }
        this.fragmentSource = Utility.readStreamToString(assetInputStreamOpenFileByPath2);
    }

    /* JADX INFO: renamed from: b */
    public void logMessage(String str) {
        GameEngine.log("shader(" + this.name + "): " + str);
    }

    /* JADX INFO: renamed from: c */
    public void logError(String str) {
        if (this.errorCount < 3) {
            this.errorCount++;
            GameEngine.reportNonFatalError("shader(" + this.name + "): " + str);
        }
        GameEngine.logErrorColored("shader(" + this.name + "): " + str);
        this.programStatus = 1;
    }

    /* JADX INFO: renamed from: a */
    public boolean isEnabled() {
        return false;
    }

    /* JADX INFO: renamed from: b */
    public boolean applyDefaultUniforms() {
        return false;
    }

    /* JADX INFO: renamed from: a */
    public boolean applyUniforms(Paint paint, Texture texture) {
        return false;
    }

    /* JADX INFO: renamed from: e */
    public boolean checkSourceFilesChanged() {
        long jA = FileChangeEngine.getFileTimestamp(this.vertexPath, false);
        long jA2 = FileChangeEngine.getFileTimestamp(this.fragmentPath, false);
        boolean z = (jA == this.vertexFileTimestamp && jA2 == this.fragmentFileTimestamp) ? false : true;
        this.vertexFileTimestamp = jA;
        this.fragmentFileTimestamp = jA2;
        return z;
    }

    /* JADX INFO: renamed from: f */
    public void reloadSourcesIfChanged() {
        this.compileCount++;
        if (this.compileCount < 100) {
            return;
        }
        this.compileCount = 0;
        if (checkSourceFilesChanged()) {
            logMessage("Reloading shader");
            try {
                loadSourceFiles();
                this.m = true;
                this.programStatus = 0;
                for (ShaderUniform shaderUniform : this.uniforms) {
                    shaderUniform.isDirty = true;
                    shaderUniform.b = -1;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /* JADX INFO: renamed from: c */
    public void disable() {
        GameEngine.getInstance().renderGraphicsEngine.a(this);
    }
}
