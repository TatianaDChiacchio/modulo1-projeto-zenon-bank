package br.com.zenon;

import br.com.zenon.domain.Transaction;
import br.com.zenon.repositories.TransactionRepository;
import br.com.zenon.repositories.impl.TransactionSQLRepository;
import br.com.zenon.service.TransactionIngestor;

import java.util.List;
import java.util.Optional;

public class DBMain {

    private static final String CSV_PATH = "C:/Users/tatia/OneDrive/Área de Trabalho/Cursos Java/CursoUnipdsPos/modulo1-projeto-zenon-bank/zenon-fraud-detector/src/data/PS_20174392719_1491204439457_log.csv";

    public static void main(String[] args) {
        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(CSV_PATH, 10_000);

        TransactionSQLRepository sqlRepo = new TransactionSQLRepository();

        // Inserção em lote (batch)
        System.out.println("\nInserindo " + transactions.size() + " transacoes no MySQL...");
        long start = System.currentTimeMillis();
        sqlRepo.saveAll(transactions);
        long end = System.currentTimeMillis();
        System.out.println("Tempo de insercao (batch): " + (end - start) + " ms");

        // Busca existente
        System.out.println("\n--- Busca por C1231006815 ---");
        Optional<Transaction> found = sqlRepo.findByOriginName("C1231006815");
        found.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Transacao nao encontrada para C1231006815")
        );

        // Busca inexistente
        System.out.println("\n--- Busca por C12345 ---");
        Optional<Transaction> notFound = sqlRepo.findByOriginName("C12345");
        notFound.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Transacao nao encontrada para C12345")
        );

        System.out.println("\nConcluido.");
    }
}