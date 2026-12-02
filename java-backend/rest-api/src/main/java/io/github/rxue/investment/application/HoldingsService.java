package io.github.rxue.investment.application;

import io.github.rxue.investment.domain.holdings.HoldingsRepository;
import io.github.rxue.investment.lotsmatching.MatchableTrade;
import io.github.rxue.investment.portfolio.holdings.HoldingMetric;
import io.github.rxue.investment.portfolio.holdings.Holdings;
import io.github.rxue.investment.portfolio.holdings.HoldingsGenerator;
import io.github.rxue.investment.transaction.Trade;
import io.github.rxue.investment.transaction.Transaction;
import io.github.rxue.investmentutility.marketquote.QuoteMetric;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static io.github.rxue.investment.Util.toMetrics;

@Service
public class HoldingsService {
    private final TransactionService transactionService;
    private final HoldingsGenerator holdingsGenerator;
    private final HoldingsRepository holdingsRepository;

    public HoldingsService(TransactionService transactionService, HoldingsGenerator holdingsGenerator, HoldingsRepository holdingsRepository) {
        this.transactionService = transactionService;
        this.holdingsGenerator = holdingsGenerator;
        this.holdingsRepository = holdingsRepository;
    }

    public HoldingMetricValuesList getHoldings() {
        return new HoldingMetricValuesList(
                List.of(QuoteMetric.COMPANY_NAME, HoldingMetric.POSITION, QuoteMetric.TRAILING_PE),
                List.of(new Object[]{"PFE", 60, 42}, new Object[]{"PFE", 60, null})
        );
    }
    public List<TransactionDTO> uploadAndGenerateHoldings(List<MultipartFile> transactionFiles) {
        List<Transaction> transactions = transactionService.add(transactionFiles);
        List<MatchableTrade> trades = transactions.stream()
                .filter(Trade.class::isInstance)
                .map(Trade.class::cast)
                .map(tr -> new MatchableTrade(tr.date(), tr.action(), tr.security().yahooTickerSymbol(), tr.shareAmount(), tr.cents()))
                .toList();
        Holdings holdings = holdingsGenerator.generate(toMetrics("COMPANY_NAME,POSITION,REGULAR_MARKET_PRICE,REGULAR_MARKET_CHANGE_PERCENT"), trades);
        holdingsRepository.add(holdings);
        return transactions.stream()
                .map(TransactionService::toTransactionDTO)
                .toList();
    }
    public HoldingMetricValuesList getHoldings(Long id) {
        Optional<Holdings> holdingsOpt = holdingsRepository.findById(id);
        if (holdingsOpt.isPresent()) {
            return HoldingMetricValuesList.of(holdingsOpt.get());
        }
        return HoldingMetricValuesList.empty();
    }
}
