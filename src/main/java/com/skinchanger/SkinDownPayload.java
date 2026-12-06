package com.skinchanger;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

/** เซิร์ฟเวอร์ -> ไคลเอนต์ : สกินของผู้เล่นคนอื่น (ความหมายของ total เหมือน SkinUpPayload) */
public record SkinDownPayload(UUID owner, int total, int index, boolean slim, byte[] data) implements CustomPayload {
    public static final CustomPayload.Id<SkinDownPayload> ID =
            new CustomPayload.Id<>(Identifier.of(SkinChangerMod.MOD_ID, "skin_down"));

    public static final PacketCodec<RegistryByteBuf, SkinDownPayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, SkinDownPayload::owner,
            PacketCodecs.INTEGER, SkinDownPayload::total,
            PacketCodecs.INTEGER, SkinDownPayload::index,
            PacketCodecs.BOOL, SkinDownPayload::slim,
            PacketCodecs.BYTE_ARRAY, SkinDownPayload::data,
            SkinDownPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
