package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftCreativeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftGrindstoneAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class CraftRequestCountTest {
    @ParameterizedTest
    @ValueSource(ints = {1, 127, 128, 255})
    void preservesUnsignedCraftCounts(int count) {
        BedrockCodecHelper helper = Bedrock_v2168.CODEC.createHelper();
        ItemStackRequestAction[] actions = {
                new CraftRecipeAction(3, count),
                new CraftCreativeAction(3, count),
                new CraftGrindstoneAction(3, count, 0)
        };
        ByteBuf buf = Unpooled.buffer();
        try {
            helper.writeItemStackRequest(buf, new ItemStackRequest(0, actions, new String[0]));
            assertArrayEquals(actions, helper.readItemStackRequest(buf).getActions());
        } finally {
            buf.release();
        }
    }
}
