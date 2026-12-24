package org.cloudburstmc.protocol.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumValueTest {
    private enum Mode {
        ORIGINAL,
        ADDED
    }

    private static final TypeMap<Mode> ORIGINAL = TypeMap.builder(Mode.class)
            .insert(4, Mode.ORIGINAL)
            .build();
    private static final TypeMap<Mode> UPDATED = ORIGINAL.toBuilder()
            .shift(4, 1)
            .insert(4, Mode.ADDED)
            .build();

    @Test
    void cachedConstantsUseTheDestinationMapping() {
        EnumValue<Mode> value = EnumValue.decode(ORIGINAL, 4);
        assertSame(EnumValue.known(Mode.ORIGINAL), value);
        assertSame(value, EnumValue.decode(UPDATED, 5));
        assertEquals(5, value.encode(UPDATED));
        assertEquals(4, value.encode(ORIGINAL));
        assertEquals(Mode.ADDED, EnumValue.decode(UPDATED, 4).requireKnown());
        assertThrows(IllegalStateException.class, value::getUnknownId);
    }

    @Test
    void unmappedValuesCannotBecomeAnotherConstant() {
        EnumValue<Mode> unknown = EnumValue.decode(ORIGINAL, 5);
        assertEquals(5, unknown.encode(ORIGINAL));
        assertThrows(IllegalArgumentException.class, () -> unknown.encode(UPDATED));
        assertThrows(IllegalArgumentException.class, () -> EnumValue.decode(UPDATED, 4).encode(ORIGINAL));
    }

    @Test
    void rawIdsAreDistinctFromMissingValues() {
        assertNull(EnumValue.ofNullable(null));
        assertNull(EnumValue.unwrap(null));
        for (int id : new int[]{Integer.MIN_VALUE, -1, 0, 255, Integer.MAX_VALUE}) {
            EnumValue<Mode> value = EnumValue.decode(ORIGINAL, id);
            assertFalse(value.isKnown());
            assertNull(EnumValue.unwrap(value));
            assertThrows(IllegalArgumentException.class, value::requireKnown);
            assertEquals(id, value.getUnknownId());
            assertEquals(id, value.encode(UPDATED));
            assertEquals(EnumValue.unknown(id), value);
        }
    }

    @Test
    void signedIdsCanBecomeKnownInALaterMapping() {
        TypeMap<Mode> signed = ORIGINAL.toBuilder().insert(-1, Mode.ADDED).build();
        EnumValue<Mode> value = EnumValue.decode(signed, -1);
        assertSame(EnumValue.known(Mode.ADDED), value);
        assertEquals(-1, value.encode(signed));
        assertThrows(IllegalArgumentException.class, () -> value.encode(TypeMap.empty(Mode.class)));
    }

    @Test
    void byteFieldsRejectTruncation() {
        assertEquals(255, EnumValue.<Mode>unknown(255).encodeUnsignedByte(ORIGINAL));
        assertThrows(IllegalArgumentException.class, () -> EnumValue.<Mode>unknown(256).encodeUnsignedByte(ORIGINAL));
        assertThrows(IllegalArgumentException.class, () -> EnumValue.<Mode>unknown(-1).encodeUnsignedByte(ORIGINAL));
    }
}
