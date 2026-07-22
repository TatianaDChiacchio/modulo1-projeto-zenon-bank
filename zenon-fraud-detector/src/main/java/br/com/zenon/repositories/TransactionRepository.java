package br.com.zenon.repositories;

import br.com.zenon.domain.Transaction;

import java.util.Optional;

public interface TransactionRepository {
    Optional<Transaction> findByOriginName(String name);

    void save(Transaction transaction);
}
