package com.skinchanger;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;

import java.util.ArrayDeque;
import java.util.Arrays;

/** ส่งสกินของเราไปเซิร์ฟเวอร์ทีละชิ้น (ไม่เกิน 4 ชิ้นต่อ tick) */
public final class SkinSync {
    private record Up(int total, int index, boolean slim, byte[] data) {}

    private static final ArrayDeque<Up> QUEUE = new ArrayDeque<>();
    public static String warning = "";

    private static void sendNow(Up u) {
        PacketByteBuf b = PacketByteBufs.create();
        b.writeInt(u.total());
        b.writeInt(u.index());
        b.writeBoolean(u.slim());
        b.writeByteArray(u.data());
        ClientPlayNetworking.send(Net.SKIN_UP, b);
    }

    public static void tick() {
        for (int i = 0; i < 4 && !QUEUE.isEmpty(); i++) {
            if (!ClientPlayNetworking.canSend(Net.SKIN_UP)) {
                QUEUE.clear();
                return;
            }
            sendNow(QUEUE.poll());
        }
    }

    public static void reset() {
        QUEUE.clear();
    }

    private static Up clearPacket() {
        return new Up(0, 0, false, new byte[0]);
    }

    public static void uploadCurrent() {
        QUEUE.clear();
        warning = "";
        if (MinecraftClient.getInstance().player == null || !ClientPlayNetworking.canSend(Net.SKIN_UP)) return;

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
            QUEUE.add(new Up(total, i, slim, part));
        }
    }

    public static void sendSlim() {
        if (!Config.share || !SkinManager.hasSkin()) return;
        if (!ClientPlayNetworking.canSend(Net.SKIN_UP)) return;
        QUEUE.add(new Up(-1, 0, Config.isSlim(), new byte[0]));
    }

    private SkinSync() {}
}
