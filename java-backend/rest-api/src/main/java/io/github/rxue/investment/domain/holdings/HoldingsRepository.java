package io.github.rxue.investment.domain.holdings;

import io.github.rxue.investment.portfolio.holdings.Holdings;

public interface HoldingsRepository {
    Holdings findById(Long id);
    void add(Holdings holdings);
}