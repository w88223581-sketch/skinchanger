package com.skinchanger;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** โหลดสกิน PNG เองโดยไม่ผ่านตัวตรวจขนาด 64x64 ของเกม (รองรับสูงสุด 4096x4096) */
public final class SkinManager {
    public static final int MAX_SIZE = 4096;
    public static final Identifier SKIN_ID = Identifier.of(SkinChangerMod.MOD_ID, "custom_skin");

    private static boolean loaded = false;

    public static boolean hasSkin() {
        return loaded;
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

    /** โหลดสกินจากไฟล์ คืนค่า null ถ้าสำเร็จ หรือข้อความ error ถ้าล้มเหลว (เรียกจาก render thread เท่านั้น) */
    public static String load(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            NativeImage img = NativeImage.read(in);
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
            return null;
        } catch (Exception e) {
            return "โหลดสกินไม่สำเร็จ: " + e.getMessage();
        }
    }

    public static void clear() {
        MinecraftClient.getInstance().getTextureManager().destroyTexture(SKIN_ID);
        loaded = false;
    }

    /** โหลดสกินที่บันทึกไว้ใน config ตอนเริ่มเกม */
    public static void loadSaved() {
        if (Config.skinFile.isEmpty()) return;
        Path p = skinsDir().resolve(Config.skinFile);
        if (Files.exists(p)) {
            String err = load(p);
            if (err != null) System.err.println("[SkinChanger] " + err);
        }
    }

    private SkinManager() {}
}
