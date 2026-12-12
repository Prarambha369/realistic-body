package com.prarambha369.realisticbody;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.EnumMap;
import java.util.Map;

public record BodyPayload(int entityId, float fat, float muscle, Map<BodyState.Part, Float> parts)
        implements CustomPacketPayload {
    public static final Type<BodyPayload> TYPE = new Type<>(Identifier.parse(RealisticBody.MOD_ID + ":body"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BodyPayload> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public BodyPayload decode(RegistryFriendlyByteBuf buf) {
                    int entityId = buf.readVarInt();
                    float fat = buf.readFloat();
                    float muscle = buf.readFloat();
                    EnumMap<BodyState.Part, Float> parts = new EnumMap<>(BodyState.Part.class);
                    for (BodyState.Part part : BodyState.Part.values()) parts.put(part, buf.readFloat());
                    return new BodyPayload(entityId, fat, muscle, parts);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, BodyPayload payload) {
                    buf.writeVarInt(payload.entityId());
                    buf.writeFloat(payload.fat());
                    buf.writeFloat(payload.muscle());
                    for (BodyState.Part part : BodyState.Part.values()) {
                        buf.writeFloat(payload.parts().getOrDefault(part, 100.0f));
                    }
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
