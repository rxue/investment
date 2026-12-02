package io.github.rxue.investment.interfaces.web;

import io.github.rxue.investment.application.HoldingMetricValuesList;
import io.github.rxue.investment.application.HoldingsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/holdings")
class HoldingsController {
    private final HoldingsService holdingsService;

    public HoldingsController(HoldingsService holdingsService) {
        this.holdingsService = holdingsService;
    }

    @GetMapping("{id}")
    public HoldingMetricValuesList getHoldingMetricValueList(@PathVariable("id") Long id) {
        return holdingsService.getHoldings(id);
    }

}
