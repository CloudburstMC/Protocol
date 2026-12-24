package org.cloudburstmc.protocol.bedrock.codec.v554.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v388.serializer.NetworkSettingsSerializer_v388;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.packet.NetworkSettingsPacket;

public class NetworkSettingsSerializer_v554 extends NetworkSettingsSerializer_v388 {
    public static final NetworkSettingsSerializer_v554 INSTANCE = new NetworkSettingsSerializer_v554();
    protected static final PacketCompressionAlgorithm[] ALGORITHMS = {
            PacketCompressionAlgorithm.ZLIB, PacketCompressionAlgorithm.SNAPPY, PacketCompressionAlgorithm.NONE
    };

    protected int getAlgorithmId(PacketCompressionAlgorithm algorithm) {
        if (algorithm == PacketCompressionAlgorithm.ZSTD) {
            throw new IllegalArgumentException("Zstd requires protocol 2272 or later");
        }
        return algorithm.ordinal();
    }

    protected PacketCompressionAlgorithm getAlgorithm(int id) {
        if (id >= ALGORITHMS.length) {
            throw new IllegalArgumentException("Unknown compression algorithm " + id);
        }
        return ALGORITHMS[id];
    }

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, NetworkSettingsPacket packet) {
        super.serialize(buffer, helper, packet);

        buffer.writeShortLE(getAlgorithmId(packet.getCompressionAlgorithm()));
        buffer.writeBoolean(packet.isClientThrottleEnabled());
        buffer.writeByte(packet.getClientThrottleThreshold());
        buffer.writeFloatLE(packet.getClientThrottleScalar());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, NetworkSettingsPacket packet) {
        super.deserialize(buffer, helper, packet);

        packet.setCompressionAlgorithm(getAlgorithm(buffer.readUnsignedShortLE()));
        packet.setClientThrottleEnabled(buffer.readBoolean());
        packet.setClientThrottleThreshold(buffer.readUnsignedByte());
        packet.setClientThrottleScalar(buffer.readFloatLE());
    }
}
