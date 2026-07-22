package br.com.zenon.service;

import br.com.zenon.domain.Customer;
import br.com.zenon.domain.Transaction;
import br.com.zenon.domain.enums.TransactionType;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    private final AtomicLong totalLines = new AtomicLong(0);
    private final AtomicLong fraudCount = new AtomicLong(0);
    private final AtomicReference<BigDecimal> totalAmount = new AtomicReference<>(BigDecimal.ZERO);
    private final AtomicLong errorCount = new AtomicLong(0);

    public long getTotalLines() { return totalLines.get(); }
    public long getFraudCount() { return fraudCount.get(); }
    public BigDecimal getTotalAmount() { return totalAmount.get(); }
    public long getErrorCount() { return errorCount.get(); }

    // 1. Stream lendo e processando uma transação por vez
    public void readAsStream(String filePath, Consumer<Transaction> consumer) {
        resetStats();
        try (Stream<String> lines = Files.lines(Path.of(filePath))) {
            lines.skip(1).forEach(line -> processLine(line, consumer));
        } catch (IOException e) {
            System.err.println("Erro: " + e.getMessage());
        }
        System.out.println("Transacoes: " + totalLines.get()
                + " | Erros: " + errorCount.get()
                + " | Fraudes: " + fraudCount.get()
                + " | Total: " + totalAmount.get());
    }

    // 2. Stream acumulando lotes e processando em batch
    public void readBatch(String filePath, Consumer<List<Transaction>> batchConsumer, int batchSize) {
        resetStats();
        List<Transaction> batch = new ArrayList<>(batchSize);
        try (Stream<String> lines = Files.lines(Path.of(filePath))) {
            for (String line : (Iterable<String>) lines.skip(1)::iterator) {
                Transaction t = parseLine(line);
                if (t != null) {
                    batch.add(t);
                    totalLines.incrementAndGet();
                    if (t.isFraud()) fraudCount.incrementAndGet();
                    totalAmount.updateAndGet(v -> v.add(t.amount()));
                    if (batch.size() >= batchSize) {
                        batchConsumer.accept(new ArrayList<>(batch));
                        batch.clear();
                    }
                }
            }
            if (!batch.isEmpty()) {
                batchConsumer.accept(new ArrayList<>(batch));
            }
        } catch (IOException e) {
            System.err.println("Erro: " + e.getMessage());
        }
        System.out.println("Transacoes: " + totalLines.get()
                + " | Erros: " + errorCount.get()
                + " | Fraudes: " + fraudCount.get()
                + " | Total: " + totalAmount.get());
    }

    // 3. Batch paralelo com thread pool
    public void readBatchParallel(String filePath, Consumer<List<Transaction>> batchConsumer,
                                  int batchSize, int numThreads) {
        resetStats();
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        try (Stream<String> lines = Files.lines(Path.of(filePath))) {
            List<Transaction> batch = new ArrayList<>(batchSize);
            for (String line : (Iterable<String>) lines.skip(1)::iterator) {
                Transaction t = parseLine(line);
                if (t != null) {
                    batch.add(t);
                    totalLines.incrementAndGet();
                    if (t.isFraud()) fraudCount.incrementAndGet();
                    totalAmount.updateAndGet(v -> v.add(t.amount()));
                    if (batch.size() >= batchSize) {
                        List<Transaction> batchToSubmit = new ArrayList<>(batch);
                        futures.add(CompletableFuture.runAsync(
                                () -> batchConsumer.accept(batchToSubmit), executor));
                        batch.clear();
                    }
                }
            }
            if (!batch.isEmpty()) {
                List<Transaction> batchToSubmit = new ArrayList<>(batch);
                futures.add(CompletableFuture.runAsync(
                        () -> batchConsumer.accept(batchToSubmit), executor));
            }
        } catch (IOException e) {
            System.err.println("Erro: " + e.getMessage());
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        executor.shutdown();
        System.out.println("Transacoes: " + totalLines.get()
                + " | Erros: " + errorCount.get()
                + " | Fraudes: " + fraudCount.get()
                + " | Total: " + totalAmount.get());
    }

    private void processLine(String line, Consumer<Transaction> consumer) {
        Transaction t = parseLine(line);
        if (t != null) {
            totalLines.incrementAndGet();
            if (t.isFraud()) fraudCount.incrementAndGet();
            totalAmount.updateAndGet(v -> v.add(t.amount()));
            consumer.accept(t);
        }
    }

    private Transaction parseLine(String line) {
        try {
            String[] fields = line.split(",");
            int step = Integer.parseInt(fields[0].trim());
            TransactionType type = TransactionType.valueOf(fields[1].trim().toUpperCase());
            BigDecimal amount = new BigDecimal(fields[2].trim());
            Customer origin = new Customer(
                    fields[3].trim(), new BigDecimal(fields[4].trim()), new BigDecimal(fields[5].trim()));
            Customer destination = new Customer(
                    fields[6].trim(), new BigDecimal(fields[7].trim()), new BigDecimal(fields[8].trim()));
            boolean isFraud = fields[9].trim().equals("1");
            boolean isFlaggedFraud = fields[10].trim().equals("1");
            return new Transaction(step, type, amount, origin, destination, isFraud, isFlaggedFraud);
        } catch (Exception e) {
            errorCount.incrementAndGet();
            return null;
        }
    }

    private void resetStats() {
        totalLines.set(0);
        fraudCount.set(0);
        totalAmount.set(BigDecimal.ZERO);
        errorCount.set(0);
    }
}