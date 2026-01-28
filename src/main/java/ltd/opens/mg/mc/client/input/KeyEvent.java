package ltd.opens.mg.mc.client.input;

import net.minecraft.client.gui.screens.Screen;

public record KeyEvent(int key, int scanCode, int modifiers) {
    public boolean hasShiftDown() {
        return Screen.hasShiftDown();
    }

    public boolean hasControlDown() {
        return Screen.hasControlDown();
    }

    public boolean hasAltDown() {
        return Screen.hasAltDown();
    }
}
