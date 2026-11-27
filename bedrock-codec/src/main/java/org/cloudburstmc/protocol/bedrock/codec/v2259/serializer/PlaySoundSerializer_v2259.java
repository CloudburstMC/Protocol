package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2193.serializer.PlaySoundSerializer_v2193;
import org.cloudburstmc.protocol.bedrock.data.sound.SoundAttachOptions;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.cloudburstmc.protocol.common.util.VarInts;

public class PlaySoundSerializer_v2259 extends PlaySoundSerializer_v2193 {

    public static final PlaySoundSerializer_v2259 INSTANCE = new PlaySoundSerializer_v2259();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, PlaySoundPacket packet) {
        super.serialize(buffer, helper, packet);

        helper.writeOptionalNull(buffer, packet.getStartDelaySeconds(), ByteBuf::writeFloatLE);
        helper.writeOptionalNull(buffer, packet.getSoundAttachOptions(), this::writeSoundAttachOptions);
    }

    private void writeSoundAttachOptions(ByteBuf byteBuf, BedrockCodecHelper bedrockCodecHelper, SoundAttachOptions soundAttachOptions) {
        VarInts.writeUnsignedLong(byteBuf, soundAttachOptions.getEntityToAttachToRuntimeId());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, PlaySoundPacket packet) {
        super.deserialize(buffer, helper, packet);

        packet.setStartDelaySeconds(helper.readOptional(buffer, null, ByteBuf::readFloatLE));
        packet.setSoundAttachOptions(helper.readOptional(buffer, null, this::readSoundAttachOptions));
    }

    private SoundAttachOptions readSoundAttachOptions(ByteBuf byteBuf, BedrockCodecHelper bedrockCodecHelper) {
        return new SoundAttachOptions(VarInts.readUnsignedLong(byteBuf));
    }
}
