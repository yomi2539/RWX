package com.corrodinggames.rts.gameFramework.utility.saf;

import android.content.Context;
import android.net.Uri;
import com.corrodinggames.rts.appFramework.AppFrameworkUtils;
import com.corrodinggames.rts.appFramework.common.SAFInterface;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.a.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/a/c.class */
class SafFile {
    /* JADX INFO: renamed from: a */
    String path;
    /* JADX INFO: renamed from: b */
    Uri uri;
    /* JADX INFO: renamed from: c */
    boolean isDirectory;
    /* JADX INFO: renamed from: d */
    HashMap children;
    /* JADX INFO: renamed from: e */
    HashMap childrenLowerCase;
    /* JADX INFO: renamed from: f */
    boolean stale;
    /* JADX INFO: renamed from: g */
    int generation;
    /* JADX INFO: renamed from: h */
    final /* synthetic */ SafFileSystem fileSystem;

    public SafFile(SafFileSystem safFileSystem, String str, Uri uri, boolean z) {
        this.fileSystem = safFileSystem;
        this.path = str;
        this.uri = uri;
        this.isDirectory = z;
    }

    /* JADX INFO: renamed from: a */
    public HashMap getChildrenMap() throws IOException {
        if (this.children == null || this.stale || this.generation != this.fileSystem.generation) {
            synchronized (this) {
                if (this.children == null || this.stale || this.generation != this.fileSystem.generation) {
                    loadChildren(AppFrameworkUtils.getContext());
                }
            }
        }
        return this.children;
    }

    /* JADX INFO: renamed from: a */
    public void loadChildren(Context context) throws IOException {
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        if (this.isDirectory) {
            for (SAFInterface.FileRow fileRow : SafFileLoader.safInterface.listWithDetails(context, this.uri)) {
                Uri childUri = SafFileLoader.safInterface.getChildUri(this.uri, fileRow.id);
                String strReplace = fileRow.name;
                boolean z = fileRow.isDirectory;
                if (strReplace.contains("/")) {
                    SafFileLoader.log("Name contains symbols: " + strReplace);
                    strReplace = strReplace.replace("/", "_");
                }
                SafFile safFile = new SafFile(this.fileSystem, this.path + "/" + strReplace, childUri, z);
                map.put(strReplace, safFile);
                String lowerCase = strReplace.toLowerCase(Locale.ROOT);
                if (map2.get(lowerCase) == null) {
                    map2.put(lowerCase, safFile);
                }
            }
        }
        this.children = map;
        this.childrenLowerCase = map2;
        this.stale = false;
        this.generation = this.fileSystem.generation;
    }
}
