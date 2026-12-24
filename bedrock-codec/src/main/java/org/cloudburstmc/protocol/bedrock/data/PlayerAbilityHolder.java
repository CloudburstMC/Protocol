package org.cloudburstmc.protocol.bedrock.data;

import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;

import java.util.List;

public interface PlayerAbilityHolder {

    long getUniqueEntityId();
    void setUniqueEntityId(long uniqueEntityId);

    PlayerPermission getPlayerPermission();
    void setPlayerPermission(PlayerPermission playerPermission);

    CommandPermission getCommandPermission();
    void setCommandPermission(CommandPermission commandPermission);

    /** @since v2272 */
    default Integer getUnknownPlayerPermissionId() {
        return null;
    }

    /** @since v2272 */
    default void setUnknownPlayerPermissionId(Integer id) {
        if (id != null) {
            throw new UnsupportedOperationException("This holder cannot preserve unknown permission IDs");
        }
    }

    /** @since v2272 */
    default Integer getUnknownCommandPermissionId() {
        return null;
    }

    /** @since v2272 */
    default void setUnknownCommandPermissionId(Integer id) {
        if (id != null) {
            throw new UnsupportedOperationException("This holder cannot preserve unknown permission IDs");
        }
    }

    List<AbilityLayer> getAbilityLayers();
    void setAbilityLayers(List<AbilityLayer> layers);
}
