package org.cloudburstmc.protocol.bedrock.packet;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.AbilityLayer;
import org.cloudburstmc.protocol.bedrock.data.PlayerAbilityHolder;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.common.PacketSignal;

import java.util.List;

@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class UpdateAbilitiesPacket implements BedrockPacket, PlayerAbilityHolder {
    /** Raw IDs for unknown enum values since v2272. Known values use the typed fields. */
    @Nullable
    private Integer unknownPlayerPermissionId;
    @Nullable
    private Integer unknownCommandPermissionId;

    private long uniqueEntityId;
    @Nullable
    private PlayerPermission playerPermission;
    @Nullable
    private CommandPermission commandPermission;
    private List<AbilityLayer> abilityLayers = new ObjectArrayList<>();

    @Override
    public void setPlayerPermission(@Nullable PlayerPermission playerPermission) {
        this.playerPermission = playerPermission;
        this.unknownPlayerPermissionId = null;
    }

    @Override
    public void setUnknownPlayerPermissionId(@Nullable Integer id) {
        if (id != null) {
            this.playerPermission = null;
        }
        this.unknownPlayerPermissionId = id;
    }

    @Override
    public void setCommandPermission(@Nullable CommandPermission commandPermission) {
        this.commandPermission = commandPermission;
        this.unknownCommandPermissionId = null;
    }

    @Override
    public void setUnknownCommandPermissionId(@Nullable Integer id) {
        if (id != null) {
            this.commandPermission = null;
        }
        this.unknownCommandPermissionId = id;
    }

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.UPDATE_ABILITIES;
    }

    @Override
    public UpdateAbilitiesPacket clone() {
        try {
            return (UpdateAbilitiesPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}

