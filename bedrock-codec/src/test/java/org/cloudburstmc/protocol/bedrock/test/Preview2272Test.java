package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.PacketSerializeException;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v2272.Bedrock_v2272;
import org.cloudburstmc.protocol.bedrock.codec.v2272.serializer.StartGameSerializer_v2272;
import org.cloudburstmc.protocol.bedrock.data.EncodingSettings;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.ManagedChatJoinInfo;
import org.cloudburstmc.protocol.bedrock.data.PassengerOfBlockArguments;
import org.cloudburstmc.protocol.bedrock.data.PlayerActionType;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack;
import org.cloudburstmc.protocol.bedrock.data.ServerConfigurationJoinInfo;
import org.cloudburstmc.protocol.bedrock.data.ShiftCollection;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack.*;
import org.cloudburstmc.protocol.bedrock.data.attributelayer.*;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraEase;
import org.cloudburstmc.protocol.bedrock.data.diagnostics.*;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.DropAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.bedrock.data.map.MapPixel;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class Preview2272Test {
    private final BedrockCodec codec = Bedrock_v2272.CODEC;
    private final BedrockCodecHelper helper = codec.createHelper();
    private final ByteBuf buffer = Unpooled.buffer();

    @AfterEach
    void release() {
        buffer.release();
    }

    private void roundTrip(BedrockPacket packet) throws Exception {
        buffer.clear();
        int id = codec.getPacketDefinition(packet.getClass()).getId();
        codec.tryEncode(helper, buffer, packet);
        assertEquals(packet, codec.tryDecode(helper, buffer, id));
        assertFalse(buffer.isReadable());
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
        roundTrip(collections);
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
        roundTrip(packet);

        ServerboundPackSettingChangePacket change = new ServerboundPackSettingChangePacket();
        change.setPackId(packet.getPacks().get(0).getPackId());
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            change.setPackSettingName(entry.getKey());
            change.setPackSettingValue(entry.getValue());
            roundTrip(change);
        }
    }

    @Test
    void unknownPermissionsDoNotGrantExistingRoles() throws Exception {
        UpdateAbilitiesPacket packet = new UpdateAbilitiesPacket();
        packet.setUnknownPlayerPermissionId(255);
        packet.setUnknownCommandPermissionId(250);
        roundTrip(packet);
        assertEquals("0000000000000000fffa00", ByteBufUtil.hexDump(buffer, 0, buffer.writerIndex()));
        AddPlayerPacket player = new AddPlayerPacket();
        buffer.readerIndex(0);
        helper.readPlayerAbilities(buffer, player);
        assertNull(player.getPlayerPermission());
        assertNull(player.getCommandPermission());
        assertEquals(255, player.getUnknownPlayerPermissionId().intValue());
        assertEquals(250, player.getUnknownCommandPermissionId().intValue());
    }

    @Test
    void unknownInventoryAndGameModeIdsArePreserved() throws Exception {
        SetPlayerInventoryOptionsPacket options = new SetPlayerInventoryOptionsPacket();
        options.setUnknownLeftTabId(-3);
        options.setUnknownRightTabId(300);
        options.setFiltering(true);
        options.setUnknownLayoutId(-1);
        options.setUnknownCraftingLayoutId(255);
        roundTrip(options);

        UpdatePlayerGameTypePacket game = new UpdatePlayerGameTypePacket();
        game.setUnknownGameTypeId(-8);
        game.setEntityId(1234L);
        game.setTick(56);
        roundTrip(game);

        ContainerRegistryCleanupPacket cleanup = new ContainerRegistryCleanupPacket();
        cleanup.getContainers().add(new FullContainerName(null, 12345, 254));
        roundTrip(cleanup);
        assertEquals("01fe0139300000", ByteBufUtil.hexDump(buffer, 0, buffer.writerIndex()));
    }

    @Test
    void itemStacksRequireKnownContainers() throws Exception {
        // A drop request and an OK response with one hotbar container (0x1c).
        checkStackContainer(ItemStackRequestPacket.class, "0102010303011c000001000000000006000000", 6);
        checkStackContainer(ItemStackResponsePacket.class, "01000201011c0000", 5);

        FullContainerName unknown = new FullContainerName(null, null, 255);
        ItemStackRequestSlotData slot = new ItemStackRequestSlotData(null, 0, 1, unknown);
        ItemStackRequestPacket request = new ItemStackRequestPacket();
        request.getRequests().add(new ItemStackRequest(1,
                new ItemStackRequestAction[]{new DropAction(1, slot, false)}, new String[0]));
        assertThrows(PacketSerializeException.class, () -> codec.tryEncode(helper, buffer, request));
        ItemStackResponseContainer response = new ItemStackResponseContainer(null, Collections.emptyList(), unknown);
        assertThrows(IllegalArgumentException.class, () -> helper.writeItemStackResponseContainer(buffer, response));
    }

    private void checkStackContainer(Class<? extends BedrockPacket> type, String hex, int offset) throws Exception {
        int id = codec.getPacketDefinition(type).getId();
        buffer.clear();
        buffer.writeBytes(ByteBufUtil.decodeHexDump(hex));
        assertEquals(type, codec.tryDecode(helper, buffer, id).getClass());
        assertFalse(buffer.isReadable());
        buffer.readerIndex(0);
        buffer.setByte(offset, 255);
        PacketSerializeException error = assertThrows(PacketSerializeException.class, () -> codec.tryDecode(helper, buffer, id));
        assertTrue(error.getCause() instanceof IllegalArgumentException);
    }

    @Test
    void removedGameModesRemainRawIds() throws Exception {
        for (int id : new int[]{-1, 3, 4}) {
            UpdatePlayerGameTypePacket packet = new UpdatePlayerGameTypePacket();
            packet.setUnknownGameTypeId(id);
            roundTrip(packet);
        }
        UpdatePlayerGameTypePacket spectator = new UpdatePlayerGameTypePacket();
        spectator.setGameType(GameType.SPECTATOR);
        roundTrip(spectator);
        assertEquals(12, buffer.getUnsignedByte(0));
    }

    @Test
    void unknownPassengerEmotePreservesPackId() throws Exception {
        SetPassengerOfBlockPacket packet = new SetPassengerOfBlockPacket();
        packet.setData(new PassengerOfBlockArguments(Vector3i.ZERO, Vector3f.ZERO, 0, 0, null, 42, new UUID(1, 2), 252));
        roundTrip(packet);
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
