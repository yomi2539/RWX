package com.corrodinggames.rts.gameFramework.gl;

import android.opengl.GLES20;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.b.aa */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/b/aa.class */
public class VertexBuffer {
    public  FloatBuffer a;
    public  ShortBuffer b;
    public int c;
    public int d;
    int[] e;
    int f;
     /* synthetic */ TextureLayer g;

    /* JADX INFO: renamed from: a */
    public void setVertexData(float[] fArr, int i, int i2) {
        this.a.clear();
        int i3 = i + i2;
        this.a.put(fArr, 0, i2);
        this.a.flip();
        this.d = i2;
    }

    /* JADX INFO: renamed from: a */
    public void enableVertexAttributes() {
        GLES20.glEnableVertexAttribArray(this.g.j.a.a);
        GLES20.glEnableVertexAttribArray(this.g.j.b.a);
        GLES20.glEnableVertexAttribArray(this.g.j.c.a);
    }

    /* JADX INFO: renamed from: b */
    public void bindAndUpload() {
        OpenGLRenderer.q();
        if (this.e == null) {
            this.e = new int[1];
            GLES20.glGenBuffers(1, this.e, 0);
            OpenGLRenderer.r();
        }
        this.f++;
        if (this.f >= 1) {
            this.f = 0;
        }
        GLES20.glBindBuffer(34962, this.e[this.f]);
        GLES20.glBufferData(34962, this.d * 4, this.a, 35040);
        GLES20.glVertexAttribPointer(this.g.j.a.a, 2, 5126, false, 32, 0);
        OpenGLRenderer.q();
        GLES20.glVertexAttribPointer(this.g.j.b.a, 2, 5126, false, 32, 8);
        OpenGLRenderer.q();
        GLES20.glVertexAttribPointer(this.g.j.c.a, 4, 5126, false, 32, 16);
        OpenGLRenderer.q();
    }

    /* JADX INFO: renamed from: a */
    public void drawElementsOrArrays(int i, int i2, int i3) {
        if (this.b != null) {
            GLES20.glDrawElements(i, i3, 5123, 0);
        } else {
            GLES20.glDrawArrays(i, i2, i3);
        }
    }

    /* JADX INFO: renamed from: c */
    public void unbindArrayBuffer() {
        GLES20.glBindBuffer(34962, 0);
    }

    /* JADX INFO: renamed from: d */
    public void bindIndexBufferAndAttributes() {
        GLES20.glBindBuffer(34963, this.c);
        enableVertexAttributes();
    }

    /* JADX INFO: renamed from: e */
    public void unbindIndexBuffer() {
        GLES20.glDisableVertexAttribArray(this.g.j.b.a);
        GLES20.glDisableVertexAttribArray(this.g.j.c.a);
        GLES20.glBindBuffer(34963, 0);
    }
}
