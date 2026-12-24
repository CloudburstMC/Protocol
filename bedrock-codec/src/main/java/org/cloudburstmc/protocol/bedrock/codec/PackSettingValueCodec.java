package org.cloudburstmc.protocol.bedrock.codec;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.List;

/**
 * Encodes the tagged setting values used by v2193 setting changes and v2272 remote pack catalogs.
 */
public final class PackSettingValueCodec {
    private PackSettingValueCodec() {
    }

    public static void write(ByteBuf buf, BedrockCodecHelper helper, Object value) {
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

    public static Object read(ByteBuf buf, BedrockCodecHelper helper) {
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
                return helper.readStringList(buf);
            }
            default: {
                throw new IllegalStateException("Unknown pack setting value type " + type);
            }
        }
    }
}
