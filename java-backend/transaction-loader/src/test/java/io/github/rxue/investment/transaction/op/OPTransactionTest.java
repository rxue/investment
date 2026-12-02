package io.github.rxue.investment.transaction.op;

import org.junit.jupiter.api.Test;

import static io.github.rxue.investment.transaction.Type.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class OPTransactionTest {

    private static OPTransaction of(String category, String explanation, String counterparty, String message) {
        return new OPTransaction("2.1.2025", "+1,00", category, explanation, counterparty, message);
    }

    @Test
    void buyOrSellIsTrade() {
        assertEquals(TRADE, of("700", "PANO", "", "O:NOKIA OYJ /100").type());
        assertEquals(TRADE, of("700", "NOSTO", "", "M:NOKIA OYJ /100").type());
    }

    @Test
    void securitiesIncomeIsDividend() {
        assertEquals(DIVIDEND, of("710", "ARVOPAPERIT","",
                "FI0009007884 Osinkotuotto Omistettu määrä 10 Kpl").type());
    }

    @Test
    void incomingTransferIsDeposit() {
        // currently fails: every 710 row is classified as DIVIDEND
        assertEquals(DEPOSIT, of("710", "TILISIIRTO", "","Oma siirto").type());
        assertEquals(DEPOSIT, of("700", "TILISIIRTO", "XUE RUI","SEPA-MAKSU").type(), "core case: I paid myself to the account");
    }

    @Test
    void outgoingTransferFrom700IsExternalPayment() {
        // currently fails: any TILISIIRTO is classified as DEPOSIT before this rule is reached
        assertEquals(OUTGOING_PAYMENT, of("700", "TILISIIRTO", "", "Maksu").type());
    }

    @Test
    void outgoingTransferFrom706IsExternalPayment() {
        // currently fails: any TILISIIRTO is classified as DEPOSIT before this rule is reached
        assertEquals(OUTGOING_PAYMENT, of("706", "TILISIIRTO", "","Maksu").type());
    }

    @Test
    void outgoingPaymentIsExternalPayment() {
        // Tiliote_2025-07-15_2025-07-31.csv line 3; currently throws IllegalStateException
        OPTransaction verkkokauppaPayment = new OPTransaction(
                "21.07.2025", "-899,99", "700", "TILISIIRTO", "VERKKOKAUPPA.COM OY", " ");
        assertEquals(OUTGOING_PAYMENT, verkkokauppaPayment.type());
    }

    @Test
    void serviceChargeIsServiceCharge() {
        assertEquals(SERVICE_CHARGE, of("730", "PALVELUMAKSU", "","").type());
    }
}
