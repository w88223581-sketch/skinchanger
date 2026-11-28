package com.skinchanger;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** แพ็กเก็ตจากไคลเอนต์ไปเซิร์ฟเวอร์ บอกส่วนสูง (ซม.) ที่ผู้เล่นเลือก */
public record HeightPayload(float cm) implements CustomPayload {
    public static final CustomPayload.Id<HeightPayload> ID =
            new CustomPayload.Id<>(Identifier.of(SkinChangerMod.MOD_ID, "height"));

    public static final PacketCodec<RegistryByteBuf, HeightPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.FLOAT, HeightPayload::cm, HeightPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
