package org.cloudburstmc.protocol.bedrock.data.attributelayer;

import lombok.Builder;
import lombok.Value;
import org.cloudburstmc.protocol.bedrock.data.attributelayer.ColorAttributeData.Color255RGB;

@Value
@Builder
public class LightingAttributeData implements AttributeData {
    Float sunIlluminance;
    Color255RGB sunColor;
    Float moonIlluminance;
    Color255RGB moonColor;
    Float orbitalOffsetDegrees;
    Float flashIlluminance;
    Color255RGB flashColor;
    Float emissiveDesaturation;
    Float ambientIlluminance;
    Color255RGB ambientColor;
    Float skyIntensity;
    @Builder.Default
    CompositeAttributeOperation operation = CompositeAttributeOperation.OVERRIDE;
}
