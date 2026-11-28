package io.github.rxue.investment.application;

import io.github.rxue.investment.portfolio.holdings.HoldingMetric;
import io.github.rxue.investmentutility.marketquote.QuoteMetric;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HoldingsService {
    public HoldingMetricValuesList getHoldings() {
        return new HoldingMetricValuesList(
                List.of(QuoteMetric.COMPANY_NAME, HoldingMetric.POSITION, QuoteMetric.TRAILING_PE),
                List.of(new Object[]{"PFE", 60, 42}, new Object[]{"PFE", 60, null})
        );
    }
}
