package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.*;

abstract class PacketSerializationTest {
    final BedrockCodec codec;
    final BedrockCodecHelper helper;
    final ByteBuf buffer = Unpooled.buffer();

    PacketSerializationTest(BedrockCodec codec) {
        this.codec = codec;
        this.helper = codec.createHelper();
    }

    @AfterEach
    void release() {
        buffer.release();
    }

    void roundTrip(BedrockPacket packet) throws Exception {
        buffer.clear();
        int id = codec.getPacketDefinition(packet.getClass()).getId();
        codec.tryEncode(helper, buffer, packet);
        assertEquals(packet, codec.tryDecode(helper, buffer, id));
        assertFalse(buffer.isReadable());
    }
}
