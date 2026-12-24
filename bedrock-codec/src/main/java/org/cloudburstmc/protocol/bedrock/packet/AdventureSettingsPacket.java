package org.cloudburstmc.protocol.bedrock.packet;

import lombok.*;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.AdventureSetting;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.util.EnumValue;

import java.util.EnumSet;
import java.util.Set;

/**
 * @deprecated Removed in 1.19.30 (553). Use {@link UpdateAbilitiesPacket} and {@link UpdateAdventureSettingsPacket} instead.
 */
@Data
@Deprecated
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class AdventureSettingsPacket implements BedrockPacket {
    private final Set<AdventureSetting> settings = EnumSet.noneOf(AdventureSetting.class);

    // AddPlayerPacket shares these permissions. Only its abilities payload permits unknown IDs.
    @Getter(AccessLevel.PACKAGE)
    @Setter(AccessLevel.PACKAGE)
    @Nullable
    private EnumValue<CommandPermission> commandPermissionValue = EnumValue.known(CommandPermission.ANY);
    @Getter(AccessLevel.PACKAGE)
    @Setter(AccessLevel.PACKAGE)
    @Nullable
    private EnumValue<PlayerPermission> playerPermissionValue = EnumValue.known(PlayerPermission.VISITOR);
    private long uniqueEntityId;

    @Nullable
    public PlayerPermission getPlayerPermission() {
        return EnumValue.unwrap(playerPermissionValue);
    }

    public void setPlayerPermission(@Nullable PlayerPermission playerPermission) {
        this.playerPermissionValue = EnumValue.ofNullable(playerPermission);
    }

    @Nullable
    public CommandPermission getCommandPermission() {
        return EnumValue.unwrap(commandPermissionValue);
    }

    public void setCommandPermission(@Nullable CommandPermission commandPermission) {
        this.commandPermissionValue = EnumValue.ofNullable(commandPermission);
    }

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.ADVENTURE_SETTINGS;
    }

    @Override
    public AdventureSettingsPacket clone() {
        try {
            return (AdventureSettingsPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}

