package io.github.rxue.investment.application;

import io.github.rxue.investment.transaction.Deposit;
import io.github.rxue.investment.transaction.Dividend;
import io.github.rxue.investment.transaction.Expense;
import io.github.rxue.investment.transaction.Loader;
import io.github.rxue.investment.transaction.Trade;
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

    public List<TransactionDTO> add(List<MultipartFile> transactionFiles) {
        List<Transaction> transactions = new ArrayList<>();
        for (MultipartFile transactionFile: transactionFiles) {
            try(InputStream in = transactionFile.getInputStream()) {
                transactions.addAll(transactionloader.load(in));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return transactions.stream()
                .map(this::toTransactionDTO)
                .toList();
    }
    private TransactionDTO toTransactionDTO(Transaction transaction) {
        String type = switch (transaction) {
            case Trade t -> "Trade";
            case Dividend d -> "Dividend";
            case Deposit d -> "Deposit";
            case Expense.OutgoingPayment p -> "Outgoing payment";
            case Expense.ServiceCharge s -> "Service charge";
        };
        return new TransactionDTO(transaction.date(), transaction.cents() / 100.0, type);
    }
}
