package org.cloudburstmc.protocol.bedrock.data.biome;

import lombok.AllArgsConstructor;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.VillageType;

import java.util.List;

@Value
@AllArgsConstructor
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
    @Nullable
    VillageType villageType;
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
    /** Raw ID if the enum value is unknown since v2272. */
    @Nullable
    Integer unknownVillageTypeId;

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
                villageType, surfaceBuilderData, subsurfaceBuilderData, null);
    }

    /**
     * If the optional village type is absent, both the type and its raw ID are null.
     */
    public boolean isVillageTypeKnown() {
        return villageType != null;
    }
}
