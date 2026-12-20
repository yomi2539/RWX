package com.corrodinggames.rts.gameFramework.utility;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/c.class */
class CachedThrowable extends Throwable {
    /* JADX INFO: renamed from: a */
    final /* synthetic */ CachedStackTrace cachedStackTrace;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    CachedThrowable(CachedStackTrace cachedStackTrace, CachedThrowable cachedThrowable) {
        super(cachedStackTrace.stackTrace, cachedThrowable);
        this.cachedStackTrace = cachedStackTrace;
    }

    @Override // java.lang.Throwable
    public Throwable fillInStackTrace() {
        setStackTrace(this.cachedStackTrace.stackTraceElements);
        return this;
    }
}
