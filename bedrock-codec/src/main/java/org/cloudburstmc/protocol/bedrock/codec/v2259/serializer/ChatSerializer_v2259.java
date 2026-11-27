package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.packet.ChatPacket;

public class ChatSerializer_v2259 implements BedrockPacketSerializer<ChatPacket> {

    public static final ChatSerializer_v2259 INSTANCE = new ChatSerializer_v2259();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ChatPacket packet) {
        ChatPacket.SignedChat signedChat = packet.getSignedChat();
        helper.writeString(buffer, signedChat.getKeyId());
        helper.writeString(buffer, signedChat.getSenderId());
        helper.writeString(buffer, signedChat.getMessageId());
        helper.writeString(buffer, signedChat.getScanText());
        helper.writeString(buffer, signedChat.getRedactedText());
        helper.writeString(buffer, signedChat.getAuthorName());
        helper.writeString(buffer, signedChat.getSignature());
        helper.writeOptionalNull(buffer, packet.getRoomId(), helper::writeString);
        helper.writeOptionalNull(buffer, packet.getFormatting(), this::writeFormatting);
    }

    private void writeFormatting(ByteBuf buffer, BedrockCodecHelper helper, ChatPacket.Formatting formatting) {
        helper.writeOptionalNull(buffer, formatting.getNamePrefix(), helper::writeString);
        helper.writeOptionalNull(buffer, formatting.getNamePostfix(), helper::writeString);
        helper.writeOptionalNull(buffer, formatting.getMessagePrefix(), helper::writeString);
        helper.writeOptionalNull(buffer, formatting.getMessagePostfix(), helper::writeString);
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ChatPacket packet) {
        packet.setSignedChat(new ChatPacket.SignedChat(
                helper.readStringMaxLen(buffer, 128),
                helper.readStringMaxLen(buffer, 64),
                helper.readStringMaxLen(buffer, 64),
                helper.readStringMaxLen(buffer, 512),
                helper.readStringMaxLen(buffer, 512),
                helper.readStringMaxLen(buffer, 192),
                helper.readStringMaxLen(buffer, 256)
        ));
        packet.setRoomId(helper.readOptional(buffer, null, buf -> helper.readStringMaxLen(buf, 128)));
        packet.setFormatting(helper.readOptional(buffer, null, this::readFormatting));
    }

    private ChatPacket.Formatting readFormatting(ByteBuf buffer, BedrockCodecHelper helper) {
        return new ChatPacket.Formatting(
                helper.readOptional(buffer, null, buf -> helper.readStringMaxLen(buf, 64)),
                helper.readOptional(buffer, null, buf -> helper.readStringMaxLen(buf, 64)),
                helper.readOptional(buffer, null, buf -> helper.readStringMaxLen(buf, 64)),
                helper.readOptional(buffer, null, buf -> helper.readStringMaxLen(buf, 64))
        );
    }
}
