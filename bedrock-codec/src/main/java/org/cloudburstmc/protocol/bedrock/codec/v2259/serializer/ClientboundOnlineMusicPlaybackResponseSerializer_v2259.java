package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.sound.MusicPlaybackState;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundOnlineMusicPlaybackResponsePacket;

public class ClientboundOnlineMusicPlaybackResponseSerializer_v2259 implements BedrockPacketSerializer<ClientboundOnlineMusicPlaybackResponsePacket> {

    public static final ClientboundOnlineMusicPlaybackResponseSerializer_v2259 INSTANCE = new ClientboundOnlineMusicPlaybackResponseSerializer_v2259();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundOnlineMusicPlaybackResponsePacket packet) {
        buffer.writeIntLE(packet.getRequestId());
        helper.writeString(buffer, packet.getState().getName());
        helper.writeString(buffer, packet.getSharedMetadata());
        helper.writeString(buffer, packet.getPlaybackContent());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundOnlineMusicPlaybackResponsePacket packet) {
        packet.setRequestId((int) buffer.readUnsignedIntLE());
        packet.setState(MusicPlaybackState.fromName(helper.readString(buffer)));
        packet.setSharedMetadata(helper.readString(buffer));
        packet.setPlaybackContent(helper.readString(buffer));
    }
}
