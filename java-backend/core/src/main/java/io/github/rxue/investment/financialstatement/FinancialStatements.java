package io.github.rxue.investment.financialstatement;

import io.github.rxue.investment.financialstatement.balancesheet.BalanceSheet;
import io.github.rxue.investment.financialstatement.notes.Notes;
import io.github.rxue.investment.lotsmatching.MatchableTrade;
import io.github.rxue.investment.lotsmatching.OpenLots;
import io.github.rxue.investment.lotsmatching.TradeMatchResult;
import io.github.rxue.investment.lotsmatching.TradeMatcher;
import io.github.rxue.investment.transaction.Trade.Action;
import io.github.rxue.investmentutility.vo.bankaccount.transaction.Period;
import io.github.rxue.investmentutility.vo.bankaccount.transaction.Trade;
import io.github.rxue.investmentutility.vo.bankaccount.transaction.TransactionList;

import java.util.List;

public record FinancialStatements(BalanceSheet balanceSheet, IncomeStatement incomeStatement, Notes notes) {
    public static FinancialStatements generate(Period period, TransactionList transactionList) {
        final TransactionList transactionListByPeriodEnd = transactionList.by(period.endDate());
        TradeMatchResult tradeMatchResult = new TradeMatcher()
                .matchInFIFO(toMatchableTrades(transactionListByPeriodEnd.trades()));
        TransactionList transactionListWithinPeriod = transactionListByPeriodEnd.since(period.startDate());
        IncomeStatement incomeStatement = new IncomeStatement(period,
                transactionListWithinPeriod.dividends(),
                transactionListWithinPeriod.expenses(),
                tradeMatchResult.sellMatches().since(period.startDate()));
        return new FinancialStatements(new BalanceSheet(period.endDate(), transactionListByPeriodEnd), incomeStatement, generateNotes(tradeMatchResult.openLotsList()));
    }
    private static List<MatchableTrade> toMatchableTrades(List<Trade> trades) {
        return trades.stream()
                .map(tr -> new MatchableTrade(tr.date(), Action.valueOf(tr.action().name()), tr.securityId(), tr.shareAmount(), tr.cents()))
                .toList();
    }
    private static Notes generateNotes(List<OpenLots> openLotsList) {
        return new Notes(openLotsList);
    }
}

