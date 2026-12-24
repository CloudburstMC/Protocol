package org.cloudburstmc.protocol.bedrock.test;

import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.codec.v2272.Bedrock_v2272;
import org.cloudburstmc.protocol.bedrock.data.EncodingSettings;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack.*;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundPackSettingsRemotePackCatalogPacket;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PackCatalogLimitsTest extends PacketSerializationTest {
    private final BedrockPacketSerializer<ClientboundPackSettingsRemotePackCatalogPacket> serializer =
            codec.getPacketDefinition(ClientboundPackSettingsRemotePackCatalogPacket.class).getSerializer();

    PackCatalogLimitsTest() {
        super(Bedrock_v2272.CODEC);
    }

    @Test
    void bothOptionTypesAcceptTwoThroughTwentyChoices() throws Exception {
        for (int count : new int[]{2, 20}) {
            List<Option> options = Collections.nCopies(count, new Option("a", "A"));
            roundTrip(catalog("", "", "", new Dropdown("p:d", "", options, "a"),
                    new MultiSelect("p:m", "", options, Collections.emptyList(), null)));
        }
    }

    @Test
    void bothOptionTypesRejectInvalidCountsOnReadAndWrite() {
        for (int count : new int[]{0, 1, 21}) {
            List<Option> options = Collections.nCopies(count, new Option("a", "A"));
            assertWriteRejected(catalog("", "", "", new Dropdown("p:d", "", options, "a")));
            assertWriteRejected(catalog("", "", "", new MultiSelect("p:m", "", options, Collections.emptyList(), null)));
            for (int type : new int[]{3, 4}) {
                // One pack with a UUID, four empty strings, three flags and one setting.
                buffer.clear();
                buffer.writeByte(1);
                buffer.writeZero(16 + 4 + 3);
                buffer.writeByte(1);
                buffer.writeByte(type);
                helper.writeString(buffer, type == 3 ? "dropdown" : "multiselect");
                helper.writeString(buffer, "p:s");
                helper.writeString(buffer, "");
                helper.writeArray(buffer, options, (buf, option) -> {
                    helper.writeString(buf, option.getName());
                    helper.writeString(buf, option.getText());
                });
                if (type == 3) {
                    helper.writeString(buffer, "a");
                } else {
                    buffer.writeZero(2);
                }
                buffer.writeZero(2);
                assertReadRejected();
            }
        }
    }

    @Test
    void multiSelectDefaultsAllowZeroThroughTwentyEntries() throws Exception {
        List<Option> options = Arrays.asList(new Option("a", "A"), new Option("b", "B"));
        roundTrip(catalog("", "", "", new MultiSelect("p:m", "", options, Collections.nCopies(20, "a"), null)));
        assertWriteRejected(catalog("", "", "", new MultiSelect("p:m", "", options, Collections.nCopies(21, "a"), null)));
    }

    @Test
    void packStringsRespectConfiguredAndProtocolLimits() throws Exception {
        String shortLimit = String.join("", Collections.nCopies(128, "é"));
        String longLimit = String.join("", Collections.nCopies(1024, "a"));
        helper.setEncodingSettings(EncodingSettings.UNLIMITED);
        roundTrip(catalog(shortLimit, shortLimit, longLimit));
        assertOversizedString(shortLimit + "a", "", "");
        assertOversizedString("", shortLimit + "a", "");
        assertOversizedString("", "", longLimit + "a");

        helper.setEncodingSettings(EncodingSettings.SERVER.toBuilder().maxStringLength(3).build());
        roundTrip(catalog("abc", "abc", "abc"));
        for (ClientboundPackSettingsRemotePackCatalogPacket packet : Arrays.asList(
                catalog("abcd", "", ""), catalog("", "abcd", ""), catalog("", "", "abcd"))) {
            buffer.clear();
            serializer.serialize(buffer, helper, packet);
            assertReadRejected();
        }
    }

    private void assertOversizedString(String contentId, String name, String description) {
        assertWriteRejected(catalog(contentId, name, description));
        buffer.clear();
        buffer.writeByte(1);
        buffer.writeZero(16 + 1);
        helper.writeString(buffer, contentId);
        helper.writeString(buffer, name);
        helper.writeString(buffer, description);
        buffer.writeZero(3 + 3);
        assertReadRejected();
    }

    private void assertReadRejected() {
        ClientboundPackSettingsRemotePackCatalogPacket packet = new ClientboundPackSettingsRemotePackCatalogPacket();
        assertThrows(IllegalArgumentException.class, () -> serializer.deserialize(buffer, helper, packet));
        assertTrue(packet.getPacks().isEmpty());
    }

    private void assertWriteRejected(ClientboundPackSettingsRemotePackCatalogPacket packet) {
        buffer.clear();
        assertThrows(IllegalArgumentException.class, () -> serializer.serialize(buffer, helper, packet));
    }

    private ClientboundPackSettingsRemotePackCatalogPacket catalog(String contentId, String name, String description, Setting... settings) {
        ClientboundPackSettingsRemotePackCatalogPacket packet = new ClientboundPackSettingsRemotePackCatalogPacket();
        packet.getPacks().add(new RemotePackSettingsPack(new UUID(1, 2), "1", contentId, name, description,
                false, false, false, Arrays.asList(settings), Collections.emptyMap(), Collections.emptyList()));
        return packet;
    }
}
