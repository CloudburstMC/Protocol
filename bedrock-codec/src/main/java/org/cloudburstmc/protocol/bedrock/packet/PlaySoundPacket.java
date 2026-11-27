package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.sound.SoundAttachOptions;
import org.cloudburstmc.protocol.common.PacketSignal;

@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class PlaySoundPacket implements BedrockPacket {
    private String sound;
    private Vector3f position;
    private float volume;
    private float pitch;
    /**
     * @since v2168
     */
    private int loopCount;
    /**
     * @since v975
     */
    @Nullable
    private Long serverSoundHandle;
    /**
     * @since v2192
     */
    private boolean bypassListenerRangeCheck;
    /**
     * @since v2192
     */
    @Nullable
    private Float playbackPositionSeconds;
    /**
     * @since v2259
     */
    @Nullable
    private Float startDelaySeconds;
    /**
     * @since v2259
     */
    @Nullable
    private SoundAttachOptions soundAttachOptions;

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.PLAY_SOUND;
    }

    @Override
    public PlaySoundPacket clone() {
        try {
            return (PlaySoundPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}

