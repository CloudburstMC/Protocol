package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.cloudburstmc.protocol.common.PacketSignal;

/**
 * Requests online music playback information for a sound event.
 * @since v2259
 */
@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class ServerboundRequestOnlineMusicPlaybackPacket implements BedrockPacket {

    private int requestId;
    private String soundEventName;

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.SERVERBOUND_REQUEST_ONLINE_MUSIC_PLAYBACK;
    }

    @Override
    public ServerboundRequestOnlineMusicPlaybackPacket clone() {
        try {
            return (ServerboundRequestOnlineMusicPlaybackPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
