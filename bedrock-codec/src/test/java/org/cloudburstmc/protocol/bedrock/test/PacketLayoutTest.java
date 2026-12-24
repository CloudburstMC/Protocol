package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBufUtil;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v2272.Bedrock_v2272;
import org.cloudburstmc.protocol.bedrock.codec.v2272.serializer.StartGameSerializer_v2272;
import org.cloudburstmc.protocol.bedrock.data.ManagedChatJoinInfo;
import org.cloudburstmc.protocol.bedrock.data.PlayerActionType;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack;
import org.cloudburstmc.protocol.bedrock.data.ServerConfigurationJoinInfo;
import org.cloudburstmc.protocol.bedrock.data.ShiftCollection;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack.*;
import org.cloudburstmc.protocol.bedrock.data.attributelayer.*;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraEase;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PacketLayoutTest extends PacketSerializationTest {

    PacketLayoutTest() {
        super(Bedrock_v2272.CODEC);
    }

    @Test
    void packetIdsAreVersioned() {
        assertNull(codec.getPacketDefinition(MotionPredictionHintsPacket.class));
        assertNotNull(Bedrock_v2259.CODEC.getPacketDefinition(MotionPredictionHintsPacket.class));
        assertNull(Bedrock_v2259.CODEC.getPacketDefinition(368));
        assertEquals(368, codec.getPacketDefinition(ClientboundPackSettingsRemotePackCatalogPacket.class).getId());
        assertEquals(369, codec.getPacketDefinition(ClientboundShiftCollectionsPacket.class).getId());
    }

    @Test
    void managedChat() {
        class JoinSerializer extends StartGameSerializer_v2272 {
            void check(ManagedChatJoinInfo chat, String hex) {
                buffer.clear();
                ServerConfigurationJoinInfo info = new ServerConfigurationJoinInfo(null, null, null, chat);
                writeServerJoinInfo(buffer, helper, info);
                assertEquals(hex, ByteBufUtil.hexDump(buffer));
                assertEquals(info, readServerJoinInfo(buffer, helper));
                assertFalse(buffer.isReadable());
            }
        }
        JoinSerializer serializer = new JoinSerializer();
        serializer.check(null, "00000000");
        serializer.check(new ManagedChatJoinInfo(true), "000000010100");
        serializer.check(new ManagedChatJoinInfo(false, true), "000000010001");
    }

    @Test
    void compositeAttributes() throws Exception {
        LightingAttributeData lighting = LightingAttributeData.builder()
                .sunIlluminance(2f)
                .ambientColor(new ColorAttributeData.ArrayColor(new int[]{1, 2, 3}))
                .build();
        AtmosphereAttributeData atmosphere = AtmosphereAttributeData.builder()
                .skyZenithColor(new ColorAttributeData.StringColor("#123456"))
                .operation(CompositeAttributeOperation.ALPHA_BLEND)
                .build();
        ColorAttributeData color = new ColorAttributeData(new ColorAttributeData.ArrayColor(new int[]{1, 2, 3, 4}),
                ColorAttributeData.Operation.ALPHA_BLEND);
        StringAttributeData text = new StringAttributeData("test", StringAttributeData.Operation.OVERRIDE);
        ClientboundAttributeLayerSyncPacket packet = new ClientboundAttributeLayerSyncPacket();
        packet.setData(new UpdateEnvironmentAttributesData("layer", 0, Arrays.asList(
                new EnvironmentAttributeData("constant", null, lighting, null, 0, 0, null, null, 0, false, null, null),
                new EnvironmentAttributeData("transition", color, null, atmosphere, 1, 2, CameraEase.LINEAR,
                        "clock", 0, false, null, null),
                new EnvironmentAttributeData("noise", atmosphere, null, lighting, 1, 2, CameraEase.LINEAR,
                        "clock", 1, true, "noise", new NoiseAlignment(NoiseAlignment.Type.MIN_LOCAL_TRANSITION_END, 1)),
                new EnvironmentAttributeData("string", null, text, null, 0, 0, null, null, 0, false, null, null))));
        roundTrip(packet);
    }

    @Test
    void shiftStepsMovedToCollections() throws Exception {
        ClientboundShiftCollectionsPacket collections = new ClientboundShiftCollectionsPacket();
        collections.getCollections().add(new ShiftCollection("a", Arrays.asList("b", "c")));
        ClientboundShiftCollectionsPacket decoded = (ClientboundShiftCollectionsPacket) roundTrip(collections);
        assertThrows(UnsupportedOperationException.class, () -> decoded.getCollections().get(0).getSteps().set(0, "x"));
        decoded.getCollections().clear();
        assertEquals("0101610201620163", ByteBufUtil.hexDump(buffer, 0, buffer.writerIndex()));
        ClientboundTextureShiftPacket shift = new ClientboundTextureShiftPacket();
        shift.setCollectionName("a");
        shift.setFromStep("b");
        shift.setToStep("c");
        shift.setAction(ClientboundTextureShiftPacket.Action.START);
        shift.setTotalLengthTicks(10);
        roundTrip(shift);
        assertEquals("02016101620163000a00", ByteBufUtil.hexDump(buffer, 0, buffer.writerIndex()));
    }

    @Test
    void fadeOut() throws Exception {
        ClientboundPlayAudioContentPacket packet = new ClientboundPlayAudioContentPacket();
        packet.setSharedMetadata("");
        packet.setPlaybackContent("");
        packet.setPlaybackType(ClientboundPlayAudioContentPacket.AudioContentPlaybackType.MUSIC);
        PlaySoundPacket sound = new PlaySoundPacket();
        sound.setSound("test");
        sound.setPosition(Vector3f.ZERO);
        packet.setPlaySound(sound);
        for (BedrockCodec legacy : Arrays.asList(Bedrock_v2225.CODEC, Bedrock_v2259.CODEC)) {
            BedrockCodecHelper legacyHelper = legacy.createHelper();
            legacy.tryEncode(legacyHelper, buffer, packet);
            int id = legacy.getPacketDefinition(ClientboundPlayAudioContentPacket.class).getId();
            assertEquals(packet, legacy.tryDecode(legacyHelper, buffer, id));
            assertFalse(buffer.isReadable());
            buffer.clear();
        }
        roundTrip(packet);
        packet.setFadeOutSeconds(1.5f);
        roundTrip(packet);
    }

    @Test
    void packSettings() throws Exception {
        List<Option> options = Arrays.asList(new Option("a", "A"), new Option("b", "B"));
        List<Setting> settings = Arrays.asList(new Label("settings"), new Toggle("p:t", "toggle", true),
                new Slider("p:s", "slider", 0, 10, 1, 2), new Dropdown("p:d", "dropdown", options, "a"),
                new MultiSelect("p:m", "multi", options, Collections.singletonList("b"), null));
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("p:t", true);
        values.put("p:s", 2f);
        values.put("p:d", "a");
        values.put("p:m", Arrays.asList("a", "b"));
        ClientboundPackSettingsRemotePackCatalogPacket packet = new ClientboundPackSettingsRemotePackCatalogPacket();
        packet.getPacks().add(new RemotePackSettingsPack(new UUID(1, 2), "1.0.0", "content", "name", "pack",
                true, false, true, settings, values, Arrays.asList(
                        new Localization("pack.title", Collections.singletonMap("en_US", "Title")),
                        new Localization("pack.title", Collections.singletonMap("fr_FR", "Titre")))));
        ClientboundPackSettingsRemotePackCatalogPacket catalog = (ClientboundPackSettingsRemotePackCatalogPacket) roundTrip(packet);
        RemotePackSettingsPack pack = catalog.getPacks().get(0);
        assertEquals(Arrays.asList("p:t", "p:s", "p:d", "p:m"), new ArrayList<>(pack.getValues().keySet()));
        assertThrows(UnsupportedOperationException.class, () -> pack.getSettings().clear());
        assertThrows(UnsupportedOperationException.class, () -> pack.getLocalizationKeys().clear());
        assertThrows(UnsupportedOperationException.class, () -> pack.getLocalizationKeys().get(0).getLocalizedValues().clear());
        assertThrows(UnsupportedOperationException.class, () -> pack.getValues().remove("p:m"));
        assertThrows(UnsupportedOperationException.class, () -> ((List<?>) pack.getValues().get("p:m")).clear());
        MultiSelect multi = (MultiSelect) pack.getSettings().get(4);
        assertThrows(UnsupportedOperationException.class, () -> multi.getOptions().clear());
        assertThrows(UnsupportedOperationException.class, () -> multi.getDefaults().set(0, "a"));
        catalog.getPacks().clear();

        ServerboundPackSettingChangePacket change = new ServerboundPackSettingChangePacket();
        change.setPackId(packet.getPacks().get(0).getPackId());
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            change.setPackSettingName(entry.getKey());
            change.setPackSettingValue(entry.getValue());
            ServerboundPackSettingChangePacket decoded = (ServerboundPackSettingChangePacket) roundTrip(change);
            if (decoded.getPackSettingValue() instanceof List) {
                ((List<?>) decoded.getPackSettingValue()).clear();
            }
        }
    }

    @Test
    void inheritedEncodings() throws Exception {
        assertEquals(20, PlayerActionType.SET_ENCHANTMENT_SEED.ordinal());
        assertSame(Bedrock_v2259.CODEC.getPacketDefinition(ResourcePacksInfoPacket.class).getSerializer(),
                codec.getPacketDefinition(ResourcePacksInfoPacket.class).getSerializer());
        BookEditPacket book = new BookEditPacket();
        book.setInventorySlot(9);
        book.setAction(BookEditPacket.Action.DELETE_PAGE);
        roundTrip(book);
        SpawnParticleEffectPacket particle = new SpawnParticleEffectPacket();
        particle.setIdentifier("test");
        particle.setPosition(Vector3f.ZERO);
        particle.setMolangVariablesJson(Optional.of("variable.foo = 1;"));
        roundTrip(particle);
    }
}
