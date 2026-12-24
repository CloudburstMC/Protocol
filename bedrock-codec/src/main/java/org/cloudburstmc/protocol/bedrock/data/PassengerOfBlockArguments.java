package org.cloudburstmc.protocol.bedrock.data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.common.util.EnumValue;

import java.util.UUID;

@Value
@AllArgsConstructor(staticName = "of")
public class PassengerOfBlockArguments {

    Vector3i blockPos;
    Vector3f offset;
    float rotation;
    float rotationLimit;
    @JsonIgnore
    @Nullable
    EnumValue<EmoteType> emoteTypeValue;
    /**
     * @since v2259
     */
    long blockType;
    /**
     * @since v2259
     */
    UUID packId;

    public PassengerOfBlockArguments(Vector3i blockPos, Vector3f offset, float rotation, float rotationLimit,
                                     EmoteType emoteType, long blockType, UUID packId) {
        this(blockPos, offset, rotation, rotationLimit, EnumValue.ofNullable(emoteType), blockType, packId);
    }

    @Nullable
    public EmoteType getEmoteType() {
        return EnumValue.unwrap(emoteTypeValue);
    }

    public enum EmoteType {
        STANDING,
        RIDING,
        LAYING
    }
}
