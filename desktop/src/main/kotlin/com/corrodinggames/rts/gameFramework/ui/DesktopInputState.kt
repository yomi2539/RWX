package com.corrodinggames.rts.gameFramework.ui

internal fun GameUI.clearDesktopInputState() {
    resetMouseState()
    isMouseOverUI = false
    isInputDisabled = false
    isDraggingSelection = false
    uiScale = 0f
    lastMouseX = 0f
    lastMouseY = 0f
    interfaceRenderer.isDragging = false
}
