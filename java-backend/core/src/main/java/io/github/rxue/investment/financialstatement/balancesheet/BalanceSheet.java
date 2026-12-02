package io.github.rxue.investment.financialstatement.balancesheet;

import io.github.rxue.investment.lotsmatching.MatchableTrade;
import io.github.rxue.investment.lotsmatching.TradeMatchResult;
import io.github.rxue.investment.lotsmatching.TradeMatcher;
import io.github.rxue.investment.transaction.Trade.Action;
import io.github.rxue.investmentutility.vo.bankaccount.transaction.TransactionList;

import java.time.LocalDate;
import java.util.List;

public class BalanceSheet {
    private final LocalDate date;
    private final TransactionList historicalTransactionList;
    private final TradeMatchResult tradeMatchResult;
    public BalanceSheet(LocalDate date, TransactionList historicalTransactionList) {
        this.date = date;
        this.historicalTransactionList = historicalTransactionList.by(date);
        this.tradeMatchResult = tradeMatchResult();
    }
    private TradeMatchResult tradeMatchResult() {
        List<MatchableTrade> matchableTrades = historicalTransactionList.trades().stream()
                .map(tr -> new MatchableTrade(tr.date(), Action.valueOf(tr.action().name()), tr.securityId(), tr.shareAmount(), tr.cents()))
                .toList();
        return new TradeMatcher().matchInFIFO(matchableTrades);
    }

    public LocalDate date() {
        return date;
    }

    public Assets assets() {
        return new Assets(tradeMatchResult.openLotsList(), historicalTransactionList.transactionList());
    }
    public Equity equity() {
        return new Equity(date, historicalTransactionList, tradeMatchResult);
    }
}
