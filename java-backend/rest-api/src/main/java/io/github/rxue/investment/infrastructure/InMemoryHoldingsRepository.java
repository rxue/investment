package io.github.rxue.investment.infrastructure;

import io.github.rxue.investment.domain.holdings.HoldingsRepository;
import io.github.rxue.investment.portfolio.holdings.Holdings;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryHoldingsRepository implements HoldingsRepository {
    private final Map<Long,Holdings> cache;

    public InMemoryHoldingsRepository() {
        this.cache = new HashMap<>();
    }

    @Override
    public Optional<Holdings> findById(Long id) {
        return Optional.ofNullable(cache.get(1L));
    }

    @Override
    public void add(Holdings holdings) {
        cache.put(1L, holdings);
    }
}
