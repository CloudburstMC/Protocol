package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2259.serializer.StartGameSerializer_v2259;
import org.cloudburstmc.protocol.bedrock.data.ManagedChatJoinInfo;

public class StartGameSerializer_v2272 extends StartGameSerializer_v2259 {
    public static final StartGameSerializer_v2272 INSTANCE = new StartGameSerializer_v2272();

    @Override
    protected void writeManagedChatJoinInfo(ByteBuf buffer, BedrockCodecHelper helper, ManagedChatJoinInfo info) {
        super.writeManagedChatJoinInfo(buffer, helper, info);
        buffer.writeBoolean(info.isGlobalChatEnabled());
    }

    @Override
    protected ManagedChatJoinInfo readManagedChatJoinInfo(ByteBuf buffer, BedrockCodecHelper helper) {
        return new ManagedChatJoinInfo(buffer.readBoolean(), buffer.readBoolean());
    }
}
