package io.github.rxue.investment.portfolio.holdings;

import io.github.rxue.investment.lotsmatching.MatchableTrade;
import io.github.rxue.investment.lotsmatching.OpenLots;
import io.github.rxue.investment.lotsmatching.TradeMatcher;
import io.github.rxue.investmentutility.marketquote.QuoteFetcher;
import io.github.rxue.investmentutility.marketquote.QuoteMetric;
import io.github.rxue.investmentutility.vo.Metric;
import io.github.rxue.investmentutility.vo.MetricValues;
import io.github.rxue.investmentutility.vo.bankaccount.transaction.Trade;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static io.github.rxue.investment.portfolio.holdings.HoldingMetric.COST;
import static io.github.rxue.investment.portfolio.holdings.HoldingMetric.POSITION;
import static io.github.rxue.investment.transaction.Trade.Action.BUY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class MetricValuesBuildersDirectorTest {
    private static final QuoteFetcher FAILING_QUOTE_FETCHER = new QuoteFetcher() {
        @Override
        public List<MetricValues> fetchAll(SequencedSet<String> securityIds, SequencedSet<QuoteMetric> quoteMetrics) {
            return fail("fetchAll should not be invoked");
        }
        @Override
        public SequencedMap<QuoteMetric, Comparable<?>> fetch(String securityId, SequencedSet<QuoteMetric> quoteMetrics) {
            return fail("fetch should not be invoked");
        }
    };

    @Test
    public void construct_withoutQuoteMetrics_doesNotFetchQuotes() {
        List<OpenLots> openLotsList = new TradeMatcher()
                .matchInFIFO(List.of(new MatchableTrade(LocalDate.of(2025, 5, 1), BUY, "PFE", 10, 16000)))
                .openLotsList();
        SequencedSet<Metric> metrics = new LinkedHashSet<>();
        metrics.add(POSITION);
        metrics.add(COST);

        Holdings holdings = new MetricValuesBuildersDirector(FAILING_QUOTE_FETCHER)
                .construct(metrics, openLotsList);

        assertEquals(1, holdings.rows().size());
        MetricValues pfe = holdings.rows().get(0);
        assertEquals("PFE", pfe.getSecurityId());
        assertEquals(List.of(POSITION, COST), pfe.metricList());
        assertEquals(10, pfe.valueOf(POSITION));
        assertEquals(openLotsList.get(0).costInCent(), pfe.valueOf(COST));
    }
}
