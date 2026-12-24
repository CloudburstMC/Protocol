package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v1001.serializer.BiomeDefinitionListSerializer_v1001;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeDefinitionChunkGenData;
import org.cloudburstmc.protocol.common.util.EnumValue;
import org.cloudburstmc.protocol.common.util.TypeMap;

public class BiomeDefinitionListSerializer_v2272 extends BiomeDefinitionListSerializer_v1001 {
    public static final BiomeDefinitionListSerializer_v2272 INSTANCE = new BiomeDefinitionListSerializer_v2272();

    @Override
    protected <E extends Enum<E>> EnumValue<E> readBiomeEnum(TypeMap<E> types, int id) {
        return EnumValue.decode(types, id);
    }

    @Override
    protected <E extends Enum<E>> int getBiomeEnumId(TypeMap<E> types, EnumValue<E> value) {
        return value.encode(types);
    }

    @Override
    protected void writeVillageType(ByteBuf buffer, BedrockCodecHelper helper, BiomeDefinitionChunkGenData data) {
        helper.writeOptionalNull(buffer, data.getVillageTypeValue(),
                (buf, value) -> buf.writeByte(value.encodeUnsignedByte(VILLAGE_TYPES)));
    }
}
