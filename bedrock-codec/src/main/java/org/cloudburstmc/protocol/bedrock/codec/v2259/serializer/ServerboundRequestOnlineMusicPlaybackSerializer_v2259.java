package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundRequestOnlineMusicPlaybackPacket;

public class ServerboundRequestOnlineMusicPlaybackSerializer_v2259 implements BedrockPacketSerializer<ServerboundRequestOnlineMusicPlaybackPacket> {

    public static final ServerboundRequestOnlineMusicPlaybackSerializer_v2259 INSTANCE = new ServerboundRequestOnlineMusicPlaybackSerializer_v2259();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ServerboundRequestOnlineMusicPlaybackPacket packet) {
        buffer.writeIntLE(packet.getRequestId());
        helper.writeString(buffer, packet.getSoundEventName());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ServerboundRequestOnlineMusicPlaybackPacket packet) {
        packet.setRequestId((int) buffer.readUnsignedIntLE());
        packet.setSoundEventName(helper.readStringMaxLen(buffer, 256));
    }
}
