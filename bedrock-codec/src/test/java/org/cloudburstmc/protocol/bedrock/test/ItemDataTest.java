package org.cloudburstmc.protocol.bedrock.test;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleBlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemDataTest {

    @Test
    void findsEqualItemsWithAndWithoutABlockDefinition() {
        ItemData stone = ItemData.builder()
                .definition(new SimpleItemDefinition("minecraft:stone", 1, false))
                .count(1)
                .build();
        ItemData withBlock = stone.toBuilder()
                .blockDefinition(new SimpleBlockDefinition("minecraft:stone", 1, NbtMap.EMPTY))
                .build();

        Set<ItemData> items = new HashSet<>();
        items.add(stone);
        assertEquals(stone, withBlock);
        assertTrue(items.contains(withBlock));
    }
}
