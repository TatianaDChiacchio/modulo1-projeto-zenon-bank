package br.com.zenon.repositories.impl;

import br.com.zenon.domain.Transaction;
import br.com.zenon.repositories.TransactionRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TransactionMapRepository implements TransactionRepository {

    private final Map<String, Transaction> transactionMap;

    public TransactionMapRepository(List<Transaction> transactions) {
        this.transactionMap = transactions.stream()
                .collect(Collectors.toMap(
                        t -> t.origin().name(),
                        t -> t,
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public Optional<Transaction> findByOriginName(String name) {
        return Optional.ofNullable(transactionMap.get(name));
    }

    @Override
    public void save(Transaction transaction) {
        transactionMap.put(transaction.origin().name(), transaction);
    }
}
