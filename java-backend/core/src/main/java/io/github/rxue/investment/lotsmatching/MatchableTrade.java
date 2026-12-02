package io.github.rxue.investment.lotsmatching;

import io.github.rxue.investment.transaction.Trade;

import java.time.LocalDate;

/**
 * Not expected to be used outside lotsmatching package
 *
 * @param date
 * @param action
 * @param securityId
 * @param shareAmount
 * @param cents
 */
public record MatchableTrade(LocalDate date, Trade.Action action, String securityId, int shareAmount, long cents) {
}
