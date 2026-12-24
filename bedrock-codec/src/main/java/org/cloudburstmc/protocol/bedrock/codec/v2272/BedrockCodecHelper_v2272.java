package org.cloudburstmc.protocol.bedrock.codec.v2272;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.codec.EntityDataTypeMap;
import org.cloudburstmc.protocol.bedrock.codec.v2259.BedrockCodecHelper_v2259;
import org.cloudburstmc.protocol.bedrock.data.*;
import org.cloudburstmc.protocol.bedrock.data.PassengerOfBlockArguments.EmoteType;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.TextProcessingEventOrigin;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestActionType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.common.util.TypeMap;

public class BedrockCodecHelper_v2272 extends BedrockCodecHelper_v2259 {
    private static final EmoteType[] EMOTES = EmoteType.values();
    private static final PlayerPermission[] PLAYER_PERMISSIONS = PlayerPermission.values();
    private static final CommandPermission[] COMMAND_PERMISSIONS = CommandPermission.values();

    public BedrockCodecHelper_v2272(EntityDataTypeMap entityData, TypeMap<Class<?>> gameRulesTypes,
                                    TypeMap<ItemStackRequestActionType> stackRequestActionTypes, TypeMap<ContainerSlotType> containerSlotTypes,
                                    TypeMap<Ability> abilities, TypeMap<TextProcessingEventOrigin> textProcessingEventOrigins) {
        super(entityData, gameRulesTypes, stackRequestActionTypes, containerSlotTypes, abilities, textProcessingEventOrigins);
    }

    @Override
    public FullContainerName readFullContainerName(ByteBuf buffer) {
        int id = buffer.readUnsignedByte();
        ContainerSlotType type = this.containerSlotTypes.getTypeUnsafe(id);
        Integer dynamicId = this.readOptional(buffer, null, ByteBuf::readIntLE);
        return new FullContainerName(type, dynamicId, type == null ? id : null);
    }

    @Override
    public void writeFullContainerName(ByteBuf buffer, FullContainerName name) {
        if (name.getContainer() != null) {
            super.writeFullContainerName(buffer, name);
        } else {
            buffer.writeByte(name.getUnknownContainerId());
            this.writeOptionalNull(buffer, name.getDynamicId(), ByteBuf::writeIntLE);
        }
    }

    // FullContainerName permits unknown IDs, but stack requests and responses require a known container.
    private static void checkStackContainer(FullContainerName name) {
        if (name.getContainer() == null) {
            throw new IllegalArgumentException("Unknown item stack container " + name.getUnknownContainerId());
        }
    }

    @Override
    protected ItemStackRequestSlotData readStackRequestSlotInfo(ByteBuf buffer) {
        ItemStackRequestSlotData slot = super.readStackRequestSlotInfo(buffer);
        checkStackContainer(slot.getContainerName());
        return slot;
    }

    @Override
    protected void writeStackRequestSlotInfo(ByteBuf buffer, ItemStackRequestSlotData slot) {
        checkStackContainer(slot.getContainerName());
        super.writeStackRequestSlotInfo(buffer, slot);
    }

    @Override
    public ItemStackResponseContainer readItemStackResponseContainer(ByteBuf buffer) {
        ItemStackResponseContainer container = super.readItemStackResponseContainer(buffer);
        checkStackContainer(container.getContainerName());
        return container;
    }

    @Override
    public void writeItemStackResponseContainer(ByteBuf buffer, ItemStackResponseContainer container) {
        checkStackContainer(container.getContainerName());
        super.writeItemStackResponseContainer(buffer, container);
    }

    @Override
    public void readPlayerAbilities(ByteBuf buffer, PlayerAbilityHolder holder) {
        holder.setUniqueEntityId(buffer.readLongLE());
        int playerId = buffer.readUnsignedByte();
        int commandId = buffer.readUnsignedByte();
        holder.setPlayerPermission(playerId < PLAYER_PERMISSIONS.length ? PLAYER_PERMISSIONS[playerId] : null);
        holder.setCommandPermission(commandId < COMMAND_PERMISSIONS.length ? COMMAND_PERMISSIONS[commandId] : null);
        holder.setUnknownPlayerPermissionId(playerId < PLAYER_PERMISSIONS.length ? null : playerId);
        holder.setUnknownCommandPermissionId(commandId < COMMAND_PERMISSIONS.length ? null : commandId);
        this.readArray(buffer, holder.getAbilityLayers(), this::readAbilityLayer);
    }

    @Override
    public void writePlayerAbilities(ByteBuf buffer, PlayerAbilityHolder holder) {
        buffer.writeLongLE(holder.getUniqueEntityId());
        buffer.writeByte(holder.getPlayerPermission() == null ? holder.getUnknownPlayerPermissionId() : holder.getPlayerPermission().ordinal());
        buffer.writeByte(holder.getCommandPermission() == null ? holder.getUnknownCommandPermissionId() : holder.getCommandPermission().ordinal());
        this.writeArray(buffer, holder.getAbilityLayers(), this::writeAbilityLayer);
    }

    @Override
    public PassengerOfBlockArguments readPassengerOfBlockArguments(ByteBuf buf) {
        Vector3i pos = readVector3i(buf);
        Vector3f offset = readVector3f(buf);
        float rotation = buf.readFloatLE();
        float limit = buf.readFloatLE();
        int id = buf.readUnsignedByte();
        EmoteType emote = id < EMOTES.length ? EMOTES[id] : null;
        return new PassengerOfBlockArguments(pos, offset, rotation, limit, emote, buf.readLongLE(), readUuid(buf),
                emote == null ? id : null);
    }

    @Override
    public void writePassengerOfBlockArguments(ByteBuf buf, PassengerOfBlockArguments args) {
        writeVector3i(buf, args.getBlockPos());
        writeVector3f(buf, args.getOffset());
        buf.writeFloatLE(args.getRotation());
        buf.writeFloatLE(args.getRotationLimit());
        buf.writeByte(args.getEmoteType() == null ? args.getUnknownEmoteTypeId() : args.getEmoteType().ordinal());
        buf.writeLongLE(args.getBlockType());
        writeUuid(buf, args.getPackId());
    }
}
