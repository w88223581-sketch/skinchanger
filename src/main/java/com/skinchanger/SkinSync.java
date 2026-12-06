package com.skinchanger;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayDeque;
import java.util.Arrays;

/** ส่งสกินของเราไปเซิร์ฟเวอร์ทีละชิ้น (ไม่เกิน 4 ชิ้นต่อ tick) */
public final class SkinSync {
    private static final ArrayDeque<SkinUpPayload> QUEUE = new ArrayDeque<>();
    public static String warning = "";

    public static void tick() {
        for (int i = 0; i < 4 && !QUEUE.isEmpty(); i++) {
            if (!ClientPlayNetworking.canSend(SkinUpPayload.ID)) {
                QUEUE.clear();
                return;
            }
            ClientPlayNetworking.send(QUEUE.poll());
        }
    }

    public static void reset() {
        QUEUE.clear();
    }

    private static SkinUpPayload clearPacket() {
        return new SkinUpPayload(0, 0, false, new byte[0]);
    }

    public static void uploadCurrent() {
        QUEUE.clear();
        warning = "";
        if (MinecraftClient.getInstance().player == null || !ClientPlayNetworking.canSend(SkinUpPayload.ID)) return;

        byte[] bytes = SkinManager.currentBytes();
        if (!Config.share || bytes == null) {
            QUEUE.add(clearPacket());
            return;
        }
        if (bytes.length > SkinChangerMod.SHARE_MAX_BYTES) {
            warning = "ไฟล์สกินใหญ่เกิน 6 MB จึงแชร์ให้คนอื่นเห็นไม่ได้";
            QUEUE.add(clearPacket());
            return;
        }
        int chunk = SkinChangerMod.CHUNK_SIZE;
        int total = (bytes.length + chunk - 1) / chunk;
        boolean slim = Config.isSlim();
        for (int i = 0; i < total; i++) {
            byte[] part = Arrays.copyOfRange(bytes, i * chunk, Math.min(bytes.length, (i + 1) * chunk));
            QUEUE.add(new SkinUpPayload(total, i, slim, part));
        }
    }

    public static void sendSlim() {
        if (!Config.share || !SkinManager.hasSkin()) return;
        if (!ClientPlayNetworking.canSend(SkinUpPayload.ID)) return;
        QUEUE.add(new SkinUpPayload(-1, 0, Config.isSlim(), new byte[0]));
    }

    private SkinSync() {}
}
