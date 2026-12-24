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
import org.cloudburstmc.protocol.common.util.EnumValue;

import java.util.List;

@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class UpdateAbilitiesPacket implements BedrockPacket, PlayerAbilityHolder {
    private long uniqueEntityId;
    @Nullable
    private EnumValue<PlayerPermission> playerPermissionValue;
    @Nullable
    private EnumValue<CommandPermission> commandPermissionValue;
    private List<AbilityLayer> abilityLayers = new ObjectArrayList<>();

    @Override
    @Nullable
    public PlayerPermission getPlayerPermission() {
        return EnumValue.unwrap(playerPermissionValue);
    }

    @Override
    public void setPlayerPermission(@Nullable PlayerPermission playerPermission) {
        this.playerPermissionValue = EnumValue.ofNullable(playerPermission);
    }

    @Override
    @Nullable
    public CommandPermission getCommandPermission() {
        return EnumValue.unwrap(commandPermissionValue);
    }

    @Override
    public void setCommandPermission(@Nullable CommandPermission commandPermission) {
        this.commandPermissionValue = EnumValue.ofNullable(commandPermission);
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

