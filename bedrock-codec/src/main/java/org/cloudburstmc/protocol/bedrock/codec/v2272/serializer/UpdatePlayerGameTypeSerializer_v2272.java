package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import lombok.RequiredArgsConstructor;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.packet.UpdatePlayerGameTypePacket;
import org.cloudburstmc.protocol.common.util.EnumValue;
import org.cloudburstmc.protocol.common.util.TypeMap;
import org.cloudburstmc.protocol.common.util.VarInts;

@RequiredArgsConstructor
public class UpdatePlayerGameTypeSerializer_v2272 implements BedrockPacketSerializer<UpdatePlayerGameTypePacket> {
    protected final TypeMap<GameType> gameTypes;

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, UpdatePlayerGameTypePacket packet) {
        VarInts.writeInt(buffer, packet.getGameTypeValue().encode(gameTypes));
        VarInts.writeLong(buffer, packet.getEntityId());
        VarInts.writeUnsignedLong(buffer, packet.getTick());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, UpdatePlayerGameTypePacket packet) {
        packet.setGameTypeValue(EnumValue.decode(gameTypes, VarInts.readInt(buffer)));
        packet.setEntityId(VarInts.readLong(buffer));
        packet.setTick(VarInts.readUnsignedLong(buffer));
    }
}
