package com.corrodinggames.rts.java.steam;

import com.codedisaster.steamworks.SteamAPI;
import com.codedisaster.steamworks.SteamNativeHandle;
import com.codedisaster.steamworks.SteamPublishedFileID;
import com.codedisaster.steamworks.SteamRemoteStorage;
import com.codedisaster.steamworks.SteamUGC;
import com.codedisaster.steamworks.SteamUGCCallback;
import com.codedisaster.steamworks.SteamUGCQuery;
import com.codedisaster.steamworks.SteamUGCUpdateHandle;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.file.FileHelper;
import com.corrodinggames.rts.gameFramework.mod.ModInfo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

/* JADX INFO: renamed from: com.corrodinggames.rts.java.c.g */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/java/c/g.class */
public class SteamWorkshopManager {
    /* JADX INFO: renamed from: b */
    JavaSteamEngine steamEngine;
    /* JADX INFO: renamed from: d */
    SteamUGC steamUGC;
    /* JADX INFO: renamed from: e */
    ModInfo pendingCreateMod;
    /* JADX INFO: renamed from: f */
    boolean uploadingNewItem;
    /* JADX INFO: renamed from: g */
    ModInfo uploadingMod;
    /* JADX INFO: renamed from: k */
    int subscribedItemCount;
    /* JADX INFO: renamed from: a */
    boolean workshopChanged = false;
    /* JADX INFO: renamed from: h */
    ArrayList<WorkshopDownloadRequest> downloadRequests = new ArrayList();
    /* JADX INFO: renamed from: i */
    HashMap itemInfos = new HashMap();
    /* JADX INFO: renamed from: j */
    ArrayList pendingDetailQueries = new ArrayList();
    /* JADX INFO: renamed from: c */
    SteamUGCCallback ugcCallback = new SteamUGCCallbackHandler(this);

    /* JADX INFO: renamed from: e */
    private void sendPendingDetailQueries() {
        if (this.pendingDetailQueries.size() == 0) {
            return;
        }
        SteamUGCQuery steamUGCQueryCreateQueryUGCDetailsRequest = this.steamUGC.createQueryUGCDetailsRequest(this.pendingDetailQueries);
        this.pendingDetailQueries.clear();
        this.steamUGC.sendQueryUGCRequest(steamUGCQueryCreateQueryUGCDetailsRequest);
        this.steamUGC.releaseQueryUserUGCRequest(steamUGCQueryCreateQueryUGCDetailsRequest);
        SteamAPI.runCallbacks();
    }

    /* JADX INFO: renamed from: e */
    private void queueDetailQuery(SteamPublishedFileID steamPublishedFileID) {
        GameEngine.log("Adding request for workshop details: " + steamPublishedFileID);
        this.pendingDetailQueries.add(steamPublishedFileID);
    }

    /* JADX INFO: renamed from: a */
    public WorkshopItemInfo getOrCreateItemInfo(SteamPublishedFileID steamPublishedFileID) {
        WorkshopItemInfo workshopItemInfo = (WorkshopItemInfo) this.itemInfos.get(steamPublishedFileID);
        if (workshopItemInfo == null) {
            GameEngine.log("New ItemInfo: " + steamPublishedFileID);
            workshopItemInfo = new WorkshopItemInfo();
            workshopItemInfo.a = steamPublishedFileID;
            this.itemInfos.put(steamPublishedFileID, workshopItemInfo);
        }
        return workshopItemInfo;
    }

    /* JADX INFO: renamed from: b */
    public String getItemTitle(SteamPublishedFileID steamPublishedFileID) {
        WorkshopItemInfo workshopItemInfoA = getOrCreateItemInfo(steamPublishedFileID);
        if (workshopItemInfoA.b == 0 && !workshopItemInfoA.c) {
            workshopItemInfoA.b = System.currentTimeMillis();
            queueDetailQuery(steamPublishedFileID);
        }
        if (workshopItemInfoA.c) {
            GameEngine.log("Got data for: " + steamPublishedFileID + " - " + workshopItemInfoA.d);
            return workshopItemInfoA.d;
        }
        GameEngine.log("No data for: " + steamPublishedFileID);
        return null;
    }

    /* JADX INFO: renamed from: c */
    public WorkshopDownloadRequest findDownloadRequest(SteamPublishedFileID steamPublishedFileID) {
        for (WorkshopDownloadRequest workshopDownloadRequest : this.downloadRequests) {
            if (workshopDownloadRequest.a.equals(steamPublishedFileID)) {
                return workshopDownloadRequest;
            }
        }
        return null;
    }

    public SteamWorkshopManager(JavaSteamEngine javaSteamEngine) {
        this.steamEngine = javaSteamEngine;
    }

    /* JADX INFO: renamed from: a */
    public void setSteamUGC(SteamUGC steamUGC) {
        this.steamUGC = steamUGC;
    }

    /* JADX INFO: renamed from: a */
    public SteamUGCCallback getUgcCallback() {
        return this.ugcCallback;
    }

    /* JADX INFO: renamed from: a */
    public void reportMessage(ModInfo modInfo, String str, boolean z) {
        GameEngine.log("workshop: " + str);
        if (z) {
            GameEngine.getInstance().alert(str);
        }
    }

    /* JADX INFO: renamed from: a */
    public boolean validateModForUpload(ModInfo modInfo) {
        if (modInfo.title == null) {
            reportMessage(modInfo, "A title is required in the file 'mod-info.txt'", true);
            return false;
        }
        if (!modInfo.dataRefreshed) {
            reportMessage(modInfo, "Please add and setup the file 'mod-info.txt' to this mod before uploading", true);
            return false;
        }
        String thumbnail = modInfo.getThumbnail();
        if (thumbnail != null && !FileHelper.fileExists(thumbnail)) {
            reportMessage(modInfo, "Could not find thumbnail file: " + thumbnail + " referenced mod-info.txt", true);
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: b */
    public void publishMod(ModInfo modInfo) {
        if (this.pendingCreateMod != null) {
            reportMessage(modInfo, "A mod is already pending publishing", false);
            return;
        }
        if (modInfo.steamId != 0) {
            reportMessage(modInfo, "This mod has already been published", false);
            return;
        }
        if (!validateModForUpload(modInfo)) {
            return;
        }
        if (!modInfo.setSteamId(0L)) {
            reportMessage(modInfo, "Failed to write metadata to mod, check file permissions", true);
            return;
        }
        this.pendingCreateMod = modInfo;
        this.steamUGC.createItem(this.steamEngine.j.getAppID(), SteamRemoteStorage.WorkshopFileType.Community);
    }

    /* JADX INFO: renamed from: a */
    public void uploadMod(ModInfo modInfo, boolean z, String str) {
        if (!validateModForUpload(modInfo)) {
            return;
        }
        SteamUGCUpdateHandle steamUGCUpdateHandleStartItemUpdate = this.steamUGC.startItemUpdate(this.steamEngine.j.getAppID(), new SteamPublishedFileID(modInfo.steamId));
        if (z) {
            if (modInfo.title != null) {
                this.steamUGC.setItemTitle(steamUGCUpdateHandleStartItemUpdate, modInfo.title);
            }
            if (modInfo.description != null) {
                this.steamUGC.setItemDescription(steamUGCUpdateHandleStartItemUpdate, modInfo.description);
            }
        }
        if (z) {
            this.steamUGC.setItemVisibility(steamUGCUpdateHandleStartItemUpdate, SteamRemoteStorage.PublishedFileVisibility.Public);
        }
        String thumbnail = modInfo.getThumbnail();
        if (thumbnail != null) {
            this.steamUGC.setItemPreview(steamUGCUpdateHandleStartItemUpdate, thumbnail);
        }
        String modInfoValue = modInfo.getModInfoValue("tags");
        if (modInfoValue != null) {
            String[] strArrSplit = modInfoValue.split(",");
            for (int i = 0; i < strArrSplit.length; i++) {
                strArrSplit[i] = strArrSplit[i].trim();
                GameEngine.log("Adding tag:" + strArrSplit[i]);
            }
            this.steamUGC.setItemTags(steamUGCUpdateHandleStartItemUpdate, strArrSplit);
        }
        String absolutePath = modInfo.getAbsolutePath();
        GameEngine.log("convertedAbsolutePath:" + absolutePath);
        this.steamUGC.setItemContent(steamUGCUpdateHandleStartItemUpdate, absolutePath);
        modInfo.firstWarning = "Uploading to workshop";
        this.uploadingNewItem = z;
        this.uploadingMod = modInfo;
        this.steamUGC.submitItemUpdate(steamUGCUpdateHandleStartItemUpdate, str);
        GameEngine.log("submitted item update for:" + modInfo.steamId);
    }

    /* JADX INFO: renamed from: b */
    public void showWorkshop() {
        this.steamEngine.c.activateGameOverlayToWebPage("http://steamcommunity.com/workshop/browse/?appid=" + this.steamEngine.j.getAppID());
    }

    /* JADX INFO: renamed from: c */
    public void showWorkshopMod(ModInfo modInfo) {
        this.steamEngine.c.activateGameOverlayToWebPage("steam://url/CommunityFilePage/" + modInfo.steamId);
    }

    /* JADX INFO: renamed from: d */
    public long getNativeHandle(SteamPublishedFileID steamPublishedFileID) {
        return SteamNativeHandle.getNativeHandle(steamPublishedFileID);
    }

    /* JADX INFO: renamed from: c */
    public void refreshSubscribedItems() throws IOException {
        if (this.workshopChanged) {
            this.workshopChanged = false;
            GameEngine.getInstance().modManager.triggerStatisticsUpdate();
        }
        int numSubscribedItems = this.steamUGC.getNumSubscribedItems();
        if (numSubscribedItems != this.subscribedItemCount) {
            GameEngine.log("Number of subscribed items changed from: " + this.subscribedItemCount + " to: " + numSubscribedItems);
            this.subscribedItemCount = numSubscribedItems;
            GameEngine.getInstance();
            loadWorkshopMods();
            this.workshopChanged = true;
        }
    }

    /* JADX INFO: renamed from: d */
    public void loadWorkshopMods() throws IOException {
        String strB;
        GameEngine gameEngine = GameEngine.getInstance();
        SteamAPI.runCallbacks();
        GameEngine.log("--------------");
        GameEngine.log("Steam: loadWorkshopMods");
        int numSubscribedItems = this.steamUGC.getNumSubscribedItems();
        this.subscribedItemCount = numSubscribedItems;
        SteamPublishedFileID[] steamPublishedFileIDArr = new SteamPublishedFileID[numSubscribedItems];
        this.steamUGC.getSubscribedItems(steamPublishedFileIDArr);
        for (SteamPublishedFileID steamPublishedFileID : steamPublishedFileIDArr) {
            Collection<SteamUGC.ItemState> itemState = this.steamUGC.getItemState(steamPublishedFileID);
            long jD = getNativeHandle(steamPublishedFileID);
            boolean z = false;
            boolean z2 = false;
            boolean z3 = false;
            boolean z4 = false;
            boolean z5 = false;
            String str = null;
            for (SteamUGC.ItemState itemState2 : itemState) {
                if (itemState2 != SteamUGC.ItemState.None) {
                    if (str == null) {
                        str = VariableScope.nullOrMissingString + itemState2;
                    } else {
                        str = str + ", " + itemState2;
                    }
                    if (itemState2 == SteamUGC.ItemState.Downloading) {
                        z2 = true;
                    }
                    if (itemState2 == SteamUGC.ItemState.DownloadPending) {
                        z2 = true;
                        z3 = true;
                    }
                    if (itemState2 == SteamUGC.ItemState.Installed) {
                        z = true;
                    }
                    if (itemState2 == SteamUGC.ItemState.NeedsUpdate) {
                        z4 = true;
                    }
                    if (itemState2 == SteamUGC.ItemState.Subscribed) {
                        z5 = true;
                    }
                }
            }
            GameEngine.log("Found workshop item " + jD + " with state: " + str + VariableScope.nullOrMissingString);
            String str2 = "sw" + jD;
            String str3 = "(Workshop item - " + jD + ")";
            if (!z && (strB = getItemTitle(steamPublishedFileID)) != null) {
                str3 = strB;
            }
            String folder = null;
            String str4 = null;
            if (!z5) {
                GameEngine.log("Skipping: " + jD + " as it is not subscribed");
            } else {
                if (z) {
                    SteamUGC.ItemInstallInfo itemInstallInfo = new SteamUGC.ItemInstallInfo();
                    this.steamUGC.getItemInstallInfo(steamPublishedFileID, itemInstallInfo);
                    folder = itemInstallInfo.getFolder();
                    GameEngine.log(" Installed at: " + folder);
                } else {
                    GameEngine.log(" Not installed");
                    str4 = "Not installed.";
                    if (z4) {
                        str4 = "Update needed..";
                    }
                    if (z3) {
                        str4 = "Download pending in steam...";
                    } else if (z2) {
                        str4 = "Steam is downloading files..";
                        final SteamUGC.ItemDownloadInfo itemDownloadInfo = new SteamUGC.ItemDownloadInfo();
                        if (this.steamUGC.getItemDownloadInfo(steamPublishedFileID, new SteamUGC.ItemDownloadInfo())) {
                            str4 = str4 + " " + Utility.formatNumberWithTwoDecimals((itemDownloadInfo.getBytesDownloaded() / (double)itemDownloadInfo.getBytesTotal()) * 100.0d) + "%";
                        }
                    }
                }
                int i = 0;
                if (!z) {
                    i = -1;
                }
                ModInfo modInfoAddOrUpdateMod = gameEngine.modManager.addOrUpdateMod(str2, str2, folder, str2, true, true, false, i);
                if (modInfoAddOrUpdateMod.title == null) {
                    modInfoAddOrUpdateMod.name = str3;
                }
                if (str4 == null && z4) {
                    if (z3) {
                        str4 = "An update is pending download in Steam.";
                    } else if (z3) {
                        str4 = "An update is downloading...";
                    } else {
                        str4 = "An update is available.";
                    }
                }
                modInfoAddOrUpdateMod.otherErrors = str4;
                if ((!z || z4) && (!z2 || z3)) {
                    GameEngine.log("Queuing download on: " + steamPublishedFileID);
                    this.steamUGC.downloadItem(steamPublishedFileID, false);
                }
            }
        }
        sendPendingDetailQueries();
    }
}
