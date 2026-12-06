package com.skinchanger;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** โหลดสกิน PNG ของเราเอง (รองรับสูงสุด 4096x4096) */
public final class SkinManager {
    public static final int MAX_SIZE = 4096;
    public static final Identifier SKIN_ID = new Identifier(SkinChangerMod.MOD_ID, "custom_skin");

    private static boolean loaded = false;
    private static byte[] currentBytes = null;

    public static boolean hasSkin() {
        return loaded;
    }

    /** ไบต์ของไฟล์ PNG ที่ใช้อยู่ (ไว้ส่งให้ผู้เล่นอื่น) */
    public static byte[] currentBytes() {
        return currentBytes;
    }

    public static Path skinsDir() {
        Path dir = FabricLoader.getInstance().getGameDir().resolve("skinchanger").resolve("skins");
        try {
            Files.createDirectories(dir);
        } catch (IOException ignored) {
        }
        return dir;
    }

    public static List<Path> listSkins() {
        List<Path> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(skinsDir())) {
            s.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".png"))
                    .sorted()
                    .forEach(out::add);
        } catch (IOException ignored) {
        }
        return out;
    }

    /** คืนค่า null ถ้าสำเร็จ หรือข้อความ error (เรียกจาก render thread เท่านั้น) */
    public static String load(Path file) {
        try {
            byte[] bytes = Files.readAllBytes(file);
            NativeImage img = NativeImage.read(new ByteArrayInputStream(bytes));
            int w = img.getWidth();
            int h = img.getHeight();
            if (w != h || w < 64 || w > MAX_SIZE || w % 64 != 0) {
                img.close();
                return "ขนาดต้องเป็นสี่เหลี่ยมจัตุรัส 64-4096 และหารด้วย 64 ลงตัว (ไฟล์นี้ " + w + "x" + h + ")";
            }
            var tm = MinecraftClient.getInstance().getTextureManager();
            tm.destroyTexture(SKIN_ID);
            tm.registerTexture(SKIN_ID, new NativeImageBackedTexture(img));
            loaded = true;
            currentBytes = bytes;
            return null;
        } catch (Exception e) {
            return "โหลดสกินไม่สำเร็จ: " + e.getMessage();
        }
    }

    public static void clear() {
        MinecraftClient.getInstance().getTextureManager().destroyTexture(SKIN_ID);
        loaded = false;
        currentBytes = null;
    }

    public static void loadSaved() {
        if (Config.skinFile.isEmpty()) return;
        Path p = skinsDir().resolve(Config.skinFile);
        if (Files.exists(p)) {
            String err = load(p);
            if (err != null) SkinChangerMod.LOGGER.warn(err);
            SkinOverride.invalidate();
        }
    }

    private SkinManager() {}
}
