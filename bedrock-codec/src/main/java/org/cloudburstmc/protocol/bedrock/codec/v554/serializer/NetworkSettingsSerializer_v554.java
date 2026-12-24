package org.cloudburstmc.protocol.bedrock.codec.v554.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v388.serializer.NetworkSettingsSerializer_v388;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.packet.NetworkSettingsPacket;
import org.cloudburstmc.protocol.common.util.TypeMap;

public class NetworkSettingsSerializer_v554 extends NetworkSettingsSerializer_v388 {
    public static final NetworkSettingsSerializer_v554 INSTANCE = new NetworkSettingsSerializer_v554();
    private static final TypeMap<PacketCompressionAlgorithm> ALGORITHMS = TypeMap.builder(PacketCompressionAlgorithm.class)
            .insert(0, PacketCompressionAlgorithm.ZLIB)
            .insert(1, PacketCompressionAlgorithm.SNAPPY)
            .insert(2, PacketCompressionAlgorithm.NONE) // Preserve the legacy ordinal encoding through v2259
            .build();

    protected TypeMap<PacketCompressionAlgorithm> getAlgorithms() {
        return ALGORITHMS;
    }

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, NetworkSettingsPacket packet) {
        super.serialize(buffer, helper, packet);

        buffer.writeShortLE(getAlgorithms().getId(packet.getCompressionAlgorithm()));
        buffer.writeBoolean(packet.isClientThrottleEnabled());
        buffer.writeByte(packet.getClientThrottleThreshold());
        buffer.writeFloatLE(packet.getClientThrottleScalar());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, NetworkSettingsPacket packet) {
        super.deserialize(buffer, helper, packet);

        packet.setCompressionAlgorithm(getAlgorithms().getType(buffer.readUnsignedShortLE()));
        packet.setClientThrottleEnabled(buffer.readBoolean());
        packet.setClientThrottleThreshold(buffer.readUnsignedByte());
        packet.setClientThrottleScalar(buffer.readFloatLE());
    }
}
