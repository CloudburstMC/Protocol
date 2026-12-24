package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.packet.UpdatePlayerGameTypePacket;
import org.cloudburstmc.protocol.common.util.TypeMap;
import org.cloudburstmc.protocol.common.util.VarInts;

public class UpdatePlayerGameTypeSerializer_v2272 implements BedrockPacketSerializer<UpdatePlayerGameTypePacket> {
    public static final UpdatePlayerGameTypeSerializer_v2272 INSTANCE = new UpdatePlayerGameTypeSerializer_v2272();

    private static final TypeMap<GameType> GAME_TYPES = TypeMap.builder(GameType.class)
            .insert(0, GameType.SURVIVAL)
            .insert(1, GameType.CREATIVE)
            .insert(2, GameType.ADVENTURE)
            .insert(5, GameType.DEFAULT)
            .insert(6, GameType.SPECTATOR)
            .build();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, UpdatePlayerGameTypePacket packet) {
        VarInts.writeInt(buffer, packet.getGameType() == null ? packet.getUnknownGameTypeId() : GAME_TYPES.getId(packet.getGameType()));
        VarInts.writeLong(buffer, packet.getEntityId());
        VarInts.writeUnsignedLong(buffer, packet.getTick());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, UpdatePlayerGameTypePacket packet) {
        int id = VarInts.readInt(buffer);
        packet.setGameType(GAME_TYPES.getTypeUnsafe(id));
        packet.setUnknownGameTypeId(packet.getGameType() == null ? id : null);
        packet.setEntityId(VarInts.readLong(buffer));
        packet.setTick(VarInts.readUnsignedLong(buffer));
    }
}
