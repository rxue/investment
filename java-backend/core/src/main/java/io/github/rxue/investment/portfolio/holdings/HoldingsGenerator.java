package io.github.rxue.investment.portfolio.holdings;

import io.github.rxue.investment.lotsmatching.MatchableTrade;
import io.github.rxue.investment.lotsmatching.OpenLots;
import io.github.rxue.investment.lotsmatching.TradeMatcher;
import io.github.rxue.investmentutility.marketquote.QuoteFetcher;
import io.github.rxue.investmentutility.vo.Metric;

import java.util.List;
import java.util.SequencedSet;

public class HoldingsGenerator {
    private final MetricValuesBuildersDirector director;

    public HoldingsGenerator(QuoteFetcher quoteFetcher) {
        this.director = new MetricValuesBuildersDirector(quoteFetcher);
    }

    public Holdings generate(SequencedSet<Metric> metrics, List<MatchableTrade> matachableTrades) {
        List<OpenLots> openLotsList = new TradeMatcher()
                .matchInFIFO(matachableTrades)
                .openLotsList();
        return director.construct(metrics, openLotsList);
    }
}
