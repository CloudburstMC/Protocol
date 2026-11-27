package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2168.serializer.TransferSerializer_v2168;
import org.cloudburstmc.protocol.bedrock.data.TransferPlayerUIOptions;
import org.cloudburstmc.protocol.bedrock.packet.TransferPacket;

public class TransferSerializer_v2259 extends TransferSerializer_v2168 {

    public static final TransferSerializer_v2259 INSTANCE = new TransferSerializer_v2259();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, TransferPacket packet) {
        super.serialize(buffer, helper, packet);

        helper.writeOptionalNull(buffer, packet.getTransferPlayerUIOptions(), this::writeTransferPlayerUIOptions);
    }

    private void writeTransferPlayerUIOptions(ByteBuf byteBuf, BedrockCodecHelper helper, TransferPlayerUIOptions transferPlayerUIOptions) {
        helper.writeOptionalNull(byteBuf, transferPlayerUIOptions.getTitleText(), helper::writeString);
        helper.writeOptionalNull(byteBuf, transferPlayerUIOptions.getBodyText(), helper::writeString);
        helper.writeOptionalNull(byteBuf, transferPlayerUIOptions.getTitleVisible(), ByteBuf::writeBoolean);
        helper.writeOptionalNull(byteBuf, transferPlayerUIOptions.getBodyVisible(), ByteBuf::writeBoolean);
        helper.writeOptionalNull(byteBuf, transferPlayerUIOptions.getCancelButtonText(), helper::writeString);
        helper.writeOptionalNull(byteBuf, transferPlayerUIOptions.getCancelButtonVisible(), ByteBuf::writeBoolean);
        helper.writeOptionalNull(byteBuf, transferPlayerUIOptions.getCancelButtonDelaySeconds(), ByteBuf::writeFloatLE);
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, TransferPacket packet) {
        super.deserialize(buffer, helper, packet);

        packet.setTransferPlayerUIOptions(helper.readOptional(buffer, null, this::readTransferPlayerUIOptions));
    }

    private TransferPlayerUIOptions readTransferPlayerUIOptions(ByteBuf byteBuf, BedrockCodecHelper helper) {
        return new TransferPlayerUIOptions(
                helper.readOptional(byteBuf, null, helper::readString),
                helper.readOptional(byteBuf, null, helper::readString),
                helper.readOptional(byteBuf, null, ByteBuf::readBoolean),
                helper.readOptional(byteBuf, null, ByteBuf::readBoolean),
                helper.readOptional(byteBuf, null, helper::readString),
                helper.readOptional(byteBuf, null, ByteBuf::readBoolean),
                helper.readOptional(byteBuf, null, ByteBuf::readFloatLE)
        );
    }
}
