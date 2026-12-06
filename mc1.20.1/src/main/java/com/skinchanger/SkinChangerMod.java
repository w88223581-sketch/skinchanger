package com.skinchanger;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkinChangerMod implements ModInitializer {
    public static final String MOD_ID = "skinchanger";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final float MIN_CM = 120f;
    public static final float MAX_CM = 200f;
    /** ผู้เล่นปกติสูง 1.8 บล็อก = 180 ซม. */
    public static final float BASE_CM = 180f;

    /** ขนาดไฟล์สกินสูงสุดที่แชร์ได้ และขนาดต่อชิ้นของแพ็กเก็ต (ต้องไม่เกิน 32 KB) */
    public static final int SHARE_MAX_BYTES = 6 * 1024 * 1024;
    public static final int CHUNK_SIZE = 30000;

    @Override
    public void onInitialize() {
        LOGGER.info("Skin Changer by Sakiee - All Rights Reserved");

        // ตัวรับแพ็กเก็ตทำงานบน network thread จึงต้องอ่านข้อมูลให้เสร็จก่อนแล้วค่อยส่งไปทำบน server thread
        ServerPlayNetworking.registerGlobalReceiver(Net.HEIGHT, (server, player, handler, buf, sender) -> {
            float cm = buf.readFloat();
            server.execute(() -> Heights.apply(player, cm));
        });

        ServerPlayNetworking.registerGlobalReceiver(Net.SKIN_UP, (server, player, handler, buf, sender) -> {
            int total = buf.readInt();
            int index = buf.readInt();
            boolean slim = buf.readBoolean();
            byte[] data = buf.readByteArray();
            server.execute(() -> ServerSkins.handleUp(player, total, index, slim, data, server));
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ServerSkins.sendAllTo(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                ServerSkins.onLeave(handler.player, server));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerSkins.clear());
    }
}
