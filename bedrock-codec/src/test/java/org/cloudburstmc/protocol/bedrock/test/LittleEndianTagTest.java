package org.cloudburstmc.protocol.bedrock.test;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.codec.v2272.Bedrock_v2272;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class LittleEndianTagTest extends PacketSerializationTest {

    LittleEndianTagTest() {
        super(Bedrock_v2272.CODEC);
    }

    @Test
    void readsOneTagAtATime() {
        NbtMap first = NbtMap.builder().putInt("x", 12).build();
        NbtMap second = NbtMap.builder().putInt("x", 34).build();
        helper.writeTagLE(buffer, first);
        helper.writeTagLE(buffer, second);

        assertEquals(first, helper.readTagLE(buffer, NbtMap.class));
        assertEquals(second, helper.readTagLE(buffer, NbtMap.class));
        assertFalse(buffer.isReadable());
    }
}
