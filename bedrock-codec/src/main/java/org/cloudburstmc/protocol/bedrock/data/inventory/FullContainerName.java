package org.cloudburstmc.protocol.bedrock.data.inventory;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.NonFinal;

@Value
@AllArgsConstructor
@RequiredArgsConstructor
public class FullContainerName {
    private final ContainerSlotType container;
    /**
     * May be null if not present since v729
     */
    private final Integer dynamicId;

    /** Raw ID if the enum value is unknown since v2272. */
    @NonFinal
    Integer unknownContainerId;
}
