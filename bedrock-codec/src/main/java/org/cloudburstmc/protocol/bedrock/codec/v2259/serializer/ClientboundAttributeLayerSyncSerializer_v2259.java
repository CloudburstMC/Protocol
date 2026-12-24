package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2225.serializer.ClientboundAttributeLayerSyncSerializer_v2225;
import org.cloudburstmc.protocol.bedrock.data.attributelayer.*;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.Arrays;
import java.util.List;

public class ClientboundAttributeLayerSyncSerializer_v2259 extends ClientboundAttributeLayerSyncSerializer_v2225 {

    public static final ClientboundAttributeLayerSyncSerializer_v2259 INSTANCE = new ClientboundAttributeLayerSyncSerializer_v2259();

    private static final List<String> STRING_OPERATIONS = Arrays.asList("override");

    @Override
    protected void writeAttributeData(ByteBuf buf, BedrockCodecHelper helper, AttributeData data) {
        if (data instanceof BoolAttributeData) {
            BoolAttributeData at = (BoolAttributeData) data;
            VarInts.writeUnsignedInt(buf, 0);
            buf.writeBoolean(at.isValue());
            helper.writeString(buf, BOOL_OPERATIONS.get(at.getOperation().ordinal()));
        } else if (data instanceof FloatAttributeData) {
            FloatAttributeData at = (FloatAttributeData) data;
            VarInts.writeUnsignedInt(buf, 1);
            buf.writeFloatLE(at.getValue());
            helper.writeString(buf, FLOAT_OPERATIONS.get(at.getOperation().ordinal()));
            helper.writeOptionalNull(buf, at.getConstraintMin(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, at.getConstraintMax(), ByteBuf::writeFloatLE);
        } else if (data instanceof ColorAttributeData) {
            ColorAttributeData at = (ColorAttributeData) data;
            VarInts.writeUnsignedInt(buf, 2);
            writeColor255(buf, helper, at.getValue());
            helper.writeString(buf, COLOR_OPERATIONS.get(at.getOperation().ordinal()));
        } else if (data instanceof StringAttributeData) {
            StringAttributeData at = (StringAttributeData) data;
            VarInts.writeUnsignedInt(buf, 3);
            helper.writeString(buf, at.getValue());
            helper.writeString(buf, STRING_OPERATIONS.get(at.getOperation().ordinal()));
        } else {
            throw new IllegalArgumentException("Unknown AttributeData: " + data);
        }
    }

    @Override
    protected AttributeData readAttributeData(ByteBuf buf, BedrockCodecHelper helper) {
        int type = VarInts.readUnsignedInt(buf);
        return readAttributePayload(buf, helper, type);
    }

    // The variant tag has already been consumed. Later codecs can add variants and delegate the rest.
    protected AttributeData readAttributePayload(ByteBuf buf, BedrockCodecHelper helper, int type) {
        switch (type) {
            case 0:
                return new BoolAttributeData(
                        buf.readBoolean(),
                        BoolAttributeData.Operation.values()[BOOL_OPERATIONS.indexOf(helper.readString(buf))]
                );
            case 1:
                return new FloatAttributeData(
                        buf.readFloatLE(),
                        FloatAttributeData.Operation.values()[FLOAT_OPERATIONS.indexOf(helper.readString(buf))],
                        helper.readOptional(buf, null, ByteBuf::readFloatLE),
                        helper.readOptional(buf, null, ByteBuf::readFloatLE)
                );
            case 2:
                return new ColorAttributeData(
                        readColor255(buf, helper),
                        ColorAttributeData.Operation.values()[COLOR_OPERATIONS.indexOf(helper.readString(buf))]
                );
            case 3:
                return new StringAttributeData(
                        helper.readString(buf),
                        StringAttributeData.Operation.values()[STRING_OPERATIONS.indexOf(helper.readString(buf))]
                );
        }
        throw new IllegalArgumentException("Unknown AttributeData type: " + type);
    }
}
