package com.corrodinggames.rts.gameFramework.utility.saf;

import android.content.Context;
import android.net.Uri;
import com.corrodinggames.rts.appFramework.AppFrameworkUtils;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.utility.AssetInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.a.b */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/a/b.class */
class SafFileSystem {
    /* JADX INFO: renamed from: a */
    Uri treeUri;
    /* JADX INFO: renamed from: b */
    Uri rootDocumentUri;
    /* JADX INFO: renamed from: c */
    String readablePath;
    /* JADX INFO: renamed from: d */
    boolean writable;
    /* JADX INFO: renamed from: e */
    SafFile root;
    /* JADX INFO: renamed from: f */
    boolean closed = false;
    /* JADX INFO: renamed from: g */
    int generation = 1;

    public SafFileSystem(Uri uri, boolean z) {
        this.treeUri = uri;
        this.rootDocumentUri = SafFileLoader.safInterface.buildDocumentUriUsingTree(uri);
        this.readablePath = SafFileLoader.safInterface.getReadablePath(getContext(), uri);
        this.writable = z;
        SafFileLoader.log("== new SafLink write:" + z + " ==");
        SafFileLoader.log("root:" + this.treeUri);
        SafFileLoader.log("rootDocument:" + this.rootDocumentUri);
        SafFileLoader.log("shownUrl:" + this.readablePath);
        this.root = new SafFile(this, VariableScope.nullOrMissingString, this.rootDocumentUri, true);
    }

    /* JADX INFO: renamed from: a */
    public void close() {
        this.closed = true;
        this.generation++;
    }

    /* JADX INFO: renamed from: b */
    public void testRoot() throws IOException {
        SafFileLoader.log("== testRoot ==");
        SafFileLoader.safInterface.listWithDetails(getContext(), this.rootDocumentUri);
    }

    /* JADX INFO: renamed from: c */
    public Context getContext() {
        return AppFrameworkUtils.getContext();
    }

    /* JADX INFO: renamed from: a */
    public boolean exists(String str) {
        boolean z = false;
        if ("mod-info.txt".equals(str)) {
            z = true;
        }
        if (z) {
            return SafFileLoader.safInterface.exists(getContext(), getUri(str));
        }
        if (findFile(str) == null) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: b */
    public AssetInputStream openAssetInputStream(String str) {
        Uri uriF;
        boolean z = false;
        if ("mod-info.txt".equals(str)) {
            z = true;
        }
        if (!z) {
            SafFile safFileK = findFile(str);
            if (safFileK == null) {
                return null;
            }
            uriF = safFileK.uri;
        } else {
            uriF = getUri(str);
        }
        if (uriF == null) {
            return null;
        }
        try {
            InputStream inputStream = SafFileLoader.safInterface.read(getContext(), uriF);
            if (inputStream == null) {
                return null;
            }
            return new AssetInputStream(inputStream, this.treeUri + "/" + str);
        } catch (FileNotFoundException e) {
            SafFileLoader.logWarning("openAssetSteam: " + e.getMessage() + " (file: " + str + ")");
            return null;
        } catch (IllegalArgumentException e2) {
            SafFileLoader.logWarning("openAssetSteam: " + e2.getMessage() + " (file: " + str + ")");
            return null;
        }
    }

    /* JADX INFO: renamed from: c */
    public long getLastModified(String str) throws IOException {
        Uri uriF = getUri(str);
        if (uriF == null) {
            SafFileLoader.log("getLastModified file missing: " + str);
            return 0L;
        }
        return SafFileLoader.safInterface.getLastModified(getContext(), uriF);
    }

    /* JADX INFO: renamed from: d */
    public long getSize(String str) {
        Uri uriF = getUri(str);
        if (uriF == null) {
            SafFileLoader.log("getEntrySize file missing: " + str);
            return -1L;
        }
        return SafFileLoader.safInterface.getFileSize(getContext(), uriF);
    }

    /* JADX INFO: renamed from: a */
    public OutputStream openOutputStream(String str, boolean z) {
        SafFileLoader.logDebug("writableOutputSteam:" + str);
        Uri uriF = getUri(str);
        if (uriF == null) {
            String name = new File(str).getName();
            Uri uriI = getParentUri(str);
            SafFileLoader.logDebug("writableOutputSteam creating: " + name + " in " + uriI);
            if (uriI == null) {
                SafFileLoader.logWarning("writableOutputSteam: Parent folder not found for: " + str);
                return null;
            }
            try {
                uriF = SafFileLoader.safInterface.createFile(getContext(), uriI, VariableScope.nullOrMissingString, name);
                SafFileLoader.logDebug("newFileUri: " + uriF);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                return null;
            }
        }
        String str2 = "w";
        if (z) {
            str2 = "wa";
        }
        try {
            OutputStream outputStreamWrite = SafFileLoader.safInterface.write(getContext(), uriF, str2);
            close();
            return outputStreamWrite;
        } catch (FileNotFoundException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    /* JADX INFO: renamed from: e */
    public boolean delete(String str) {
        if (!this.writable) {
            SafFileLoader.logWarning("deleteFile: Not open as writable");
            return false;
        }
        Uri uriF = getUri(str);
        if (uriF == null) {
            SafFileLoader.logWarning("deleteFile: fileUri==null for:" + str);
            return false;
        }
        if (SafFileLoader.safInterface.isDirectory(getContext(), uriF)) {
            throw new RuntimeException("Attempted to delete folder at: " + str + " url:" + uriF);
        }
        try {
            boolean zDeleteFile = SafFileLoader.safInterface.deleteFile(getContext(), uriF);
            close();
            return zDeleteFile;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } catch (IllegalArgumentException e2) {
            e2.printStackTrace();
            return false;
        }
    }

    /* JADX INFO: renamed from: a */
    public boolean rename(String str, String str2) {
        if (!this.writable) {
            SafFileLoader.logWarning("renameFile: Not open as writable");
            return false;
        }
        Uri uriF = getUri(str);
        if (uriF == null) {
            SafFileLoader.logWarning("renameFile: fileUri==null for:" + str);
            return false;
        }
        String fileNameWithoutExtension = Utility.getFileName(str2);
        SafFileLoader.logDebug("Rename: " + uriF + " to " + fileNameWithoutExtension);
        try {
            Uri uriRenameFile = SafFileLoader.safInterface.renameFile(getContext(), uriF, fileNameWithoutExtension);
            close();
            return uriRenameFile != null;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /* JADX INFO: renamed from: f */
    public Uri getUri(String str) {
        SafFile safFileK = findFile(str);
        if (safFileK == null) {
            return null;
        }
        return safFileK.uri;
    }

    /* JADX INFO: renamed from: g */
    public String[] listDir(String str) throws IOException {
        SafFile safFileK = findFile(str);
        if (safFileK == null || !safFileK.isDirectory) {
            return null;
        }
        HashMap mapA = safFileK.getChildrenMap();
        ArrayList arrayList = new ArrayList();
        Iterator it = mapA.keySet().iterator();
        while (it.hasNext()) {
            arrayList.add((String) it.next());
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    /* JADX INFO: renamed from: h */
    public boolean isDirectory(String str) {
        if (str.equals("/") || str.equals(VariableScope.nullOrMissingString)) {
            return true;
        }
        SafFile safFileK = findFile(str);
        if (safFileK == null) {
            return false;
        }
        return safFileK.isDirectory;
    }

    /* JADX INFO: renamed from: i */
    public Uri getParentUri(String str) {
        String parent = new File(str).getParent();
        if (parent == null) {
            parent = VariableScope.nullOrMissingString;
        }
        Uri uriF = getUri(parent);
        if (uriF == null) {
            SafFileLoader.logWarning("createDirectory: Parent folder: " + parent + " not found");
        }
        return uriF;
    }

    /* JADX INFO: renamed from: j */
    public boolean createDirectory(String str) throws FileNotFoundException {
        String name = new File(str).getName();
        Uri uriI = getParentUri(str);
        if (uriI == null) {
            return false;
        }
        Uri uriCreateDirectory = SafFileLoader.safInterface.createDirectory(getContext(), uriI, name);
        close();
        return uriCreateDirectory != null;
    }

    /* JADX INFO: renamed from: k */
    private SafFile findFile(String str) {
        return resolveFile(str);
    }

    /* JADX INFO: renamed from: l */
    private SafFile resolveFile(String str) {
        String[] strArrSplit = str.split("[\\\\/]");
        SafFile safFile = this.root;
        for (String str2 : strArrSplit) {
            if (!str2.trim().equals(VariableScope.nullOrMissingString)) {
                try {
                    SafFile safFile2 = (SafFile) safFile.getChildrenMap().get(str2);
                    if (safFile2 != null) {
                        safFile = safFile2;
                    } else {
                        SafFile safFile3 = (SafFile) safFile.childrenLowerCase.get(str2.toLowerCase(Locale.ROOT));
                        if (safFile3 != null) {
                            safFile = safFile3;
                        } else {
                            SafFileLoader.logDebug("child null for: " + str);
                            SafFileLoader.logDebug("element: " + str2);
                            return null;
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    return null;
                }
            }
        }
        return safFile;
    }
}
