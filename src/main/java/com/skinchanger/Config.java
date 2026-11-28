package com.skinchanger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skinchanger.json");

    public static int heightCm = 180;
    public static boolean slim = false;
    /** ชื่อไฟล์ในโฟลเดอร์ skinchanger/skins (ว่าง = ใช้สกินเดิมของเกม) */
    public static String skinFile = "";

    private static class Data {
        int heightCm = 180;
        boolean slim = false;
        String skinFile = "";
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data d = GSON.fromJson(Files.readString(FILE), Data.class);
            if (d == null) return;
            heightCm = Math.max(120, Math.min(200, d.heightCm));
            slim = d.slim;
            skinFile = d.skinFile == null ? "" : d.skinFile;
        } catch (Exception e) {
            System.err.println("[SkinChanger] อ่าน config ไม่ได้: " + e);
        }
    }

    public static void save() {
        Data d = new Data();
        d.heightCm = heightCm;
        d.slim = slim;
        d.skinFile = skinFile;
        try {
            Files.writeString(FILE, GSON.toJson(d));
        } catch (IOException e) {
            System.err.println("[SkinChanger] บันทึก config ไม่ได้: " + e);
        }
    }

    private Config() {}
}
