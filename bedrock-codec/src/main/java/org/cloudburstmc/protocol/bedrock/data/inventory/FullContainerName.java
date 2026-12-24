package org.cloudburstmc.protocol.bedrock.data.inventory;

import lombok.AllArgsConstructor;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;

@Value
@AllArgsConstructor
public class FullContainerName {
    @Nullable
    private final ContainerSlotType container;
    /**
     * May be null if not present since v729
     */
    @Nullable
    private final Integer dynamicId;

    /** Raw ID if the enum value is unknown since v2272. */
    @Nullable
    private final Integer unknownContainerId;

    public FullContainerName(ContainerSlotType container, Integer dynamicId) {
        this(container, dynamicId, null);
    }

    public boolean isContainerKnown() {
        return container != null;
    }
}
