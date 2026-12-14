package io.github.rwx.input;

import com.corrodinggames.rts.gameFramework.GameEngine;

/* JADX INFO: renamed from: com.corrodinggames.rts.appFramework.m */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/appFramework/m.class */
public class MultiTouchPointerState {
    private static final boolean DEBUG_SLICK_MENU = "1".equals(System.getenv("RWX_DEBUG_SLICK_MENU"));

    private int numPointers;

    private float[] x = new float[10];

    private float[] y = new float[10];

    private float[] pressure = new float[10];

    private int[] pointerIds = new int[10];

    private float startX;

    private float startY;

    private float startPressure;

    private float distX;

    private float distY;

    private boolean isDown;

    private boolean isMultiTouch;

    private boolean wasDown;

    private int lastNumPointers;

    private boolean isDragging;

    private boolean isPinching;

    private boolean isRotating;

    private int historyCount;

    private boolean releaseButtonPendingClear;

    /**
     * 键鼠模式下「本次释放的按钮编号」，由 updateState() 延迟一帧清除。
     * -1 表示没有待清除的鼠标释放（触屏路径或已处理完毕）。
     */
    private int pendingReleaseButtonCode = -1;

    public MultiTouchPointerState() {
        for (int i = 0; i < this.x.length; i++) {
            this.x[i] = 40.0f;
        }
        for (int i2 = 0; i2 < this.y.length; i2++) {
            this.y[i2] = 40.0f;
        }
    }

    public int getLastNumPointers() {
        return this.lastNumPointers;
    }

    public boolean wasDown() {
        return this.wasDown;
    }

    public void updateState() {
        boolean previousWasDown = this.wasDown;
        this.wasDown = this.isDown;
        this.lastNumPointers = this.numPointers;
        if (!this.isDown && this.releaseButtonPendingClear && !previousWasDown) {
            if (this.pendingReleaseButtonCode > 0) {
                // 键鼠模式：只清本次释放的按钮槽位，保留仍按着的其它键
                // （例如「左键按住 + 右键点击」时不能把左键一起清掉）。
                int slot = this.pendingReleaseButtonCode;
                if (slot < MultiTouchController.pointerIndices.length) {
                    MultiTouchController.pointerIndices[slot] = -1;
                }
                MultiTouchController.pointerIndices[0] = firstActiveButtonCode();
                this.pendingReleaseButtonCode = -1;
            } else {
                // 触屏 / 旧路径：维持基线的全量清除语义
                for (int i = 0; i < MultiTouchController.pointerIndices.length; i++) {
                    MultiTouchController.pointerIndices[i] = -1;
                }
            }
            this.releaseButtonPendingClear = false;
        }
        if (DEBUG_SLICK_MENU && (this.isDown || this.wasDown || previousWasDown || this.lastNumPointers != 0 || this.numPointers != 0 || this.releaseButtonPendingClear)) {
            GameEngine.log("RWX_DEBUG_SLICK_MENU pointer.updateState previousWasDown=" + previousWasDown
                    + " wasDown=" + this.wasDown
                    + " isDown=" + this.isDown
                    + " numPointers=" + this.numPointers
                    + " lastNumPointers=" + this.lastNumPointers
                    + " releasePendingClear=" + this.releaseButtonPendingClear
                    + " x0=" + this.x[0]
                    + " y0=" + this.y[0]
                    + " pointer0=" + MultiTouchController.pointerIndices[0]);
        }
    }

    public void setStart(float f, float f2) {
        this.x[0] = f;
        this.y[0] = f2;
        // 键鼠模式下按钮编号占用同号槽位（pointerIndices[1..3]），引擎会用
        // getTouchX(findTouchPointerIndex(buttonCode)) 读取该槽位的坐标。
        // 移动事件必须同步这些槽位，否则拖动时框选终点停留在按下位置。
        syncActiveButtonSlots(f, f2);
        this.startX = this.x[0];
        this.startY = this.y[0];
        this.distY = 0.0f;
        this.distX = 0.0f;
    }

    /**
     * 把当前指针坐标同步到所有"按钮按下"槽位。
     *
     * 引擎的 GameEngine.findTouchPointerIndex(buttonCode) 返回 pointerIndices
     * 中的槽位下标，随后 GameInterfaceRenderer / GameUI 会用同一个下标去
     * getTouchX(slot) / getTouchY(slot) 取坐标。因此槽位编号与坐标数组下标
     * 必须保持同一套语义：写 pointerIndices[slot] 的同时也要写 x[slot]/y[slot]。
     *
     * 反编译基线里 processEvent 只把按钮编号写进 pointerIndices[0]，坐标也只写
     * x[0]/y[0]，两者恰好一致；改成多键槽位后若漏掉坐标同步，
     * getTouchX(1)/getTouchX(2) 会一直返回构造时的默认值 40.0f，导致
     * 点选/框选/右键指令全部落在错误位置。
     */
    private void syncActiveButtonSlots(float f, float f2) {
        if (!GameEngine.isMouseInputMode()) {
            return;
        }
        int[] indices = MultiTouchController.pointerIndices;
        int limit = Math.min(Math.min(indices.length, this.x.length), this.y.length);
        // 槽位 0 专用于当前指针坐标，不参与按钮记录
        for (int slot = 1; slot < limit; slot++) {
            if (indices[slot] > 0) {
                this.x[slot] = f;
                this.y[slot] = f2;
            }
        }
    }

    public void processEvent(float f, float f2, boolean z, int i) {
        this.historyCount = 0;
        this.numPointers = z ? 1 : 0;
        // -----------------------------------------------------------------
        // 鼠标多键支持
        //
        // 原实现每次调用都清空整个 pointerIndices，再只写 [0]。
        // 这带来两个问题：
        //  · GameEngine.isMouseButtonPressed(1|2|3) 依赖该数组匹配按钮编号，
        //    清空后其它按键立即"松开"
        //  · 鼠标移动走 movePointer()→setStart()，本身不清数组，
        //    但按键事件与移动事件交替到达时会互相覆盖
        //
        // 现在改为：按按钮编号维护槽位，按下写入、松开只清除对应槽位，
        // 使"左键按住 + 右键点击"这类组合操作能被正确识别。
        // -----------------------------------------------------------------
        if (!GameEngine.isMouseInputMode()) {
            // 非键鼠模式完全保持原有语义：清空数组，仅在 i != -1 时写 [0]。
            // 这样纯触屏用户的既有行为零变化。
            for (int k = 0; k < MultiTouchController.pointerIndices.length; k++) {
                MultiTouchController.pointerIndices[k] = -1;
            }
            if (i != -1) {
                MultiTouchController.pointerIndices[0] = i;
            }
        } else if (i != -1 && i > 0 && i <= MultiTouchController.pointerIndices.length) {
            // -------------------------------------------------------------
            // 按钮编号 i 直接落在**同号槽位**（1→[1]、2→[2]、3→[3]），
            // 使"左键按住 + 右键点击"这类组合操作能被正确识别。
            //
            // 同时把"当前主键"镜像到槽位 0：反编译层大量使用
            // getTouchPointerId(0)（GameUI.lastTouchCount）与
            // findTouchPointerIndex(code)，基线实现就是只在 [0] 写按钮编号。
            // pointerIndices[] 与坐标数组 x[]/y[] 是两个独立数组，
            // 因此 [0] 记主键与 x[0]/y[0] 记当前指针坐标并不冲突。
            // 不镜像会让 lastTouchCount 恒为 -1，误触发"拖拽即平移视角"分支。
            // -------------------------------------------------------------
            int slot = i;
            if (slot >= MultiTouchController.pointerIndices.length) {
                slot = MultiTouchController.pointerIndices.length - 1;
            }
            if (z) {
                MultiTouchController.pointerIndices[slot] = i;
                MultiTouchController.pointerIndices[0] = i;
                this.pendingReleaseButtonCode = -1;
            } else {
                // -------------------------------------------------------------
                // 关键：松开帧**不立即清空按键槽位**。
                //
                // 反编译基线的 processEvent 在松开时仍把按钮编号写回
                // pointerIndices[0]，并靠 updateState() 的
                // releaseButtonPendingClear 延迟一帧才真正清除。
                //
                // GameUI.handleTouchGestures 的指令判定发生在「松开后的下一帧」
                // （isTouchDown() 变 false、isSelectionBoxActive 变 true），
                // 那一帧必须还能通过 isMouseButtonPressed(code) 读到本次释放的键，
                // 才能正确设置 z3（左键点选/双击）与 z4（右键下令）。
                //
                // 11.7 曾在这里立即把槽位置 -1，导致判定帧 z3/z4 恒 false：
                // 右键单击、双击、左键点选全部失效；只有走拖拽路径的框选
                // 不依赖 z3/z4，所以仍能工作 —— 与真机实测完全吻合。
                // -------------------------------------------------------------
                MultiTouchController.pointerIndices[0] = i;
                this.pendingReleaseButtonCode = i;
            }
        } else if (i == -1 && !z) {
            // 显式释放全部按键（ACTION_CANCEL / HOVER_EXIT / clearInputState）
            for (int k = 0; k < MultiTouchController.pointerIndices.length; k++) {
                MultiTouchController.pointerIndices[k] = -1;
            }
            this.pendingReleaseButtonCode = -1;
        }
        this.releaseButtonPendingClear = !z && i != -1;
        this.x[0] = f;
        this.y[0] = f2;
        // pointerIndices 已在上方更新，这里把坐标同步到新按下的按钮槽位，
        // 保证 findTouchPointerIndex(code) -> getTouchX(slot) 读到本次事件坐标。
        syncActiveButtonSlots(f, f2);
        this.pressure[0] = 0.0f;
        this.pointerIds[0] = z ? i : -1;
        // -----------------------------------------------------------------
        // isDown 必须**只反映本次事件**，不能混入"其它键还按着"。
        //
        // 曾经写成 `z || hasAnyButtonDown()`，后果很严重：
        // 右键松开时 z=false，但左键槽位若仍有残留，hasAnyButtonDown() 为 true，
        // 于是 isDown 保持 true → wasDown 不翻转 → GameEngine.isTouchDown() 永不结束，
        // 引擎会认为"鼠标一直按着"，表现为：
        //   · 双击判定失效（touchStartTime 不重置）
        //   · 右键指令不触发
        //   · 右键长按拖不动视角（中心点被持续按住逻辑吃掉）
        //
        // 多键并存由 pointerIndices 表达即可（isMouseButtonPressed 会直接查它），
        // 不需要污染 isDown 这个"当前是否按下"的开关。
        // -----------------------------------------------------------------
        this.isDown = z;
        this.isMultiTouch = false;
        if (this.isDown) {
            this.wasDown = this.isDown;
        }
        if (this.numPointers > 0) {
            this.lastNumPointers = this.numPointers;
        }
        this.startX = this.x[0];
        this.startY = this.y[0];
        this.startPressure = this.pressure[0];
        this.distY = 0.0f;
        this.distX = 0.0f;
        this.isRotating = false;
        this.isPinching = false;
        this.isDragging = false;
        if (DEBUG_SLICK_MENU) {
            GameEngine.log("RWX_DEBUG_SLICK_MENU pointer.processEvent x=" + f
                    + " y=" + f2
                    + " down=" + z
                    + " pointerId=" + i
                    + " wasDown=" + this.wasDown
                    + " numPointers=" + this.numPointers
                    + " lastNumPointers=" + this.lastNumPointers
                    + " releasePendingClear=" + this.releaseButtonPendingClear
                    + " pointer0=" + MultiTouchController.pointerIndices[0]);
        }
    }

    /** 返回仍在按下的第一个按钮编号；全部松开时为 -1。 */
    private static int firstActiveButtonCode() {
        int[] indices = MultiTouchController.pointerIndices;
        for (int slot = 1; slot < indices.length; slot++) {
            if (indices[slot] > 0) {
                return indices[slot];
            }
        }
        return -1;
    }

    /** 当前是否有任一鼠标按键处于按下状态。 */
    private boolean hasAnyButtonDown() {
        for (int idx : MultiTouchController.pointerIndices) {
            if (idx > 0) {
                return true;
            }
        }
        return false;
    }

    public void processTouchSnapshot(float[] pointerX, float[] pointerY, int count, boolean down, int buttonState) {
        int pointerCount = Math.max(0, Math.min(count, this.x.length));
        this.historyCount = 0;
        this.numPointers = pointerCount;
        // 触屏快照不参与鼠标按钮的延迟清除，避免残留的鼠标释放码误清槽位。
        this.pendingReleaseButtonCode = -1;
        // 纯触屏会话（未进入键鼠模式）保持原有行为：无条件清空按键位。
        // 只有键鼠模式才需要"保护"鼠标按键，避免触摸快照把它覆盖掉。
        // 这样触摸用户的既有行为完全不受影响。
        boolean preserveMouseButtons = GameEngine.isMouseInputMode() && buttonState == 0
                && this.hasAnyButtonDown();
        if (!preserveMouseButtons) {
            for (int i = 0; i < MultiTouchController.pointerIndices.length; i++) {
                MultiTouchController.pointerIndices[i] = -1;
            }
        }
        for (int i = 0; i < pointerCount; i++) {
            this.x[i] = pointerX[i];
            this.y[i] = pointerY[i];
            this.pressure[i] = 0.0f;
            this.pointerIds[i] = -1;
            // MotionEvent.getButtonState() 返回的是 **位掩码**
            // (BUTTON_PRIMARY=1, BUTTON_SECONDARY=2, BUTTON_TERTIARY=4)，
            // 而引擎的 isMouseButtonPressed() 期望的是 **按钮编号** (1=左, 2=右, 3=中)。
            // 原实现把掩码直接写进槽位，导致：
            //   · 右键(2) 恰好与编号相同而"碰巧"可用
            //   · 中键(4) 永远匹配不到 1/2/3，中键彻底失效
            //   · 多键并发(3) 会把槽位写成 3，被误判为中键
            // 这里改为按位拆解，逐键占用独立槽位；无按键时保持 -1。
            int mapped = buttonCodeToPointerId(buttonState, i);
            if (mapped != -1) {
                MultiTouchController.pointerIndices[i] = mapped;
            }
        }
        this.releaseButtonPendingClear = !down && buttonState != 0;
        this.isDown = down;
        this.isMultiTouch = pointerCount > 1;
        if (down) {
            this.wasDown = true;
        }
        if (pointerCount > 0) {
            this.lastNumPointers = pointerCount;
        }
        this.distY = 0.0f;
        this.distX = 0.0f;
        this.isRotating = false;
        this.isPinching = false;
        this.isDragging = false;
    }

    /**
     * 把位掩码形式的 buttonState 映射为引擎使用的按钮编号。
     *
     * @param buttonState MotionEvent 的按键位掩码（触屏通常为 0）
     * @param slot        当前指针槽位，用于让多个按键落到不同槽位
     * @return 1=左键, 2=右键, 3=中键；无按键时为 -1
     */
    private static int buttonCodeToPointerId(int buttonState, int slot) {
        if (buttonState == 0) {
            return -1;
        }
        // 单键直接返回对应编号（保持与原引擎语义一致）
        if (buttonState == 1) {
            return 1;
        }
        if (buttonState == 2) {
            return 2;
        }
        if (buttonState == 4) {
            return 3;
        }
        // 多键并发：按槽位轮流分配，保证每个按键都能被 findTouchPointerIndex 找到
        int[] ordered = new int[]{1, 2, 3};
        int activeIndex = 0;
        int wanted = 0;
        // 找出第 slot 个被按下的键
        for (int code : ordered) {
            boolean pressed = (code == 1 && (buttonState & 1) != 0)
                    || (code == 2 && (buttonState & 2) != 0)
                    || (code == 3 && (buttonState & 4) != 0);
            if (pressed) {
                if (activeIndex == slot) {
                    wanted = code;
                    break;
                }
                activeIndex++;
            }
        }
        return wanted == 0 ? -1 : wanted;
    }

    public float[] getX() {
        return this.x;
    }

    public int[] getPointerIndices() {
        return MultiTouchController.pointerIndices;
    }

    public float[] getY() {
        return this.y;
    }
}
