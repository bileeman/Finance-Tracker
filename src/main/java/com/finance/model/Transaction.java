package com.finance.model;

import java.util.Date;

public class Transaction {

    private int id;
    private String username; // <-- 1. ADD THIS FIELD
    private TransactionType type;
    private TransactionCategory category;
    private String description;
    private double amount;
    private Date date;

    public Transaction() {
    }

    // Constructor for fetching/creating a complete transaction from the database
    public Transaction(int id, String username, TransactionType type, TransactionCategory category, String description, double amount, Date date) {
        this.id = id;
        this.username = username; // <-- 2. INITIALIZE IN CONSTRUCTOR
        this.type = type;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.date = date;
    }

    // Constructor for creating/updating a transaction from user input
    public Transaction(String username, TransactionType type, TransactionCategory category, String description, double amount) {
        this.username = username; // <-- 3. INITIALIZE IN CONSTRUCTOR
        this.type = type;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    // <-- 4. ADD GETTER AND SETTER FOR USERNAME
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // --- Keep all your existing getters and setters below this line ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }
    public TransactionCategory getCategory() { return category; }
    public void setCategory(TransactionCategory category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
}