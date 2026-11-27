package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v898.serializer.CommandOutputSerializer_v898;
import org.cloudburstmc.protocol.bedrock.data.command.CommandOutputMessage;

public class CommandOutputSerializer_v2259 extends CommandOutputSerializer_v898 {

    public static final CommandOutputSerializer_v2259 INSTANCE = new CommandOutputSerializer_v2259();

    @Override
    public CommandOutputMessage readMessage(ByteBuf buffer, BedrockCodecHelper helper) {
        String messageId = helper.readString(buffer);
        boolean internal = buffer.readBoolean();
        String[] parameters = helper.readArray(buffer, new String[0], helper::readString);
        String rawMessage = helper.readOptional(buffer, null, helper::readString);
        return new CommandOutputMessage(internal, messageId, parameters, rawMessage);
    }

    @Override
    public void writeMessage(ByteBuf buffer, BedrockCodecHelper helper, CommandOutputMessage outputMessage) {
        super.writeMessage(buffer, helper, outputMessage);

        helper.writeOptionalNull(buffer, outputMessage.getRawMessage(), helper::writeString);
    }
}
