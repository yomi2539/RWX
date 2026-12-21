package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;
import java.util.Properties;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.ac */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/ac.class */
public class InputController {
    public static AbstractC0003aj a = new DefaultInputHandler();
    public static InputHandler b = new InputHandler();
        /* JADX INFO: renamed from: c */
    public KeyBinding shootKey;
        /* JADX INFO: renamed from: d */
    public KeyBinding moveUpKey;
        /* JADX INFO: renamed from: e */
    public KeyBinding moveDownKey;
        /* JADX INFO: renamed from: f */
    public KeyBinding moveLeftKey;
        /* JADX INFO: renamed from: g */
    public KeyBinding moveRightKey;
        /* JADX INFO: renamed from: h */
    public KeyBinding aimUpKey;
        /* JADX INFO: renamed from: i */
    public KeyBinding aimDownKey;
        /* JADX INFO: renamed from: j */
    public KeyBinding aimLeftKey;
        /* JADX INFO: renamed from: k */
    public KeyBinding aimRightKey;
    public KeyBinding l = createKeyBinding("Debug Left");
    public KeyBinding m = createKeyBinding("Debug Right");
    public KeyBinding n = createDefaultKeyBinding("Camera Up");
    public KeyBinding o = createDefaultKeyBinding("Camera Down");
    public KeyBinding p = createDefaultKeyBinding("Camera Left");
    public KeyBinding q = createDefaultKeyBinding("Camera Right");
    public KeyBinding r = createDefaultKeyBinding("Zoom In");
    public KeyBinding s = createDefaultKeyBinding("Zoom Out");
    public KeyBinding t = createDefaultKeyBinding("Send Chat");
    public KeyBinding u = createDefaultKeyBinding("Send Team Chat");
    public KeyBinding v = createDefaultKeyBinding("Ping Map");
    public KeyBinding w = createDefaultKeyBinding("Show Menu");
    public KeyBinding x = createDefaultKeyBinding("Save Game");
    public KeyBinding y = createDefaultKeyBinding("Deselect units");
    public KeyBinding z = createDefaultKeyBinding("Go to notification");
    public KeyBinding A = createDefaultKeyBinding("Select Whole Army");
    public KeyBinding B = createDefaultKeyBinding("Select Command Center");
    public KeyBinding C = createDefaultKeyBinding("Cycle Builders");
    public KeyBinding D = createDefaultKeyBinding("Cycle Extractors");
    public KeyBinding E = createDefaultKeyBinding("Cycle Upgradable Fabricators");
    public KeyBinding F = createDefaultKeyBinding("Cycle Land Factories");
    public KeyBinding G = createDefaultKeyBinding("Cycle Air Factories");
    public KeyBinding H = createDefaultKeyBinding("Next Music Track");
    public AlwaysActiveKeyBinding I = createAlwaysActiveKeyBinding("Game Speed (Single player)");
    public KeyBinding J = createDefaultKeyBinding("Slower");
    public KeyBinding K = createDefaultKeyBinding("Faster");
    public KeyBinding L = createDefaultKeyBinding("Pause Game");
    public AlwaysActiveKeyBinding M = createAlwaysActiveKeyBinding("Unit Actions");
    public KeyBinding N = createDefaultKeyBinding("Attack Move");
    public KeyBinding O = createDefaultKeyBinding("Stop");
    public KeyBinding P = createDefaultKeyBinding("Guard Unit");
    public KeyBinding Q = createDefaultKeyBinding("Patrol");
    public KeyBinding R = createDefaultKeyBinding("Reclaim");
    public KeyBinding S = createDefaultKeyBinding("Action - Upgrade");
    public KeyBinding T = createDefaultKeyBinding("Action - Set Rally");
    public KeyBinding U = createKeyBinding("Debug Editor");
    public KeyBinding V = createKeyBinding("Debug Pause");
    public KeyBinding W = createKeyBinding("Debug Slow");
    public KeyBinding X = createKeyBinding("Debug HideInterface");
    public KeyBinding Y = createKeyBinding("Debug HideInterface Temp");
    public KeyBinding Z = createKeyBinding("Debug InvincibleUnits");
    public KeyBinding aa = createKeyBinding("debugPrintSelectedUnit");
    public KeyBinding ab = createKeyBinding("debugDevModeSwitch");
    public KeyBinding ac = createKeyBinding("debugAIViewSwitch");
    public KeyBinding ad = createKeyBinding("debugMapSwitch");
    public KeyBinding ae = createKeyBinding("Debug Take Screenshot");
    public KeyBinding af = createKeyBinding("Debug Take Screenshot High");
    public KeyBinding[] ag;
    public AlwaysActiveKeyBinding ah;
    public KeyBinding[] ai;
    public KeyBinding[] aj;
    public KeyBinding[] ak;
    public ArrayList<KeyBinding> al;
    Properties am;
    int an;
    int ao;

    public InputController() {
        this.n.bindKeyFromName("UP").bindKeyFromName("NUMPAD8");
        this.o.bindKeyFromName("DOWN").bindKeyFromName("NUMPAD2");
        this.p.bindKeyFromName("LEFT").bindKeyFromName("NUMPAD4");
        this.q.bindKeyFromName("RIGHT").bindKeyFromName("NUMPAD6");
        this.l.bindKeyFromName("F5");
        this.m.bindKeyFromName("F6");
        this.x.bindKeyFromName("CTRL+S");
        this.t.bindKeyFromName("ENTER").bindKeyFromName("T");
        this.u.bindKeyFromName("SHIFT+ENTER").bindKeyFromName("Y");
        this.v.bindKeyFromName("CTRL+M").bindKeyFromName("CTRL+P");
        this.w.bindKeyFromName("ESCAPE").bindKeyFromName("F10");
        this.y.bindKeyFromName("SPACE");
        this.z.bindKeyFromName("CTRL+SPACE");
        this.A.bindKeyFromName("CTRL+A");
        this.C.bindKeyFromName("CTRL+B");
        this.D.bindKeyFromName("CTRL+E");
        this.E.bindKeyFromName("CTRL+F");
        this.F.bindKeyFromName("CTRL+L");
        this.G.bindKeyFromName("CTRL+K");
        this.B.bindKeyFromName("CTRL+C");
        this.H.bindKeyFromName("CTRL+N");
        this.N.bindKeyFromName("A");
        this.L.bindKeyFromName("BREAK");
        this.O.bindKeyFromName("S");
        this.P.bindKeyFromName("G");
        this.Q.bindKeyFromName("P");
        this.S.bindKeyFromName("U");
        this.T.bindKeyFromName("R");
        this.U.bindKeyFromName("CTRL+SHIFT+E");
        this.V.bindKeyFromName("CTRL+SHIFT+P");
        this.W.bindKeyFromName("CTRL+SHIFT+S");
        this.X.bindKeyFromName("CTRL+SHIFT+H");
        this.Y.bindKeyFromName("CTRL+H");
        this.Z.bindKeyFromName("CTRL+SHIFT+I");
        this.aa.bindKeyFromName("CTRL+SHIFT+L");
        this.ab.bindKeyFromName("CTRL+SHIFT+D");
        this.ac.bindKeyFromName("SHIFT+F3");
        this.ad.bindKeyFromName("SHIFT+F4");
        this.ae.bindKeyFromName("CTRL+SHIFT+ALT+S");
        this.af.bindKeyFromName("CTRL+SHIFT+ALT+D");
        this.J.bindKeyFromName("minus").bindKeyFromName("NUMPADSUBTRACT");
        this.K.bindKeyFromName("equals").bindKeyFromName("NUMPADADD");
        int[] iArr = {54, 52, 31, 50, 30, 42, 41, 38, 39, 40, 37, 43};
        this.ag = new KeyBinding[10];
        for (int i = 0; i < this.ag.length; i++) {
            this.ag[i] = createDefaultKeyBinding("unit action " + (i + 1));
            this.ag[i].bindKey(iArr[i]);
        }
        this.ah = createAlwaysActiveKeyBinding("Unit Groups");
        this.ak = new KeyBinding[10];
        int i2 = 0;
        while (i2 < this.ak.length) {
            this.ak[i2] = createDefaultKeyBinding("create group " + (i2 + 1));
            this.ak[i2].setKeyboardBinding(getNumberKeyCode(i2 == 9 ? 0 : i2 + 1), 0, 1, false);
            i2++;
        }
        this.ai = new KeyBinding[10];
        int i3 = 0;
        while (i3 < this.ai.length) {
            this.ai[i3] = createDefaultKeyBinding("select group " + (i3 + 1));
            this.ai[i3].bindKey(getNumberKeyCode(i3 == 9 ? 0 : i3 + 1));
            i3++;
        }
        this.aj = new KeyBinding[10];
        int i4 = 0;
        while (i4 < this.aj.length) {
            this.aj[i4] = createDefaultKeyBinding("Add group to selection " + (i4 + 1));
            this.aj[i4].setKeyboardBinding(getNumberKeyCode(i4 == 9 ? 0 : i4 + 1), 0, 2, false);
            i4++;
        }
        this.am = new Properties();
        this.an = 0;
        this.ao = 0;
    }

    /* JADX INFO: renamed from: a */
    public int getNumberKeyCode(int i) {
        if (i >= 10) {
            throw new RuntimeException("number:" + i + " too high");
        }
        if (i == 0) {
            return 7;
        }
        return 8 + (i - 1);
    }

    /* JADX INFO: renamed from: a */
    public KeyBinding createKeyBinding(String str) {
        if (this.al == null) {
            this.al = new ArrayList();
        }
        KeyBinding keyBinding = new KeyBinding();
        keyBinding.name = str;
        keyBinding.isDefault = false;
        this.al.add(keyBinding);
        return keyBinding;
    }

    /* JADX INFO: renamed from: b */
    public KeyBinding createDefaultKeyBinding(String str) {
        if (this.al == null) {
            this.al = new ArrayList();
        }
        KeyBinding keyBinding = new KeyBinding();
        keyBinding.name = str;
        keyBinding.isDefault = true;
        this.al.add(keyBinding);
        return keyBinding;
    }

    /* JADX INFO: renamed from: c */
    public AlwaysActiveKeyBinding createAlwaysActiveKeyBinding(String str) {
        if (this.al == null) {
            this.al = new ArrayList();
        }
        AlwaysActiveKeyBinding alwaysActiveKeyBinding = new AlwaysActiveKeyBinding();
        alwaysActiveKeyBinding.name = str;
        alwaysActiveKeyBinding.isDefault = true;
        this.al.add(alwaysActiveKeyBinding);
        return alwaysActiveKeyBinding;
    }

    /* JADX INFO: renamed from: a */
    public void loadKeyBinding(String str, String str2) {
        String strTrim = str.toLowerCase(Locale.ENGLISH).trim();
        KeyBinding keyBinding = null;
        for (KeyBinding keyBinding2 : this.al) {
            if (keyBinding2.name != null && keyBinding2.getNormalizedName().equals(strTrim)) {
                keyBinding = keyBinding2;
            }
        }
        if (keyBinding == null) {
            GameEngine.logColored("loadKey: could not find:" + strTrim);
            return;
        }
        String[] strArrSplit = str2.split(",");
        for (int i = 0; i <= 1 && i < strArrSplit.length; i++) {
            String str3 = strArrSplit[i];
            if (!str3.equalsIgnoreCase("DEFAULT")) {
                keyBinding.bindKeyFromNameAt(str3, i);
                if (keyBinding.bindings.size() > i && keyBinding.bindings.get(i) != null) {
                    ((InputBinding) keyBinding.bindings.get(i)).isUserDefined = true;
                } else {
                    GameEngine.logWarningAndStack("out of range");
                }
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public String getBindingConfigString(KeyBinding keyBinding) {
        String str = VariableScope.nullOrMissingString;
        boolean z = true;
        for (InputBinding inputBinding : keyBinding.bindings) {
            if (z) {
                z = false;
            } else {
                str = str + ",";
            }
            if (inputBinding.isUserDefined) {
                if (inputBinding.isCleared()) {
                    str = str + "CLEARED";
                } else {
                    str = str + inputBinding.getDisplayName();
                }
            } else {
                str = str + "DEFAULT";
            }
        }
        return str;
    }

    /* JADX INFO: renamed from: a */
    public boolean isBindingConflicting(KeyBinding keyBinding, int i) {
        GameEngine gameEngine = GameEngine.getInstance();
        InputBinding inputBindingA = keyBinding.getBinding(i);
        if (inputBindingA == null) {
            return false;
        }
        ArrayList arrayList = gameEngine.inputController.al;
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            KeyBinding keyBinding2 = (KeyBinding) arrayList.get(i2);
            if (keyBinding2 != keyBinding) {
                Iterator it = keyBinding2.bindings.iterator();
                while (it.hasNext()) {
                    if (inputBindingA.matches((InputBinding) it.next())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: a */
    public void initDefaultBindings() {
        this.shootKey = createKeyBinding("shoot");
        this.moveUpKey = createKeyBinding("move up");
        this.moveDownKey = createKeyBinding("move down");
        this.moveLeftKey = createKeyBinding("move left");
        this.moveRightKey = createKeyBinding("move right");
        this.aimUpKey = createKeyBinding("aim up");
        this.aimDownKey = createKeyBinding("aim down");
        this.aimLeftKey = createKeyBinding("aim left");
        this.aimRightKey = createKeyBinding("aim right");
        this.shootKey.addKeyboardBindingFromSpec(0, "enter", -1);
        this.shootKey.addKeyboardBindingFromSpec(0, "space", -1);
        this.moveUpKey.addKeyboardBindingFromSpec(0, "w", -1);
        this.moveDownKey.addKeyboardBindingFromSpec(0, "s", -1);
        this.moveLeftKey.addKeyboardBindingFromSpec(0, "a", -1);
        this.moveRightKey.addKeyboardBindingFromSpec(0, "d", -1);
        this.aimUpKey.addKeyboardBindingFromSpec(0, "UP", -1);
        this.aimDownKey.addKeyboardBindingFromSpec(0, "DOWN", -1);
        this.aimLeftKey.addKeyboardBindingFromSpec(0, "LEFT", -1);
        this.aimRightKey.addKeyboardBindingFromSpec(0, "RIGHT", -1);
        GameEngine.log("getControllerCount:" + b.a());
        this.moveUpKey.addAxisBinding(0, 1, 0, true);
        this.moveDownKey.addAxisBinding(0, 1, 0, false);
        this.moveLeftKey.addAxisBinding(0, 1, 1, true);
        this.moveRightKey.addAxisBinding(0, 1, 1, false);
        this.aimUpKey.addAxisBinding(0, 1, 2, true);
        this.aimDownKey.addAxisBinding(0, 1, 2, false);
        this.aimLeftKey.addAxisBinding(0, 1, 3, true);
        this.aimRightKey.addAxisBinding(0, 1, 3, false);
        this.shootKey.addAxisBinding(0, 1, 4, true);
    }

    /* JADX INFO: renamed from: b */
    public void checkControllerCountChange() {
        if (b.a() != this.ao) {
            this.ao = b.a();
            GameEngine.log("Number of controllers changed, now:" + this.ao);
        }
    }

    /* JADX INFO: renamed from: d */
    public static int getKeyCodeFromName(String str) throws SlickToAndroidKeycodes.MissingKey {
        if (str.equalsIgnoreCase("CLEARED")) {
            return 0;
        }
        return SlickToAndroidKeycodes.getAndroidKeyCode(str);
    }
}
