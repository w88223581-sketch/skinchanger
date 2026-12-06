package com.skinchanger;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * ไคลเอนต์ -> เซิร์ฟเวอร์
 * total > 0 : ชิ้นส่วนของไฟล์สกิน PNG (index = ลำดับชิ้น)
 * total == 0 : ลบสกินที่แชร์
 * total < 0 : อัปเดตเฉพาะชนิดแขน (slim)
 */
public record SkinUpPayload(int total, int index, boolean slim, byte[] data) implements CustomPayload {
    public static final CustomPayload.Id<SkinUpPayload> ID =
            new CustomPayload.Id<>(Identifier.of(SkinChangerMod.MOD_ID, "skin_up"));

    public static final PacketCodec<RegistryByteBuf, SkinUpPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER, SkinUpPayload::total,
            PacketCodecs.INTEGER, SkinUpPayload::index,
            PacketCodecs.BOOL, SkinUpPayload::slim,
            PacketCodecs.BYTE_ARRAY, SkinUpPayload::data,
            SkinUpPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
