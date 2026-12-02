package io.github.rxue.investment.transaction.op;

import io.github.rxue.investment.transaction.Type;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;

import static io.github.rxue.investment.transaction.Type.*;

public record OPTransaction(String bookingDateString, String amountInEuro, String category, String explanation, String counterparty, String message) {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d.M.yyyy");
    Type type() {
        if ("700".equals(category) && Set.of("PANO", "NOSTO").contains(explanation))
            return TRADE;
        if ("710".equals(category)) {
            if ("ARVOPAPERIT".equals(explanation))
                return DIVIDEND;
            else if ("TILISIIRTO".equals(explanation))
                return DEPOSIT;
        }
        if (("700".equals(category) || "706".equals(category)) && "TILISIIRTO".equals(explanation)) {
            if ("XUE RUI".equals(counterparty) && !amountInEuro.startsWith("-"))
                return DEPOSIT;
            else
                return OUTGOING_PAYMENT;
        }
        if ("730".equals(category))
            return SERVICE_CHARGE;
        throw new IllegalStateException();
    }
    LocalDate bookingDate() {
        return LocalDate.parse(bookingDateString, DATE_FORMAT);
    }
    long amountInCent() {
        return new BigDecimal(amountInEuro.replace(",", "."))
                .multiply(BigDecimal.valueOf(100))
                .longValue();
    }
}
