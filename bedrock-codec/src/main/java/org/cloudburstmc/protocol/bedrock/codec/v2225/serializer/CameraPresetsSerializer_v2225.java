package org.cloudburstmc.protocol.bedrock.codec.v2225.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2193.serializer.CameraPresetsSerializer_v2193;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraAimAssistPreset;

public class CameraPresetsSerializer_v2225 extends CameraPresetsSerializer_v2193 {

    public static final CameraPresetsSerializer_v2225 INSTANCE = new CameraPresetsSerializer_v2225();

    @Override
    protected void writeCameraAimAssist(ByteBuf buffer, BedrockCodecHelper helper, CameraAimAssistPreset aimAssist) {
        helper.writeOptionalNull(buffer, aimAssist.getIdentifier(), helper::writeString);
        helper.writeOptionalNull(buffer, aimAssist.getTargetMode(), ByteBuf::writeByte);
        helper.writeOptionalNull(buffer, aimAssist.getAngle(), helper::writeVector2f);
        helper.writeOptionalNull(buffer, aimAssist.getDistance(), ByteBuf::writeFloatLE);
    }

    @Override
    protected CameraAimAssistPreset readCameraAimAssist(ByteBuf buffer, BedrockCodecHelper helper) {
        String identifier = helper.readOptional(buffer, null, helper::readString);
        Integer targetMode = helper.readOptional(buffer, null, buf -> (int) buf.readUnsignedByte());
        Vector2f angle = helper.readOptional(buffer, null, helper::readVector2f);
        Float distance = helper.readOptional(buffer, null, ByteBuf::readFloatLE);
        return new CameraAimAssistPreset(identifier, targetMode, angle, distance);
    }
}
