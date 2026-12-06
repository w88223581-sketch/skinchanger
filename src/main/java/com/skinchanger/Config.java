package com.skinchanger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skinchanger.json");

    public static int heightCm = 180;
    /** ชื่อไฟล์ในโฟลเดอร์ skinchanger/skins (ว่าง = ใช้สกินเดิมของเกม) */
    public static String skinFile = "";
    /** แชร์สกินให้ผู้เล่นอื่นเห็น */
    public static boolean share = true;
    /** ความละเอียดสูงสุดของสกินคนอื่นที่ยอมแสดง (ประหยัด VRAM) */
    public static int remoteMax = 2048;
    /** ความทึบของพื้นหลังดำ 0-100 */
    public static int bgOpacity = 100;
    /** ดัชนีสีตกแต่ง */
    public static int accent = 0;
    /** จำชนิดแขนแยกตามสกินแต่ละตัว */
    private static Map<String, Boolean> slimBySkin = new HashMap<>();

    public static boolean isSlim() {
        return slimBySkin.getOrDefault(skinFile, false);
    }

    public static void setSlim(boolean v) {
        slimBySkin.put(skinFile, v);
    }

    private static class Data {
        int heightCm = 180;
        String skinFile = "";
        boolean share = true;
        int remoteMax = 2048;
        int bgOpacity = 100;
        int accent = 0;
        Map<String, Boolean> slimBySkin = new HashMap<>();
        boolean slim = false; // ค่าจากเวอร์ชันเก่า
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data d = GSON.fromJson(Files.readString(FILE), Data.class);
            if (d == null) return;
            heightCm = Math.max(120, Math.min(200, d.heightCm));
            skinFile = d.skinFile == null ? "" : d.skinFile;
            share = d.share;
            remoteMax = Math.max(64, Math.min(4096, d.remoteMax));
            bgOpacity = Math.max(0, Math.min(100, d.bgOpacity));
            accent = Math.max(0, d.accent);
            slimBySkin = d.slimBySkin == null ? new HashMap<>() : d.slimBySkin;
            if (d.slim && !slimBySkin.containsKey(skinFile)) slimBySkin.put(skinFile, true);
        } catch (Exception e) {
            SkinChangerMod.LOGGER.warn("อ่าน config ไม่ได้: {}", e.toString());
        }
    }

    public static void save() {
        Data d = new Data();
        d.heightCm = heightCm;
        d.skinFile = skinFile;
        d.share = share;
        d.remoteMax = remoteMax;
        d.bgOpacity = bgOpacity;
        d.accent = accent;
        d.slimBySkin = slimBySkin;
        try {
            Files.writeString(FILE, GSON.toJson(d));
        } catch (IOException e) {
            SkinChangerMod.LOGGER.warn("บันทึก config ไม่ได้: {}", e.toString());
        }
    }

    private Config() {}
}
