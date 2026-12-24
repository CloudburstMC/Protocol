package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryLayout;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabLeft;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabRight;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerInventoryOptionsPacket;
import org.cloudburstmc.protocol.common.util.VarInts;

public class SetPlayerInventoryOptionsSerializer_v2272 implements BedrockPacketSerializer<SetPlayerInventoryOptionsPacket> {
    public static final SetPlayerInventoryOptionsSerializer_v2272 INSTANCE = new SetPlayerInventoryOptionsSerializer_v2272();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, SetPlayerInventoryOptionsPacket packet) {
        VarInts.writeInt(buffer, packet.isLeftTabKnown() ? packet.getLeftTab().ordinal() : packet.getUnknownLeftTabId());
        VarInts.writeInt(buffer, packet.isRightTabKnown() ? packet.getRightTab().ordinal() : packet.getUnknownRightTabId());
        buffer.writeBoolean(packet.isFiltering());
        VarInts.writeInt(buffer, packet.isLayoutKnown() ? packet.getLayout().ordinal() : packet.getUnknownLayoutId());
        VarInts.writeInt(buffer, packet.isCraftingLayoutKnown() ? packet.getCraftingLayout().ordinal() : packet.getUnknownCraftingLayoutId());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, SetPlayerInventoryOptionsPacket packet) {
        int leftTab = VarInts.readInt(buffer);
        packet.setLeftTab(lookup(InventoryTabLeft.VALUES, leftTab));
        packet.setUnknownLeftTabId(packet.isLeftTabKnown() ? null : leftTab);
        int rightTab = VarInts.readInt(buffer);
        packet.setRightTab(lookup(InventoryTabRight.VALUES, rightTab));
        packet.setUnknownRightTabId(packet.isRightTabKnown() ? null : rightTab);
        packet.setFiltering(buffer.readBoolean());
        int layout = VarInts.readInt(buffer);
        packet.setLayout(lookup(InventoryLayout.VALUES, layout));
        packet.setUnknownLayoutId(packet.isLayoutKnown() ? null : layout);
        int craftingLayout = VarInts.readInt(buffer);
        packet.setCraftingLayout(lookup(InventoryLayout.VALUES, craftingLayout));
        packet.setUnknownCraftingLayoutId(packet.isCraftingLayoutKnown() ? null : craftingLayout);
    }

    private static <T> T lookup(T[] values, int id) {
        return id >= 0 && id < values.length ? values[id] : null;
    }
}
