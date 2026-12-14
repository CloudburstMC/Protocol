package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v776.Bedrock_v776;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ThirdFlagGroupTest {

    @Test
    public void flagsFrom128AreWrittenToTheThirdGroup() {
        BedrockCodecHelper helper = Bedrock_v2259.CODEC.createHelper();
        EntityDataMap original = new EntityDataMap();
        original.setFlag(EntityFlag.USING_ITEM, true);
        original.setFlag(EntityFlag.USING_OFFHAND_ITEM, true);
        original.setFlag(EntityFlag.HIDE_ARMOR, false);

        ByteBuf buffer = Unpooled.buffer();
        helper.writeEntityData(buffer, original);
        EntityDataMap read = new EntityDataMap();
        helper.readEntityData(buffer, read);

        assertTrue(read.getFlag(EntityFlag.USING_ITEM));
        assertTrue(read.getFlag(EntityFlag.USING_OFFHAND_ITEM));
        assertFalse(read.getFlag(EntityFlag.HIDE_ARMOR));
        assertTrue(read.containsKey(EntityDataTypes.FLAGS_3));
    }

    @Test
    public void flagsAreStillWrittenForVersionsWithoutTheThirdGroup() {
        BedrockCodecHelper helper = Bedrock_v776.CODEC.createHelper();
        EntityDataMap original = new EntityDataMap();
        original.setFlag(EntityFlag.BLOCKING, true);

        ByteBuf buffer = Unpooled.buffer();
        helper.writeEntityData(buffer, original);
        EntityDataMap read = new EntityDataMap();
        helper.readEntityData(buffer, read);

        assertTrue(read.getFlag(EntityFlag.BLOCKING));
    }
}
