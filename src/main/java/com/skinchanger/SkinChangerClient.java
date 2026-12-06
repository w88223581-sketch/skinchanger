package com.skinchanger;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SkinChangerClient implements ClientModInitializer {
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skinchanger.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.skinchanger"));

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> SkinManager.loadSaved());

        ClientPlayNetworking.registerGlobalReceiver(SkinDownPayload.ID,
                (payload, context) -> RemoteSkins.handle(payload));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new SkinChangerScreen());
                }
            }
            SkinSync.tick();
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            sendHeight();
            SkinSync.uploadCurrent();
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            RemoteSkins.clearAll();
            SkinSync.reset();
        });
    }

    public static void sendHeight() {
        if (MinecraftClient.getInstance().player == null) return;
        if (ClientPlayNetworking.canSend(HeightPayload.ID)) {
            ClientPlayNetworking.send(new HeightPayload(Config.heightCm));
        }
    }
}
