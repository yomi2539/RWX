package io.github.rwx.platform;

import io.github.rwx.input.MultiTouchPointerState;
import io.github.rwx.session.GameMenuController;

public interface CoreGameView {
    void pause();

    boolean isActive();

    boolean isContinuousRendering();

    boolean isRendering();

    GameMenuController getInGameMenuController();

    void onResume();

    MultiTouchPointerState getSettings();

    void onSizeChanged();

    void stopRender();
}
