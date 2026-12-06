package com.skinchanger;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** ฝั่งเซิร์ฟเวอร์: รับสกินจากผู้เล่น เก็บไว้ในหน่วยความจำ แล้วกระจายให้คนอื่น (ไม่เขียนลงดิสก์) */
public final class ServerSkins {
    private static final Map<UUID, byte[]> SKINS = new HashMap<>();
    private static final Map<UUID, Boolean> SLIMS = new HashMap<>();
    private static final Map<UUID, ByteArrayOutputStream> PENDING = new HashMap<>();
    private static final Map<UUID, Integer> NEXT = new HashMap<>();
    private static final Map<UUID, Integer> TOTAL = new HashMap<>();

    private static final int MAX_CHUNKS = SkinChangerMod.SHARE_MAX_BYTES / SkinChangerMod.CHUNK_SIZE + 2;

    public static void handleUp(ServerPlayerEntity player, SkinUpPayload p, MinecraftServer server) {
        UUID id = player.getUuid();
        int total = p.total();

        if (total == 0) {
            drop(id);
            SKINS.remove(id);
            SLIMS.remove(id);
            broadcastControl(server, player, id, 0, false);
            return;
        }
        if (total < 0) {
            SLIMS.put(id, p.slim());
            if (SKINS.containsKey(id)) broadcastControl(server, player, id, -1, p.slim());
            return;
        }

        if (total > MAX_CHUNKS || p.data().length > SkinChangerMod.CHUNK_SIZE) {
            drop(id);
            return;
        }
        if (p.index() == 0) {
            PENDING.put(id, new ByteArrayOutputStream());
            NEXT.put(id, 0);
            TOTAL.put(id, total);
        }
        ByteArrayOutputStream buf = PENDING.get(id);
        if (buf == null || NEXT.getOrDefault(id, -1) != p.index() || TOTAL.getOrDefault(id, -1) != total) {
            drop(id);
            return;
        }
        buf.write(p.data(), 0, p.data().length);
        NEXT.put(id, p.index() + 1);
        if (buf.size() > SkinChangerMod.SHARE_MAX_BYTES) {
            drop(id);
            return;
        }

        if (p.index() == total - 1) {
            byte[] png = buf.toByteArray();
            drop(id);
            if (!isPng(png)) return;
            SKINS.put(id, png);
            SLIMS.put(id, p.slim());
            for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
                if (other != player) sendSkin(other, id, png, p.slim());
            }
        }
    }

    public static void sendAllTo(ServerPlayerEntity joiner) {
        for (Map.Entry<UUID, byte[]> e : SKINS.entrySet()) {
            if (e.getKey().equals(joiner.getUuid())) continue;
            sendSkin(joiner, e.getKey(), e.getValue(), SLIMS.getOrDefault(e.getKey(), false));
        }
    }

    public static void onLeave(ServerPlayerEntity player, MinecraftServer server) {
        UUID id = player.getUuid();
        drop(id);
        SLIMS.remove(id);
        if (SKINS.remove(id) != null) {
            broadcastControl(server, player, id, 0, false);
        }
    }

    public static void clear() {
        SKINS.clear();
        SLIMS.clear();
        PENDING.clear();
        NEXT.clear();
        TOTAL.clear();
    }

    private static void drop(UUID id) {
        PENDING.remove(id);
        NEXT.remove(id);
        TOTAL.remove(id);
    }

    private static boolean isPng(byte[] b) {
        return b.length > 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
    }

    private static void sendSkin(ServerPlayerEntity to, UUID owner, byte[] png, boolean slim) {
        if (!ServerPlayNetworking.canSend(to, SkinDownPayload.ID)) return;
        int chunk = SkinChangerMod.CHUNK_SIZE;
        int total = (png.length + chunk - 1) / chunk;
        for (int i = 0; i < total; i++) {
            byte[] part = Arrays.copyOfRange(png, i * chunk, Math.min(png.length, (i + 1) * chunk));
            ServerPlayNetworking.send(to, new SkinDownPayload(owner, total, i, slim, part));
        }
    }

    private static void broadcastControl(MinecraftServer server, ServerPlayerEntity except, UUID owner, int total, boolean slim) {
        for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
            if (other == except) continue;
            if (!ServerPlayNetworking.canSend(other, SkinDownPayload.ID)) continue;
            ServerPlayNetworking.send(other, new SkinDownPayload(owner, total, 0, slim, new byte[0]));
        }
    }

    private ServerSkins() {}
}
