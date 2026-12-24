package org.cloudburstmc.protocol.bedrock.data.biome;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.CoordinateEvaluationOrder;
import org.cloudburstmc.protocol.bedrock.data.ExpressionOp;
import org.cloudburstmc.protocol.common.util.index.Indexable;
import org.cloudburstmc.protocol.common.util.index.Unindexed;

import java.util.List;

@Value
@AllArgsConstructor
public class BiomeScatterParamData {

    List<BiomeCoordinateData> coordinates;
    @Nullable
    CoordinateEvaluationOrder evalOrder;
    ExpressionOp chancePercentType;
    @Getter(AccessLevel.NONE)
    transient Indexable<String> chancePercent;
    int chanceNumerator;
    int changeDenominator;
    ExpressionOp iterationsType;
    @Getter(AccessLevel.NONE)
    transient Indexable<String> iterations;
    /** Raw ID if the enum value is unknown since v2272. */
    @Nullable
    Integer unknownEvalOrderId;

    @Deprecated
    public BiomeScatterParamData(List<BiomeCoordinateData> coordinates, CoordinateEvaluationOrder evalOrder,
                                 ExpressionOp chancePercentType, Indexable<String> chancePercent, int chanceNumerator,
                                 int changeDenominator, ExpressionOp iterationsType, Indexable<String> iterations) {
        this(coordinates, evalOrder, chancePercentType, chancePercent, chanceNumerator,
                changeDenominator, iterationsType, iterations, null);
    }

    @JsonCreator
    public BiomeScatterParamData(List<BiomeCoordinateData> coordinates, CoordinateEvaluationOrder evalOrder,
                                 ExpressionOp chancePercentType, String chancePercent, int chanceNumerator,
                                 int changeDenominator, ExpressionOp iterationsType, String iterations) {
        this(coordinates, evalOrder, chancePercentType, new Unindexed<>(chancePercent), chanceNumerator,
                changeDenominator, iterationsType, new Unindexed<>(iterations), null);
    }

    public String getChancePercent() {
        return chancePercent.get();
    }

    public String getIterations() {
        return iterations.get();
    }

    public boolean isEvalOrderKnown() {
        return evalOrder != null;
    }
}
