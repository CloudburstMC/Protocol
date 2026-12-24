package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.PacketSerializeException;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v2272.Bedrock_v2272;
import org.cloudburstmc.protocol.bedrock.data.CoordinateEvaluationOrder;
import org.cloudburstmc.protocol.bedrock.data.RandomDistributionType;
import org.cloudburstmc.protocol.bedrock.data.VillageType;
import org.cloudburstmc.protocol.bedrock.data.biome.*;
import org.cloudburstmc.protocol.bedrock.packet.BiomeDefinitionListPacket;
import org.cloudburstmc.protocol.common.util.EnumValue;
import org.cloudburstmc.protocol.common.util.index.Unindexed;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class BiomeDefinitionListSerializationTest {
    private final ByteBuf buffer = Unpooled.buffer();

    @AfterEach
    void release() {
        buffer.release();
    }

    private BiomeDefinitionListPacket packet(Integer distribution, Integer order, EnumValue<VillageType> village,
                                               BiomeSurfaceBuilderData surface, BiomeSurfaceBuilderData subsurface) {
        BiomeCoordinateData coordinate = BiomeCoordinateData.of(null, new Unindexed<>("0"), null, new Unindexed<>("1"),
                0, 1, distribution == null ? EnumValue.known(RandomDistributionType.UNIFORM) : EnumValue.unknown(distribution));
        BiomeScatterParamData scatter = BiomeScatterParamData.of(Collections.singletonList(coordinate),
                order == null ? EnumValue.known(CoordinateEvaluationOrder.XYZ) : EnumValue.unknown(order),
                null, new Unindexed<>("chance"),
                1, 2, null, new Unindexed<>("iterations"));
        BiomeConsolidatedFeatureData feature = new BiomeConsolidatedFeatureData(scatter, "feature", "id", "pass", false);
        BiomeDefinitionChunkGenData chunk = BiomeDefinitionChunkGenData.of(null, Collections.singletonList(feature),
                null, null, null, false, false, false, false, null, null, null, null, null, null,
                village, surface, subsurface);
        BiomeDefinitionData biome = new BiomeDefinitionData(null, 0, 0, 0, 0, 0, Color.BLUE, true, Collections.emptyList(), chunk);
        BiomeDefinitionListPacket packet = new BiomeDefinitionListPacket();
        packet.setBiomes(new BiomeDefinitions(Collections.singletonMap("biome", biome)));
        return packet;
    }

    private BiomeDefinitionChunkGenData roundTrip(BedrockCodec codec, BiomeDefinitionListPacket packet) throws Exception {
        BedrockCodecHelper helper = codec.createHelper();
        int id = codec.getPacketDefinition(BiomeDefinitionListPacket.class).getId();
        buffer.clear();
        codec.tryEncode(helper, buffer, packet);
        BiomeDefinitionListPacket decoded = (BiomeDefinitionListPacket) codec.tryDecode(helper, buffer, id);
        assertFalse(buffer.isReadable());
        return decoded.getBiomes().getDefinitions().get("biome").getChunkGenData();
    }

    @Test
    void optionalBuildersStayAlignedAcrossVersions() throws Exception {
        BiomeSurfaceBuilderData builder = new BiomeSurfaceBuilderData(null, true, false, false, false, null, null, null);
        for (BedrockCodec codec : Arrays.asList(Bedrock_v975.CODEC, Bedrock_v2259.CODEC, Bedrock_v2272.CODEC)) {
            for (int flags = 0; flags < 4; flags++) {
                BiomeSurfaceBuilderData surface = (flags & 1) == 0 ? null : builder;
                BiomeSurfaceBuilderData subsurface = (flags & 2) == 0 ? null : builder;
                BiomeDefinitionChunkGenData chunk = roundTrip(codec,
                        packet(null, null, EnumValue.known(VillageType.TAIGA), surface, subsurface));
                assertEquals(surface, chunk.getSurfaceBuilderData());
                assertEquals(subsurface, chunk.getSubsurfaceBuilderData());
                assertEquals(VillageType.TAIGA, chunk.getVillageType());
                BiomeScatterParamData scatter = chunk.getConsolidatedFeatures().get(0).getScatter();
                assertEquals(CoordinateEvaluationOrder.XYZ, scatter.getEvalOrder());
                assertEquals(RandomDistributionType.UNIFORM, scatter.getCoordinates().get(0).getDistribution());
                assertEquals("iterations", scatter.getIterations());
            }
        }
    }

    @Test
    void absentVillageHasNoEnumValue() throws Exception {
        BiomeDefinitionChunkGenData chunk = roundTrip(Bedrock_v2272.CODEC, packet(null, null, null, null, null));
        assertNull(chunk.getVillageTypeValue());
        assertNull(chunk.getVillageType());
    }

    @Test
    void onlyPreviewWritesUnknownIds() throws Exception {
        BedrockCodec legacy = Bedrock_v2259.CODEC;
        for (BiomeDefinitionListPacket packet : Arrays.asList(packet(300, null, null, null, null),
                packet(null, -12, null, null, null), packet(null, null, EnumValue.unknown(250), null, null))) {
            buffer.clear();
            PacketSerializeException error = assertThrows(PacketSerializeException.class,
                    () -> legacy.tryEncode(legacy.createHelper(), buffer, packet));
            assertTrue(error.getCause() instanceof IllegalArgumentException);
        }

        BiomeDefinitionChunkGenData chunk = roundTrip(Bedrock_v2272.CODEC,
                packet(300, -12, EnumValue.unknown(250), null, null));
        assertFalse(chunk.getVillageTypeValue().isKnown());
        assertNull(chunk.getVillageType());
        assertEquals(250, chunk.getVillageTypeValue().getUnknownId());
        BiomeScatterParamData scatter = chunk.getConsolidatedFeatures().get(0).getScatter();
        assertFalse(scatter.getEvalOrderValue().isKnown());
        assertNull(scatter.getEvalOrder());
        assertEquals(-12, scatter.getEvalOrderValue().getUnknownId());
        BiomeCoordinateData coordinate = scatter.getCoordinates().get(0);
        assertFalse(coordinate.getDistributionValue().isKnown());
        assertNull(coordinate.getDistribution());
        assertEquals(300, coordinate.getDistributionValue().getUnknownId());
        assertEquals("iterations", scatter.getIterations());
    }
}
