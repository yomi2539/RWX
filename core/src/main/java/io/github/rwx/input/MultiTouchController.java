package io.github.rwx.input;

/* JADX INFO: renamed from: com.corrodinggames.rts.appFramework.l */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/appFramework/l.class */
public class MultiTouchController {
    public static final boolean isSupported = true;
    public static final boolean isMouseSupported = true;
    static final int[] pointerIndices = new int[10];

    static {
        for (int i = 0; i < pointerIndices.length; i++) {
            pointerIndices[i] = -1;
        }
    }
}
