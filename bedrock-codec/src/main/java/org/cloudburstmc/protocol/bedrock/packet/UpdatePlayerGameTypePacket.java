package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.common.PacketSignal;

@Data
@EqualsAndHashCode
@ToString(doNotUseGetters = true)
public class UpdatePlayerGameTypePacket implements BedrockPacket {
    /** Raw ID if the game type is unknown since v2272. */
    @Nullable
    private Integer unknownGameTypeId;

    @Nullable
    private GameType gameType;
    private long entityId;
    /**
     * @since v671
     */
    private long tick;

    public void setGameType(@Nullable GameType gameType) {
        this.gameType = gameType;
        this.unknownGameTypeId = null;
    }

    public void setUnknownGameTypeId(@Nullable Integer id) {
        if (id != null) {
            this.gameType = null;
        }
        this.unknownGameTypeId = id;
    }

    public boolean isGameTypeKnown() {
        return gameType != null;
    }

    @Override
    public PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    @Override
    public BedrockPacketType getPacketType() {
        return BedrockPacketType.UPDATE_PLAYER_GAME_TYPE;
    }

    @Override
    public UpdatePlayerGameTypePacket clone() {
        try {
            return (UpdatePlayerGameTypePacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}

