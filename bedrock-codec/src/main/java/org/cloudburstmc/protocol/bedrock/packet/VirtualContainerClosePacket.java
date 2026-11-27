package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.cloudburstmc.protocol.common.PacketSignal;

/**
 * Coordinates closing a virtual container session. Request is server-to-client.
 * Closed is client-to-server for opening failure, user close, or acknowledgement of a server request.
 * Confirmed is server-to-client after inventory work drains. Successful opening sends no acknowledgement.
 * @since v2259
 */
@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class VirtualContainerClosePacket implements BedrockPacket {

    private long sessionId;
    private Kind kind;
    private Cause cause;

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.VIRTUAL_CONTAINER_CLOSE;
    }

    @Override
    public VirtualContainerClosePacket clone() {
        try {
            return (VirtualContainerClosePacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    public enum Kind {
        REQUEST,
        CLOSED,
        CONFIRMED
    }

    public enum Cause {
        UNKNOWN,
        USER_CLOSED,
        SERVER_REQUESTED,
        USER_BUSY,
        CLIENT_NOT_READY,
        INVALID_CONTENTS,
        UI_CREATION_FAILED,
        UI_CANCELLED
    }
}
