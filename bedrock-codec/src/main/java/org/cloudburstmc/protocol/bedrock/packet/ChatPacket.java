package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.common.PacketSignal;

/**
 * Player chat signed by the Chat Service. The signed chat must be relayed unmodified, the formatting may be set freely.
 * @since v2259
 */
@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class ChatPacket implements BedrockPacket {

    private SignedChat signedChat;
    @Nullable
    private String roomId;
    @Nullable
    private Formatting formatting;

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.CHAT;
    }

    @Override
    public ChatPacket clone() {
        try {
            return (ChatPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Value
    public static class SignedChat {
        String keyId;
        String senderId;
        String messageId;
        String scanText;
        String redactedText;
        String authorName;
        String signature;
    }

    @Value
    public static class Formatting {
        @Nullable
        String namePrefix;
        @Nullable
        String namePostfix;
        @Nullable
        String messagePrefix;
        @Nullable
        String messagePostfix;
    }
}
