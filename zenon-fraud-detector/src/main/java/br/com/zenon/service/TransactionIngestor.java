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

    private static final int MAX_LINES = 1000;

    public List<Transaction> ingest(String filePath) {
        List<Transaction> transactions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int ingested = 0;

            while ((line = reader.readLine()) != null) {
                if (isHeaderLine(line)) {
                    continue;
                }

                if (ingested >= MAX_LINES) {
                    break;
                }

                String[] columns = parseCsvLine(line);
                Transaction transaction = parseTransaction(columns);
                transactions.add(transaction);
                ingested++;
            }

            System.out.println("Ingested " + transactions.size() + " transactions from " + filePath);
            return transactions;
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private Transaction parseTransaction(String[] columns) {
        int step = Integer.parseInt(columns[0].trim());
        TransactionType type = TransactionType.valueOf(columns[1].trim());
        BigDecimal amount = new BigDecimal(columns[2].trim());

        Customer origin = parseCustomer(columns[3], columns[4], columns[5]);
        Customer dest = parseCustomer(columns[6], columns[7], columns[8]);

        boolean isFraud = "1".equals(columns[9].trim());
        boolean isFlaggedFraud = "1".equals(columns[10].trim());

        return new Transaction(step, type, amount, origin, dest, isFraud, isFlaggedFraud);
    }

    private Customer parseCustomer(String name, String oldBalance, String newBalance) {
        return new Customer(
                name.trim(),
                new BigDecimal(oldBalance.trim()),
                new BigDecimal(newBalance.trim())
        );
    }

    private boolean isHeaderLine(String line) {
        if (line == null) {
            return false;
        }

        String[] columns = parseCsvLine(line);
        return columns.length > 0 && "step".equals(columns[0].trim());
    }

    private String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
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
                    tokens.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }

        tokens.add(current.toString());
        return tokens.toArray(new String[0]);
    }
}