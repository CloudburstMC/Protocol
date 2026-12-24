package org.cloudburstmc.protocol.bedrock.data;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;

import java.util.UUID;

@Value
@AllArgsConstructor
@RequiredArgsConstructor
public class PassengerOfBlockArguments {

    Vector3i blockPos;
    Vector3f offset;
    float rotation;
    float rotationLimit;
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
    @NonFinal
    Integer unknownEmoteTypeId;

    public enum EmoteType {
        STANDING,
        RIDING,
        LAYING
    }
}
