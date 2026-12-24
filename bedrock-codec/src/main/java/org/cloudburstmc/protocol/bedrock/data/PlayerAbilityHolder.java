package org.cloudburstmc.protocol.bedrock.data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.common.util.EnumValue;

import java.util.List;

public interface PlayerAbilityHolder {

    long getUniqueEntityId();
    void setUniqueEntityId(long uniqueEntityId);

    @Nullable
    PlayerPermission getPlayerPermission();
    void setPlayerPermission(@Nullable PlayerPermission playerPermission);

    @Nullable
    CommandPermission getCommandPermission();
    void setCommandPermission(@Nullable CommandPermission commandPermission);

    /** @since v2272 */
    @JsonIgnore
    @Nullable
    default EnumValue<PlayerPermission> getPlayerPermissionValue() {
        return EnumValue.ofNullable(getPlayerPermission());
    }

    /** @since v2272 */
    default void setPlayerPermissionValue(@Nullable EnumValue<PlayerPermission> value) {
        setPlayerPermission(value == null ? null : value.requireKnown());
    }

    /** @since v2272 */
    @JsonIgnore
    @Nullable
    default EnumValue<CommandPermission> getCommandPermissionValue() {
        return EnumValue.ofNullable(getCommandPermission());
    }

    /** @since v2272 */
    default void setCommandPermissionValue(@Nullable EnumValue<CommandPermission> value) {
        setCommandPermission(value == null ? null : value.requireKnown());
    }

    List<AbilityLayer> getAbilityLayers();
    void setAbilityLayers(List<AbilityLayer> layers);
}
