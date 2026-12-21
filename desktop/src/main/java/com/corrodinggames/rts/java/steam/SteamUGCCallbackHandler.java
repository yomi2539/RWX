package com.corrodinggames.rts.java.steam;

import com.codedisaster.steamworks.SteamNativeHandle;
import com.codedisaster.steamworks.SteamPublishedFileID;
import com.codedisaster.steamworks.SteamResult;
import com.codedisaster.steamworks.SteamUGCCallback;
import com.codedisaster.steamworks.SteamUGCDetails;
import com.codedisaster.steamworks.SteamUGCQuery;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.mod.ModInfo;

/* JADX INFO: renamed from: com.corrodinggames.rts.java.c.j */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/java/c/j.class */
public class SteamUGCCallbackHandler implements SteamUGCCallback {
    final /* synthetic */ SteamWorkshopManager a;

    public SteamUGCCallbackHandler(SteamWorkshopManager steamWorkshopManager) {
        this.a = steamWorkshopManager;
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onUGCQueryCompleted(SteamUGCQuery steamUGCQuery, int i, int i2, boolean z, SteamResult steamResult) {
        GameEngine.log("Got workshop callback: onUGCQueryCompleted (" + steamResult + ") numResultsReturned:" + i);
        if (steamResult != SteamResult.OK) {
            return;
        }
        for (int i3 = 0; i3 < i; i3++) {
            SteamUGCDetails steamUGCDetails = new SteamUGCDetails();
            if (!this.a.steamUGC.getQueryUGCResult(steamUGCQuery, i3, steamUGCDetails)) {
                GameEngine.log("getQueryUGCResult failed for index: " + i3);
            } else {
                SteamPublishedFileID publishedFileID = steamUGCDetails.getPublishedFileID();
                GameEngine.log("getQueryUGCResult: " + publishedFileID);
                WorkshopItemInfo workshopItemInfoA = this.a.getOrCreateItemInfo(publishedFileID);
                workshopItemInfoA.d = steamUGCDetails.getTitle();
                workshopItemInfoA.c = true;
                this.a.workshopChanged = true;
            }
        }
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onSubscribeItem(SteamPublishedFileID steamPublishedFileID, SteamResult steamResult) {
        logCallback("onSubscribeItem", steamResult);
        GameEngine.getInstance();
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onUnsubscribeItem(SteamPublishedFileID steamPublishedFileID, SteamResult steamResult) {
        logCallback("onUnsubscribeItem", steamResult);
        GameEngine.getInstance();
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onRequestUGCDetails(SteamUGCDetails steamUGCDetails, SteamResult steamResult) {
        logCallback("onRequestUGCDetails", steamResult);
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onCreateItem(SteamPublishedFileID steamPublishedFileID, boolean z, SteamResult steamResult) {
        logCallback("onCreateItem", steamResult);
        if (this.a.pendingCreateMod == null) {
            this.a.reportMessage((ModInfo) null, "Error no mod pending creation!", false);
            return;
        }
        if (this.a.pendingCreateMod.steamId != 0) {
            this.a.reportMessage(this.a.pendingCreateMod, "This mod has already been published", true);
            return;
        }
        this.a.pendingCreateMod.setSteamId(SteamNativeHandle.getNativeHandle(steamPublishedFileID));
        this.a.uploadMod(this.a.pendingCreateMod, true, "Created.");
        this.a.pendingCreateMod = null;
        GameEngine.getInstance().modManager.triggerStatisticsUpdate();
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onSubmitItemUpdate(boolean z, SteamResult steamResult) {
        String str;
        ModInfo modInfo = this.a.uploadingMod;
        this.a.uploadingMod = null;
        logCallback("onSubmitItemUpdate", steamResult);
        if (steamResult == SteamResult.OK) {
            str = "Workshop item updated.";
        } else if (this.a.uploadingNewItem) {
            str = "Error. Workshop returned: " + steamResult + " while trying to upload workshop data.";
        } else {
            str = "Error. Workshop returned: " + steamResult + " while trying to update existing workshop item.";
            if (steamResult == SteamResult.FileNotFound) {
                str = str + " (If you want to create a new workshop item instead of updating, delete steam.dat from this mod.)";
            }
        }
        if (z) {
            str = str + "WLA agreement needs to be accepted on the workshop site.";
        }
        GameEngine.getInstance().alert(str);
        GameEngine.getInstance().modManager.triggerStatisticsUpdate();
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onDownloadItemResult(int i, SteamPublishedFileID steamPublishedFileID, SteamResult steamResult) {
        logCallback("onDownloadItemResult", steamResult);
        synchronized (this.a.downloadRequests) {
            WorkshopDownloadRequest workshopDownloadRequestC = this.a.findDownloadRequest(steamPublishedFileID);
            if (workshopDownloadRequestC != null) {
                workshopDownloadRequestC.complete(steamResult);
                this.a.downloadRequests.remove(workshopDownloadRequestC);
            }
        }
        GameEngine.getInstance().modManager.triggerStatisticsUpdate();
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onUserFavoriteItemsListChanged(SteamPublishedFileID steamPublishedFileID, boolean z, SteamResult steamResult) {
        logCallback("onUserFavoriteItemsListChanged", steamResult);
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onSetUserItemVote(SteamPublishedFileID steamPublishedFileID, boolean z, SteamResult steamResult) {
        logCallback("onSetUserItemVote", steamResult);
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onGetUserItemVote(SteamPublishedFileID steamPublishedFileID, boolean z, boolean z2, boolean z3, SteamResult steamResult) {
        logCallback("onGetUserItemVote", steamResult);
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onStartPlaytimeTracking(SteamResult steamResult) {
        logCallback("onStartPlaytimeTracking", steamResult);
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onStopPlaytimeTracking(SteamResult steamResult) {
        logCallback("onStopPlaytimeTracking", steamResult);
    }

    @Override // com.codedisaster.steamworks.SteamUGCCallback
    public void onStopPlaytimeTrackingForAllItems(SteamResult steamResult) {
        logCallback("onStopPlaytimeTrackingForAllItems", steamResult);
    }

    /* JADX INFO: renamed from: a */
    public void logCallback(String str, SteamResult steamResult) {
        GameEngine.log("Got workshop callback: " + str + " (" + steamResult + ")");
    }
}
