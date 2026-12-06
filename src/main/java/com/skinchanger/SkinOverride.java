package com.skinchanger;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** ตัดสินใจว่าผู้เล่นแต่ละคนใช้สกิน/แขนแบบไหน (มีแคชเพื่อไม่ให้หน่วงเวลาเรนเดอร์ ใช้ร่วมกับ Figura ได้ลื่นขึ้น) */
public final class SkinOverride {
    private record Entry(SkinTextures original, int version, SkinTextures result) {}

    private static final Map<UUID, Entry> CACHE = new HashMap<>();
    private static int version = 0;

    public static void invalidate() {
        version++;
    }

    public static SkinTextures apply(UUID id, SkinTextures original) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Identifier tex;
        boolean slim;

        if (mc.player != null && id.equals(mc.player.getUuid())) {
            tex = SkinManager.hasSkin() ? SkinManager.SKIN_ID : original.texture();
            slim = Config.isSlim();
        } else {
            Identifier remote = RemoteSkins.texture(id);
            if (remote == null) return original;
            tex = remote;
            slim = Boolean.TRUE.equals(RemoteSkins.slim(id));
        }

        Entry e = CACHE.get(id);
        if (e != null && e.version() == version && e.original().equals(original)) {
            return e.result();
        }
        SkinTextures result = new SkinTextures(
                tex,
                original.textureUrl(),
                original.capeTexture(),
                original.elytraTexture(),
                slim ? SkinTextures.Model.SLIM : SkinTextures.Model.WIDE,
                original.secure()
        );
        CACHE.put(id, new Entry(original, version, result));
        return result;
    }

    private SkinOverride() {}
}
