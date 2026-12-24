package org.cloudburstmc.protocol.bedrock.data;

import lombok.AllArgsConstructor;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;

import java.util.UUID;

@Value
@AllArgsConstructor
public class PassengerOfBlockArguments {

    Vector3i blockPos;
    Vector3f offset;
    float rotation;
    float rotationLimit;
    @Nullable
    EmoteType emoteType;
    /**
     * @since v2259
     */
    long blockType;
    /**
     * @since v2259
     */
    UUID packId;
    /** Raw ID if the enum value is unknown since v2272. */
    @Nullable
    Integer unknownEmoteTypeId;

    public PassengerOfBlockArguments(Vector3i blockPos, Vector3f offset, float rotation, float rotationLimit,
                                     EmoteType emoteType, long blockType, UUID packId) {
        this(blockPos, offset, rotation, rotationLimit, emoteType, blockType, packId, null);
    }

    public boolean isEmoteTypeKnown() {
        return emoteType != null;
    }

    public enum EmoteType {
        STANDING,
        RIDING,
        LAYING
    }
}
