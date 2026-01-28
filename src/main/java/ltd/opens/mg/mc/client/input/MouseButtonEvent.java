package ltd.opens.mg.mc.client.input;

import net.minecraft.client.gui.screens.Screen;

public record MouseButtonEvent(double x, double y, ButtonInfo buttonInfo, int modifiers) {
    public record ButtonInfo(int button) {}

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
