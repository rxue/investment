package io.github.rxue.investment.application;

import java.time.LocalDate;

public record TransactionDTO(LocalDate date, double value, String type) {
}
