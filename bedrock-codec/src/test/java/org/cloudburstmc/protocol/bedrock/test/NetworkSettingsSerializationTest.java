package org.cloudburstmc.protocol.bedrock.test;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v2272.Bedrock_v2272;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.packet.NetworkSettingsPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NetworkSettingsSerializationTest extends PacketSerializationTest {

    NetworkSettingsSerializationTest() {
        super(Bedrock_v2272.CODEC);
    }

    @Test
    void compressionIds() throws Exception {
        NetworkSettingsPacket packet = new NetworkSettingsPacket();
        packet.setCompressionAlgorithm(PacketCompressionAlgorithm.ZSTD);
        roundTrip(packet);
        assertEquals(2, buffer.getUnsignedShortLE(2));
        packet.setCompressionAlgorithm(PacketCompressionAlgorithm.NONE);
        roundTrip(packet);
        assertEquals(65535, buffer.getUnsignedShortLE(2));
    }

    @Test
    void legacyCompressionAcceptsBothNoneIds() throws Exception {
        BedrockCodec legacy = Bedrock_v2259.CODEC;
        BedrockCodecHelper legacyHelper = legacy.createHelper();
        int id = legacy.getPacketDefinition(NetworkSettingsPacket.class).getId();
        NetworkSettingsPacket packet = new NetworkSettingsPacket();
        packet.setCompressionAlgorithm(PacketCompressionAlgorithm.NONE);
        legacy.tryEncode(legacyHelper, buffer, packet);
        assertEquals(2, buffer.getUnsignedShortLE(2));
        assertEquals(packet, legacy.tryDecode(legacyHelper, buffer, id));

        buffer.readerIndex(0);
        buffer.setShortLE(2, 0xffff);
        assertEquals(packet, legacy.tryDecode(legacyHelper, buffer, id));
        assertFalse(buffer.isReadable());
    }
}
