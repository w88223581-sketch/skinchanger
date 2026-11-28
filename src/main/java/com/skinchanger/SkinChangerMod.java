package com.skinchanger;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.math.MathHelper;

public class SkinChangerMod implements ModInitializer {
    public static final String MOD_ID = "skinchanger";
    public static final float MIN_CM = 120f;
    public static final float MAX_CM = 200f;
    /** ผู้เล่นปกติสูง 1.8 บล็อก = 180 ซม. */
    public static final float BASE_CM = 180f;

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(HeightPayload.ID, HeightPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(HeightPayload.ID, (payload, context) -> {
            float cm = MathHelper.clamp(payload.cm(), MIN_CM, MAX_CM);
            EntityAttributeInstance scale = context.player().getAttributeInstance(EntityAttributes.GENERIC_SCALE);
            if (scale != null) {
                // attribute scale ปรับตัว ฮิตบ็อกซ์ และความสูงกล้องให้อัตโนมัติ
                scale.setBaseValue(cm / BASE_CM);
            }
        });
    }
}
