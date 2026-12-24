package de.macefx.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class MaceFxClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config config = Config.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("macefx", "main"));
        KeyBinding openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.macefx.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MaceFxScreen(config));
            }
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> config.send());
    }
}
