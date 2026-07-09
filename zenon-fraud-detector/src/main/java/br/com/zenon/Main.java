package br.com.zenon;

import br.com.zenon.domain.Customer;
import br.com.zenon.domain.Transaction;
import br.com.zenon.domain.enums.TransactionType;
import br.com.zenon.service.TransactionIngestor;

import java.math.BigDecimal;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        Transaction t1 = new Transaction(
                1,
                TransactionType.PAYMENT,
                new BigDecimal("9839.64"),
                new Customer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new Customer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
                false,
                false
        );

        Transaction t2 = new Transaction(
                743,
                TransactionType.CASH_OUT,
                new BigDecimal("850002.52"),
                new Customer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new Customer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true,
                false
        );

        System.out.println("=== Transações hardcoded ===");
        System.out.println("1. " + t1);
        System.out.println("2. " + t2);

        System.out.println();
        System.out.println("=== Teste do TransactionIngestor ===");

        String csvPath = "C:/Users/tatia/OneDrive/Área de Trabalho/Cursos Java/CursoUnipdsPos/modulo1-projeto-zenon-bank/zenon-fraud-detector/src/data/PS_20174392719_1491204439457_log.csv";

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(csvPath);

        System.out.println("=== Primeiras 10 transações importadas ===");
        for (int i = 0; i < 10 && i < transactions.size(); i++) {
            System.out.println((i + 1) + ". " + transactions.get(i));
        }

        System.out.println("Total de transações importadas: " + transactions.size());
    }
}