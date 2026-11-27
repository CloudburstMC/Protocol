package org.cloudburstmc.protocol.bedrock.data.command;

import lombok.NonNull;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;

@Value
public class CommandOutputMessage {
    /**
     * Successful
     */
    boolean internal;
    @NonNull
    String messageId;
    @NonNull
    String[] parameters;
    @Nullable
    String rawMessage;
}
