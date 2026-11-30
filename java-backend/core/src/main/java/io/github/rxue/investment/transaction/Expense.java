package io.github.rxue.investment.transaction;

import java.time.LocalDate;

public sealed interface Expense extends Transaction {
    record ExternalPayment(LocalDate date, long cents) implements Expense {}
    record ServiceCharge(LocalDate date, long cents) implements Expense {}
}
