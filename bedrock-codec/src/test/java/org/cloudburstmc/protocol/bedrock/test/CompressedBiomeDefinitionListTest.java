package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.UnpooledByteBufAllocator;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v582.Bedrock_v582;
import org.cloudburstmc.protocol.bedrock.packet.CompressedBiomeDefinitionListPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CompressedBiomeDefinitionListTest {

    @Test
    void releasesTemporaryBuffersAfterRoundTrip() throws Exception {
        BedrockCodec codec = Bedrock_v582.CODEC;
        BedrockCodecHelper helper = codec.createHelper();
        CompressedBiomeDefinitionListPacket packet = new CompressedBiomeDefinitionListPacket();
        packet.setDefinitions(NbtMap.builder().putByte("value", (byte) 0xff).build());

        UnpooledByteBufAllocator allocator = new UnpooledByteBufAllocator(false);
        ByteBuf buffer = allocator.heapBuffer();
        try {
            codec.tryEncode(helper, buffer, packet);
            int id = codec.getPacketDefinition(packet.getClass()).getId();
            assertEquals(packet, codec.tryDecode(helper, buffer, id));
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }

        assertEquals(0, allocator.metric().usedHeapMemory());
        assertEquals(0, allocator.metric().usedDirectMemory());
    }
}
