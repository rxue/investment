package io.github.rxue.investment.application;

import io.github.rxue.investment.portfolio.holdings.Holdings;
import io.github.rxue.investmentutility.vo.MetricValues;
import io.github.rxue.investmentutility.vo.QuotePrice;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static io.github.rxue.investment.portfolio.holdings.HoldingMetric.POSITION;
import static io.github.rxue.investmentutility.marketquote.QuoteMetric.REGULAR_MARKET_PRICE;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class HoldingMetricValuesListTest {

    @Test
    public void of_one_stock_with_regular_market_price() {
        QuotePrice pfePrice = new QuotePrice(new BigDecimal("25.37"), "USD");
        MetricValues pfe = new MetricValues.Builder("PFE")
                .add(POSITION, 10)
                .add(REGULAR_MARKET_PRICE, pfePrice)
                .build();

        HoldingMetricValuesList holdingMetricValuesList = HoldingMetricValuesList.of(new Holdings(List.of(pfe)));

        assertEquals(List.of(POSITION, REGULAR_MARKET_PRICE), holdingMetricValuesList.metrics());
        assertEquals(1, holdingMetricValuesList.valuesList().size());
        assertArrayEquals(new Object[]{10, "25.37 USD"}, holdingMetricValuesList.valuesList().get(0));
    }
}
