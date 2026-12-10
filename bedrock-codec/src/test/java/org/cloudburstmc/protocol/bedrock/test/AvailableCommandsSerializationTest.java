package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.data.EncodingSettings;
import org.cloudburstmc.protocol.bedrock.data.command.CommandData;
import org.cloudburstmc.protocol.bedrock.packet.AvailableCommandsPacket;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AvailableCommandsSerializationTest {

    private static final BedrockCodec CODEC = Bedrock_v2259.CODEC;
    private static final BedrockPacketSerializer<AvailableCommandsPacket> SERIALIZER =
            CODEC.getPacketDefinition(AvailableCommandsPacket.class).getSerializer();

    /**
     * The packet BDS 1.26.70 sends an operator, captured without the packet id.
     */
    private static byte[] bdsPacket() throws IOException {
        try (InputStream in = new GZIPInputStream(AvailableCommandsSerializationTest.class
                .getResourceAsStream("/available_commands_bds_1.26.70.bin.gz"))) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            for (int read; (read = in.read(chunk)) != -1; ) {
                out.write(chunk, 0, read);
            }
            return out.toByteArray();
        }
    }

    private static BedrockCodecHelper helper() {
        BedrockCodecHelper helper = CODEC.createHelper();
        // The packet has more entries than the default list limits allow
        helper.setEncodingSettings(EncodingSettings.UNLIMITED);
        return helper;
    }

    private static AvailableCommandsPacket decode(byte[] bytes) {
        ByteBuf buffer = Unpooled.wrappedBuffer(bytes);
        try {
            AvailableCommandsPacket packet = new AvailableCommandsPacket();
            SERIALIZER.deserialize(buffer, helper(), packet);
            assertEquals(0, buffer.readableBytes(), "bytes left after decoding");
            return packet;
        } finally {
            buffer.release();
        }
    }

    private static byte[] encode(AvailableCommandsPacket packet) {
        ByteBuf buffer = Unpooled.buffer();
        try {
            SERIALIZER.serialize(buffer, helper(), packet);
            return ByteBufUtil.getBytes(buffer);
        } finally {
            buffer.release();
        }
    }

    @Test
    void bdsPacketSurvivesReencoding() throws IOException {
        AvailableCommandsPacket packet = decode(bdsPacket());
        assertFalse(command(packet, "execute").getSubcommands().isEmpty(), "BDS chains /execute subcommands");
        assertTrue(command(packet, "op").getFlags().contains(CommandData.Flag.ALLOWED_FOR_TEACHER));

        AvailableCommandsPacket again = decode(encode(packet));
        assertEquals(packet.getCommands(), again.getCommands());
        // BDS sends enums (like CommandName) and values that no command references
        assertEquals(packet.getEnumValues(), again.getEnumValues());
        assertEquals(packet.getEnums(), again.getEnums());
        assertEquals(packet.getSoftEnums(), again.getSoftEnums());
    }

    private static CommandData command(AvailableCommandsPacket packet, String name) {
        return packet.getCommands().stream()
                .filter(command -> command.getName().equals(name))
                .findFirst().orElseThrow(AssertionError::new);
    }
}
