package br.com.zenon;

import br.com.zenon.domain.Transaction;
import br.com.zenon.repositories.impl.TransactionSQLRepository;
import br.com.zenon.service.TransactionIngestor;

import java.util.List;

public class IngestionBenchmark {

    private static final String CSV_PATH = "C:/Users/tatia/OneDrive/Área de Trabalho/Cursos Java/CursoUnipdsPos/modulo1-projeto-zenon-bank/zenon-fraud-detector/src/data/PS_20174392719_1491204439457_log.csv";
    private static final int LIMIT = 100;

    public static void main(String[] args) {
        TransactionSQLRepository sqlRepo = new TransactionSQLRepository();
        TransactionIngestor ingestor = new TransactionIngestor();

        // Carrega 10 mil transacoes
        List<Transaction> transactions = ingestor.ingest(CSV_PATH, LIMIT);

        // --- TESTE 1: Insert individual (uma por uma) ---
        System.out.println("\n========== TESTE 1: Insert individual ==========");
        sqlRepo.deleteAll();
        long start = System.currentTimeMillis();
        for (Transaction t : transactions) {
            sqlRepo.save(t);
        }
        long end = System.currentTimeMillis();
        System.out.println("Tempo: " + (end - start) + " ms | Registros: " + sqlRepo.count());

        // --- TESTE 2: Insert batch (saveAll) ---
        System.out.println("\n========== TESTE 2: Insert batch ==========");
        sqlRepo.deleteAll();
        start = System.currentTimeMillis();
        sqlRepo.saveAll(transactions);
        end = System.currentTimeMillis();
        System.out.println("Tempo: " + (end - start) + " ms | Registros: " + sqlRepo.count());

        // --- TESTE 3: Batch paralelo (4 threads, dividindo a lista) ---
        System.out.println("\n========== TESTE 3: Insert batch paralelo (4 threads) ==========");
        sqlRepo.deleteAll();
        int batchSize = transactions.size() / 4;
        start = System.currentTimeMillis();
        Thread t1 = new Thread(() -> sqlRepo.saveAll(transactions.subList(0, batchSize)));
        Thread t2 = new Thread(() -> sqlRepo.saveAll(transactions.subList(batchSize, batchSize * 2)));
        Thread t3 = new Thread(() -> sqlRepo.saveAll(transactions.subList(batchSize * 2, batchSize * 3)));
        Thread t4 = new Thread(() -> sqlRepo.saveAll(transactions.subList(batchSize * 3, transactions.size())));
        t1.start(); t2.start(); t3.start(); t4.start();
        try {
            t1.join(); t2.join(); t3.join(); t4.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        end = System.currentTimeMillis();
        System.out.println("Tempo: " + (end - start) + " ms | Registros: " + sqlRepo.count());

        System.out.println("\nConcluido.");
    }
}