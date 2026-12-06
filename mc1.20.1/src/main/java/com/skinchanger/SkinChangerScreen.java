package com.skinchanger;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

public class SkinChangerScreen extends Screen {
    private static final int ROW_H = 20;
    private static final int RED = 0xFFFF5555;
    private static final int ORANGE = 0xFFFFAA00;
    private static final int[] ACCENTS = {
            0xFF55AAFF, 0xFFFF5555, 0xFF55FF55, 0xFFFFAA00,
            0xFFFF55FF, 0xFFAA77FF, 0xFFFFFFFF, 0xFF55FFFF};
    private static final String[] ACCENT_NAMES = {
            "ฟ้า", "แดง", "เขียว", "ส้ม", "ชมพู", "ม่วง", "ขาว", "ฟ้าอ่อน"};
    private static final int[] REMOTE_LIMITS = {512, 1024, 2048, 4096};

    /** index 0 = null = สกินเดิมของเกม */
    private final List<Path> skins = new ArrayList<>();
    private int selected = 0;
    private int scroll = 0;
    private String status = "";
    private int statusColor = RED;

    private int lx, ly, lw, lh;
    private int px1, py1, px2, py2;
    private int rx, ry, rw;
    private int themeLabelY;

    private ButtonWidget armBtn, shareBtn, limitBtn, accentBtn;

    public SkinChangerScreen() {
        super(Text.literal("Skin Changer"));
    }

    private int accent() {
        return ACCENTS[Math.floorMod(Config.accent, ACCENTS.length)];
    }

    @Override
    public boolean shouldPause() {
        return false; // ไม่หยุดเกม เพื่อให้แพ็กเก็ตสกิน/ส่วนสูงทำงานในโหมดเล่นคนเดียวด้วย
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }

    private void reloadSkins() {
        skins.clear();
        skins.add(null);
        skins.addAll(SkinManager.listSkins());
        selected = 0;
        for (int i = 1; i < skins.size(); i++) {
            if (skins.get(i).getFileName().toString().equals(Config.skinFile)) selected = i;
        }
        scroll = 0;
    }

    @Override
    protected void init() {
        reloadSkins();

        lx = 10;
        ly = 34;
        lw = Math.max(130, width / 3 - 10);
        lh = Math.max(120, height - ly - 30);
        rw = 170;
        rx = width - 10 - rw;
        ry = ly;
        px1 = lx + lw + 10;
        px2 = rx - 10;
        py1 = ly;
        py2 = ly + lh;

        int step = Math.max(22, Math.min(25, (lh - 20) / 9));
        int wx = rx + 6;
        int ww = rw - 12;
        int y = ry + 6;

        armBtn = addDrawableChild(ButtonWidget.builder(armLabel(), b -> {
            Config.setSlim(!Config.isSlim());
            Config.save();
            SkinOverride.invalidate();
            SkinSync.sendSlim();
            b.setMessage(armLabel());
        }).dimensions(wx, y, ww, 20).build());
        y += step;

        addDrawableChild(new ConfigSlider(wx, y, ww, 120, 200, Config.heightCm,
                v -> Text.literal("ส่วนสูง: " + v + " ซม."),
                v -> Config.heightCm = v,
                () -> {
                    Config.save();
                    SkinChangerClient.sendHeight();
                    if (!Heights.available()) {
                        status = "ปรับส่วนสูงต้องลงม็อด Pehkui ก่อน (เวอร์ชัน 1.20.1)";
                        statusColor = ORANGE;
                    }
                }));
        y += step;

        shareBtn = addDrawableChild(ButtonWidget.builder(shareLabel(), b -> {
            Config.share = !Config.share;
            Config.save();
            SkinSync.uploadCurrent();
            b.setMessage(shareLabel());
            showSyncWarning();
        }).dimensions(wx, y, ww, 20).build());
        y += step;

        limitBtn = addDrawableChild(ButtonWidget.builder(limitLabel(), b -> {
            int idx = 0;
            for (int i = 0; i < REMOTE_LIMITS.length; i++) if (REMOTE_LIMITS[i] == Config.remoteMax) idx = i;
            Config.remoteMax = REMOTE_LIMITS[(idx + 1) % REMOTE_LIMITS.length];
            Config.save();
            b.setMessage(limitLabel());
        }).dimensions(wx, y, ww, 20).build());
        y += step;

        addDrawableChild(ButtonWidget.builder(Text.literal("เปิดโฟลเดอร์สกิน"), b ->
                Util.getOperatingSystem().open(SkinManager.skinsDir().toUri())
        ).dimensions(wx, y, ww, 20).build());
        y += step;

        addDrawableChild(ButtonWidget.builder(Text.literal("รีเฟรชรายการสกิน"), b -> reloadSkins())
                .dimensions(wx, y, ww, 20).build());
        y += step;

        themeLabelY = y + 2;
        y += 14;

        addDrawableChild(new ConfigSlider(wx, y, ww, 0, 100, Config.bgOpacity,
                v -> Text.literal("พื้นหลังดำ: " + v + "%"),
                v -> Config.bgOpacity = v,
                Config::save));
        y += step;

        accentBtn = addDrawableChild(ButtonWidget.builder(accentLabel(), b -> {
            Config.accent = (Math.floorMod(Config.accent, ACCENTS.length) + 1) % ACCENTS.length;
            Config.save();
            b.setMessage(accentLabel());
        }).dimensions(wx, y, ww, 20).build());
        y += step;

        addDrawableChild(ButtonWidget.builder(Text.literal("ปิด"), b -> close())
                .dimensions(wx, y, ww, 20).build());
    }

    private Text armLabel() {
        return Text.literal("แขน: " + (Config.isSlim() ? "เล็ก (Alex)" : "ใหญ่ (Steve)"));
    }

    private Text shareLabel() {
        return Text.literal("แชร์ให้คนอื่นเห็น: " + (Config.share ? "เปิด" : "ปิด"));
    }

    private Text limitLabel() {
        return Text.literal("จำกัดสกินคนอื่น: " + Config.remoteMax + "px");
    }

    private Text accentLabel() {
        int i = Math.floorMod(Config.accent, ACCENTS.length);
        int rgb = ACCENTS[i] & 0xFFFFFF;
        return Text.literal("สีตกแต่ง: " + ACCENT_NAMES[i]).styled(s -> s.withColor(rgb));
    }

    private void showSyncWarning() {
        if (!SkinSync.warning.isEmpty()) {
            status = SkinSync.warning;
            statusColor = ORANGE;
        }
    }

    private void select(int i) {
        int prev = selected;
        selected = i;
        Path p = skins.get(i);
        if (p == null) {
            SkinManager.clear();
            Config.skinFile = "";
            status = "";
        } else {
            String err = SkinManager.load(p);
            if (err != null) {
                selected = prev;
                status = err;
                statusColor = RED;
                return;
            }
            Config.skinFile = p.getFileName().toString();
            status = "";
        }
        Config.save();
        SkinOverride.invalidate();
        armBtn.setMessage(armLabel());
        SkinSync.uploadCurrent();
        showSyncWarning();
    }

    private boolean inList(double mx, double my) {
        return mx >= lx && mx < lx + lw && my >= ly && my < ly + lh;
    }

    private int maxScroll() {
        return Math.max(0, skins.size() * ROW_H + 8 - lh);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && inList(mx, my)) {
            int row = (int) ((my - ly - 4 + scroll) / ROW_H);
            if (row >= 0 && row < skins.size()) select(row);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    // 1.20.1: mouseScrolled มี 3 พารามิเตอร์
    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        if (inList(mx, my)) {
            scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (amount * ROW_H)));
            return true;
        }
        return super.mouseScrolled(mx, my, amount);
    }

    private void panel(DrawContext ctx, int x1, int y1, int x2, int y2) {
        int c = accent();
        ctx.fill(x1, y1, x2, y2, 0xFF0D0D0D);
        ctx.fill(x1, y1, x2, y1 + 1, c);
        ctx.fill(x1, y2 - 1, x2, y2, c);
        ctx.fill(x1, y1, x1 + 1, y2, c);
        ctx.fill(x2 - 1, y1, x2, y2, c);
    }

    private void drawBackdrop(DrawContext ctx) {
        int a = Math.round(Config.bgOpacity * 2.55f);
        ctx.fill(0, 0, width, height, a << 24); // พื้นหลังสีดำ
        panel(ctx, lx, ly, lx + lw, ly + lh);
        panel(ctx, px1, py1, px2, py2);
        panel(ctx, rx, ry, rx + rw, ry + lh);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        drawBackdrop(ctx); // 1.20.1: Screen.render ไม่วาดพื้นหลังให้ จึงวาดเองก่อนปุ่ม
        super.render(ctx, mouseX, mouseY, delta);

        // หัวข้อและสถานะ
        ctx.drawTextWithShadow(textRenderer, Text.literal("SKIN CHANGER").styled(s -> s.withBold(true)), lx, 14, accent());
        if (!status.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(status), width / 2, 14, statusColor);
        }

        // รายการสกิน (เลื่อนด้วยลูกกลิ้งเมาส์)
        ctx.enableScissor(lx + 1, ly + 1, lx + lw - 1, ly + lh - 1);
        for (int i = 0; i < skins.size(); i++) {
            int y = ly + 4 + i * ROW_H - scroll;
            if (y + ROW_H < ly || y > ly + lh) continue;
            boolean sel = i == selected;
            boolean hover = mouseX >= lx && mouseX < lx + lw && mouseY >= y && mouseY < y + ROW_H - 2 && inList(mouseX, mouseY);
            if (sel) {
                ctx.fill(lx + 3, y, lx + lw - 3, y + ROW_H - 2, (accent() & 0xFFFFFF) | 0x66000000);
                ctx.fill(lx + 3, y, lx + 5, y + ROW_H - 2, accent());
            } else if (hover) {
                ctx.fill(lx + 3, y, lx + lw - 3, y + ROW_H - 2, 0x33FFFFFF);
            }
            ctx.drawTextWithShadow(textRenderer, skinName(i), lx + 10, y + 5, sel ? 0xFFFFFFFF : 0xFFAAAAAA);
        }
        ctx.disableScissor();
        if (skins.size() == 1) {
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("วางไฟล์ .png ในโฟลเดอร์สกิน"), lx + lw / 2, ly + 34, 0xFF777777);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("แล้วกด รีเฟรชรายการสกิน"), lx + lw / 2, ly + 46, 0xFF777777);
        }

        // ตัวอย่างตัวละคร (1.20.1: drawEntity รับตำแหน่งเท้า x,y และขนาด)
        if (client != null && client.player != null && px2 - px1 > 40) {
            int size = (int) ((py2 - py1) * 0.40);
            int cx = (px1 + px2) / 2;
            int feetY = py2 - 26;
            InventoryScreen.drawEntity(ctx, cx, feetY, size,
                    cx - mouseX, feetY - size * 5f / 3f - mouseY, client.player);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(skinName(selected)), (px1 + px2) / 2, py2 - 13, accent());

        // หัวข้อธีม
        ctx.drawTextWithShadow(textRenderer, Text.literal("ตกแต่ง"), rx + 8, themeLabelY, accent());

        // เครดิต
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Skin Changer โดย Sakiee"), width / 2, height - 24, accent());
        ctx.drawCenteredTextWithShadow(textRenderer,
                Text.literal("ห้ามนำไปใช้ แจกจ่าย หรือดัดแปลงโดยไม่ได้รับอนุญาตจาก Sakiee"), width / 2, height - 13, 0xFF888888);
    }

    private String skinName(int i) {
        Path p = skins.get(i);
        String n = p == null ? "สกินเดิมของเกม" : p.getFileName().toString();
        if (p != null && n.toLowerCase().endsWith(".png")) n = n.substring(0, n.length() - 4);
        return textRenderer.trimToWidth(n, lw - 18);
    }

    private static class ConfigSlider extends SliderWidget {
        private final int min;
        private final int max;
        private final IntFunction<Text> label;
        private final IntConsumer onChange;
        private final Runnable onReleased;

        ConfigSlider(int x, int y, int w, int min, int max, int current,
                     IntFunction<Text> label, IntConsumer onChange, Runnable onReleased) {
            super(x, y, w, 20, Text.empty(), (current - min) / (double) (max - min));
            this.min = min;
            this.max = max;
            this.label = label;
            this.onChange = onChange;
            this.onReleased = onReleased;
            updateMessage();
        }

        private int cur() {
            return min + (int) Math.round(value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(label.apply(cur()));
        }

        @Override
        protected void applyValue() {
            onChange.accept(cur());
        }

        @Override
        public void onRelease(double mouseX, double mouseY) {
            super.onRelease(mouseX, mouseY);
            onReleased.run();
        }
    }
}
