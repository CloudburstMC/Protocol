package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.cloudburstmc.protocol.bedrock.data.sound.MusicPlaybackState;
import org.cloudburstmc.protocol.common.PacketSignal;

/**
 * Provides online music playback information for a correlated request.
 * @since v2259
 */
@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class ClientboundOnlineMusicPlaybackResponsePacket implements BedrockPacket {

    private int requestId;
    private MusicPlaybackState state;
    private String sharedMetadata;
    private String playbackContent;

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.CLIENTBOUND_ONLINE_MUSIC_PLAYBACK_RESPONSE;
    }

    @Override
    public ClientboundOnlineMusicPlaybackResponsePacket clone() {
        try {
            return (ClientboundOnlineMusicPlaybackResponsePacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
