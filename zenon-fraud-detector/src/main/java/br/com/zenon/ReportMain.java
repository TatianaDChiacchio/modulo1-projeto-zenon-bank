package br.com.zenon;
import br.com.zenon.domain.Transaction;
import br.com.zenon.domain.enums.TransactionType;
import br.com.zenon.service.TransactionIngestor;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ReportMain {

    private static final String CSV_PATH = "C:/Users/tatia/OneDrive/Área de Trabalho/Cursos Java/CursoUnipdsPos/modulo1-projeto-zenon-bank/zenon-fraud-detector/src/data/PS_20174392719_1491204439457_log.csv";

    public static void main(String[] args) {
        String lang = (args.length > 0) ? args[0] : "pt";
        Locale locale = parseLocale(lang);
        ResourceBundle bundle = ResourceBundle.getBundle("report", locale);

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(CSV_PATH, 50000);

        report(transactions, locale, bundle);
    }

    private static void report(List<Transaction> transactions, Locale locale, ResourceBundle bundle) {
        System.out.println("=======================================");
        System.out.println("  " + bundle.getString("report.title"));
        System.out.println("=======================================");

        // 1 - Total de Fraudes
        long count = transactions.stream()
                .filter(Transaction::isFraud)
                .count();
        System.out.println("1. " + bundle.getString("report.total.frauds") + ": " + count);

        // 2 - Top 3 Fraudes de Maior Valor
        List<Transaction> top3 = transactions.stream()
                .filter(Transaction::isFraud)
                .sorted((t1, t2) -> t2.amount().compareTo(t1.amount()))
                .limit(3)
                .collect(Collectors.toList());
        System.out.println("2. " + bundle.getString("report.top3") + ":");
        for (Transaction t : top3) {
            System.out.println("   " + formatCurrency(t.amount(), locale, bundle));
        }

        // 3 - Clientes Suspeitos
        List<String> suspicious = transactions.stream()
                .filter(Transaction::isFraud)
                .map(t -> t.origin().name())
                .distinct()
                .limit(5)
                .collect(Collectors.toList());
        System.out.println("3. " + bundle.getString("report.suspicious") + ": " + String.join(" ", suspicious));

        // 4 - Prejuízo Total
        BigDecimal total = transactions.stream()
                .filter(Transaction::isFraud)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("4. " + bundle.getString("report.total.loss") + ": " + formatCurrency(total, locale, bundle));

        // 5 - Fraudes por Tipo
        Map<TransactionType, Long> byType = transactions.stream()
                .filter(Transaction::isFraud)
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
        System.out.println("5. " + bundle.getString("report.frauds.by.type") + ":");
        for (Map.Entry<TransactionType, Long> entry : byType.entrySet()) {
            System.out.println("   - " + entry.getKey() + ": " + entry.getValue());
        }
    }

    private static String formatCurrency(BigDecimal value, Locale locale, ResourceBundle bundle) {
        NumberFormat nf = NumberFormat.getNumberInstance(locale);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return bundle.getString("report.currency") + nf.format(value);
    }

    private static Locale parseLocale(String arg) {
        if ("en".equals(arg)) {
            return new Locale("en", "US");
        }
        return new Locale("pt", "BR");
    }
}