package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2259.serializer.ClientboundPlayAudioContentSerializer_v2259;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundPlayAudioContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;

public class ClientboundPlayAudioContentSerializer_v2272 extends ClientboundPlayAudioContentSerializer_v2259 {
    public static final ClientboundPlayAudioContentSerializer_v2272 INSTANCE = new ClientboundPlayAudioContentSerializer_v2272();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundPlayAudioContentPacket packet) {
        super.serialize(buffer, helper, packet);
        helper.writeOptionalNull(buffer, packet.getFadeOutSeconds(), ByteBuf::writeFloatLE);
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundPlayAudioContentPacket packet) {
        packet.setPlaySound(new PlaySoundPacket());
        super.deserialize(buffer, helper, packet);
        packet.setFadeOutSeconds(helper.readOptional(buffer, null, ByteBuf::readFloatLE));
    }
}
