package br.com.zenon.service;

import br.com.zenon.domain.Transaction;
import br.com.zenon.domain.Customer;
import br.com.zenon.domain.enums.TransactionType;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class TransactionIngestor {

    public List<Transaction> ingest(String filePath) {
        return ingest(filePath, Integer.MAX_VALUE);
    }

    public List<Transaction> ingest(String filePath, int maxLines) {
        List<Transaction> transactions = new ArrayList<>();
        int errorCount = 0;

        try (Stream<String> lines = Files.lines(Path.of(filePath))) {
            List<String> lineList = lines.skip(1)
                    .limit(maxLines)
                    .toList();

            for (String line : lineList) {
                try {
                    Transaction transaction = parseLine(line);
                    transactions.add(transaction);
                } catch (Exception e) {
                    System.err.println("Erro: " + line + " | " + e.getClass().getSimpleName() + ": " + e.getMessage());
                    errorCount++;
                }
            }

        } catch (IOException e) {
            System.err.println("Erro ao ler arquivo: " + e.getMessage());
        }

        System.out.println("Transacoes validas: " + transactions.size() + " | Erros: " + errorCount);
        return transactions;
    }

    private Transaction parseLine(String line) {
        String[] fields = line.split(",");

        int step = Integer.parseInt(fields[0].trim());
        TransactionType type = TransactionType.valueOf(fields[1].trim().toUpperCase());
        BigDecimal amount = new BigDecimal(fields[2].trim());
        String nameOrig = fields[3].trim();
        BigDecimal oldBalanceOrg = new BigDecimal(fields[4].trim());
        BigDecimal newBalanceOrig = new BigDecimal(fields[5].trim());
        String nameDest = fields[6].trim();
        BigDecimal oldBalanceDest = new BigDecimal(fields[7].trim());
        BigDecimal newBalanceDest = new BigDecimal(fields[8].trim());
        boolean isFraud = fields[9].trim().equals("1");
        boolean isFlaggedFraud = fields[10].trim().equals("1");

        Customer origin = new Customer(nameOrig, oldBalanceOrg, newBalanceOrig);
        Customer recipient = new Customer(nameDest, oldBalanceDest, newBalanceDest);

        return new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud);
    }
}