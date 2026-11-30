package io.github.rxue.investment.transaction;

import io.github.rxue.investment.vo.Security;

import java.time.LocalDate;

public record Dividend(LocalDate date, Security security, int shareAmount, long cents) implements Transaction {
}
