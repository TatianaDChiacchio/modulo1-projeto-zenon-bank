package br.com.zenon.service;
import br.com.zenon.domain.Transaction;
import br.com.zenon.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;


public class FraudAnalyzer {

    public long countFrauds(List<Transaction> transactions) {
        long count = transactions.stream()
                .filter(Transaction::isFraud)
                .count();
        System.out.print("1. Total de Fraudes: " + count);
        return count;
    }

    public void top3HighestFrauds(List<Transaction> transactions) {
        System.out.print("2. Top 3 Fraudes de Maior Valor:");
        transactions.stream()
                .filter(Transaction::isFraud)
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .limit(3)
                .forEach(t -> System.out.print(" R$ " + format(t.amount())));
        System.out.println();
    }

    public void topSuspiciousCustomers(List<Transaction> transactions) {
        System.out.print("3. Clientes Suspeitos: ");
        transactions.stream()
                .filter(Transaction::isFraud)
                .map(t -> t.origin().name())
                .distinct()
                .limit(5)
                .forEach(name -> System.out.print(name + ", "));
        System.out.println();
    }

    public BigDecimal totalLoss(List<Transaction> transactions) {
        BigDecimal total = transactions.stream()
                .filter(Transaction::isFraud)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("4. Prejuizo Total: R$ " + format(total));
        return total;
    }

    public void fraudsByType(List<Transaction> transactions) {
        Map<TransactionType, Long> byType = transactions.stream()
                .filter(Transaction::isFraud)
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
        System.out.print("5. Fraudes por Tipo:");
        byType.forEach((type, count) -> System.out.print(" - " + type + ": " + count));
        System.out.println();
    }

    private String format(BigDecimal value) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.of("pt", "BR"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(value);
    }
}
