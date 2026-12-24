package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import lombok.RequiredArgsConstructor;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryLayout;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabLeft;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabRight;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerInventoryOptionsPacket;
import org.cloudburstmc.protocol.common.util.EnumValue;
import org.cloudburstmc.protocol.common.util.TypeMap;
import org.cloudburstmc.protocol.common.util.VarInts;

@RequiredArgsConstructor
public class SetPlayerInventoryOptionsSerializer_v2272 implements BedrockPacketSerializer<SetPlayerInventoryOptionsPacket> {
    protected final TypeMap<InventoryTabLeft> leftTabs;
    protected final TypeMap<InventoryTabRight> rightTabs;
    protected final TypeMap<InventoryLayout> layouts;

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, SetPlayerInventoryOptionsPacket packet) {
        VarInts.writeInt(buffer, packet.getLeftTabValue().encode(leftTabs));
        VarInts.writeInt(buffer, packet.getRightTabValue().encode(rightTabs));
        buffer.writeBoolean(packet.isFiltering());
        VarInts.writeInt(buffer, packet.getLayoutValue().encode(layouts));
        VarInts.writeInt(buffer, packet.getCraftingLayoutValue().encode(layouts));
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, SetPlayerInventoryOptionsPacket packet) {
        packet.setLeftTabValue(EnumValue.decode(leftTabs, VarInts.readInt(buffer)));
        packet.setRightTabValue(EnumValue.decode(rightTabs, VarInts.readInt(buffer)));
        packet.setFiltering(buffer.readBoolean());
        packet.setLayoutValue(EnumValue.decode(layouts, VarInts.readInt(buffer)));
        packet.setCraftingLayoutValue(EnumValue.decode(layouts, VarInts.readInt(buffer)));
    }
}
