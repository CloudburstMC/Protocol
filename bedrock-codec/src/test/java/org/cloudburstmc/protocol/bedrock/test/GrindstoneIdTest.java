package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBufUtil;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v471.Bedrock_v471;
import org.cloudburstmc.protocol.bedrock.codec.v475.Bedrock_v475;
import org.cloudburstmc.protocol.bedrock.codec.v486.Bedrock_v486;
import org.cloudburstmc.protocol.bedrock.codec.v712.Bedrock_v712;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftGrindstoneAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftLoomAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GrindstoneIdTest extends PacketSerializationTest {
    GrindstoneIdTest() {
        super(Bedrock_v471.CODEC);
    }

    private void check(BedrockCodecHelper codec, String expected, ItemStackRequestAction... actions) {
        buffer.writeBytes(ByteBufUtil.decodeHexDump(expected));
        ItemStackRequest request = codec.readItemStackRequest(buffer);
        assertEquals(-3, request.getRequestId());
        assertArrayEquals(actions, request.getActions());
        assertFalse(buffer.isReadable());
        codec.writeItemStackRequest(buffer.clear(), request);
        assertEquals(expected, ByteBufUtil.hexDump(buffer));
    }

    @Test
    void previousRequestId() {
        check(helper, "05010ead1f0000", new CraftGrindstoneAction(-2007, 0, 0));
    }

    @Test
    void grindstoneAndLoomBeforeContainerActions() {
        check(Bedrock_v475.CODEC.createHelper(), "05020ebd32000f016100",
                new CraftGrindstoneAction(-3231, 0, 0), new CraftLoomAction("a", 0));
    }

    @Test
    void grindstoneAndLoomAfterContainerActions() {
        check(Bedrock_v486.CODEC.createHelper(), "050210b53f0011016100",
                new CraftGrindstoneAction(-4059, 0, 0), new CraftLoomAction("a", 0));
    }

    @Test
    void stackIdBeforeCraftCount() {
        check(Bedrock_v712.CODEC.createHelper(), "050110b428010000ffffffff",
                new CraftGrindstoneAction(2586, 1, 0));
    }
}
