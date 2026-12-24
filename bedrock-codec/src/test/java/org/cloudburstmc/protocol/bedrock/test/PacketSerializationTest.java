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

    BedrockPacket roundTrip(BedrockPacket packet) throws Exception {
        return roundTrip(codec, packet);
    }

    BedrockPacket roundTrip(BedrockCodec version, BedrockPacket packet) throws Exception {
        BedrockCodecHelper versionHelper = version == codec ? helper : version.createHelper();
        buffer.clear();
        int id = version.getPacketDefinition(packet.getClass()).getId();
        version.tryEncode(versionHelper, buffer, packet);
        BedrockPacket decoded = version.tryDecode(versionHelper, buffer, id);
        assertEquals(packet, decoded);
        assertFalse(buffer.isReadable());
        return decoded;
    }
}
