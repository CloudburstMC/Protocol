package org.cloudburstmc.protocol.bedrock.codec.v554.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v388.serializer.NetworkSettingsSerializer_v388;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.packet.NetworkSettingsPacket;
import org.cloudburstmc.protocol.common.util.TypeMap;

public class NetworkSettingsSerializer_v554 extends NetworkSettingsSerializer_v388 {
    public static final NetworkSettingsSerializer_v554 INSTANCE = new NetworkSettingsSerializer_v554();

    /** @deprecated Use getAlgorithms() to look up version-specific IDs. */
    @Deprecated
    protected static final PacketCompressionAlgorithm[] ALGORITHMS = {
            PacketCompressionAlgorithm.ZLIB, PacketCompressionAlgorithm.SNAPPY, PacketCompressionAlgorithm.NONE
    };

    // Preserve Cloudburst's ordinal encoding through v2259 without exposing later algorithms.
    private static final TypeMap<PacketCompressionAlgorithm> ALGORITHM_IDS =
            TypeMap.fromEnum(PacketCompressionAlgorithm.class, ALGORITHMS.length - 1);

    protected TypeMap<PacketCompressionAlgorithm> getAlgorithms() {
        return ALGORITHM_IDS;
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

        // Bedrock uses 0xffff for NONE even on versions where Cloudburst wrote 2.
        int id = buffer.readUnsignedShortLE();
        packet.setCompressionAlgorithm(id == 0xffff ? PacketCompressionAlgorithm.NONE : getAlgorithms().getType(id));
        packet.setClientThrottleEnabled(buffer.readBoolean());
        packet.setClientThrottleThreshold(buffer.readUnsignedByte());
        packet.setClientThrottleScalar(buffer.readFloatLE());
    }
}
