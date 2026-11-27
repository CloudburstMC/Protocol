package org.cloudburstmc.protocol.bedrock.packet;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.common.PacketSignal;

import java.util.List;

/**
 * Sent from the server to open a container screen onto a script owned virtual container, which has no block or entity.
 * Includes all initial slots and their server net IDs. The number of slots determines the container size.
 * @since v2259
 */
@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class VirtualContainerOpenPacket implements BedrockPacket {

    private int containerId;
    private long sessionId;
    private String title;
    private final List<ItemData> slots = new ObjectArrayList<>();

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.VIRTUAL_CONTAINER_OPEN;
    }

    @Override
    public VirtualContainerOpenPacket clone() {
        try {
            return (VirtualContainerOpenPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
