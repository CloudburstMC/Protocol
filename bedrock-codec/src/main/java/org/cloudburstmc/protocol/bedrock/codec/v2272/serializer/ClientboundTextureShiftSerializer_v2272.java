package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundTextureShiftPacket;
import org.cloudburstmc.protocol.common.util.VarInts;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ClientboundTextureShiftSerializer_v2272 implements BedrockPacketSerializer<ClientboundTextureShiftPacket> {

    public static final ClientboundTextureShiftSerializer_v2272 INSTANCE = new ClientboundTextureShiftSerializer_v2272();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundTextureShiftPacket packet) {
        buffer.writeByte(packet.getAction().ordinal());
        helper.writeString(buffer, packet.getCollectionName());
        helper.writeString(buffer, packet.getFromStep());
        helper.writeString(buffer, packet.getToStep());
        VarInts.writeUnsignedLong(buffer, packet.getCurrentLengthTicks());
        VarInts.writeUnsignedLong(buffer, packet.getTotalLengthTicks());
        buffer.writeBoolean(packet.isEnabled());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundTextureShiftPacket packet) {
        packet.setAction(ClientboundTextureShiftPacket.Action.values()[buffer.readUnsignedByte()]);
        packet.setCollectionName(helper.readString(buffer));
        packet.setFromStep(helper.readString(buffer));
        packet.setToStep(helper.readString(buffer));
        packet.setCurrentLengthTicks(VarInts.readUnsignedLong(buffer));
        packet.setTotalLengthTicks(VarInts.readUnsignedLong(buffer));
        packet.setEnabled(buffer.readBoolean());
    }
}
