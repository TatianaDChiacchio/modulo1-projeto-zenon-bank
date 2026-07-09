package br.com.zenon.service;

import br.com.zenon.domain.Customer;
import br.com.zenon.domain.Transaction;
import br.com.zenon.domain.enums.TransactionType;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TransactionIngestor {

    public List<Transaction> ingest(String filePath) {
        List<Transaction> transactions = new ArrayList<>();
        int validCount = 0;
        int errorCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean headerRead = false;

            while ((line = reader.readLine()) != null) {
                if (!headerRead) {
                    headerRead = true;
                    if (line.toLowerCase().contains("step")) {
                        continue;
                    }
                }

                if (line.isBlank()) {
                    continue;
                }

                try {
                    String[] columns = parseCsvLine(line);
                    Transaction transaction = parseTransaction(columns);
                    transactions.add(transaction);
                    validCount++;
                } catch (Exception e) {
                    errorCount++;
                    System.err.println("Erro: " + line + " | " + e.getClass().getName() + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Erro: " + e.getClass().getName() + ": " + e.getMessage());
        }

        System.out.println("Transacoes validas: " + validCount + " | Erros: " + errorCount);
        return transactions;
    }

    private Transaction parseTransaction(String[] columns) {
        int step = Integer.parseInt(columns[0].trim());
        TransactionType type = TransactionType.valueOf(columns[1].trim().toUpperCase());
        BigDecimal amount = new BigDecimal(columns[2].trim());

        Customer origin = new Customer(
                columns[3].trim(),
                new BigDecimal(columns[4].trim()),
                new BigDecimal(columns[5].trim())
        );

        Customer destination = new Customer(
                columns[6].trim(),
                new BigDecimal(columns[7].trim()),
                new BigDecimal(columns[8].trim())
        );

        boolean isFraud = "1".equals(columns[9].trim());
        boolean isFlaggedFraud = "1".equals(columns[10].trim());

        return new Transaction(step, type, amount, origin, destination, isFraud, isFlaggedFraud);
    }

    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }

        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}