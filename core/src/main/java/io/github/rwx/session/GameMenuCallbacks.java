package io.github.rwx.session;

public interface GameMenuCallbacks {
    GameMenuCallbacks SESSION_EVENTS = new GameMenuCallbacks() {
        @Override
        public void requestSettings() {
            SessionEventQueue.requestInGameSettings();
        }

        @Override
        public void requestSave() {
            SessionEventQueue.requestInGameSave();
        }

        @Override
        public void requestExportMap() {
            SessionEventQueue.requestInGameExportMap();
        }

        @Override
        public void requestChat(boolean teamOnly) {
            SessionEventQueue.requestInGameChat(teamOnly);
        }

        @Override
        public void requestPlayerList() {
            SessionEventQueue.requestInGamePlayerList();
        }

        @Override
        public void requestSurrender() {
            SessionEventQueue.requestInGameSurrender();
        }

        @Override
        public void requestExit() {
            SessionEventQueue.requestInGameExit();
        }

        @Override
        public void requestBattleRoomRefresh() {
            SessionEventQueue.requestBattleRoomRefresh();
        }

        @Override
        public void requestReturnToBattleRoom() {
            SessionEventQueue.requestInGameReturnToBattleRoom();
        }
    };

    void requestSettings();

    void requestSave();

    void requestExportMap();

    void requestChat(boolean teamOnly);

    void requestPlayerList();

    void requestSurrender();

    void requestExit();

    void requestBattleRoomRefresh();

    void requestReturnToBattleRoom();
}
