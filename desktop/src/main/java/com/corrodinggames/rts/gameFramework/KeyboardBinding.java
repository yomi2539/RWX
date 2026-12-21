package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.ag */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/ag.class */
public class KeyboardBinding extends InputBinding {
    /* JADX INFO: renamed from: e */
    int keyCode;

    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: a */
    public boolean matches(InputBinding inputBinding) {
        if (!(inputBinding instanceof KeyboardBinding) || this.keyCode != ((KeyboardBinding) inputBinding).keyCode) {
            return false;
        }
        return super.matches(inputBinding);
    }

    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: a */
    public boolean isJustPressed() {
        if (InputController.b.a(this.keyCode, this.modifierFlags, false)) {
            if (!this.isPressed) {
                this.isPressed = true;
                return true;
            }
            return false;
        }
        if (InputController.b.a(this.keyCode, this.modifierFlags, true)) {
            this.isPressed = true;
            return false;
        }
        if (this.isPressed) {
            this.isPressed = false;
            return false;
        }
        return false;
    }

    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: b */
    public boolean isPressed() {
        return InputController.b.a(this.keyCode, this.modifierFlags, false);
    }

    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: c */
    public String getDisplayName() {
        if (this.keyCode == 0) {
            return VariableScope.nullOrMissingString;
        }
        return InputController.b.c(this.keyCode, this.modifierFlags);
    }

    @Override // com.corrodinggames.rts.gameFramework.InputBinding
    /* JADX INFO: renamed from: d */
    public boolean isCleared() {
        if (this.keyCode == 0) {
            return true;
        }
        return false;
    }
}
