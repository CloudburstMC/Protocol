package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v291.Bedrock_v291;
import org.cloudburstmc.protocol.bedrock.codec.v354.Bedrock_v354;
import org.cloudburstmc.protocol.bedrock.data.MapDecoration;
import org.cloudburstmc.protocol.bedrock.data.MapTrackedObject;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundMapItemDataPacket;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LegacyMapUpdateTest {
    @Test
    void decorationsWithoutTrackedObjects() {
        ClientboundMapItemDataPacket packet = new ClientboundMapItemDataPacket();
        packet.setDecorations(Collections.singletonList(new MapDecoration(1, 2, 3, 4, "Home", 5)));

        ClientboundMapItemDataPacket decoded = roundTrip(Bedrock_v291.CODEC, packet);
        assertEquals(packet.getDecorations(), decoded.getDecorations());
        assertTrue(decoded.getTrackedObjects().isEmpty());
    }

    @Test
    void trackedObjectsWithoutDecorations() {
        ClientboundMapItemDataPacket packet = new ClientboundMapItemDataPacket();
        packet.setTrackedObjects(Collections.singletonList(new MapTrackedObject(42L)));

        ClientboundMapItemDataPacket decoded = roundTrip(Bedrock_v291.CODEC, packet);
        assertEquals(packet.getTrackedObjects(), decoded.getTrackedObjects());
        assertTrue(decoded.getDecorations().isEmpty());
    }

    @Test
    void missingScaleDefaultsToZero() {
        ClientboundMapItemDataPacket packet = new ClientboundMapItemDataPacket();
        packet.setTrackedObjects(Collections.singletonList(new MapTrackedObject(42L)));

        ClientboundMapItemDataPacket decoded = roundTrip(Bedrock_v354.CODEC, packet);
        assertEquals((byte) 0, decoded.getScale());
        assertEquals(packet.getTrackedObjects(), decoded.getTrackedObjects());
    }

    private static ClientboundMapItemDataPacket roundTrip(BedrockCodec codec, ClientboundMapItemDataPacket packet) {
        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.tryEncode(codec.createHelper(), buffer, packet);
            ClientboundMapItemDataPacket decoded = (ClientboundMapItemDataPacket) codec.tryDecode(
                    codec.createHelper(), buffer, 67, PacketRecipient.CLIENT);
            assertFalse(buffer.isReadable());
            return decoded;
        } finally {
            buffer.release();
        }
    }
}
