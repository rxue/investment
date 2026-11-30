package io.github.rxue.investment.interfaces.web;

import io.github.rxue.investment.application.TransactionService;
import io.github.rxue.investment.transaction.Loader;
import io.github.rxue.investment.transaction.Transaction;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/transactions")
class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public List<Transaction> add(@RequestPart("files") List<MultipartFile> files) {
        return transactionService.add(files);
    }
}
