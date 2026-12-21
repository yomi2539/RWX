package com.corrodinggames.rts.gameFramework.gl.font;

import android.opengl.GLES20;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.b.a.g */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/b/a/g.class */
public class TextMesh {
    /* JADX INFO: renamed from: a */
    public final int positionComponentCount = 2;
    /* JADX INFO: renamed from: b */
    public final int vertexStride = this.positionComponentCount + 2;
    /* JADX INFO: renamed from: c */
    public final int vertexStrideBytes = this.vertexStride * 4;
    /* JADX INFO: renamed from: d */
    public final IntBuffer vertexBuffer;
    /* JADX INFO: renamed from: e */
    public final ShortBuffer indexBuffer;
    /* JADX INFO: renamed from: f */
    public int vertexCount;
    /* JADX INFO: renamed from: g */
    public int indexCount;
    /* JADX INFO: renamed from: h */
    final int[] scratchInts;
    /* JADX INFO: renamed from: i */
    private int texCoordLocation;
    /* JADX INFO: renamed from: j */
    private int positionLocation;

    public TextMesh(int i, int i2) {
        ByteBuffer byteBufferAllocateDirect = ByteBuffer.allocateDirect(i * this.vertexStrideBytes);
        byteBufferAllocateDirect.order(ByteOrder.nativeOrder());
        this.vertexBuffer = byteBufferAllocateDirect.asIntBuffer();
        if (i2 > 0) {
            ByteBuffer byteBufferAllocateDirect2 = ByteBuffer.allocateDirect(i2 * 2);
            byteBufferAllocateDirect2.order(ByteOrder.nativeOrder());
            this.indexBuffer = byteBufferAllocateDirect2.asShortBuffer();
        } else {
            this.indexBuffer = null;
        }
        this.vertexCount = 0;
        this.indexCount = 0;
        this.scratchInts = new int[(i * this.vertexStrideBytes) / 4];
        this.texCoordLocation = ShaderAttributeType.A_TexCoordinate.getLocation();
        this.positionLocation = ShaderAttributeType.A_Position.getLocation();
    }

    /* JADX INFO: renamed from: a */
    public void setVertexData(float[] fArr, int i, int i2) {
        this.vertexBuffer.clear();
        int i3 = i + i2;
        int i4 = i;
        int i5 = 0;
        while (i4 < i3) {
            this.scratchInts[i5] = Float.floatToRawIntBits(fArr[i4]);
            i4++;
            i5++;
        }
        this.vertexBuffer.put(this.scratchInts, 0, i2);
        this.vertexBuffer.flip();
        this.vertexCount = i2 / this.vertexStride;
    }

    /* JADX INFO: renamed from: a */
    public void setIndexData(short[] sArr, int i, int i2) {
        this.indexBuffer.clear();
        this.indexBuffer.put(sArr, i, i2);
        this.indexBuffer.flip();
        this.indexCount = i2;
    }

    /* JADX INFO: renamed from: a */
    public void bind() {
        this.vertexBuffer.position(0);
        GLES20.glVertexAttribPointer(this.positionLocation, this.positionComponentCount, 5126, false, this.vertexStrideBytes, (Buffer) this.vertexBuffer);
        GLES20.glEnableVertexAttribArray(this.positionLocation);
        this.vertexBuffer.position(this.positionComponentCount);
        GLES20.glVertexAttribPointer(this.texCoordLocation, 2, 5126, false, this.vertexStrideBytes, (Buffer) this.vertexBuffer);
        GLES20.glEnableVertexAttribArray(this.texCoordLocation);
    }

    /* JADX INFO: renamed from: a */
    public void draw(int i, int i2, int i3) {
        if (this.indexBuffer != null) {
            this.indexBuffer.position(i2);
            GLES20.glDrawElements(i, i3, 5123, this.indexBuffer);
        } else {
            GLES20.glDrawArrays(i, i2, i3);
        }
    }

    /* JADX INFO: renamed from: b */
    public void unbind() {
        GLES20.glDisableVertexAttribArray(this.texCoordLocation);
    }
}
