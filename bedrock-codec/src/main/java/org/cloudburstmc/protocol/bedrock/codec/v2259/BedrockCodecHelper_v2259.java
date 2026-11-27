package org.cloudburstmc.protocol.bedrock.codec.v2259;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.EntityDataTypeMap;
import org.cloudburstmc.protocol.bedrock.codec.v2225.BedrockCodecHelper_v2225;
import org.cloudburstmc.protocol.bedrock.data.*;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.TextProcessingEventOrigin;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestActionType;
import org.cloudburstmc.protocol.bedrock.data.skin.*;
import org.cloudburstmc.protocol.common.util.TypeMap;

public class BedrockCodecHelper_v2259 extends BedrockCodecHelper_v2225 {

    public BedrockCodecHelper_v2259(EntityDataTypeMap entityData, TypeMap<Class<?>> gameRulesTypes, TypeMap<ItemStackRequestActionType> stackRequestActionTypes,
                                    TypeMap<ContainerSlotType> containerSlotTypes, TypeMap<Ability> abilities, TypeMap<TextProcessingEventOrigin> textProcessingEventOrigins) {
        super(entityData, gameRulesTypes, stackRequestActionTypes, containerSlotTypes, abilities, textProcessingEventOrigins);
    }

    @Override
    public void writePassengerOfBlockArguments(ByteBuf buf, PassengerOfBlockArguments passengerOfBlockArguments) {
        super.writePassengerOfBlockArguments(buf, passengerOfBlockArguments);

        buf.writeLongLE(passengerOfBlockArguments.getBlockType());
        writeUuid(buf, passengerOfBlockArguments.getPackId());
    }

    @Override
    public PassengerOfBlockArguments readPassengerOfBlockArguments(ByteBuf buf) {
        return new PassengerOfBlockArguments(
                readVector3i(buf),
                readVector3f(buf),
                buf.readFloatLE(),
                buf.readFloatLE(),
                PassengerOfBlockArguments.EmoteType.values()[buf.readUnsignedByte()],
                buf.readLongLE(),
                readUuid(buf)
        );
    }
}
