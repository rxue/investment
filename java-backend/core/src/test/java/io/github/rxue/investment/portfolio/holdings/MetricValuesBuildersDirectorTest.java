package io.github.rxue.investment.portfolio.holdings;

import io.github.rxue.investment.lotsmatching.MatchableTrade;
import io.github.rxue.investment.lotsmatching.OpenLots;
import io.github.rxue.investment.lotsmatching.TradeMatcher;
import io.github.rxue.investmentutility.marketquote.QuoteFetcher;
import io.github.rxue.investmentutility.marketquote.QuoteMetric;
import io.github.rxue.investmentutility.vo.Metric;
import io.github.rxue.investmentutility.vo.MetricValues;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static io.github.rxue.investment.portfolio.holdings.HoldingMetric.COST;
import static io.github.rxue.investment.portfolio.holdings.HoldingMetric.POSITION;
import static io.github.rxue.investment.transaction.Trade.Action.BUY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class  MetricValuesBuildersDirectorTest {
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

        MetricValues expectedPfe = new MetricValues.Builder("PFE")
                .add(POSITION, 10)
                .add(COST, openLotsList.get(0).costInCent())
                .build();
        assertEquals(List.of(expectedPfe), holdings.rows());
    }

    @Test
    public void construct_2_open_lots_then_1_open_lot_again() {
        final String pfe = "PFE";
        final String goog = "GOOG";
        MatchableTrade pfeTrade = new MatchableTrade(LocalDate.of(2025, 5, 1), BUY, pfe, 10, 16000);
        TradeMatcher tradeMatcher = new TradeMatcher();
        List<OpenLots> openLotsList = tradeMatcher
                .matchInFIFO(List.of(
                        pfeTrade,
                        new MatchableTrade(LocalDate.of(2025, 5, 2), BUY, goog, 5, 85000)))
                .openLotsList();
        SequencedSet<Metric> metrics = new LinkedHashSet<>();
        metrics.add(POSITION);

        MetricValuesBuildersDirector metricValuesBuildersDirector = new MetricValuesBuildersDirector(FAILING_QUOTE_FETCHER);

        Holdings holdings = metricValuesBuildersDirector.construct(metrics, openLotsList);
        MetricValues expectedPfe = new MetricValues.Builder(pfe)
                .add(POSITION, 10)
                .build();
        MetricValues expectedGoog = new MetricValues.Builder(goog)
                .add(POSITION, 5)
                .build();
        assertEquals(2, holdings.rows().size());
        assertEquals(Set.of(expectedPfe, expectedGoog), new HashSet<>(holdings.rows()));
        //construct for the second time
        List<OpenLots> secondTimeOpenLotsList = tradeMatcher
                .matchInFIFO(List.of(pfeTrade)).openLotsList();
        Holdings secondTimeHoldings = metricValuesBuildersDirector.construct(metrics, secondTimeOpenLotsList);
        assertEquals(1, secondTimeHoldings.rows().size());
        assertEquals(Set.of(expectedPfe), new HashSet<>(secondTimeHoldings.rows()));

    }
}
