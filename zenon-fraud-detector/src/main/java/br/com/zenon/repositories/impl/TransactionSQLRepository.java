package br.com.zenon.repositories.impl;

import br.com.zenon.domain.Customer;
import br.com.zenon.domain.Transaction;
import br.com.zenon.domain.enums.TransactionType;
import br.com.zenon.repositories.TransactionRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository {

    private static final String URL = "jdbc:mysql://localhost:3306/zenon_fraud";
    private static final String USER = "zenon";
    private static final String PASSWORD = "zenon123";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    @Override
    public Optional<Transaction> findByOriginName(String name) {
        String sql = "SELECT * FROM TRANSACTIONS WHERE name_orig = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro na busca: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public void save(Transaction t) {
        String sql = """
            INSERT INTO TRANSACTIONS
                (step, type, amount, name_orig, old_balance_orig,
                 new_balance_orig, name_dest, old_balance_dest,
                 new_balance_dest, is_fraud, is_flagged_fraud)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            setParams(stmt, t);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao salvar: " + e.getMessage());
        }
    }

    public void saveAll(List<Transaction> transactions) {
        String sql = """
            INSERT INTO TRANSACTIONS
                (step, type, amount, name_orig, old_balance_orig,
                 new_balance_orig, name_dest, old_balance_dest,
                 new_balance_dest, is_fraud, is_flagged_fraud)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            for (Transaction t : transactions) {
                setParams(stmt, t);
                stmt.addBatch();
            }
            stmt.executeBatch();
            conn.commit();

        } catch (SQLException e) {
            System.err.println("Erro no batch insert: " + e.getMessage());
        }
    }

    private void setParams(PreparedStatement stmt, Transaction t) throws SQLException {
        stmt.setInt(1, t.step());
        stmt.setString(2, t.type().name());
        stmt.setBigDecimal(3, t.amount());
        stmt.setString(4, t.origin().name());
        stmt.setBigDecimal(5, t.origin().oldBalance());
        stmt.setBigDecimal(6, t.origin().newBalance());
        stmt.setString(7, t.destination().name());
        stmt.setBigDecimal(8, t.destination().oldBalance());
        stmt.setBigDecimal(9, t.destination().newBalance());
        stmt.setBoolean(10, t.isFraud());
        stmt.setBoolean(11, t.isFlaggedFraud());
    }

    private Transaction mapToTransaction(ResultSet rs) throws SQLException {
        int step = rs.getInt("step");
        TransactionType type = TransactionType.valueOf(rs.getString("type"));
        BigDecimal amount = rs.getBigDecimal("amount");
        Customer origin = new Customer(
                rs.getString("name_orig"),
                rs.getBigDecimal("old_balance_orig"),
                rs.getBigDecimal("new_balance_orig")
        );
        Customer recipient = new Customer(
                rs.getString("name_dest"),
                rs.getBigDecimal("old_balance_dest"),
                rs.getBigDecimal("new_balance_dest")
        );
        boolean isFraud = rs.getBoolean("is_fraud");
        boolean isFlaggedFraud = rs.getBoolean("is_flagged_fraud");
        return new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud);
    }

    public void deleteAll() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE TRANSACTIONS");
        } catch (SQLException e) {
            System.err.println("Erro ao truncar: " + e.getMessage());
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM TRANSACTIONS";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            System.err.println("Erro no count: " + e.getMessage());
        }
        return 0;
    }

    public long fraudCount() {
        String sql = "SELECT COUNT(*) FROM TRANSACTIONS WHERE is_fraud = 1";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            System.err.println("Erro no fraudCount: " + e.getMessage());
        }
        return 0;
    }

    public BigDecimal totalAmount() {
        String sql = "SELECT SUM(amount) FROM TRANSACTIONS";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            System.err.println("Erro no totalAmount: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }
}