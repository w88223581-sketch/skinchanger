package com.skinchanger;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

import java.lang.reflect.Method;

/**
 * 1.20.1 ยังไม่มี attribute scale ในเกม จึงใช้ม็อด Pehkui ปรับขนาดตัว/ฮิตบ็อกซ์/กล้อง
 * เรียกผ่าน reflection เพื่อให้ม็อดนี้ไม่บังคับต้องมี Pehkui (ถ้าไม่มี แค่ปรับส่วนสูงไม่ได้)
 */
public final class Heights {
    private static boolean tried = false;
    private static Object baseType;
    private static Method getScaleData;
    private static Method setScale;

    public static boolean available() {
        return FabricLoader.getInstance().isModLoaded("pehkui");
    }

    private static boolean init() {
        if (tried) return getScaleData != null;
        tried = true;
        try {
            Class<?> types = Class.forName("virtuoel.pehkui.api.ScaleTypes");
            baseType = types.getField("BASE").get(null);
            Class<?> typeCls = Class.forName("virtuoel.pehkui.api.ScaleType");
            Class<?> dataCls = Class.forName("virtuoel.pehkui.api.ScaleData");
            getScaleData = typeCls.getMethod("getScaleData", Entity.class);
            setScale = dataCls.getMethod("setScale", float.class);
        } catch (Throwable t) {
            getScaleData = null;
            SkinChangerMod.LOGGER.warn("ใช้ Pehkui ไม่ได้ ส่วนสูงจะไม่ทำงาน: {}", t.toString());
        }
        return getScaleData != null;
    }

    public static boolean apply(Entity entity, float cm) {
        if (!init()) return false;
        try {
            float scale = MathHelper.clamp(cm, SkinChangerMod.MIN_CM, SkinChangerMod.MAX_CM) / SkinChangerMod.BASE_CM;
            Object data = getScaleData.invoke(baseType, entity);
            setScale.invoke(data, scale);
            return true;
        } catch (Throwable t) {
            SkinChangerMod.LOGGER.warn("ตั้งส่วนสูงไม่สำเร็จ: {}", t.toString());
            return false;
        }
    }

    private Heights() {}
}
