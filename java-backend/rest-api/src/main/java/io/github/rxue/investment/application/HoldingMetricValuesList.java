package io.github.rxue.investment.application;

import io.github.rxue.investment.portfolio.holdings.Holdings;
import io.github.rxue.investmentutility.vo.Metric;
import io.github.rxue.investmentutility.vo.QuotePrice;

import java.util.List;

import static io.github.rxue.investment.Util.toBaseUnit;

public record HoldingMetricValuesList(List<Metric> metrics, List<Object[]> valuesList) {
    public static HoldingMetricValuesList empty() {
        return new HoldingMetricValuesList(List.of(), List.of());
    }
    public static HoldingMetricValuesList of(Holdings holdings) {
        if (holdings.rows().isEmpty())
            return new HoldingMetricValuesList(List.of(), List.of());
        List<Metric> metrics = holdings.metrics();
        List<Object[]> valuesList = holdings.rows().stream()
                .map(metricValues -> metrics.stream()
                        .map(metric -> toDisplayValue(metricValues.valueOf(metric)))
                        .toArray())
                .toList();
        return new HoldingMetricValuesList(metrics, valuesList);
    }
    // values in cents (Long) are converted to the base unit, as the cli does
    private static Object toDisplayValue(Comparable<?> value) {
       if (value instanceof QuotePrice q)
           return q.toString();
       else if (value instanceof Long valueInCent)
           return toBaseUnit(valueInCent);
       return value;
    }
}
