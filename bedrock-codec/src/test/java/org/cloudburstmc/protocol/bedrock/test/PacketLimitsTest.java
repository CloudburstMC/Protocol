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
    void readListPreservesOrderAndExposesAnUnmodifiableResult() {
        for (int size : new int[]{0, 1, 2, 128}) {
            buffer.clear();
            VarInts.writeUnsignedInt(buffer, size);
            for (int i = 0; i < size; i++) {
                buffer.writeByte(i);
            }

            List<Integer> values = helper.readList(buffer, (buf, h) -> (int) buf.readUnsignedByte());
            assertEquals(size, values.size());
            for (int i = 0; i < size; i++) {
                assertEquals(i, values.get(i).intValue());
            }
            assertFalse(buffer.isReadable());
            assertThrows(UnsupportedOperationException.class, () -> values.add(1));
        }
    }

    @Test
    void readListAppendsToPacketListsWithoutReplacingExistingEntries() {
        List<String> values = new ArrayList<>(Collections.singletonList("a"));
        buffer.writeBytes(ByteBufUtil.decodeHexDump("0201620163"));
        helper.readList(buffer, values, (buf, h) -> h.readString(buf), 2);
        assertEquals(Arrays.asList("a", "b", "c"), values);
        values.add("d");
        assertFalse(buffer.isReadable());
    }

    @Test
    void bothListReadersRejectInvalidSizesBeforeReadingEntries() {
        helper.setEncodingSettings(EncodingSettings.UNLIMITED);
        for (int invalid : new int[]{-1, Integer.MAX_VALUE, 2}) {
            buffer.clear();
            VarInts.writeUnsignedInt(buffer, invalid);
            buffer.writeByte(0);
            assertThrows(IllegalArgumentException.class, () -> helper.readList(buffer, (buf, h) -> buf.readByte()));
            assertEquals(1, buffer.readableBytes());
            buffer.readerIndex(0);
            assertThrows(IllegalArgumentException.class, () -> helper.readStringList(buffer));
            assertEquals(1, buffer.readableBytes());
        }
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
    }

    @Test
    void readMapPreservesOrderAndUsesTheLastValueForRepeatedKeys() {
        // An empty map, a singleton and three entries with the first key repeated.
        buffer.writeByte(0);
        buffer.writeBytes(ByteBufUtil.decodeHexDump("01070178"));
        buffer.writeBytes(ByteBufUtil.decodeHexDump("03090161020162090163"));
        Map<Integer, String> empty = helper.readMap(buffer, VarInts::readUnsignedInt, helper::readString);
        assertTrue(empty.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> empty.put(1, "x"));

        Map<Integer, String> single = helper.readMap(buffer, VarInts::readUnsignedInt, helper::readString);
        assertEquals(Collections.singletonMap(7, "x"), single);
        assertThrows(UnsupportedOperationException.class, () -> single.remove(7));

        Map<Integer, String> values = helper.readMap(buffer, VarInts::readUnsignedInt, helper::readString, 3);
        assertEquals(Arrays.asList(9, 2), new ArrayList<>(values.keySet()));
        assertEquals(Arrays.asList("c", "b"), new ArrayList<>(values.values()));
        assertThrows(UnsupportedOperationException.class, () -> values.put(9, "x"));
        assertFalse(buffer.isReadable());
    }

    @Test
    void readMapChecksConfiguredAndFieldLimitsBeforeReadingEntries() {
        buffer.writeBytes(ByteBufUtil.decodeHexDump("0200000100"));
        helper.setEncodingSettings(EncodingSettings.SERVER.toBuilder().maxListSize(1).build());
        assertThrows(IllegalArgumentException.class, () -> helper.readMap(buffer, VarInts::readUnsignedInt, helper::readString, 2));
        assertEquals(1, buffer.readerIndex());

        helper.setEncodingSettings(EncodingSettings.UNLIMITED);
        buffer.readerIndex(0);
        assertThrows(IllegalArgumentException.class, () -> helper.readMap(buffer, VarInts::readUnsignedInt, helper::readString, 1));
        assertEquals(1, buffer.readerIndex());
    }

    @Test
    void catalogRejectsACountThatCannotFitTheMapEntries() {
        // One pack with a UUID, four empty strings, three flags and no setting definitions.
        buffer.writeByte(1);
        buffer.writeZero(16 + 4 + 3 + 1);
        // Two entries need at least four bytes even with empty keys.
        buffer.writeByte(2);
        buffer.writeZero(3);
        ClientboundPackSettingsRemotePackCatalogPacket packet = new ClientboundPackSettingsRemotePackCatalogPacket();
        assertThrows(IllegalArgumentException.class, () -> codec.getPacketDefinition(ClientboundPackSettingsRemotePackCatalogPacket.class)
                .getSerializer().deserialize(buffer, helper, packet));
        assertEquals(3, buffer.readableBytes());
        assertTrue(packet.getPacks().isEmpty());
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
