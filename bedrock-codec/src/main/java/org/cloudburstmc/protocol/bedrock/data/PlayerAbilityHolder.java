package org.cloudburstmc.protocol.bedrock.data;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;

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

    default boolean isPlayerPermissionKnown() {
        return getPlayerPermission() != null;
    }

    /** @since v2272 */
    @Nullable
    default Integer getUnknownPlayerPermissionId() {
        return null;
    }

    /** @since v2272 */
    default void setUnknownPlayerPermissionId(@Nullable Integer id) {
        if (id != null) {
            throw new UnsupportedOperationException("This holder cannot preserve unknown permission IDs");
        }
    }

    default boolean isCommandPermissionKnown() {
        return getCommandPermission() != null;
    }

    /** @since v2272 */
    @Nullable
    default Integer getUnknownCommandPermissionId() {
        return null;
    }

    /** @since v2272 */
    default void setUnknownCommandPermissionId(@Nullable Integer id) {
        if (id != null) {
            throw new UnsupportedOperationException("This holder cannot preserve unknown permission IDs");
        }
    }

    List<AbilityLayer> getAbilityLayers();
    void setAbilityLayers(List<AbilityLayer> layers);
}
