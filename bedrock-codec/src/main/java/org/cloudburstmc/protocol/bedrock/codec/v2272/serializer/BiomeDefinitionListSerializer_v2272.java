package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v1001.serializer.BiomeDefinitionListSerializer_v1001;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeSurfaceBuilderData;

public class BiomeDefinitionListSerializer_v2272 extends BiomeDefinitionListSerializer_v1001 {
    public static final BiomeDefinitionListSerializer_v2272 INSTANCE = new BiomeDefinitionListSerializer_v2272();

    @Override
    protected <T extends Enum<T>> T readBiomeEnum(T[] values, int id) {
        return id >= 0 && id < values.length ? values[id] : null;
    }

    @Override
    protected void writeBiomeSurfaceBuilderData(ByteBuf buffer, BedrockCodecHelper helper, BiomeSurfaceBuilderData data) {
        // Match the optional surface and subsurface builders read by readDefinitionChunkGen.
        buffer.writeBoolean(data != null);
        if (data != null) {
            super.writeBiomeSurfaceBuilderData(buffer, helper, data);
        }
    }
}
