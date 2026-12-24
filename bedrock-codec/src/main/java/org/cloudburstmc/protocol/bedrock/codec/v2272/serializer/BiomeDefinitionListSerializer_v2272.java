package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import org.cloudburstmc.protocol.bedrock.codec.v1001.serializer.BiomeDefinitionListSerializer_v1001;

public class BiomeDefinitionListSerializer_v2272 extends BiomeDefinitionListSerializer_v1001 {
    public static final BiomeDefinitionListSerializer_v2272 INSTANCE = new BiomeDefinitionListSerializer_v2272();

    @Override
    protected <T extends Enum<T>> T readBiomeEnum(T[] values, int id) {
        return id >= 0 && id < values.length ? values[id] : null;
    }

    @Override
    protected Integer getBiomeEnumId(Enum<?> value, Integer unknownId) {
        if (value != null) {
            return value.ordinal();
        }
        return unknownId;
    }
}
