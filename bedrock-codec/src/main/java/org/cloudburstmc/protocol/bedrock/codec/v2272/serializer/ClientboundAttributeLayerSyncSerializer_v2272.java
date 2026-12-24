package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2259.serializer.ClientboundAttributeLayerSyncSerializer_v2259;
import org.cloudburstmc.protocol.bedrock.data.attributelayer.*;
import org.cloudburstmc.protocol.bedrock.data.attributelayer.ColorAttributeData.Color255RGB;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.Locale;

public class ClientboundAttributeLayerSyncSerializer_v2272 extends ClientboundAttributeLayerSyncSerializer_v2259 {
    public static final ClientboundAttributeLayerSyncSerializer_v2272 INSTANCE = new ClientboundAttributeLayerSyncSerializer_v2272();

    @Override
    protected void writeAttributeData(ByteBuf buf, BedrockCodecHelper helper, AttributeData data) {
        if (data instanceof LightingAttributeData) {
            LightingAttributeData value = (LightingAttributeData) data;
            VarInts.writeUnsignedInt(buf, 4);
            helper.writeOptionalNull(buf, value.getSunIlluminance(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getSunColor(), this::writeRgb);
            helper.writeOptionalNull(buf, value.getMoonIlluminance(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getMoonColor(), this::writeRgb);
            helper.writeOptionalNull(buf, value.getOrbitalOffsetDegrees(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getFlashIlluminance(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getFlashColor(), this::writeRgb);
            helper.writeOptionalNull(buf, value.getEmissiveDesaturation(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getAmbientIlluminance(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getAmbientColor(), this::writeRgb);
            helper.writeOptionalNull(buf, value.getSkyIntensity(), ByteBuf::writeFloatLE);
            helper.writeString(buf, value.getOperation().name().toLowerCase(Locale.ROOT));
        } else if (data instanceof AtmosphereAttributeData) {
            AtmosphereAttributeData value = (AtmosphereAttributeData) data;
            VarInts.writeUnsignedInt(buf, 5);
            helper.writeOptionalNull(buf, value.getSkyZenithColor(), this::writeRgb);
            helper.writeOptionalNull(buf, value.getSkyHorizonColor(), this::writeRgb);
            helper.writeOptionalNull(buf, value.getHorizonBlendMin(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getHorizonBlendStart(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getHorizonBlendMieStart(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getHorizonBlendMax(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getRayleighStrength(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getSunMieStrength(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getMoonMieStrength(), ByteBuf::writeFloatLE);
            helper.writeOptionalNull(buf, value.getSunGlareShape(), ByteBuf::writeFloatLE);
            helper.writeString(buf, value.getOperation().name().toLowerCase(Locale.ROOT));
        } else {
            super.writeAttributeData(buf, helper, data);
        }
    }

    @Override
    protected AttributeData readAttributeData(ByteBuf buf, BedrockCodecHelper helper, int type) {
        if (type == 4) {
            return LightingAttributeData.builder()
                    .sunIlluminance(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .sunColor(helper.readOptional(buf, null, this::readRgb))
                    .moonIlluminance(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .moonColor(helper.readOptional(buf, null, this::readRgb))
                    .orbitalOffsetDegrees(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .flashIlluminance(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .flashColor(helper.readOptional(buf, null, this::readRgb))
                    .emissiveDesaturation(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .ambientIlluminance(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .ambientColor(helper.readOptional(buf, null, this::readRgb))
                    .skyIntensity(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .operation(CompositeAttributeOperation.valueOf(helper.readString(buf).toUpperCase(Locale.ROOT)))
                    .build();
        }
        if (type == 5) {
            return AtmosphereAttributeData.builder()
                    .skyZenithColor(helper.readOptional(buf, null, this::readRgb))
                    .skyHorizonColor(helper.readOptional(buf, null, this::readRgb))
                    .horizonBlendMin(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .horizonBlendStart(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .horizonBlendMieStart(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .horizonBlendMax(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .rayleighStrength(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .sunMieStrength(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .moonMieStrength(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .sunGlareShape(helper.readOptional(buf, null, ByteBuf::readFloatLE))
                    .operation(CompositeAttributeOperation.valueOf(helper.readString(buf).toUpperCase(Locale.ROOT)))
                    .build();
        }
        return super.readAttributeData(buf, helper, type);
    }

    private void writeRgb(ByteBuf buf, BedrockCodecHelper helper, Color255RGB color) {
        if (color instanceof ColorAttributeData.StringColor) {
            VarInts.writeUnsignedInt(buf, 0);
            helper.writeString(buf, ((ColorAttributeData.StringColor) color).getValue());
        } else if (color instanceof ColorAttributeData.ArrayColor) {
            int[] components = ((ColorAttributeData.ArrayColor) color).getValue();
            if (components.length != 3) {
                throw new IllegalArgumentException("Expected three RGB components");
            }
            VarInts.writeUnsignedInt(buf, 1);
            for (int component : components) {
                buf.writeIntLE(component);
            }
        } else {
            throw new IllegalArgumentException("Unknown RGB color " + color);
        }
    }

    private Color255RGB readRgb(ByteBuf buf, BedrockCodecHelper helper) {
        int type = VarInts.readUnsignedInt(buf);
        if (type == 0) {
            return new ColorAttributeData.StringColor(helper.readString(buf));
        }
        if (type == 1) {
            return new ColorAttributeData.ArrayColor(new int[]{buf.readIntLE(), buf.readIntLE(), buf.readIntLE()});
        }
        throw new IllegalArgumentException("Unknown RGB type " + type);
    }
}
