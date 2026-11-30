package io.github.rxue.investment.transaction;

import java.time.LocalDate;

public sealed interface Transaction permits Deposit, Dividend, Expense, Trade {
    LocalDate date();
    long cents();
}
