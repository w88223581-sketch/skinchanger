package com.skinchanger;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.util.UUID;

/** ตัดสินใจว่าผู้เล่นแต่ละคนใช้สกิน/แขนแบบไหน (เวอร์ชัน 1.20.1 ใช้ getSkinTexture / getModel) */
public final class SkinOverride {
    /** เว้นไว้ให้โค้ดส่วนอื่นเรียกได้เหมือนเวอร์ชัน 1.21.1 (ที่นี่ไม่ต้องใช้แคช) */
    public static void invalidate() {}

    private static boolean isLocal(UUID id) {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.player != null && id.equals(mc.player.getUuid());
    }

    public static Identifier texture(UUID id, Identifier original) {
        if (isLocal(id)) {
            return SkinManager.hasSkin() ? SkinManager.SKIN_ID : original;
        }
        Identifier remote = RemoteSkins.texture(id);
        return remote != null ? remote : original;
    }

    public static String model(UUID id, String original) {
        if (isLocal(id)) {
            return Config.isSlim() ? "slim" : "default";
        }
        if (RemoteSkins.texture(id) == null) return original;
        return Boolean.TRUE.equals(RemoteSkins.slim(id)) ? "slim" : "default";
    }

    private SkinOverride() {}
}
