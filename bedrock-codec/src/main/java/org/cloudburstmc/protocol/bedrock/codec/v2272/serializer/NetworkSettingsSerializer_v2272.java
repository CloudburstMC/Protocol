package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.v2259.serializer.NetworkSettingsSerializer_v2259;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;

public class NetworkSettingsSerializer_v2272 extends NetworkSettingsSerializer_v2259 {
    public static final NetworkSettingsSerializer_v2272 INSTANCE = new NetworkSettingsSerializer_v2272();

    @Override
    protected int getAlgorithmId(PacketCompressionAlgorithm algorithm) {
        if (algorithm == PacketCompressionAlgorithm.ZSTD) {
            return 2;
        }
        if (algorithm == PacketCompressionAlgorithm.NONE) {
            return 0xffff;
        }
        return super.getAlgorithmId(algorithm);
    }

    @Override
    protected PacketCompressionAlgorithm getAlgorithm(int id) {
        if (id == 2) {
            return PacketCompressionAlgorithm.ZSTD;
        }
        if (id == 0xffff) {
            return PacketCompressionAlgorithm.NONE;
        }
        return super.getAlgorithm(id);
    }
}
