package org.cloudburstmc.protocol.bedrock.data.biome;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.VillageType;
import org.cloudburstmc.protocol.common.util.EnumValue;

import java.util.List;

@Value
@AllArgsConstructor(staticName = "of")
public class BiomeDefinitionChunkGenData {
    @Nullable
    BiomeClimateData climate;
    @Nullable
    List<BiomeConsolidatedFeatureData> consolidatedFeatures;
    @Nullable
    BiomeMountainParamsData mountainParams;
    @Nullable
    BiomeSurfaceMaterialAdjustmentData surfaceMaterialAdjustment;
    @Nullable
    BiomeSurfaceMaterialData surfaceMaterial;
    /**
     * @since v844
     */
    boolean hasDefaultOverworldSurface;
    boolean hasSwampSurface;
    boolean hasFrozenOceanSurface;
    boolean hasTheEndSurface;
    @Nullable
    BiomeMesaSurfaceData mesaSurface;
    @Nullable
    BiomeCappedSurfaceData cappedSurface;
    @Nullable
    BiomeOverworldGenRulesData overworldGenRules;
    @Nullable
    BiomeMultinoiseGenRulesData multinoiseGenRules;
    @Nullable
    BiomeLegacyWorldGenRulesData legacyWorldGenRules;
    /**
     * @since v859
     */
    @Nullable
    List<BiomeReplacementData> biomeReplacements;
    /**
     * @since v924
     */
    @JsonIgnore
    @Nullable
    EnumValue<VillageType> villageTypeValue;
    /**
     * @since v975
     */
    @Nullable
    BiomeSurfaceBuilderData surfaceBuilderData;
    /**
     * @since v975
     */
    @Nullable
    BiomeSurfaceBuilderData subsurfaceBuilderData;

    public BiomeDefinitionChunkGenData(BiomeClimateData climate, List<BiomeConsolidatedFeatureData> consolidatedFeatures,
                                       BiomeMountainParamsData mountainParams, BiomeSurfaceMaterialAdjustmentData surfaceMaterialAdjustment,
                                       BiomeSurfaceMaterialData surfaceMaterial, boolean hasDefaultOverworldSurface,
                                       boolean hasSwampSurface, boolean hasFrozenOceanSurface, boolean hasTheEndSurface,
                                       BiomeMesaSurfaceData mesaSurface, BiomeCappedSurfaceData cappedSurface,
                                       BiomeOverworldGenRulesData overworldGenRules, BiomeMultinoiseGenRulesData multinoiseGenRules,
                                       BiomeLegacyWorldGenRulesData legacyWorldGenRules, List<BiomeReplacementData> biomeReplacements,
                                       VillageType villageType, BiomeSurfaceBuilderData surfaceBuilderData,
                                       BiomeSurfaceBuilderData subsurfaceBuilderData) {
        this(climate, consolidatedFeatures, mountainParams, surfaceMaterialAdjustment, surfaceMaterial,
                hasDefaultOverworldSurface, hasSwampSurface, hasFrozenOceanSurface, hasTheEndSurface, mesaSurface,
                cappedSurface, overworldGenRules, multinoiseGenRules, legacyWorldGenRules, biomeReplacements,
                EnumValue.ofNullable(villageType), surfaceBuilderData, subsurfaceBuilderData);
    }

    @Nullable
    public VillageType getVillageType() {
        return EnumValue.unwrap(villageTypeValue);
    }
}
