package org.cloudburstmc.protocol.bedrock.codec.v2193.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v844.serializer.ServerboundPackSettingChangeSerializer_v844;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundPackSettingChangePacket;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.ArrayList;
import java.util.List;

public class ServerboundPackSettingChangeSerializer_v2193 extends ServerboundPackSettingChangeSerializer_v844 {

    public static final ServerboundPackSettingChangeSerializer_v2193 INSTANCE = new ServerboundPackSettingChangeSerializer_v2193();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ServerboundPackSettingChangePacket packet) {
        helper.writeUuid(buffer, packet.getPackId());
        helper.writeString(buffer, packet.getPackSettingName());

        writeSettingValue(buffer, helper, packet.getPackSettingValue());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ServerboundPackSettingChangePacket packet) {
        packet.setPackId(helper.readUuid(buffer));
        packet.setPackSettingName(helper.readStringMaxLen(buffer, 128));

        packet.setPackSettingValue(readSettingValue(buffer, helper));
    }

    public static void writeSettingValue(ByteBuf buf, BedrockCodecHelper helper, Object value) {
        if (value instanceof Float) {
            VarInts.writeUnsignedInt(buf, 0);
            buf.writeFloatLE((Float) value);
        } else if (value instanceof Boolean) {
            VarInts.writeUnsignedInt(buf, 1);
            buf.writeBoolean((Boolean) value);
        } else if (value instanceof String) {
            VarInts.writeUnsignedInt(buf, 2);
            helper.writeString(buf, (String) value);
        } else if (value instanceof List) {
            VarInts.writeUnsignedInt(buf, 3);
            helper.writeArray(buf, (List<?>) value, (b, item) -> helper.writeString(b, (String) item));
        } else {
            throw new IllegalStateException("Unknown pack setting value " + value);
        }
    }

    public static Object readSettingValue(ByteBuf buf, BedrockCodecHelper helper) {
        int type = VarInts.readUnsignedInt(buf);
        switch (type) {
            case 0: {
                return buf.readFloatLE();
            }
            case 1: {
                return buf.readBoolean();
            }
            case 2: {
                return helper.readString(buf);
            }
            case 3: {
                List<String> values = new ArrayList<>();
                helper.readArray(buf, values, helper::readString);
                return values;
            }
            default: {
                throw new IllegalStateException("Unknown pack setting value type " + type);
            }
        }
    }
}
