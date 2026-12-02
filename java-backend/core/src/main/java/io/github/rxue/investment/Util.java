package io.github.rxue.investment;

import io.github.rxue.investment.portfolio.holdings.HoldingMetric;
import io.github.rxue.investmentutility.marketquote.QuoteMetric;
import io.github.rxue.investmentutility.vo.Metric;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.SequencedSet;
import java.util.stream.Collectors;

public class Util {
    public static BigDecimal toBaseUnit(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }
    public static SequencedSet<Metric> toMetrics(String metricNames) {
        return Arrays.stream(metricNames.split(","))
                .map(Util::toMetric)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
    private static Metric toMetric(String name) {
        Optional<HoldingMetric> holdingMetricOptional = Arrays.stream(HoldingMetric.values())
                .filter(m -> m.name().equals(name))
                .findFirst();
        if (holdingMetricOptional.isPresent())
            return holdingMetricOptional.get();
        return toQuoteMetric(name);
    }
    static QuoteMetric toQuoteMetric(String name) {
        return Arrays.stream(QuoteMetric.values())
                .filter(m -> m.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown metric: " + name));
    }
}
