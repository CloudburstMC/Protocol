package org.cloudburstmc.protocol.bedrock.data;

import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;

@Value
public class TransferPlayerUIOptions {

    @Nullable
    String titleText;
    @Nullable
    String bodyText;
    @Nullable
    Boolean titleVisible;
    @Nullable
    Boolean bodyVisible;
    @Nullable
    String cancelButtonText;
    @Nullable
    Boolean cancelButtonVisible;
    @Nullable
    Float cancelButtonDelaySeconds;
}
