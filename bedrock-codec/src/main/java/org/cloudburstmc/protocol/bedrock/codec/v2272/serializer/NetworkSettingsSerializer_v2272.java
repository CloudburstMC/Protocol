package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.v2259.serializer.NetworkSettingsSerializer_v2259;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.common.util.TypeMap;

public class NetworkSettingsSerializer_v2272 extends NetworkSettingsSerializer_v2259 {
    public static final NetworkSettingsSerializer_v2272 INSTANCE = new NetworkSettingsSerializer_v2272();

    private static final TypeMap<PacketCompressionAlgorithm> ALGORITHMS = TypeMap.builder(PacketCompressionAlgorithm.class)
            .insert(0, PacketCompressionAlgorithm.ZLIB)
            .insert(1, PacketCompressionAlgorithm.SNAPPY)
            .insert(2, PacketCompressionAlgorithm.ZSTD)
            .insert(0xffff, PacketCompressionAlgorithm.NONE)
            .build();

    @Override
    protected TypeMap<PacketCompressionAlgorithm> getAlgorithms() {
        return ALGORITHMS;
    }
}
