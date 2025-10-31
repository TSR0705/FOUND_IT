package com.foundit.backend.db;

import java.sql.Connection;
import java.sql.SQLException;

public class TransactionHelper {
    
    /**
     * Execute a transaction with the given operation
     */
    public static <T> T executeInTransaction(TransactionOperation<T> operation) throws SQLException {
        Connection conn = Database.getConnection();
        try {
            conn.setAutoCommit(false);
            
            T result = operation.execute(conn);
            
            conn.commit();
            return result;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
    
    /**
     * Execute a transaction without return value
     */
    public static void executeInTransaction(VoidTransactionOperation operation) throws SQLException {
        Connection conn = Database.getConnection();
        try {
            conn.setAutoCommit(false);
            
            operation.execute(conn);
            
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
    
    @FunctionalInterface
    public interface TransactionOperation<T> {
        T execute(Connection conn) throws SQLException;
    }
    
    @FunctionalInterface
    public interface VoidTransactionOperation {
        void execute(Connection conn) throws SQLException;
    }
}