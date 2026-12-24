package org.cloudburstmc.protocol.bedrock.data.attributelayer;

import lombok.Builder;
import lombok.Value;
import org.cloudburstmc.protocol.bedrock.data.attributelayer.ColorAttributeData.Color255RGB;

@Value
@Builder
public class AtmosphereAttributeData implements AttributeData {
    Color255RGB skyZenithColor;
    Color255RGB skyHorizonColor;
    Float horizonBlendMin;
    Float horizonBlendStart;
    Float horizonBlendMieStart;
    Float horizonBlendMax;
    Float rayleighStrength;
    Float sunMieStrength;
    Float moonMieStrength;
    Float sunGlareShape;
    @Builder.Default
    CompositeAttributeOperation operation = CompositeAttributeOperation.OVERRIDE;
}
