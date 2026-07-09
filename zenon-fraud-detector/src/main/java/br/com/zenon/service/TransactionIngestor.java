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
        return ingest(filePath, Integer.MAX_VALUE);
    }

    public List<Transaction> ingest(String filePath, int maxLines) {
        List<Transaction> transactions = new ArrayList<>();
        int validCount = 0;
        int errorCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean headerSkipped = false;
            int dataLinesRead = 0;

            while ((line = reader.readLine()) != null && dataLinesRead < maxLines) {
                if (!headerSkipped && isHeaderLine(line)) {
                    headerSkipped = true;
                    continue;
                }
                headerSkipped = true;

                if (line.trim().isEmpty()) {
                    continue;
                }

                dataLinesRead++;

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
            System.err.println("Erro de IO: " + e.getClass().getName() + ": " + e.getMessage());
        }

        System.out.println("Transacoes validas: " + validCount + " | Erros: " + errorCount);
        return transactions;
    }

    private Transaction parseTransaction(String[] columns) {
        int step = Integer.parseInt(columns[0].trim());
        TransactionType type = TransactionType.valueOf(columns[1].trim().toUpperCase());
        BigDecimal amount = new BigDecimal(columns[2].trim());

        String nameOrig = columns[3].trim();
        BigDecimal oldBalanceOrig = new BigDecimal(columns[4].trim());
        BigDecimal newBalanceOrig = new BigDecimal(columns[5].trim());
        Customer origin = new Customer(nameOrig, oldBalanceOrig, newBalanceOrig);

        String nameDest = columns[6].trim();
        BigDecimal oldBalanceDest = new BigDecimal(columns[7].trim());
        BigDecimal newBalanceDest = new BigDecimal(columns[8].trim());
        Customer destination = new Customer(nameDest, oldBalanceDest, newBalanceDest);

        boolean isFraud = "1".equals(columns[9].trim());
        boolean isFlaggedFraud = "1".equals(columns[10].trim());

        return new Transaction(step, type, amount, origin, destination, isFraud, isFlaggedFraud);
    }

    private String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        tokens.add(current.toString());
        return tokens.toArray(new String[0]);
    }

    private boolean isHeaderLine(String line) {
        if (line == null || line.isEmpty()) {
            return false;
        }
        String[] columns = parseCsvLine(line);
        return columns.length > 0 && columns[0].trim().equalsIgnoreCase("step");
    }
}