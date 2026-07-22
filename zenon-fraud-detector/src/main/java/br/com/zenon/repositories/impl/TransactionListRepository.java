package br.com.zenon.repositories.impl;

import br.com.zenon.domain.Transaction;
import br.com.zenon.repositories.TransactionRepository;

import java.util.List;
import java.util.Optional;

public class TransactionListRepository implements TransactionRepository {

    private final List<Transaction> transactions;

    public TransactionListRepository(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    @Override
    public Optional<Transaction> findByOriginName(String name) {
        return transactions.stream()
                .filter(t -> t.origin().name().equals(name))
                .findFirst();
    }

    @Override
    public void save(Transaction transaction) {
        transactions.add(transaction);
    }
}
