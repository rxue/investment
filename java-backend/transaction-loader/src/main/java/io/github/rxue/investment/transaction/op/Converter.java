package io.github.rxue.investment.transaction.op;

import io.github.rxue.investment.transaction.*;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.github.rxue.investment.transaction.Trade.Action.BUY;
import static io.github.rxue.investment.transaction.Trade.Action.SELL;

class Converter {
    private static final Pattern TRADE_PATTERN = Pattern.compile("^\\s*([OM]):(.+?)\\s*/(\\d+)");
    private static final Pattern DIVIDEND_PAYMENT_PATTERN = Pattern.compile("([A-Z]{2}[A-Z0-9]{9}\\d)\\s+Osinkotuotto.*?Omistettu määrä\\s+(\\d+)\\s*Kpl");
    private final SecurityRepository securityRepository;
    Converter(SecurityRepository securityRepository) {
        this.securityRepository = securityRepository;
    }

    Transaction convert(OPTransaction opTransaction) {
        return switch (opTransaction.type()) {
            case TRADE -> toTrade(opTransaction);
            case DIVIDEND -> toDividend(opTransaction);
            case DEPOSIT -> new Deposit(opTransaction.bookingDate(), opTransaction.amountInCent());
            case SERVICE_CHARGE -> new Expense.ServiceCharge(opTransaction.bookingDate(), opTransaction.amountInCent());
            case OUTGOING_PAYMENT -> new Expense.OutgoingPayment(opTransaction.bookingDate(), opTransaction.amountInCent());
        };
    }
    private Trade toTrade(OPTransaction opTransaction) {
        Matcher m = TRADE_PATTERN.matcher(opTransaction.message());
        if (m.lookingAt()) {                     // like Python's re.match
            String action = m.group(1);          // "O" (osto = buy) or "M" (myynti = sell)
            int shareAmount = Integer.parseInt(m.group(3));
            return new Trade(
                    opTransaction.bookingDate(),
                    "O".equals(action) ? BUY : SELL,
                    securityRepository.findByOPTicker(m.group(2)),
                    shareAmount,
                    opTransaction.amountInCent()
            );
        }
        throw new IllegalStateException();
    }
    private Dividend toDividend(OPTransaction opTransaction) {
        Matcher m = DIVIDEND_PAYMENT_PATTERN.matcher(opTransaction.message());
        if (m.find()) {
            int shareAmount = Integer.parseInt(m.group(2));    // "Omistettu määrä" = amount of shares held
            return new Dividend(
                    opTransaction.bookingDate(),
                    securityRepository.findByISIN(m.group(1)),
                    shareAmount,
                    opTransaction.amountInCent()
            );
        }
        throw new IllegalStateException("Transaction message format parsed inappropriately: "+ opTransaction.message());
    }
}
