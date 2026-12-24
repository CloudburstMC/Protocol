package org.cloudburstmc.protocol.bedrock.data.inventory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.common.util.EnumValue;

@Value
@AllArgsConstructor(staticName = "of")
public class FullContainerName {
    @JsonIgnore
    @Nullable
    private final EnumValue<ContainerSlotType> containerValue;
    /**
     * May be null if not present since v729
     */
    @Nullable
    private final Integer dynamicId;

    public FullContainerName(ContainerSlotType container, Integer dynamicId) {
        this(EnumValue.ofNullable(container), dynamicId);
    }

    @Nullable
    public ContainerSlotType getContainer() {
        return EnumValue.unwrap(containerValue);
    }
}
