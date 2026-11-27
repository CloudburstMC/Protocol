package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.sound.MusicPlaybackState;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundMusicPlaybackFailurePacket;

public class ClientboundMusicPlaybackFailureSerializer_v2259 implements BedrockPacketSerializer<ClientboundMusicPlaybackFailurePacket> {

    public static final ClientboundMusicPlaybackFailureSerializer_v2259 INSTANCE = new ClientboundMusicPlaybackFailureSerializer_v2259();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundMusicPlaybackFailurePacket packet) {
        helper.writeArray(buffer, packet.getFailures(), (buf, entry) -> {
            helper.writeString(buf, entry.getState().getName());
            helper.writeString(buf, entry.getDescription());
        });
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundMusicPlaybackFailurePacket packet) {
        helper.readArray(buffer, packet.getFailures(), buf -> new ClientboundMusicPlaybackFailurePacket.Entry(
                MusicPlaybackState.fromName(helper.readString(buf)),
                helper.readString(buf)));
    }
}
