package io.github.rxue.investment.transaction;

import io.github.rxue.investment.vo.Security;

import java.time.LocalDate;

public record Trade(LocalDate date, Action action, Security security, int shareAmount, long cents) implements Transaction {
    public enum Action {
        BUY,SELL
    }
}
