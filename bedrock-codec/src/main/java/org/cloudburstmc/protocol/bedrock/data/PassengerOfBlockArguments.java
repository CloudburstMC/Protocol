package org.cloudburstmc.protocol.bedrock.data;

import lombok.Value;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;

import java.util.UUID;

@Value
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

    public enum EmoteType {
        STANDING,
        RIDING,
        LAYING
    }
}
