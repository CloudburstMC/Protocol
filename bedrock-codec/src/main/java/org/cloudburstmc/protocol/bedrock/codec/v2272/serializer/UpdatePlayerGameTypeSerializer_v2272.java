package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.packet.UpdatePlayerGameTypePacket;
import org.cloudburstmc.protocol.common.util.VarInts;

public class UpdatePlayerGameTypeSerializer_v2272 implements BedrockPacketSerializer<UpdatePlayerGameTypePacket> {
    public static final UpdatePlayerGameTypeSerializer_v2272 INSTANCE = new UpdatePlayerGameTypeSerializer_v2272();
    private static final GameType[] TYPES = GameType.values();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, UpdatePlayerGameTypePacket packet) {
        VarInts.writeInt(buffer, packet.getGameType() == null ? packet.getUnknownGameTypeId() : packet.getGameType().ordinal());
        VarInts.writeLong(buffer, packet.getEntityId());
        VarInts.writeUnsignedLong(buffer, packet.getTick());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, UpdatePlayerGameTypePacket packet) {
        int id = VarInts.readInt(buffer);
        packet.setGameType(id >= 0 && id < TYPES.length ? TYPES[id] : null);
        packet.setUnknownGameTypeId(packet.getGameType() == null ? id : null);
        packet.setEntityId(VarInts.readLong(buffer));
        packet.setTick(VarInts.readUnsignedLong(buffer));
    }
}
