package br.com.zenon;

import br.com.zenon.service.TransactionReport;

public class ReportMain {

    private static final String CSV_PATH = "C:/Users/tatia/OneDrive/Área de Trabalho/Cursos Java/CursoUnipdsPos/modulo1-projeto-zenon-bank/zenon-fraud-detector/src/data/PS_20174392719_1491204439457_log.csv";

    public static void main(String[] args) {
        TransactionReport.generateReport(CSV_PATH);
    }
}