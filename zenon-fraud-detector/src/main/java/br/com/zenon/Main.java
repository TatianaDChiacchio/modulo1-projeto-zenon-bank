package br.com.zenon;

import br.com.zenon.domain.Customer;
import br.com.zenon.domain.Transaction;
import br.com.zenon.domain.enums.TransactionType;
import br.com.zenon.service.TransactionIngestor;

import java.math.BigDecimal;

import java.util.List;

public class Main {


    public static void main(String[] args) {
        String csvPath = "C:/Users/tatia/OneDrive/Área de Trabalho/Cursos Java/CursoUnipdsPos/modulo1-projeto-zenon-bank/zenon-fraud-detector/src/data/paysim_with_bad_data.csv";

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(csvPath);

        System.out.println("=== Transacoes importadas ===");
        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }

        System.out.println("Total: " + transactions.size());
    }

}