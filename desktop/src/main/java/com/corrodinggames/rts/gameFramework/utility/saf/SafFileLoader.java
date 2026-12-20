package com.corrodinggames.rts.gameFramework.utility.saf;

import android.net.Uri;
import com.corrodinggames.rts.appFramework.android.AndroidSAF;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.file.FileHelper;
import com.corrodinggames.rts.gameFramework.utility.AssetInputStream;
import com.corrodinggames.rts.gameFramework.utility.IFileLoader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.a.a */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/a/a.class */
public class SafFileLoader extends IFileLoader {
    /* JADX INFO: renamed from: a */
    static AndroidSAF safInterface = AndroidSAF.getInstance();
    /* JADX INFO: renamed from: b */
    static HashMap openFileSystems = new HashMap();
    /* JADX INFO: renamed from: c */
    public static int nextLinkId = 1;

    /* JADX INFO: renamed from: h */
    public static void log(String str) {
        GameEngine.log("Saf: " + str);
    }

    /* JADX INFO: renamed from: i */
    public static void logDebug(String str) {
    }

    /* JADX INFO: renamed from: j */
    public static void logWarning(String str) {
        GameEngine.log("Saf: " + str);
    }

    /* JADX INFO: renamed from: k */
    public static void logDebugWarning(String str) {
    }

    /* JADX INFO: renamed from: l */
    public static boolean isSafLinkPath(String str) {
        if (str.contains(".[saflink]/") || str.contains(".[saflink]\\") || str.endsWith(".[saflink]")) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: m */
    public static String extractSafLink(String str) {
        int iIndexOf = str.indexOf(".[saflink]/");
        int iIndexOf2 = str.indexOf(".[saflink]\\");
        if (iIndexOf2 != -1 && (iIndexOf2 < iIndexOf || iIndexOf == -1)) {
            iIndexOf = iIndexOf2;
        }
        if (iIndexOf == -1 && str.endsWith(".[saflink]")) {
            iIndexOf = str.length() - ".[saflink]".length();
        }
        if (iIndexOf == -1) {
            throw new RuntimeException("Could not find saf link in path: " + str);
        }
        return str.substring(0, iIndexOf + ".[saflink]".length());
    }

    /* JADX INFO: renamed from: d */
    public static SafFileSystem getFileSystem(String str, boolean z) {
        String strM = extractSafLink(str);
        synchronized (openFileSystems) {
            SafFileSystem safFileSystem = (SafFileSystem) openFileSystems.get(strM);
            if (safFileSystem == null) {
                FileHelper.setLastError("Folder link no longer open");
                return null;
            }
            return safFileSystem;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: a */
    public void closeAll() {
        synchronized (openFileSystems) {
            Iterator it = openFileSystems.values().iterator();
            while (it.hasNext()) {
                ((SafFileSystem) it.next()).close();
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static String createSafLink(Uri uri, boolean z) {
        GameEngine.log("createSAFLink: " + uri);
        synchronized (openFileSystems) {
            String str = "/saf-virtual/" + nextLinkId + ".[saflink]";
            nextLinkId++;
            if (registerSafLink(uri, z, str) == null) {
                return null;
            }
            return str;
        }
    }

    /* JADX INFO: renamed from: a */
    public static SafFileSystem registerSafLink(Uri uri, boolean z, String str) {
        SafFileSystem safFileSystem;
        GameEngine.log("createSAFLink: " + uri + " to " + str);
        synchronized (openFileSystems) {
            if (((SafFileSystem) openFileSystems.get(str)) != null) {
                GameEngine.logColored("createSAFLink: Already open");
            }
            safFileSystem = new SafFileSystem(uri, z);
            try {
                safFileSystem.testRoot();
                openFileSystems.put(str, safFileSystem);
            } catch (IOException e) {
                e.printStackTrace();
                FileHelper.setLastError("Failed to list files: " + e.getMessage());
                return null;
            }
        }
        return safFileSystem;
    }

    /* JADX INFO: renamed from: n */
    public static String toRelativePath(String str) {
        String strSubstring = str.substring(extractSafLink(str).length());
        if (strSubstring.startsWith("/") || strSubstring.startsWith("\\")) {
            strSubstring = strSubstring.substring(1);
        }
        if (strSubstring.startsWith("/") || strSubstring.startsWith("\\")) {
            strSubstring = strSubstring.substring(1);
        }
        if (strSubstring.contains("\\")) {
            strSubstring = strSubstring.replace("\\", "/");
        }
        if (strSubstring.contains("..")) {
            String[] strArrSplitByChar = Utility.splitByChar(strSubstring, '/');
            ArrayList arrayList = new ArrayList(strArrSplitByChar.length);
            int i = 0;
            for (int length = strArrSplitByChar.length - 1; length >= 0; length--) {
                if (strArrSplitByChar[length].equals("..")) {
                    i++;
                } else if (i > 0) {
                    i--;
                } else {
                    arrayList.add(0, strArrSplitByChar[length]);
                }
            }
            if (i != 0) {
                logWarning("getPathInZip: Backtracking attempt out of zip: " + strSubstring);
            }
            strSubstring = Utility.joinStrings("/", arrayList);
        }
        return strSubstring;
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: a */
    public boolean exists(String str) {
        if (str.endsWith(".[saflink]") || str.endsWith(".[saflink]/") || str.endsWith(".[saflink]\\")) {
            return true;
        }
        SafFileSystem safFileSystemD = getFileSystem(str, true);
        if (safFileSystemD == null) {
            log("fileExists failed to open for: " + str);
            return false;
        }
        try {
            return safFileSystemD.exists(toRelativePath(str));
        } catch (Exception e) {
            logDebug("fileExists failed for: " + str);
            return false;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: f */
    public String convertAbstractPathForDebug(String str) {
        if (str.endsWith(".[saflink]") || str.endsWith(".[saflink]/") || str.endsWith(".[saflink]\\")) {
            return str;
        }
        SafFileSystem safFileSystemD = getFileSystem(str, true);
        if (safFileSystemD == null) {
            logWarning("convertAbstractPathForDebug failed for: " + str);
            return str;
        }
        return safFileSystemD.readablePath + "/" + toRelativePath(str);
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: d */
    public boolean isDirectory(String str) {
        if (str.endsWith(".[saflink]") || str.endsWith(".[saflink]/") || str.endsWith(".[saflink]\\")) {
            return true;
        }
        SafFileSystem safFileSystemD = getFileSystem(str, true);
        if (safFileSystemD == null) {
            return false;
        }
        try {
            return safFileSystemD.isDirectory(toRelativePath(str));
        } catch (Exception e) {
            logDebug("isDirectory failed for: " + str);
            return false;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: e */
    public boolean createDirectory(String str) {
        if (str.endsWith(".[saflink]") || str.endsWith(".[saflink]/") || str.endsWith(".[saflink]\\")) {
            logDebug("createDirectory on root path: " + str);
            return false;
        }
        SafFileSystem safFileSystemD = getFileSystem(str, true);
        if (safFileSystemD == null) {
            logWarning("createDirectory failed for: " + str);
            return false;
        }
        try {
            return safFileSystemD.createDirectory(toRelativePath(str));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return false;
        } catch (IllegalArgumentException e2) {
            e2.printStackTrace();
            return false;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: b */
    public String[] listDir(String str) {
        SafFileSystem safFileSystemD = getFileSystem(str, true);
        if (safFileSystemD == null) {
            return null;
        }
        try {
            return safFileSystemD.listDir(toRelativePath(str));
        } catch (IOException e) {
            e.printStackTrace();
            FileHelper.setLastError("Failed to open saf, " + e.getMessage());
            return null;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: a */
    public long getSize(String str, boolean z) {
        SafFileSystem safFileSystemD = getFileSystem(str, z);
        if (safFileSystemD == null) {
            logWarning("saf==null: for '" + str + "'");
            return -1L;
        }
        return safFileSystemD.getSize(toRelativePath(str));
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: b */
    public AssetInputStream openAssetInputStream(String str, boolean z) {
        SafFileSystem safFileSystemD = getFileSystem(str, z);
        if (safFileSystemD == null) {
            logWarning("openAssetSteam: saf==null: for '" + str + "'");
            return null;
        }
        String strN = toRelativePath(str);
        try {
            AssetInputStream assetInputStreamB = safFileSystemD.openAssetInputStream(strN);
            if (assetInputStreamB == null) {
                logDebugWarning("openAssetSteam: Failed to find: '" + strN + "' in: '" + str + "'");
            }
            return assetInputStreamB;
        } catch (Exception e) {
            e.printStackTrace();
            logWarning("Error opening: '" + strN + "' in: '" + str + "'");
            return null;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: g */
    public long getLastModified(String str) {
        SafFileSystem safFileSystemD = getFileSystem(str, true);
        if (safFileSystemD == null) {
            log("saf==null: for '" + str + "'");
            return 0L;
        }
        try {
            return safFileSystemD.getLastModified(toRelativePath(str));
        } catch (IOException e) {
            e.printStackTrace();
            return 0L;
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: c */
    public OutputStream openOutputStream(String str, boolean z) {
        SafFileSystem safFileSystemD = getFileSystem(str, true);
        if (safFileSystemD == null) {
            return null;
        }
        String strN = toRelativePath(str);
        OutputStream outputStreamA = safFileSystemD.openOutputStream(strN, z);
        if (outputStreamA == null) {
            logWarning("Failed to find: '" + strN + "' in: '" + str + "'");
        }
        return outputStreamA;
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: a */
    public boolean rename(String str, String str2) {
        log("Rename: " + str + " to " + str2);
        SafFileSystem safFileSystemD = getFileSystem(str, true);
        if (safFileSystemD == null) {
            return false;
        }
        String strN = toRelativePath(str);
        String strN2 = toRelativePath(str2);
        logDebug("Relative path: " + strN + " to " + strN2);
        return safFileSystemD.rename(strN, strN2);
    }

    @Override // com.corrodinggames.rts.gameFramework.utility.IFileLoader
    /* JADX INFO: renamed from: c */
    public boolean delete(String str) {
        log("deleteFile: " + str);
        SafFileSystem safFileSystemD = getFileSystem(str, true);
        if (safFileSystemD == null) {
            logWarning("saf==null: for deleteFile: '" + str + "'");
            return false;
        }
        return safFileSystemD.delete(toRelativePath(str));
    }
}
