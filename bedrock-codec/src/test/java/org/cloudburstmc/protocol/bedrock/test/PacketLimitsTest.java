package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBufUtil;
import org.cloudburstmc.protocol.bedrock.codec.v2272.Bedrock_v2272;
import org.cloudburstmc.protocol.bedrock.data.EncodingSettings;
import org.cloudburstmc.protocol.bedrock.data.diagnostics.*;
import org.cloudburstmc.protocol.bedrock.data.map.MapPixel;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PacketLimitsTest extends PacketSerializationTest {

    PacketLimitsTest() {
        super(Bedrock_v2272.CODEC);
    }

    @Test
    void summaries() throws Exception {
        ServerboundDiagnosticsPacket packet = new ServerboundDiagnosticsPacket();
        roundTrip(packet);
        packet.getEntityDiagnostics().add(new EntityDiagnosticTimingInfo("name", "type", 1, (byte) 2, null, "dimension"));
        packet.getSystemDiagnostics().add(new SystemDiagnosticTimingInfo("display", 3, 4, (byte) 5));
        packet.getSystemCategories().add(new SystemCategory("category", 6));
        packet.getWhiskerScopes().add(new WhiskerScopeDataSummary("label", "  ", 7, 8, 9));
        roundTrip(packet);
        packet.getWhiskerScopes().add(new WhiskerScopeDataSummary("label", "123456789", 0, 0, 0));
        buffer.clear();
        codec.tryEncode(helper, buffer, packet);
        assertThrows(IllegalArgumentException.class, () -> codec.getPacketDefinition(ServerboundDiagnosticsPacket.class)
                .getSerializer().deserialize(buffer, helper, new ServerboundDiagnosticsPacket()));
    }

    @Test
    void diagnosticsRespectConfiguredAndProtocolLimits() throws Exception {
        ServerboundDiagnosticsPacket packet = new ServerboundDiagnosticsPacket();
        SystemDiagnosticTimingInfo timing = new SystemDiagnosticTimingInfo("test", 1, 2, (byte) 3);
        packet.getSystemDiagnostics().addAll(Collections.nCopies(1025, timing));
        helper.setEncodingSettings(EncodingSettings.SERVER);
        assertDiagnosticsRejected(packet);

        helper.setEncodingSettings(EncodingSettings.UNLIMITED);
        roundTrip(packet);
        packet.getSystemDiagnostics().addAll(Collections.nCopies(8192 - 1025, timing));
        roundTrip(packet);
        packet.getSystemDiagnostics().add(timing);
        assertDiagnosticsRejected(packet);

        helper.setEncodingSettings(EncodingSettings.SERVER.toBuilder().maxStringLength(3).build());
        packet.getSystemDiagnostics().clear();
        packet.getSystemDiagnostics().add(timing);
        assertDiagnosticsRejected(packet);
    }

    private void assertDiagnosticsRejected(ServerboundDiagnosticsPacket packet) throws Exception {
        buffer.clear();
        codec.tryEncode(helper, buffer, packet);
        assertThrows(IllegalArgumentException.class, () -> codec.getPacketDefinition(ServerboundDiagnosticsPacket.class)
                .getSerializer().deserialize(buffer, helper, new ServerboundDiagnosticsPacket()));
    }

    @Test
    void stringListsCheckLengthsBeforeAllocation() {
        helper.setEncodingSettings(EncodingSettings.SERVER.toBuilder().maxListSize(1).build());
        buffer.writeBytes(ByteBufUtil.decodeHexDump("020000"));
        assertThrows(IllegalArgumentException.class, () -> helper.readStringList(buffer, 20));
        helper.setEncodingSettings(EncodingSettings.UNLIMITED);
        buffer.readerIndex(0);
        assertThrows(IllegalArgumentException.class, () -> helper.readStringList(buffer, 1));
        buffer.readerIndex(0);
        assertEquals(Arrays.asList("", ""), helper.readStringList(buffer, 2));
        assertFalse(buffer.isReadable());

        for (int invalid : new int[]{-1, Integer.MAX_VALUE, 2}) {
            buffer.clear();
            VarInts.writeUnsignedInt(buffer, invalid);
            buffer.writeByte(0);
            assertThrows(IllegalArgumentException.class, () -> helper.readStringList(buffer));
        }
    }

    @Test
    void mapPixelIndexIsBounded() throws Exception {
        MapInfoRequestPacket packet = new MapInfoRequestPacket();
        packet.getPixels().add(new MapPixel(42, 16383));
        roundTrip(packet);
        buffer.clear();
        VarInts.writeLong(buffer, 1);
        buffer.writeIntLE(1);
        buffer.writeIntLE(42);
        buffer.writeShortLE(16384);
        assertThrows(IllegalArgumentException.class, () -> codec.getPacketDefinition(MapInfoRequestPacket.class)
                .getSerializer().deserialize(buffer, helper, new MapInfoRequestPacket()));
    }
}
