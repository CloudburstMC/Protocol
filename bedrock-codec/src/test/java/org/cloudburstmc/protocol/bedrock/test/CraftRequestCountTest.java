package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBufUtil;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftCreativeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftGrindstoneAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CraftRequestCountTest extends PacketSerializationTest {
    CraftRequestCountTest() {
        super(Bedrock_v2168.CODEC);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 127, 128, 255})
    void preservesUnsignedCraftCounts(int count) {
        ItemStackRequestAction[] actions = {
                new CraftRecipeAction(3, count),
                new CraftCreativeAction(3, count),
                new CraftGrindstoneAction(3, count, 5)
        };
        ItemStackRequest request = new ItemStackRequest(-3, actions, new String[0], null);
        helper.writeItemStackRequest(buffer, request);
        assertEquals(request, helper.readItemStackRequest(buffer));
        assertFalse(buffer.isReadable());
    }

    @Test
    void grindstoneCountBetweenIdAndCost() {
        buffer.writeBytes(ByteBufUtil.decodeHexDump("05010e1003000000ff0a00ffffffff"));
        ItemStackRequest request = helper.readItemStackRequest(buffer);
        assertEquals(new CraftGrindstoneAction(3, 255, 5), request.getActions()[0]);
        assertFalse(buffer.isReadable());
    }

    @Test
    void recipeAndCreativeCountsUseOneByte() {
        BedrockCodecHelper v2225 = Bedrock_v2225.CODEC.createHelper();
        ItemStackRequestAction[] actions = {new CraftRecipeAction(3, 128), new CraftCreativeAction(3, 255)};
        ItemStackRequest request = new ItemStackRequest(-3, actions, new String[0], null);
        v2225.writeItemStackRequest(buffer, request);
        // In v2225, recipe (0a/0c) and creative (0c/0e) each carry one count byte.
        assertEquals("05020a0c03800c0e03ff00ffffffff", ByteBufUtil.hexDump(buffer));
        assertEquals(request, v2225.readItemStackRequest(buffer));
        assertFalse(buffer.isReadable());
    }
}
