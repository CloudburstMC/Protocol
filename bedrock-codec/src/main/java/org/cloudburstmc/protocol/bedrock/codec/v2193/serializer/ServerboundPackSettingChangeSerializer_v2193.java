package org.cloudburstmc.protocol.bedrock.codec.v2193.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.PackSettingValueCodec;
import org.cloudburstmc.protocol.bedrock.codec.v844.serializer.ServerboundPackSettingChangeSerializer_v844;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundPackSettingChangePacket;

public class ServerboundPackSettingChangeSerializer_v2193 extends ServerboundPackSettingChangeSerializer_v844 {

    public static final ServerboundPackSettingChangeSerializer_v2193 INSTANCE = new ServerboundPackSettingChangeSerializer_v2193();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ServerboundPackSettingChangePacket packet) {
        helper.writeUuid(buffer, packet.getPackId());
        helper.writeString(buffer, packet.getPackSettingName());

        PackSettingValueCodec.write(buffer, helper, packet.getPackSettingValue());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ServerboundPackSettingChangePacket packet) {
        packet.setPackId(helper.readUuid(buffer));
        packet.setPackSettingName(helper.readStringMaxLen(buffer, 128));

        packet.setPackSettingValue(PackSettingValueCodec.read(buffer, helper));
    }
}
