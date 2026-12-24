package org.cloudburstmc.protocol.bedrock.data.biome;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Value;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.CoordinateEvaluationOrder;
import org.cloudburstmc.protocol.bedrock.data.ExpressionOp;
import org.cloudburstmc.protocol.common.util.EnumValue;
import org.cloudburstmc.protocol.common.util.index.Indexable;
import org.cloudburstmc.protocol.common.util.index.Unindexed;

import java.util.List;

@Value
@AllArgsConstructor(staticName = "of")
public class BiomeScatterParamData {

    List<BiomeCoordinateData> coordinates;
    @JsonIgnore
    @Nullable
    EnumValue<CoordinateEvaluationOrder> evalOrderValue;
    ExpressionOp chancePercentType;
    @Getter(AccessLevel.NONE)
    transient Indexable<String> chancePercent;
    int chanceNumerator;
    int changeDenominator;
    ExpressionOp iterationsType;
    @Getter(AccessLevel.NONE)
    transient Indexable<String> iterations;

    @Deprecated
    public BiomeScatterParamData(List<BiomeCoordinateData> coordinates, CoordinateEvaluationOrder evalOrder,
                                 ExpressionOp chancePercentType, Indexable<String> chancePercent, int chanceNumerator,
                                 int changeDenominator, ExpressionOp iterationsType, Indexable<String> iterations) {
        this(coordinates, EnumValue.ofNullable(evalOrder), chancePercentType, chancePercent, chanceNumerator,
                changeDenominator, iterationsType, iterations);
    }

    @JsonCreator
    public BiomeScatterParamData(List<BiomeCoordinateData> coordinates, CoordinateEvaluationOrder evalOrder,
                                 ExpressionOp chancePercentType, String chancePercent, int chanceNumerator,
                                 int changeDenominator, ExpressionOp iterationsType, String iterations) {
        this(coordinates, EnumValue.ofNullable(evalOrder), chancePercentType, new Unindexed<>(chancePercent), chanceNumerator,
                changeDenominator, iterationsType, new Unindexed<>(iterations));
    }

    public String getChancePercent() {
        return chancePercent.get();
    }

    public String getIterations() {
        return iterations.get();
    }

    @Nullable
    public CoordinateEvaluationOrder getEvalOrder() {
        return EnumValue.unwrap(evalOrderValue);
    }
}
