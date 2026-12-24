package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBufUtil;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.codec.PacketSerializeException;
import org.cloudburstmc.protocol.bedrock.codec.v2272.Bedrock_v2272;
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
        packet.setUnknownPlayerPermissionId(255);
        packet.setUnknownCommandPermissionId(250);
        roundTrip(packet);
        assertEquals("0000000000000000fffa00", ByteBufUtil.hexDump(buffer, 0, buffer.writerIndex()));
        AddPlayerPacket player = new AddPlayerPacket();
        buffer.readerIndex(0);
        helper.readPlayerAbilities(buffer, player);
        assertFalse(player.isPlayerPermissionKnown());
        assertFalse(player.isCommandPermissionKnown());
        assertNull(player.getPlayerPermission());
        assertNull(player.getCommandPermission());
        assertEquals(255, player.getUnknownPlayerPermissionId().intValue());
        assertEquals(250, player.getUnknownCommandPermissionId().intValue());

        player.setAdventureSettings(new AdventureSettingsPacket());
        assertTrue(player.isPlayerPermissionKnown());
        assertTrue(player.isCommandPermissionKnown());
        assertNull(player.getUnknownPlayerPermissionId());
        assertNull(player.getUnknownCommandPermissionId());
    }

    @Test
    void replacingAPermissionClearsThePreviousRepresentation() {
        for (PlayerAbilityHolder holder : Arrays.asList(new UpdateAbilitiesPacket(), new AddPlayerPacket())) {
            holder.setPlayerPermission(PlayerPermission.OPERATOR);
            holder.setCommandPermission(CommandPermission.ADMIN);
            holder.setUnknownPlayerPermissionId(255);
            holder.setUnknownCommandPermissionId(250);
            assertFalse(holder.isPlayerPermissionKnown());
            assertFalse(holder.isCommandPermissionKnown());
            assertNull(holder.getPlayerPermission());
            assertNull(holder.getCommandPermission());

            holder.setPlayerPermission(PlayerPermission.VISITOR);
            holder.setCommandPermission(CommandPermission.ANY);
            assertTrue(holder.isPlayerPermissionKnown());
            assertTrue(holder.isCommandPermissionKnown());
            assertNull(holder.getUnknownPlayerPermissionId());
            assertNull(holder.getUnknownCommandPermissionId());
            buffer.clear();
            helper.writePlayerAbilities(buffer, holder);
            assertEquals("0000000000000000000000", ByteBufUtil.hexDump(buffer));
        }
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
        assertFalse(options.isLeftTabKnown());
        assertFalse(options.isRightTabKnown());
        assertFalse(options.isLayoutKnown());
        assertFalse(options.isCraftingLayoutKnown());

        options.setLeftTab(InventoryTabLeft.SURVIVAL);
        options.setRightTab(InventoryTabRight.CRAFTING);
        options.setLayout(InventoryLayout.DEFAULT);
        options.setCraftingLayout(InventoryLayout.NONE);
        assertTrue(options.isLeftTabKnown());
        assertTrue(options.isRightTabKnown());
        assertTrue(options.isLayoutKnown());
        assertTrue(options.isCraftingLayoutKnown());
        roundTrip(options);

        UpdatePlayerGameTypePacket game = new UpdatePlayerGameTypePacket();
        game.setUnknownGameTypeId(-8);
        game.setEntityId(1234L);
        game.setTick(56);
        roundTrip(game);
        assertFalse(game.isGameTypeKnown());
        game.setGameType(GameType.ADVENTURE);
        assertTrue(game.isGameTypeKnown());
        assertNull(game.getUnknownGameTypeId());
        roundTrip(game);
        game.setUnknownGameTypeId(300);
        assertFalse(game.isGameTypeKnown());
        roundTrip(game);

        ContainerRegistryCleanupPacket cleanup = new ContainerRegistryCleanupPacket();
        cleanup.getContainers().add(new FullContainerName(null, 12345, 254));
        assertFalse(cleanup.getContainers().get(0).isContainerKnown());
        assertTrue(new FullContainerName(ContainerSlotType.HOTBAR, null).isContainerKnown());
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
        assertFalse(packet.getData().isEmoteTypeKnown());
        roundTrip(packet);
    }
}
