package io.github.rxue.investment.application;

import io.github.rxue.investment.transaction.Loader;
import io.github.rxue.investment.transaction.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
@Service
public class TransactionService {
    private final Loader transactionloader;
    public TransactionService(Loader transactionloader) {
        this.transactionloader = transactionloader;
    }

    public List<Transaction> add(List<MultipartFile> transactionFiles) {
        List<Transaction> transactions = new ArrayList<>();
        for (MultipartFile transactionFile: transactionFiles) {
            try(InputStream in = transactionFile.getInputStream()) {
                transactions.addAll(transactionloader.load(in));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return Collections.unmodifiableList(transactions);
    }
}
