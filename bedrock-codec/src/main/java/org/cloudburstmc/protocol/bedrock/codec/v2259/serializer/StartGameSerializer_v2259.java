package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2225.serializer.StartGameSerializer_v2225;
import org.cloudburstmc.protocol.bedrock.data.*;

public class StartGameSerializer_v2259 extends StartGameSerializer_v2225 {

    public static final StartGameSerializer_v2259 INSTANCE = new StartGameSerializer_v2259();

    @Override
    protected void writeServerJoinInfo(ByteBuf buffer, BedrockCodecHelper helper, ServerConfigurationJoinInfo info) {
        super.writeServerJoinInfo(buffer, helper, info);

        helper.writeOptionalNull(buffer, info.getManagedChatJoinInfo(), this::writeManagedChatJoinInfo);
    }

    protected void writeManagedChatJoinInfo(ByteBuf byteBuf, BedrockCodecHelper bedrockCodecHelper, ManagedChatJoinInfo managedChatJoinInfo) {
        byteBuf.writeBoolean(managedChatJoinInfo.isManagedChat());
    }

    @Override
    protected ServerConfigurationJoinInfo readServerJoinInfo(ByteBuf buffer, BedrockCodecHelper helper) {
        GatheringsConfigurationJoinInfo gatheringsConfigurationJoinInfo = helper.readOptional(buffer, null, helper::readGatheringsConfiguration);
        ClientStoreEntrypointConfiguration clientStoreEntrypointConfiguration = helper.readOptional(buffer, null, this::readClientStoreEntrypointConfiguration);
        PresenceConfiguration presenceConfiguration = helper.readOptional(buffer, null, helper::readPresenceConfiguration);
        ManagedChatJoinInfo managedChatJoinInfo = helper.readOptional(buffer, null, this::readManagedChatJoinInfo);

        return new ServerConfigurationJoinInfo(gatheringsConfigurationJoinInfo, clientStoreEntrypointConfiguration, presenceConfiguration, managedChatJoinInfo);
    }

    protected ManagedChatJoinInfo readManagedChatJoinInfo(ByteBuf byteBuf, BedrockCodecHelper bedrockCodecHelper) {
        return new ManagedChatJoinInfo(byteBuf.readBoolean());
    }
}
