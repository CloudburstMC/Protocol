package org.cloudburstmc.protocol.bedrock.codec.v898.serializer;

import io.netty.buffer.ByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v748.serializer.MovementEffectSerializer_v748;
import org.cloudburstmc.protocol.bedrock.data.MovementEffectType;
import org.cloudburstmc.protocol.bedrock.packet.MovementEffectPacket;
import org.cloudburstmc.protocol.common.util.VarInts;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class MovementEffectSerializer_v898 extends MovementEffectSerializer_v748 {

    public static final MovementEffectSerializer_v898 INSTANCE = new MovementEffectSerializer_v898();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, MovementEffectPacket packet) {
        VarInts.writeUnsignedLong(buffer, packet.getEntityRuntimeId());
        VarInts.writeInt(buffer, packet.getEffectType().getId());
        VarInts.writeInt(buffer, packet.getDuration());
        VarInts.writeUnsignedLong(buffer, packet.getTick());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, MovementEffectPacket packet) {
        packet.setEntityRuntimeId(VarInts.readUnsignedLong(buffer));
        packet.setEffectType(MovementEffectType.byId(VarInts.readInt(buffer)));
        packet.setDuration(VarInts.readInt(buffer));
        packet.setTick(VarInts.readUnsignedLong(buffer));
    }
}
