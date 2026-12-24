package com.amjad.items;

import com.amjad.items.gui.AmjadItemsScreen;
import com.amjad.items.util.ItemsConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AmjadItems implements ClientModInitializer {
    public static final String MOD_ID = "amjad_items";
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        ItemsConfig.load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.amjad_items.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.amjad_items"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) client.openScreen(new AmjadItemsScreen(null));
            }
        });
    }
}
