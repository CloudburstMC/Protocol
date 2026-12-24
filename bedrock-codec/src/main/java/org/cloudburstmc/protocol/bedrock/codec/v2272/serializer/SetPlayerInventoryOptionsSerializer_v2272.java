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
        VarInts.writeInt(buffer, packet.getLeftTab() == null ? packet.getUnknownLeftTabId() : packet.getLeftTab().ordinal());
        VarInts.writeInt(buffer, packet.getRightTab() == null ? packet.getUnknownRightTabId() : packet.getRightTab().ordinal());
        buffer.writeBoolean(packet.isFiltering());
        VarInts.writeInt(buffer, packet.getLayout() == null ? packet.getUnknownLayoutId() : packet.getLayout().ordinal());
        VarInts.writeInt(buffer, packet.getCraftingLayout() == null ? packet.getUnknownCraftingLayoutId() : packet.getCraftingLayout().ordinal());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, SetPlayerInventoryOptionsPacket packet) {
        int leftTab = VarInts.readInt(buffer);
        packet.setLeftTab(lookup(InventoryTabLeft.VALUES, leftTab));
        packet.setUnknownLeftTabId(packet.getLeftTab() == null ? leftTab : null);
        int rightTab = VarInts.readInt(buffer);
        packet.setRightTab(lookup(InventoryTabRight.VALUES, rightTab));
        packet.setUnknownRightTabId(packet.getRightTab() == null ? rightTab : null);
        packet.setFiltering(buffer.readBoolean());
        int layout = VarInts.readInt(buffer);
        packet.setLayout(lookup(InventoryLayout.VALUES, layout));
        packet.setUnknownLayoutId(packet.getLayout() == null ? layout : null);
        int craftingLayout = VarInts.readInt(buffer);
        packet.setCraftingLayout(lookup(InventoryLayout.VALUES, craftingLayout));
        packet.setUnknownCraftingLayoutId(packet.getCraftingLayout() == null ? craftingLayout : null);
    }

    private static <T> T lookup(T[] values, int id) {
        return id >= 0 && id < values.length ? values[id] : null;
    }
}
