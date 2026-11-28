package com.skinchanger;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SkinChangerScreen extends Screen {
    /** index 0 = null = สกินเดิมของเกม */
    private final List<Path> skins = new ArrayList<>();
    private int idx = 0;
    private ButtonWidget skinBtn;
    private ButtonWidget armBtn;
    private String status = "";

    public SkinChangerScreen() {
        super(Text.literal("Skin Changer"));
    }

    @Override
    protected void init() {
        skins.clear();
        skins.add(null);
        skins.addAll(SkinManager.listSkins());
        idx = 0;
        for (int i = 1; i < skins.size(); i++) {
            if (skins.get(i).getFileName().toString().equals(Config.skinFile)) idx = i;
        }

        int cx = width / 2;
        int y = height / 2 - 70;

        skinBtn = addDrawableChild(ButtonWidget.builder(skinLabel(), b -> {
            idx = (idx + 1) % skins.size();
            applySkin();
            b.setMessage(skinLabel());
        }).dimensions(cx - 100, y, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("เปิดโฟลเดอร์สกิน"), b ->
                Util.getOperatingSystem().open(SkinManager.skinsDir().toUri())
        ).dimensions(cx - 100, y + 24, 200, 20).build());

        armBtn = addDrawableChild(ButtonWidget.builder(armLabel(), b -> {
            Config.slim = !Config.slim;
            Config.save();
            b.setMessage(armLabel());
        }).dimensions(cx - 100, y + 52, 200, 20).build());

        addDrawableChild(new HeightSlider(cx - 100, y + 80, 200));

        addDrawableChild(ButtonWidget.builder(Text.literal("ปิด"), b -> close())
                .dimensions(cx - 100, y + 112, 200, 20).build());
    }

    private Text skinLabel() {
        Path p = skins.get(idx);
        return Text.literal("สกิน: " + (p == null ? "เดิมของเกม" : p.getFileName().toString()) + "  (กดเพื่อสลับ)");
    }

    private Text armLabel() {
        return Text.literal("แขน: " + (Config.slim ? "เล็ก (Alex)" : "ใหญ่ (Steve)"));
    }

    private void applySkin() {
        Path p = skins.get(idx);
        if (p == null) {
            SkinManager.clear();
            Config.skinFile = "";
            status = "";
        } else {
            String err = SkinManager.load(p);
            if (err == null) {
                Config.skinFile = p.getFileName().toString();
                status = "";
            } else {
                status = err;
            }
        }
        Config.save();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 100, 0xFFFFFF);
        if (!status.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(status), width / 2, height / 2 + 80, 0xFF5555);
        }
    }

    private static class HeightSlider extends SliderWidget {
        HeightSlider(int x, int y, int w) {
            super(x, y, w, 20, Text.empty(),
                    (Config.heightCm - SkinChangerMod.MIN_CM) / (SkinChangerMod.MAX_CM - SkinChangerMod.MIN_CM));
            updateMessage();
        }

        private int cm() {
            return (int) Math.round(SkinChangerMod.MIN_CM + value * (SkinChangerMod.MAX_CM - SkinChangerMod.MIN_CM));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("ส่วนสูง: " + cm() + " ซม."));
        }

        @Override
        protected void applyValue() {
            Config.heightCm = cm();
        }

        @Override
        public void onRelease(double mouseX, double mouseY) {
            super.onRelease(mouseX, mouseY);
            Config.save();
            SkinChangerClient.sendHeight();
        }
    }
}
