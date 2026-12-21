package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.appFramework.AppFrameworkUtils;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.PerformanceProfiler;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.file.FileHelper;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.utility.ah */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/utility/ah.class */
public class ZipHelper {
    /* JADX INFO: renamed from: a */
    String entryPrefix = VariableScope.nullOrMissingString;
    /* JADX INFO: renamed from: b */
    String zipPath;

    /* JADX INFO: renamed from: c */
    ZipFile zipFile;

    /* JADX INFO: renamed from: d */
    String[] entries;
    /* JADX INFO: renamed from: e */
    boolean closed;

    public ZipHelper(String str, String str2) throws IOException {
        this.zipPath = str;
        GameEngine.logWarningAndStack("Opening new zip at: " + str2);
        IFileLoader zipFileLoaderForPath = FileLoaderFactory.getZipFileLoaderForPath(str2);
        if (zipFileLoaderForPath != null) {
            GameEngine.log("Temp file needed for zip with SAF interface");
            if (!GameEngine.isAndroidPlatform()) {
                throw new IOException("Failed to open source zip with mapper: " + str2);
            }
            long jA = PerformanceProfiler.getCurrentTimeNanos();
            AssetInputStream assetInputStreamOpenAssetInputStream = zipFileLoaderForPath.openAssetInputStream(str2, true);
            if (assetInputStreamOpenAssetInputStream == null) {
                throw new IOException("Failed to open file of zip: " + str2);
            }
            this.zipFile = openZipFromStream(assetInputStreamOpenAssetInputStream, (Charset) null);
            GameEngine.log("Streamed zip open took:" + PerformanceProfiler.formatMillis(PerformanceProfiler.getElapsedMillisSince(jA)));
        } else {
            this.zipFile = new ZipFile(str2);
        }
        try {
            buildEntryCache();
        } catch (IllegalArgumentException e) {
            RwmodFileLoader.logZipMessage("Failed to open source zip with unicode encoding, attempting with ISO-8859-1");
            Charset charsetForName = Charset.forName("ISO-8859-1");
            try {
                if (zipFileLoaderForPath != null) {
                    GameEngine.log("Temp file needed for zip with SAF interface");
                    if (!GameEngine.isAndroidPlatform()) {
                        throw new IOException("Failed to open source zip with mapper: " + str2);
                    }
                    long jA2 = PerformanceProfiler.getCurrentTimeNanos();
                    this.zipFile = openZipFromStream(zipFileLoaderForPath.openAssetInputStream(str2, true), charsetForName);
                    GameEngine.log("Streamed zip open took:" + PerformanceProfiler.formatMillis(PerformanceProfiler.getElapsedMillisSince(jA2)));
                } else {
                    this.zipFile = openZipWithCharset(str2, charsetForName);
                }
                buildEntryCache();
            } catch (RuntimeException e2) {
                e.printStackTrace();
                throw new IOException("Failed to open source zip with unicode and ISO-8859-1 encoding", e2);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void close() {
        if (!this.closed) {
            this.closed = true;
            if (this.zipFile != null) {
                try {
                    this.zipFile.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public static ZipFile openZipFromStream(InputStream inputStream, Charset charset) throws IOException {
        File fileCreateTempFileInContext = FileHelper.createTempFileInContext(AppFrameworkUtils.getContext(), "safMod", "zip");
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(fileCreateTempFileInContext);
            Utility.copyStream(inputStream, fileOutputStream);
            fileOutputStream.close();
            inputStream.close();
            if (charset == null) {
                ZipFile zipFile = new ZipFile(fileCreateTempFileInContext);
                fileCreateTempFileInContext.delete();
                return zipFile;
            }
            ZipFile zipFileA = openZipWithCharset(fileCreateTempFileInContext.getAbsolutePath(), charset);
            fileCreateTempFileInContext.delete();
            return zipFileA;
        } catch (Throwable th) {
            fileCreateTempFileInContext.delete();
            throw th;
        }
    }

    /* JADX INFO: renamed from: a */
    public static ZipFile openZipWithCharset(String str, Charset charset) throws IOException {
        Constructor declaredConstructor = null;
        try {
            declaredConstructor = ZipFile.class.getDeclaredConstructor(String.class, Charset.class);
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (SecurityException e2) {
            e2.printStackTrace();
        }
        if (declaredConstructor == null) {
            throw new IOException("Failed to open source zip with unicode encoding, and no method for ISO-8859-1");
        }
        try {
            return (ZipFile) declaredConstructor.newInstance(str, charset);
        } catch (IllegalAccessException e3) {
            throw new IOException(e3);
        } catch (IllegalArgumentException e4) {
            throw new IOException(e4);
        } catch (InstantiationException e5) {
            throw new IOException(e5);
        } catch (InvocationTargetException e6) {
            throw new IOException(e6);
        }
    }

    /* JADX INFO: renamed from: b */
    public void buildEntryCache() {
        long jA = PerformanceProfiler.getCurrentTimeNanos();
        ArrayList arrayList = new ArrayList();
        Enumeration<? extends ZipEntry> enumerationEntries = this.zipFile.entries();
        while (enumerationEntries.hasMoreElements()) {
            String name = enumerationEntries.nextElement().getName();
            if (name == null) {
                throw new RuntimeException("filePath==null");
            }
            arrayList.add(name);
        }
        this.entries = (String[]) arrayList.toArray(new String[0]);
        this.entryPrefix = VariableScope.nullOrMissingString;
        String[] strArrE = listDir(VariableScope.nullOrMissingString);
        if (strArrE.length == 1 && isDirectory(strArrE[0])) {
            this.entryPrefix = strArrE[0] + "/";
            for (int i = 0; i < this.entries.length; i++) {
                if (this.entries[i].startsWith(this.entryPrefix)) {
                    this.entries[i] = this.entries[i].substring(this.entryPrefix.length());
                }
            }
        }
        double dA = PerformanceProfiler.getElapsedMillisSince(jA);
        if (dA > 3.0d) {
            GameEngine.log("zip: buildCache for: " + this.zipPath + ", took:" + PerformanceProfiler.formatMillis(dA));
        }
    }

    /* JADX INFO: renamed from: a */
    public void log(String str) {
        GameEngine.log("Zip: " + str);
    }

    /* JADX INFO: renamed from: b */
    public boolean containsEntry(String str) {
        for (String str2 : this.entries) {
            if (str2.equals(str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: c */
    public boolean containsEntryIgnoreCase(String str) {
        for (String str2 : this.entries) {
            if (str2.equals(str)) {
                return true;
            }
        }
        for (String str3 : this.entries) {
            if (str3.equalsIgnoreCase(str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: d */
    public boolean isDirectory(String str) {
        if (!str.endsWith("/")) {
            str = str + "/";
        }
        if (str.equals("/")) {
            return true;
        }
        for (String str2 : this.entries) {
            if (str2.contains(str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: e */
    public String[] listDir(String str) {
        if (str.equals(VariableScope.nullOrMissingString) || str.equals("/") || str.equals("\\")) {
            str = VariableScope.nullOrMissingString;
        } else if (!str.endsWith("/")) {
            str = str + "/";
        }
        ArrayList arrayList = new ArrayList();
        for (String str2 : this.entries) {
            if (str.equals(VariableScope.nullOrMissingString) || str2.startsWith(str)) {
                String strSubstring = str2.substring(str.length());
                if (strSubstring.length() != 0 && !strSubstring.equals("..")) {
                    if (strSubstring.contains("/")) {
                        String strSubstring2 = strSubstring.substring(0, strSubstring.indexOf("/"));
                        if (!arrayList.contains(strSubstring2)) {
                            arrayList.add(strSubstring2);
                        }
                    } else {
                        arrayList.add(strSubstring);
                    }
                }
            }
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    /* JADX INFO: renamed from: f */
    public ZipEntry getEntry(String str) {
        ZipEntry zipEntryNextElement = null;
        String str2 = this.entryPrefix + str;
        ZipEntry entry = null;
        IllegalArgumentException illegalArgumentException = null;
        try {
            entry = this.zipFile.getEntry(str2);
        } catch (IllegalArgumentException e) {
            illegalArgumentException = e;
        }
        if (entry == null && containsEntry(str) && !isDirectory(str)) {
            Enumeration<? extends ZipEntry> enumerationEntries = this.zipFile.entries();
            while (enumerationEntries.hasMoreElements()) {
                try {
                    zipEntryNextElement = enumerationEntries.nextElement();
                } catch (IllegalArgumentException e2) {
                    e2.printStackTrace();
                }
                if (zipEntryNextElement.getName().equals(str2)) {
                    return zipEntryNextElement;
                }
            }
            log("getEntry: Still did not find file after workaround");
        }
        if (illegalArgumentException != null) {
            throw new RuntimeException("Failed to decode data in zip: " + str + " (Check zip encoding, utf-8 is recommended)", illegalArgumentException);
        }
        return entry;
    }

    /* JADX INFO: renamed from: g */
    public String resolveEntryName(String str) {
        String str2 = str;
        if (!str2.endsWith("/")) {
            str2 = str2 + "/";
        }
        for (String str3 : this.entries) {
            if (str3.equals(str)) {
                return str3;
            }
        }
        for (String str4 : this.entries) {
            if (str4.equals(str2)) {
                return str4;
            }
        }
        for (String str5 : this.entries) {
            if (str5.equalsIgnoreCase(str)) {
                return str5;
            }
        }
        for (String str6 : this.entries) {
            if (str6.equalsIgnoreCase(str2)) {
                return str6;
            }
        }
        return str;
    }

    /* JADX INFO: renamed from: h */
    public long getEntrySize(String str) {
        ZipEntry zipEntryF = getEntry(str);
        if (zipEntryF == null) {
            log("getEntrySize: File not found: " + str);
            return -1L;
        }
        return zipEntryF.getSize();
    }

    /* JADX INFO: renamed from: i */
    public AssetInputStream openAssetInputStream(String str) {
        ZipEntry zipEntryF = getEntry(str);
        if (zipEntryF == null) {
            zipEntryF = getEntry(resolveEntryName(str));
        }
        if (zipEntryF == null) {
            return null;
        }
        try {
            try {
                return new AssetInputStream(this.zipFile.getInputStream(zipEntryF), this.zipPath + "/" + str);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                return null;
            }
        } catch (IOException e2) {
            e2.printStackTrace();
            return null;
        }
    }
}
