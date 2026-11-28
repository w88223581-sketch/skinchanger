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

        // โหลดสกินหลังเกมพร้อมแล้ว (ต้องใช้ TextureManager)
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> SkinManager.loadSaved());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new SkinChangerScreen());
                }
            }
        });

        // เข้าเซิร์ฟเวอร์/โลกแล้วส่งส่วนสูงที่บันทึกไว้
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> sendHeight());
    }

    public static void sendHeight() {
        if (MinecraftClient.getInstance().player == null) return;
        if (ClientPlayNetworking.canSend(HeightPayload.ID)) {
            ClientPlayNetworking.send(new HeightPayload(Config.heightCm));
        }
    }
}
