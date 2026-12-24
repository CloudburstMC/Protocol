package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBufUtil;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.PacketSerializeException;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v2272.Bedrock_v2272;
import org.cloudburstmc.protocol.bedrock.codec.v2272.serializer.SetPlayerInventoryOptionsSerializer_v2272;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.PassengerOfBlockArguments;
import org.cloudburstmc.protocol.bedrock.data.PlayerAbilityHolder;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.inventory.*;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.DropAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.util.EnumValue;
import org.cloudburstmc.protocol.common.util.TypeMap;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class UnknownEnumSerializationTest extends PacketSerializationTest {

    UnknownEnumSerializationTest() {
        super(Bedrock_v2272.CODEC);
    }

    @Test
    void unknownPermissionsDoNotGrantExistingRoles() throws Exception {
        UpdateAbilitiesPacket packet = new UpdateAbilitiesPacket();
        packet.setPlayerPermissionValue(EnumValue.unknown(-1));
        packet.setCommandPermissionValue(EnumValue.unknown(250));
        roundTrip(packet);
        assertEquals("0000000000000000fffa00", ByteBufUtil.hexDump(buffer, 0, buffer.writerIndex()));
        AddPlayerPacket player = new AddPlayerPacket();
        buffer.readerIndex(0);
        helper.readPlayerAbilities(buffer, player);
        assertFalse(player.getPlayerPermissionValue().isKnown());
        assertFalse(player.getCommandPermissionValue().isKnown());
        assertNull(player.getPlayerPermission());
        assertNull(player.getCommandPermission());
        assertEquals(-1, player.getPlayerPermissionValue().getUnknownId());
        assertEquals(250, player.getCommandPermissionValue().getUnknownId());

        player.getAdventureSettings().setPlayerPermission(PlayerPermission.OPERATOR);
        assertSame(EnumValue.known(PlayerPermission.OPERATOR), player.getPlayerPermissionValue());
        assertEquals(250, player.getCommandPermissionValue().getUnknownId());

        player.setAdventureSettings(new AdventureSettingsPacket());
        assertTrue(player.getPlayerPermissionValue().isKnown());
        assertTrue(player.getCommandPermissionValue().isKnown());
    }

    @Test
    void playerPermissionIsSignedAndCommandPermissionIsUnsigned() throws Exception {
        UpdateAbilitiesPacket packet = new UpdateAbilitiesPacket();
        packet.setCommandPermissionValue(EnumValue.unknown(255));
        for (int id : new int[]{-128, -1, 127}) {
            packet.setPlayerPermissionValue(EnumValue.unknown(id));
            roundTrip(packet);
            assertEquals(id, buffer.getByte(8));
            assertEquals(255, buffer.getUnsignedByte(9));
        }

        for (int id : new int[]{-129, 128}) {
            packet.setPlayerPermissionValue(EnumValue.unknown(id));
            buffer.clear();
            assertThrows(IllegalArgumentException.class, () -> helper.writePlayerAbilities(buffer, packet));
        }
    }

    @Test
    void olderAbilityCodecsRejectUnknownPermissions() {
        BedrockCodec legacy = Bedrock_v2259.CODEC;
        int id = legacy.getPacketDefinition(UpdateAbilitiesPacket.class).getId();
        for (String hex : Arrays.asList("0000000000000000ff0000", "000000000000000000ff00")) {
            buffer.clear();
            buffer.writeBytes(ByteBufUtil.decodeHexDump(hex));
            assertThrows(PacketSerializeException.class, () -> legacy.tryDecode(legacy.createHelper(), buffer, id));
        }
    }

    @Test
    void replacingAPermissionClearsThePreviousRepresentation() {
        for (PlayerAbilityHolder holder : Arrays.asList(new UpdateAbilitiesPacket(), new AddPlayerPacket())) {
            holder.setPlayerPermission(PlayerPermission.OPERATOR);
            holder.setCommandPermission(CommandPermission.ADMIN);
            holder.setPlayerPermissionValue(EnumValue.unknown(-1));
            holder.setCommandPermissionValue(EnumValue.unknown(250));
            assertFalse(holder.getPlayerPermissionValue().isKnown());
            assertFalse(holder.getCommandPermissionValue().isKnown());
            assertNull(holder.getPlayerPermission());
            assertNull(holder.getCommandPermission());

            holder.setPlayerPermission(PlayerPermission.VISITOR);
            holder.setCommandPermission(CommandPermission.ANY);
            assertTrue(holder.getPlayerPermissionValue().isKnown());
            assertTrue(holder.getCommandPermissionValue().isKnown());
            buffer.clear();
            helper.writePlayerAbilities(buffer, holder);
            assertEquals("0000000000000000000000", ByteBufUtil.hexDump(buffer));
        }
    }

    @Test
    void unknownInventoryAndGameModeIdsArePreserved() throws Exception {
        SetPlayerInventoryOptionsPacket options = new SetPlayerInventoryOptionsPacket();
        options.setLeftTabValue(EnumValue.unknown(-3));
        options.setRightTabValue(EnumValue.unknown(300));
        options.setFiltering(true);
        options.setLayoutValue(EnumValue.unknown(-1));
        options.setCraftingLayoutValue(EnumValue.unknown(255));
        roundTrip(options);
        assertFalse(options.getLeftTabValue().isKnown());
        assertFalse(options.getRightTabValue().isKnown());
        assertFalse(options.getLayoutValue().isKnown());
        assertFalse(options.getCraftingLayoutValue().isKnown());

        options.setLeftTab(InventoryTabLeft.SURVIVAL);
        options.setRightTab(InventoryTabRight.CRAFTING);
        options.setLayout(InventoryLayout.DEFAULT);
        options.setCraftingLayout(InventoryLayout.NONE);
        assertTrue(options.getLeftTabValue().isKnown());
        assertTrue(options.getRightTabValue().isKnown());
        assertTrue(options.getLayoutValue().isKnown());
        assertTrue(options.getCraftingLayoutValue().isKnown());
        roundTrip(options);

        UpdatePlayerGameTypePacket game = new UpdatePlayerGameTypePacket();
        game.setGameTypeValue(EnumValue.unknown(-8));
        game.setEntityId(1234L);
        game.setTick(56);
        roundTrip(game);
        assertFalse(game.getGameTypeValue().isKnown());
        game.setGameType(GameType.ADVENTURE);
        assertTrue(game.getGameTypeValue().isKnown());
        UpdatePlayerGameTypePacket decoded = (UpdatePlayerGameTypePacket) roundTrip(game);
        assertSame(game.getGameTypeValue(), decoded.getGameTypeValue());
        game.setGameTypeValue(EnumValue.unknown(300));
        assertFalse(game.getGameTypeValue().isKnown());
        roundTrip(game);

        ContainerRegistryCleanupPacket cleanup = new ContainerRegistryCleanupPacket();
        cleanup.getContainers().add(FullContainerName.of(EnumValue.unknown(254), 12345));
        assertFalse(cleanup.getContainers().get(0).getContainerValue().isKnown());
        assertTrue(new FullContainerName(ContainerSlotType.HOTBAR, null).getContainerValue().isKnown());
        roundTrip(cleanup);
        assertEquals("01fe0139300000", ByteBufUtil.hexDump(buffer, 0, buffer.writerIndex()));
    }

    @Test
    void inventoryTabsFollowTheDestinationCodec() throws Exception {
        TypeMap<InventoryTabLeft> shifted = TypeMap.fromEnum(InventoryTabLeft.class, 6)
                .toBuilder()
                .shift(4, 1)
                .build();
        BedrockCodec updated = codec.toBuilder()
                .updateSerializer(SetPlayerInventoryOptionsPacket.class, new SetPlayerInventoryOptionsSerializer_v2272(
                        shifted, TypeMap.fromEnum(InventoryTabRight.class, 3), TypeMap.fromEnum(InventoryLayout.class, 3)))
                .build();

        SetPlayerInventoryOptionsPacket packet = new SetPlayerInventoryOptionsPacket();
        packet.setLeftTab(InventoryTabLeft.RECIPE_NATURE);
        packet.setRightTab(InventoryTabRight.NONE);
        packet.setLayout(InventoryLayout.NONE);
        packet.setCraftingLayout(InventoryLayout.NONE);
        SetPlayerInventoryOptionsPacket original = (SetPlayerInventoryOptionsPacket) roundTrip(packet);
        assertEquals("0800000000", ByteBufUtil.hexDump(buffer, 0, buffer.writerIndex()));

        SetPlayerInventoryOptionsPacket translated = (SetPlayerInventoryOptionsPacket) roundTrip(updated, original);
        assertEquals("0a00000000", ByteBufUtil.hexDump(buffer, 0, buffer.writerIndex()));
        assertSame(original.getLeftTabValue(), translated.getLeftTabValue());

        translated.setLeftTabValue(EnumValue.unknown(4));
        roundTrip(updated, translated);
        buffer.clear();
        assertThrows(PacketSerializeException.class, () -> codec.tryEncode(helper, buffer, translated));
    }

    @Test
    void inventoryPacketsPreserveUnknownContainers() throws Exception {
        FullContainerName unknown = FullContainerName.of(EnumValue.unknown(255), null);
        InventoryContentPacket content = new InventoryContentPacket();
        content.setContainerNameData(unknown);
        roundTrip(content);

        InventorySlotPacket slot = new InventorySlotPacket();
        slot.setContainerNameData(unknown);
        slot.setItem(ItemData.AIR);
        roundTrip(slot);
    }

    @Test
    void itemStacksRequireKnownContainers() throws Exception {
        // A drop request and an OK response with one hotbar container (0x1c).
        checkStackContainer(ItemStackRequestPacket.class, "0102010303011c000001000000000006000000", 6);
        checkStackContainer(ItemStackResponsePacket.class, "01000201011c0000", 5);

        FullContainerName unknown = FullContainerName.of(EnumValue.unknown(255), null);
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
            packet.setGameTypeValue(EnumValue.unknown(id));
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
        packet.setData(PassengerOfBlockArguments.of(Vector3i.ZERO, Vector3f.ZERO, 0, 0,
                EnumValue.unknown(252), 42, new UUID(1, 2)));
        assertFalse(packet.getData().getEmoteTypeValue().isKnown());
        roundTrip(packet);
    }
}
