package org.cloudburstmc.protocol.bedrock.data.biome;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.VillageType;

import java.util.List;

@Value
@AllArgsConstructor
@RequiredArgsConstructor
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
    @NonFinal
    Integer unknownVillageTypeId;
}
