package ltd.opens.mg.mc;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import ltd.opens.mg.mc.client.gui.screens.BlueprintWorkbenchScreen;
import ltd.opens.mg.mc.client.gui.screens.BlueprintSelectionScreen;
import ltd.opens.mg.mc.client.gui.screens.AboutScreen;
import ltd.opens.mg.mc.core.registry.MGMCRegistries;
import org.lwjgl.glfw.GLFW;
import com.mojang.blaze3d.platform.InputConstants;
import ltd.opens.mg.mc.network.MGMCNetwork;

public class MaingraphforMCClient implements ClientModInitializer {
    public static final String KEY_CATEGORY_MGMC = "key.categories.mgmc.main";

    public static final KeyMapping BLUEPRINT_KEY = new KeyMapping(
        "key.mgmc.open_blueprint",
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_M,
        KEY_CATEGORY_MGMC
    );

    @Override
    public void onInitializeClient() {
        MGMCNetwork.registerClient();
        KeyBindingHelper.registerKeyBinding(BLUEPRINT_KEY);
        
        MenuScreens.register(MGMCRegistries.BLUEPRINT_WORKBENCH_MENU, BlueprintWorkbenchScreen::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (BLUEPRINT_KEY.consumeClick()) {
                handleBlueprintKey();
            }
        });
    }

    private void handleBlueprintKey() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            // Main Menu - Global Mode
            mc.setScreen(new BlueprintSelectionScreen());
        } else if (mc.player != null && mc.player.isCreative()) {
            // In Game - Server Mode (Local or Remote)
            mc.setScreen(new BlueprintSelectionScreen());
        } else if (mc.level != null) {
            mc.setScreen(new AboutScreen(null));
        }
    }
}
