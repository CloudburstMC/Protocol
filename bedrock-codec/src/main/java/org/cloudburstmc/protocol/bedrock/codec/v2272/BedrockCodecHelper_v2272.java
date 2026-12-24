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
import org.cloudburstmc.protocol.common.util.EnumValue;
import org.cloudburstmc.protocol.common.util.TypeMap;

public class BedrockCodecHelper_v2272 extends BedrockCodecHelper_v2259 {
    private static final TypeMap<EmoteType> EMOTES = TypeMap.fromEnum(EmoteType.class, 2);
    private static final TypeMap<PlayerPermission> PLAYER_PERMISSIONS = TypeMap.fromEnum(PlayerPermission.class, 3);
    private static final TypeMap<CommandPermission> COMMAND_PERMISSIONS = TypeMap.fromEnum(CommandPermission.class, 5);

    public BedrockCodecHelper_v2272(EntityDataTypeMap entityData, TypeMap<Class<?>> gameRulesTypes,
                                    TypeMap<ItemStackRequestActionType> stackRequestActionTypes, TypeMap<ContainerSlotType> containerSlotTypes,
                                    TypeMap<Ability> abilities, TypeMap<TextProcessingEventOrigin> textProcessingEventOrigins) {
        super(entityData, gameRulesTypes, stackRequestActionTypes, containerSlotTypes, abilities, textProcessingEventOrigins);
    }

    @Override
    public FullContainerName readFullContainerName(ByteBuf buffer) {
        EnumValue<ContainerSlotType> container = EnumValue.decode(this.containerSlotTypes, buffer.readUnsignedByte());
        Integer dynamicId = this.readOptional(buffer, null, ByteBuf::readIntLE);
        return FullContainerName.of(container, dynamicId);
    }

    @Override
    public void writeFullContainerName(ByteBuf buffer, FullContainerName name) {
        buffer.writeByte(name.getContainerValue().encodeUnsignedByte(this.containerSlotTypes));
        this.writeOptionalNull(buffer, name.getDynamicId(), ByteBuf::writeIntLE);
    }

    // FullContainerName permits unknown IDs, but stack requests and responses require a known container.
    private static void checkStackContainer(FullContainerName name) {
        if (name.getContainer() == null) {
            throw new IllegalArgumentException("Unknown item stack container " + name.getContainerValue());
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
        holder.setPlayerPermissionValue(EnumValue.decode(PLAYER_PERMISSIONS, buffer.readUnsignedByte()));
        holder.setCommandPermissionValue(EnumValue.decode(COMMAND_PERMISSIONS, buffer.readUnsignedByte()));
        this.readList(buffer, holder.getAbilityLayers(), (buf, h) -> this.readAbilityLayer(buf));
    }

    @Override
    public void writePlayerAbilities(ByteBuf buffer, PlayerAbilityHolder holder) {
        buffer.writeLongLE(holder.getUniqueEntityId());
        buffer.writeByte(holder.getPlayerPermissionValue().encodeUnsignedByte(PLAYER_PERMISSIONS));
        buffer.writeByte(holder.getCommandPermissionValue().encodeUnsignedByte(COMMAND_PERMISSIONS));
        this.writeArray(buffer, holder.getAbilityLayers(), this::writeAbilityLayer);
    }

    @Override
    public PassengerOfBlockArguments readPassengerOfBlockArguments(ByteBuf buf) {
        Vector3i pos = readVector3i(buf);
        Vector3f offset = readVector3f(buf);
        float rotation = buf.readFloatLE();
        float limit = buf.readFloatLE();
        EnumValue<EmoteType> emote = EnumValue.decode(EMOTES, buf.readUnsignedByte());
        return PassengerOfBlockArguments.of(pos, offset, rotation, limit, emote, buf.readLongLE(), readUuid(buf));
    }

    @Override
    public void writePassengerOfBlockArguments(ByteBuf buf, PassengerOfBlockArguments args) {
        writeVector3i(buf, args.getBlockPos());
        writeVector3f(buf, args.getOffset());
        buf.writeFloatLE(args.getRotation());
        buf.writeFloatLE(args.getRotationLimit());
        buf.writeByte(args.getEmoteTypeValue().encodeUnsignedByte(EMOTES));
        buf.writeLongLE(args.getBlockType());
        writeUuid(buf, args.getPackId());
    }
}
