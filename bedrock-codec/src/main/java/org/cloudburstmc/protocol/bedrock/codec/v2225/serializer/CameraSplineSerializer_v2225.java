package org.cloudburstmc.protocol.bedrock.codec.v2225.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v944.serializer.CameraSplineSerializer_v944;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraEase;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraSplineDefinition;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraSplineInstruction;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraSplineType;
import org.cloudburstmc.protocol.bedrock.packet.CameraSplinePacket;

import java.util.ArrayList;
import java.util.List;

public class CameraSplineSerializer_v2225 extends CameraSplineSerializer_v944 {

    public static final CameraSplineSerializer_v2225 INSTANCE = new CameraSplineSerializer_v2225();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, CameraSplinePacket packet) {
        helper.writeArray(buffer, packet.getSplines(), (buf, spline) -> {
            helper.writeString(buf, spline.getName());
            buf.writeFloatLE(spline.getInstruction().getTotalTime());
            helper.writeString(buf, spline.getInstruction().getType().getSerializeName());
            helper.writeArray(buf, spline.getInstruction().getCurve(), helper::writeVector3f);
            helper.writeArray(buf, spline.getInstruction().getProgressKeyFrames(), (buf2, frame) -> {
                buf2.writeFloatLE(frame.getValue());
                buf2.writeFloatLE(frame.getTime());
                writeEase(buf2, helper, frame.getEase());
            });
            helper.writeArray(buf, spline.getInstruction().getRotationOption(), (buf2, rotationOption) -> {
                helper.writeVector3f(buf2, rotationOption.getKeyFrameValues());
                buf2.writeFloatLE(rotationOption.getKeyFrameTimes());
                writeEase(buf2, helper, rotationOption.getEase());
            });
        });
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, CameraSplinePacket packet) {
        List<CameraSplineDefinition> splines = new ArrayList<>();

        helper.readArray(buffer, splines, (buf, h) -> {
            String name = helper.readString(buf);
            float totalTime = buf.readFloatLE();
            CameraSplineType type = CameraSplineType.fromName(helper.readString(buf));
            List<Vector3f> curve = new ArrayList<>();
            helper.readArray(buf, curve, helper::readVector3f);
            List<CameraSplineInstruction.SplineProgressOption> progressKeyFrames = new ArrayList<>();
            helper.readArray(buf, progressKeyFrames, buf2 -> new CameraSplineInstruction.SplineProgressOption(
                    buf2.readFloatLE(), buf2.readFloatLE(), readEase(buf2, helper)));
            List<CameraSplineInstruction.SplineRotationOption> rotationOption = new ArrayList<>();
            helper.readArray(buf, rotationOption, buf2 -> new CameraSplineInstruction.SplineRotationOption(
                    helper.readVector3f(buf2), buf2.readFloatLE(), readEase(buf2, helper)));
            return new CameraSplineDefinition(name, new CameraSplineInstruction(totalTime, type, curve, progressKeyFrames, rotationOption, null, false));
        });

        packet.setSplines(splines);
    }

    private static void writeEase(ByteBuf buffer, BedrockCodecHelper helper, CameraEase ease) {
        helper.writeOptionalNull(buffer, ease, (buf, e) -> helper.writeString(buf, e.getSerializeName()));
    }

    private static CameraEase readEase(ByteBuf buffer, BedrockCodecHelper helper) {
        return helper.readOptional(buffer, null, buf -> CameraEase.fromName(helper.readString(buf)));
    }
}
