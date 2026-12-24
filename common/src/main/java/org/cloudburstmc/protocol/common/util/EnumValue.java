package org.cloudburstmc.protocol.common.util;

import lombok.EqualsAndHashCode;
import org.checkerframework.checker.nullness.qual.Nullable;

import static org.cloudburstmc.protocol.common.util.Preconditions.checkArgument;
import static org.cloudburstmc.protocol.common.util.Preconditions.checkState;

/**
 * A known enum constant or an unrecognized wire ID. A missing optional field is represented by null.
 * Known constants are shared across codecs and acquire their wire ID from the encoding codec's map.
 *
 * @param <E> enum type
 */
@EqualsAndHashCode(doNotUseGetters = true)
public final class EnumValue<E extends Enum<?>> {
    private static final ClassValue<EnumValue<?>[]> KNOWN = new ClassValue<EnumValue<?>[]>() {
        @Override
        protected EnumValue<?>[] computeValue(Class<?> type) {
            Object[] constants = type.getEnumConstants();
            EnumValue<?>[] values = new EnumValue<?>[constants.length];
            for (int i = 0; i < constants.length; i++) {
                values[i] = new EnumValue<>((Enum<?>) constants[i], 0);
            }
            return values;
        }
    };

    @Nullable
    private final E value;
    private final int unknownId;

    private EnumValue(@Nullable E value, int unknownId) {
        this.value = value;
        this.unknownId = unknownId;
    }

    @SuppressWarnings("unchecked")
    public static <E extends Enum<?>> EnumValue<E> known(E value) {
        // The ordinal only indexes the declaring class's cache. Wire IDs can vary by version.
        return (EnumValue<E>) KNOWN.get(value.getDeclaringClass())[value.ordinal()];
    }

    public static <E extends Enum<?>> EnumValue<E> unknown(int id) {
        return new EnumValue<>(null, id);
    }

    @Nullable
    public static <E extends Enum<?>> EnumValue<E> ofNullable(@Nullable E value) {
        return value == null ? null : known(value);
    }

    @Nullable
    public static <E extends Enum<?>> E unwrap(@Nullable EnumValue<E> value) {
        return value == null ? null : value.value;
    }

    public boolean isKnown() {
        return value != null;
    }

    public E requireKnown() {
        checkArgument(isKnown(), "Unknown enum ID %s", unknownId);
        return value;
    }

    public int getUnknownId() {
        checkState(!isKnown(), "Known enum values have no raw ID");
        return unknownId;
    }

    public static <E extends Enum<?>> EnumValue<E> decode(TypeMap<E> types, int id) {
        E value = types.getTypeUnsafe(id);
        return value == null ? unknown(id) : known(value);
    }

    /**
     * Preserve an unknown ID only if the destination also treats it as unknown. Otherwise
     * forwarding the ID could silently select a different value, such as a permission.
     *
     * @param types destination mapping
     * @return the wire ID for the destination codec
     * @throws IllegalArgumentException if the destination cannot represent this value
     */
    public int encode(TypeMap<E> types) {
        if (value != null) {
            return types.getId(value);
        }
        checkArgument(types.getTypeUnsafe(unknownId) == null, "Unknown ID %s is mapped in the target codec", unknownId);
        return unknownId;
    }

    public int encodeSignedByte(TypeMap<E> types) {
        int id = encode(types);
        checkArgument(id >= Byte.MIN_VALUE && id <= Byte.MAX_VALUE, "Enum ID %s does not fit in a signed byte", id);
        return id;
    }

    public int encodeUnsignedByte(TypeMap<E> types) {
        int id = encode(types);
        checkArgument(id >= 0 && id <= 255, "Enum ID %s does not fit in an unsigned byte", id);
        return id;
    }

    @Override
    public String toString() {
        return value == null ? "Unknown(" + unknownId + ")" : value.toString();
    }
}
