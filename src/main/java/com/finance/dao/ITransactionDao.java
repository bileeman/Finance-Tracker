package com.finance.dao;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

import com.finance.model.Transaction;
import com.finance.model.TransactionCategory;
import com.finance.model.TransactionType;

public interface ITransactionDao {
    List<Transaction> getAllTransactions();
    List<Transaction> getTransactionsByUser(String username);
    boolean addTransaction(Transaction transaction);
    boolean updateTransaction(Transaction transaction);
    boolean deleteTransaction(int id, String username);
    HashMap<TransactionCategory, Double> getCategoryTotals(String username);

    List<Transaction> getTransactionsByCategory(String username, TransactionCategory category);
    List<Transaction> getTransactionsByType(String username, TransactionType type);
    List<Transaction> getTransactionsByDateRange(String username, Date from, Date to);
}