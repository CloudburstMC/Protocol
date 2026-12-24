package org.cloudburstmc.protocol.bedrock.data.biome;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.ExpressionOp;
import org.cloudburstmc.protocol.bedrock.data.RandomDistributionType;
import org.cloudburstmc.protocol.common.util.index.Indexable;
import org.cloudburstmc.protocol.common.util.index.Unindexed;

@Value
@AllArgsConstructor
public class BiomeCoordinateData {
    ExpressionOp minValueType;
    @Getter(AccessLevel.NONE)
    transient Indexable<String> minValue;
    ExpressionOp maxValueType;
    @Getter(AccessLevel.NONE)
    transient Indexable<String> maxValue;
    long gridOffset;
    long gridStepSize;
    @Nullable
    RandomDistributionType distribution;
    /** Raw ID if the enum value is unknown since v2272. */
    @Nullable
    Integer unknownDistributionId;

    @Deprecated
    public BiomeCoordinateData(ExpressionOp minValueType, Indexable<String> minValue, ExpressionOp maxValueType,
                               Indexable<String> maxValue, long gridOffset, long gridStepSize, RandomDistributionType distribution) {
        this(minValueType, minValue, maxValueType, maxValue, gridOffset, gridStepSize, distribution, null);
    }

    @JsonCreator
    public BiomeCoordinateData(ExpressionOp minValueType, String minValue, ExpressionOp maxValueType, String maxValue,
                               long gridOffset, long gridStepSize, RandomDistributionType distribution) {
        this(minValueType, new Unindexed<>(minValue), maxValueType, new Unindexed<>(maxValue),
                gridOffset, gridStepSize, distribution, null);
    }

    public String getMinValue() {
        return minValue.get();
    }

    public String getMaxValue() {
        return maxValue.get();
    }

    public boolean isDistributionKnown() {
        return distribution != null;
    }
}
