package io.github.rxue.investment.application;

import io.github.rxue.investmentutility.vo.Metric;

import java.util.List;

public record HoldingMetricValuesList(List<Metric> metrics, List<Object[]> valuesList) {
}
