package io.github.rxue.investment.cli;

import com.github.freva.asciitable.AsciiTable;
import com.github.freva.asciitable.Column;
import com.github.freva.asciitable.ColumnData;
import io.github.rxue.investment.adapter.Account;
import io.github.rxue.investment.adapter.CSVTransactionLoader;
import io.github.rxue.investment.portfolio.holdings.*;
import io.github.rxue.investment.lotsmatching.MatchableTrade;
import io.github.rxue.investment.transaction.Trade.Action;
import io.github.rxue.investmentutility.marketquote.yahoofinance.YahooFinanceQuoteFetcher;
import io.github.rxue.investmentutility.vo.Metric;
import io.github.rxue.investmentutility.vo.MetricValues;
import io.github.rxue.investmentutility.vo.bankaccount.transaction.Trade;
import io.github.rxue.investmentutility.vo.bankaccount.transaction.Transaction;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

import java.math.BigDecimal;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.Callable;

import static io.github.rxue.investment.Util.toBaseUnit;
import static io.github.rxue.investment.Util.toMetrics;


@Command(name = "holdings", description = "Fetch holdings from a given csv file or directory storing csv files",
        mixinStandardHelpOptions = true)
public class HoldingsCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "metrics (delimited by comma) needed to be listed")
    private String metricNames;

    @Parameters(index = "1", description = "The portfolio bank account, possible values include OP, NORDNET atm")
    private String accountName;

    @Parameters(index = "2", description = "The Path of the CSV file or directory")
    private String csvFileOrDirectoryPath;

    @Spec
    private CommandSpec spec;

    @Override
    public Integer call() {
        Account account = Account.valueOf(accountName);
        CSVTransactionLoader transactionLoader = new CSVTransactionLoader(account, Path.of(csvFileOrDirectoryPath));
        List<Transaction> transactions = transactionLoader.load().transactionList();
        HttpClient httpClient = HttpClient.newBuilder()
                .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        SequencedSet<Metric> metrics = toMetrics(metricNames);
        List<MatchableTrade> trades = transactions.stream()
                .filter(Trade.class::isInstance)
                .map(Trade.class::cast)
                .map(tr -> new MatchableTrade(tr.date(), Action.valueOf(tr.action().name()), tr.securityId(), tr.shareAmount(), tr.cents()))
                .toList();
        Holdings holdings = new HoldingsGenerator(new YahooFinanceQuoteFetcher(httpClient,"EUR"))
                .generate(metrics, trades);
        List<MetricValues> metricValuesList = holdings.rows();
        printMetricValues(metrics, metricValuesList);
        printSummary(holdings.summary());
        return 0;
    }
    private static void printMetricValues(SequencedSet<Metric> metrics, List<MetricValues> values) {
        List<ColumnData<MetricValues>> columns = new ArrayList<>();
        columns.add(new Column().header("Ticker Symbol").with(MetricValues::getSecurityId));
        for (Metric metric : metrics) {
            columns.add(new Column().header(metric.label())
                    .with(mv -> {
                        var value = mv.valueOf(metric);
                        if (value instanceof Long valueIncent)
                            return String.valueOf(toBaseUnit(valueIncent));
                        return String.valueOf(mv.valueOf(metric));
                    }));
        }
        System.out.println(AsciiTable.getTable(values, columns));
    }
    private static void printSummary(Summary summary) {
        BigDecimal totalCost = summary.totalCost();
        if (totalCost != null)
            System.out.println("Total cost in report currency: " + totalCost);
        BigDecimal totalMarketValue = summary.totalMarketValue();
        if (totalMarketValue != null)
            System.out.println("Total market value in report currency: " + totalMarketValue);

    }
}
