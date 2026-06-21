package com.finance.service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

import com.finance.dao.ITransactionDao;
import com.finance.dao.TransactionDao;
import com.finance.model.Transaction;
import com.finance.model.TransactionCategory;
import com.finance.model.TransactionType;

public class TransactionService {
    private ITransactionDao dao;
    private String username;


    public TransactionService() {
        this.dao = new TransactionDao();
    }

    public List<Transaction> getAllTransactions(String username) {
        List<Transaction> transactions = dao.getAllTransactions();
        return transactions != null ? transactions : List.of();
    }

    public List<Transaction> getTransactionsByUser(String username) {
        if (username == null || username.isBlank()) {
            return List.of();
        }
        List<Transaction> transactions = dao.getTransactionsByUser(username);
        return transactions != null ? transactions : List.of();
    }

    public List<Transaction> getTransactionsByCategory(String username, TransactionCategory category) {
        if (username == null || username.isBlank() || category == null) {
            return List.of();
        }
        List<Transaction> transactions = dao.getTransactionsByCategory(username, category);
        return transactions != null ? transactions : List.of();
    }

    public List<Transaction> getTransactionsByType(String username, TransactionType type) {
        if (username == null || username.isBlank() || type == null) {
            return List.of();
        }
        List<Transaction> transactions = dao.getTransactionsByType(username, type);
        return transactions != null ? transactions : List.of();
    }

    public List<Transaction> getTransactionsByDateRange(String username, Date from, Date to) {
        if (username == null || username.isBlank() || from == null || to == null) {
            return List.of();
        }
        List<Transaction> transactions = dao.getTransactionsByDateRange(username, from, to);
        return transactions != null ? transactions : List.of();
    }

    public boolean addTransaction(Transaction transaction) {
        if (transaction == null)
            return false;
        if (transaction.getAmount() <= 0)
            return false;
        if (transaction.getDescription() == null || transaction.getDescription().isBlank())
            return false;
        return dao.addTransaction(transaction);
    }

    public boolean updateTransaction(Transaction transaction) {
        if (transaction == null || transaction.getId() <= 0)
            return false;
        if (transaction.getAmount() <= 0)
            return false;
        if (transaction.getDescription() == null || transaction.getDescription().isBlank())
            return false;
        return dao.updateTransaction(transaction);
    }

    public boolean deleteTransaction(int id, String username) {
        return id > 0 && username != null && !username.isBlank()
                && dao.deleteTransaction(id, username);
    }

    public HashMap<TransactionCategory, Double> getCategoryTotals(String username) {
        if (username == null || username.isBlank()) {
            return new HashMap<>();
        }
        return dao.getCategoryTotals(username);
    }
}
