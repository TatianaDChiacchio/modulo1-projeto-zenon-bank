package br.com.zenon;

import br.com.zenon.domain.Transaction;
import br.com.zenon.repositories.impl.TransactionSQLRepository;
import br.com.zenon.service.EfficientTransactionIngestor;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Consumer;

public class IngestionMain {

    private static final String CSV_PATH = "C:/Users/tatia/OneDrive/Área de Trabalho/Cursos Java/CursoUnipdsPos/modulo1-projeto-zenon-bank/zenon-fraud-detector/src/data/PS_20174392719_1491204439457_log.csv";

    public static void main(String[] args) {
        TransactionSQLRepository sqlRepo = new TransactionSQLRepository();
        EfficientTransactionIngestor ingestor = new EfficientTransactionIngestor();

        // Valores esperados do TransactionReport
        long expectedLines = 6362620;
        long expectedFraud = 8213;
        BigDecimal expectedAmount = new BigDecimal("1144392944759.77");

        // =============================================
        // TESTE 1: readAsStream + save individual (10k)
        // =============================================
        System.out.println("\n========== TESTE 1: Stream + save individual (10k) ==========");
        sqlRepo.deleteAll();
        Consumer<Transaction> singleSave = t -> sqlRepo.save(t);
        long start = System.currentTimeMillis();
        ingestor.readAsStream(CSV_PATH, singleSave);
        long end = System.currentTimeMillis();
        System.out.println("Tempo: " + (end - start) + " ms");
        System.out.println("BD: " + sqlRepo.count() + " registros");

        // =============================================
        // TESTE 2: readBatch + saveAll (lote de 10k)
        // =============================================
        System.out.println("\n========== TESTE 2: Batch 10k + saveAll ==========");
        sqlRepo.deleteAll();
        Consumer<List<Transaction>> batchSave = batch -> sqlRepo.saveAll(batch);
        start = System.currentTimeMillis();
        ingestor.readBatch(CSV_PATH, batchSave, 10_000);
        end = System.currentTimeMillis();
        System.out.println("Tempo: " + (end - start) + " ms");
        System.out.println("BD: " + sqlRepo.count() + " registros");

        // =============================================
        // TESTE 3: readBatchParallel + saveAll (4 threads)
        // =============================================
        System.out.println("\n========== TESTE 3: Batch paralelo (4 threads) ==========");
        sqlRepo.deleteAll();
        start = System.currentTimeMillis();
        ingestor.readBatchParallel(CSV_PATH, batchSave, 10_000, 4);
        end = System.currentTimeMillis();
        System.out.println("Tempo: " + (end - start) + " ms");

        // =============================================
        // VERIFICAÇÃO DE CORRETUDE
        // =============================================
        System.out.println("\n========== VERIFICACAO DE CORRETUDE ==========");
        long dbCount = sqlRepo.count();
        long dbFraud = sqlRepo.fraudCount();
        BigDecimal dbAmount = sqlRepo.totalAmount();

        System.out.println("Total linhas     | Esperado: " + expectedLines + " | BD: " + dbCount + " | " + (dbCount == expectedLines ? "OK" : "DIVERGENTE"));
        System.out.println("Total fraudes    | Esperado: " + expectedFraud + " | BD: " + dbFraud + " | " + (dbFraud == expectedFraud ? "OK" : "DIVERGENTE"));
        System.out.println("Valor total      | Esperado: " + expectedAmount + " | BD: " + dbAmount + " | " + (dbAmount.compareTo(expectedAmount) == 0 ? "OK" : "DIVERGENTE"));

        // =============================================
        // TESTE 4: Testar com diferentes números de threads
        // =============================================
        System.out.println("\n========== TESTE 4: Variacao de threads ==========");
        for (int threads : new int[]{1, 2, 4, 8, 16}) {
            sqlRepo.deleteAll();
            start = System.currentTimeMillis();
            ingestor.readBatchParallel(CSV_PATH, batchSave, 10_000, threads);
            end = System.currentTimeMillis();
            long count = sqlRepo.count();
            System.out.println("Threads: " + threads + " | Tempo: " + (end - start) + " ms | Registros: " + count);
        }

        System.out.println("\nConcluido.");
    }
}