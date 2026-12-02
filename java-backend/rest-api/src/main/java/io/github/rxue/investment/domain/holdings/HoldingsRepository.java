package io.github.rxue.investment.domain.holdings;

import io.github.rxue.investment.portfolio.holdings.Holdings;

import java.util.Optional;

public interface HoldingsRepository {
    Optional<Holdings> findById(Long id);
    void add(Holdings holdings);
}