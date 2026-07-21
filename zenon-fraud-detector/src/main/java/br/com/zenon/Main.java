package br.com.zenon;

import br.com.zenon.domain.Transaction;
import br.com.zenon.repositories.TransactionRepository;
import br.com.zenon.repositories.impl.TransactionListRepository;
import br.com.zenon.repositories.impl.TransactionMapRepository;
import br.com.zenon.service.TransactionIngestor;

import java.util.List;
import java.util.Optional;

public class Main {

    private static final String CSV_PATH = "C:/Users/tatia/OneDrive/Área de Trabalho/Cursos Java/CursoUnipdsPos/modulo1-projeto-zenon-bank/zenon-fraud-detector/src/data/PS_20174392719_1491204439457_log.csv";

    public static void main(String[] args) {
        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(CSV_PATH, 100_000);

        // Repository com List
        TransactionRepository listRepo = new TransactionListRepository(transactions);

        // 1 - Busca existente
        Optional<Transaction> found = listRepo.findByOriginName("C1231006815");
        found.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Transacao nao encontrada para o cliente C1231006815")
        );

        // 2 - Busca inexistente
        Optional<Transaction> notFound = listRepo.findByOriginName("C12345");
        notFound.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Transacao nao encontrada para o cliente C12345")
        );

        // 3 - Pior caso com List (última transação)
        String lastOrigin = transactions.get(transactions.size() - 1).origin().name();
        System.out.println("\n--- Pior caso (List) ---");
        System.out.println("Buscando: " + lastOrigin);

        long startList = System.nanoTime();
        Optional<Transaction> lastFound = listRepo.findByOriginName(lastOrigin);
        long endList = System.nanoTime();
        long listTime = endList - startList;

        lastFound.ifPresent(System.out::println);
        System.out.println("Tempo de busca (List): " + listTime + " ns\n");

        // 4 - Repository com Map
        TransactionRepository mapRepo = new TransactionMapRepository(transactions);

        System.out.println("--- Pior caso (Map) ---");
        System.out.println("Buscando: " + lastOrigin);

        long startMap = System.nanoTime();
        Optional<Transaction> mapFound = mapRepo.findByOriginName(lastOrigin);
        long endMap = System.nanoTime();
        long mapTime = endMap - startMap;

        mapFound.ifPresent(System.out::println);
        System.out.println("Tempo de busca (Map): " + mapTime + " ns\n");

        // 5 - Comparação
        System.out.println("--- Comparacao de performance ---");
        System.out.println("List: " + listTime + " ns");
        System.out.println("Map:  " + mapTime + " ns");
        if (mapTime > 0) {
            System.out.printf("Map e %.1fx mais rapido%n", (double) listTime / mapTime);
        }
    }
}