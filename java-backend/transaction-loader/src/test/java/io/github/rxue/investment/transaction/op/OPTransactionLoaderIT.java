package io.github.rxue.investment.transaction.op;

import io.github.rxue.investment.transaction.Deposit;
import io.github.rxue.investment.transaction.Dividend;
import io.github.rxue.investment.transaction.Expense;
import io.github.rxue.investment.transaction.SecurityRepository;
import io.github.rxue.investment.transaction.Trade;
import io.github.rxue.investment.transaction.Transaction;
import io.github.rxue.investment.vo.Security;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static io.github.rxue.investment.transaction.Trade.Action.BUY;
import static io.github.rxue.investment.transaction.Trade.Action.SELL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the public {@link OPTransactionLoader#load} end to end, including the
 * security lookup against the real securities.csv on the classpath.
 */
class OPTransactionLoaderIT {
    // header of a real OP export (10 columns)
    private static final String HEADER =
            "Kirjauspäivä;Arvopäivä;Määrä EUROA;Laji;Selitys;Saaja/Maksaja;Saajan tilinumero ja pankin BIC;Viite;Viesti;Arkistointitunnus\n";

    private final OPTransactionLoader loader = new OPTransactionLoader(new SecurityRepository());

    private static InputStream opCsv(String content) {
        // OP exports its CSV files in ISO-8859-1
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.ISO_8859_1));
    }

    private List<Transaction> load(String csv) {
        return loader.load(opCsv(csv));
    }

    @Test
    void buyResolvesSecurityByOPTicker() {
        String csv = HEADER + "02.01.2025;02.01.2025;-1234,56;700;NOSTO;;;;O:FORTUM /100;A1\n";

        assertEquals(List.of(
                new Trade(LocalDate.of(2025, 1, 2), BUY, new Security("FORTUM.HE"), 100, -123456)
        ), load(csv));
    }

    @Test
    void sellResolvesSecurityByOPTickerContainingSpace() {
        // op_ticker "NOVO B" -> NOVO-B.CO in securities.csv
        String csv = HEADER + "03.02.2025;03.02.2025;+500,00;700;PANO;;;;M:NOVO B /5;A2\n";

        assertEquals(List.of(
                new Trade(LocalDate.of(2025, 2, 3), SELL, new Security("NOVO-B.CO"), 5, 50000)
        ), load(csv));
    }

    @Test
    void dividendResolvesSecurityByISIN() {
        // Viesti taken from a real OP statement (Tiliote_2025-08-01_2025-08-29.csv)
        String csv = HEADER + "27.08.2025;27.08.2025;+5,89;710;ARVOPAPERIT;OUTLIERX OY; ; ;"
                + "OP Säilytys Oy SIRIUSXM HOLDINGS US8299331004 Osinkotuotto Osinko 0,27 USD/Kpl"
                + "Omistettu määrä 30Kpl Tuoton määrä 8,10USD;A3\n";

        assertEquals(List.of(
                new Dividend(LocalDate.of(2025, 8, 27), new Security("SIRI"), 30, 589)
        ), load(csv));
    }

    @Test
    void convertsTransfersAndServiceCharge() {
        String csv = HEADER
                + "14.01.2026;14.01.2026;+1000;710;TILISIIRTO;XUE RUI; ; ; SEPA-MAKSU to yritystili NDEAFIHH ;A4\n"
                + "04.08.2025;03.08.2025;-15,49;700;TILISIIRTO;ELISA OYJ;FI75 5000 0120 2346 45 OKOYFIHH;55511 55695 90654 10169; ;A5\n"
                + "03.01.2025;03.01.2025;-5,00;730;PALVELUMAKSU;;;;;A6\n";

        assertEquals(List.of(
                new Deposit(LocalDate.of(2026, 1, 14), 100000),
                new Expense.OutgoingPayment(LocalDate.of(2025, 8, 4), -1549),
                new Expense.ServiceCharge(LocalDate.of(2025, 1, 3), -500)
        ), load(csv));
    }

    @Test
    void keepsSemicolonInsideQuotedValue() {
        // a split value would shift "730" out of the Laji column
        String csv = HEADER + "03.01.2025;03.01.2025;-5,00;730;PALVELUMAKSU;;;;\"fee; January\";A7\n";

        assertEquals(List.of(new Expense.ServiceCharge(LocalDate.of(2025, 1, 3), -500)), load(csv));
    }

    @Test
    void concatenatesMultipleFilesInOrder() {
        String first = HEADER + "03.01.2025;03.01.2025;-5,00;730;PALVELUMAKSU;;;;;A8\n";
        String second = HEADER + "03.02.2025;03.02.2025;-6,00;730;PALVELUMAKSU;;;;;A9\n";

        assertEquals(List.of(
                new Expense.ServiceCharge(LocalDate.of(2025, 1, 3), -500)
        ), loader.load(opCsv(first)));
        assertEquals(List.of(
                new Expense.ServiceCharge(LocalDate.of(2025, 2, 3), -600)
        ), loader.load(opCsv(second)));
    }

    @Test
    void returnsEmptyListWhenOnlyHeader() {
        assertTrue(load(HEADER).isEmpty());
    }

    @Test
    void failsWhenRequiredColumnIsMissing() {
        String csv = "Kirjauspäivä;Määrä EUROA\n02.01.2025;-1,00\n";

        assertThrows(IllegalArgumentException.class, () -> load(csv));
    }

    @Test
    void closesInputStream() {
        class TrackingStream extends ByteArrayInputStream {
            boolean closed;
            TrackingStream(byte[] bytes) { super(bytes); }
            @Override public void close() throws IOException { closed = true; super.close(); }
        }
        TrackingStream in = new TrackingStream(HEADER.getBytes(StandardCharsets.ISO_8859_1));

        loader.load(in);

        assertTrue(in.closed);
    }
}
