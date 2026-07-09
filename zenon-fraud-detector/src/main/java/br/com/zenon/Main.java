package br.com.zenon;

import br.com.zenon.domain.Transaction;
import br.com.zenon.service.FraudAnalyzer;
import br.com.zenon.service.TransactionIngestor;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        String csvPath = "C:/Users/tatia/OneDrive/Área de Trabalho/Cursos Java/CursoUnipdsPos/modulo1-projeto-zenon-bank/zenon-fraud-detector/src/data/PS_20174392719_1491204439457_log.csv";

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(csvPath, 50000);

        FraudAnalyzer analyzer = new FraudAnalyzer();

        analyzer.countFrauds(transactions);
        System.out.println();
        analyzer.top3HighestFrauds(transactions);
        analyzer.topSuspiciousCustomers(transactions);
        analyzer.totalLoss(transactions);
        analyzer.fraudsByType(transactions);
    }
}