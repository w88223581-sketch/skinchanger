package com.skinchanger;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** สกินของผู้เล่นคนอื่นที่ได้รับจากเซิร์ฟเวอร์ (ฝั่งไคลเอนต์) */
public final class RemoteSkins {
    private static final Map<UUID, Identifier> TEX = new HashMap<>();
    private static final Map<UUID, Boolean> SLIM = new HashMap<>();
    private static final Map<UUID, ByteArrayOutputStream> PENDING = new HashMap<>();
    private static final Map<UUID, Integer> NEXT = new HashMap<>();
    private static final Map<UUID, Integer> TOTAL = new HashMap<>();

    public static Identifier texture(UUID id) {
        return TEX.get(id);
    }

    public static Boolean slim(UUID id) {
        return SLIM.get(id);
    }

    /** เรียกจาก client thread เท่านั้น */
    public static void handle(UUID id, int total, int index, boolean slim, byte[] data) {
        if (total == 0) {
            remove(id);
            return;
        }
        if (total < 0) {
            SLIM.put(id, slim);
            return;
        }

        if (index == 0) {
            PENDING.put(id, new ByteArrayOutputStream());
            NEXT.put(id, 0);
            TOTAL.put(id, total);
        }
        ByteArrayOutputStream buf = PENDING.get(id);
        if (buf == null || NEXT.getOrDefault(id, -1) != index || TOTAL.getOrDefault(id, -1) != total) {
            dropPending(id);
            return;
        }
        buf.write(data, 0, data.length);
        NEXT.put(id, index + 1);

        if (index == total - 1) {
            byte[] png = buf.toByteArray();
            dropPending(id);
            register(id, png, slim);
        }
    }

    private static void register(UUID id, byte[] png, boolean slim) {
        try {
            NativeImage img = NativeImage.read(new ByteArrayInputStream(png));
            int w = img.getWidth();
            if (img.getHeight() != w || w < 64 || w > Config.remoteMax || w % 64 != 0) {
                img.close();
                remove(id);
                return;
            }
            var tm = MinecraftClient.getInstance().getTextureManager();
            Identifier tid = new Identifier(SkinChangerMod.MOD_ID, "remote/" + id);
            tm.destroyTexture(tid);
            tm.registerTexture(tid, new NativeImageBackedTexture(img));
            TEX.put(id, tid);
            SLIM.put(id, slim);
        } catch (Exception e) {
            SkinChangerMod.LOGGER.warn("รับสกินของผู้เล่นอื่นไม่สำเร็จ: {}", e.toString());
        }
    }

    private static void remove(UUID id) {
        dropPending(id);
        Identifier tid = TEX.remove(id);
        SLIM.remove(id);
        if (tid != null) MinecraftClient.getInstance().getTextureManager().destroyTexture(tid);
    }

    private static void dropPending(UUID id) {
        PENDING.remove(id);
        NEXT.remove(id);
        TOTAL.remove(id);
    }

    public static void clearAll() {
        var tm = MinecraftClient.getInstance().getTextureManager();
        for (Identifier tid : TEX.values()) tm.destroyTexture(tid);
        TEX.clear();
        SLIM.clear();
        PENDING.clear();
        NEXT.clear();
        TOTAL.clear();
    }

    private RemoteSkins() {}
}
