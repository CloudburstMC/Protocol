package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBufUtil;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v557.Bedrock_v557;
import org.cloudburstmc.protocol.bedrock.codec.v712.Bedrock_v712;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemTagDescriptor;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.AutoCraftRecipeAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftNonImplementedAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class AutoCraftIngredientsTest extends PacketSerializationTest {
    AutoCraftIngredientsTest() {
        super(Bedrock_v557.CODEC);
    }

    private ItemStackRequest request(int crafts, int size) {
        ItemDescriptorWithCount tag = new ItemDescriptorWithCount(new ItemTagDescriptor("a"), 1);
        return new ItemStackRequest(-3, new ItemStackRequestAction[]{
                new AutoCraftRecipeAction(3, 2, Collections.nCopies(size, tag), crafts),
                new CraftNonImplementedAction()
        }, new String[0], null);
    }

    private void check(BedrockCodec version, int crafts, int size, String expected) {
        ItemStackRequest request = request(crafts, size);
        version.createHelper().writeItemStackRequest(buffer.clear(), request);
        assertEquals(expected, ByteBufUtil.hexDump(buffer));
        assertEquals(request, version.createHelper().readItemStackRequest(buffer));
        assertFalse(buffer.isReadable());
    }

    @Test
    void singleLengthBeforeNextAction() {
        check(Bedrock_v557.CODEC, 0, 0, "05020d0302001200ffffffff");
        check(Bedrock_v557.CODEC, 0, 1, "05020d030201030161021200ffffffff");
    }

    @Test
    void preservesBothCraftCounts() {
        check(Bedrock_v712.CODEC, 1, 0, "05020d030102001200ffffffff");
        check(Bedrock_v712.CODEC, 1, 1, "05020d03010201030161021200ffffffff");
    }

    @Test
    void lengthUsesOneUnsignedByte() {
        // At 128 a VarInt would insert 01 before the first ingredient.
        check(Bedrock_v712.CODEC, 1, 128,
                "05020d03010280" + String.join("", Collections.nCopies(128, "03016102")) + "1200ffffffff");
        check(Bedrock_v557.CODEC, 0, 255,
                "05020d0302ff" + String.join("", Collections.nCopies(255, "03016102")) + "1200ffffffff");
    }

    @Test
    void rejectsLengthsThatDoNotFit() {
        assertThrows(IllegalArgumentException.class, () -> helper.writeItemStackRequest(buffer, request(0, 256)));
        assertThrows(IllegalArgumentException.class, () ->
                Bedrock_v712.CODEC.createHelper().writeItemStackRequest(buffer.clear(), request(1, 256)));
    }
}
