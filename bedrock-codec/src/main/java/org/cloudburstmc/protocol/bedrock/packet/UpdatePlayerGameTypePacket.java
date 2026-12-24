package org.cloudburstmc.protocol.bedrock.packet;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.util.EnumValue;

@Data
@EqualsAndHashCode
@ToString(doNotUseGetters = true)
public class UpdatePlayerGameTypePacket implements BedrockPacket {
    @JsonIgnore
    @Nullable
    private EnumValue<GameType> gameTypeValue;
    private long entityId;
    /**
     * @since v671
     */
    private long tick;

    @Nullable
    public GameType getGameType() {
        return EnumValue.unwrap(gameTypeValue);
    }

    public void setGameType(@Nullable GameType gameType) {
        this.gameTypeValue = EnumValue.ofNullable(gameType);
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

