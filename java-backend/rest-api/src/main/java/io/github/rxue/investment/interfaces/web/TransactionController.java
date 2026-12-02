package io.github.rxue.investment.interfaces.web;

import io.github.rxue.investment.application.HoldingsService;
import io.github.rxue.investment.application.TransactionDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/transactions")
class TransactionController {
    private final HoldingsService holdingsService;

    public TransactionController(HoldingsService holdingsService) {
        this.holdingsService = holdingsService;
    }

    @PostMapping
    public List<TransactionDTO> add(@RequestPart("files") List<MultipartFile> files) {
        return holdingsService.uploadAndGenerateHoldings(files);
    }
}
