package br.com.zenon.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class TransactionReport {

    public static void generateReport(String filePath) {
        AtomicLong totalLines = new AtomicLong(0);
        AtomicLong fraudCount = new AtomicLong(0);
        AtomicReference<BigDecimal> totalAmount = new AtomicReference<>(BigDecimal.ZERO);

        try (var lines = Files.lines(Path.of(filePath))) {
            lines.skip(1) // pula cabeçalho
                    .forEach(line -> {
                        totalLines.incrementAndGet();
                        String[] fields = line.split(",");

                        BigDecimal amount = new BigDecimal(fields[2].trim());
                        totalAmount.updateAndGet(v -> v.add(amount));

                        if (fields[9].trim().equals("1")) {
                            fraudCount.incrementAndGet();
                        }
                    });
        } catch (IOException e) {
            System.err.println("Erro ao ler arquivo: " + e.getMessage());
            return;
        }

        System.out.println("Total de linhas: " + totalLines.get());
        System.out.println("Total de fraudes: " + fraudCount.get());
        System.out.println("Valor total transacionado: " + totalAmount.get());
    }
}