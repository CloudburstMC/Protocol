package org.cloudburstmc.protocol.bedrock.packet;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.cloudburstmc.protocol.bedrock.data.command.CommandData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandEnumData;
import org.cloudburstmc.protocol.common.PacketSignal;

import java.util.List;

@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class AvailableCommandsPacket implements BedrockPacket {
    private final List<CommandData> commands = new ObjectArrayList<>();
    /**
     * Filled when decoding, in wire order, including entries no command references.
     * Encoding writes these first, then whatever the commands add.
     */
    private final List<String> enumValues = new ObjectArrayList<>();
    private final List<CommandEnumData> enums = new ObjectArrayList<>();
    private final List<CommandEnumData> softEnums = new ObjectArrayList<>();

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.AVAILABLE_COMMANDS;
    }

    @Override
    public AvailableCommandsPacket clone() {
        try {
            return (AvailableCommandsPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}

