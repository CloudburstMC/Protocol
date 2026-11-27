package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.Value;
import org.cloudburstmc.protocol.bedrock.data.sound.MusicPlaybackState;
import org.cloudburstmc.protocol.common.PacketSignal;

import java.util.ArrayList;
import java.util.List;

/**
 * Reports music discs that could not play so the client can classify their failures.
 * @since v2259
 */
@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class ClientboundMusicPlaybackFailurePacket implements BedrockPacket {

    private final List<Entry> failures = new ArrayList<>();

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.CLIENTBOUND_MUSIC_PLAYBACK_FAILURE;
    }

    @Override
    public ClientboundMusicPlaybackFailurePacket clone() {
        try {
            return (ClientboundMusicPlaybackFailurePacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Value
    public static class Entry {
        MusicPlaybackState state;
        String description;
    }
}
