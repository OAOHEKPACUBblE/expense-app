package ru.didenko;

import java.time.LocalDate;

public class Expense {
    private final double amount;
    private final Category category;
    private final String name;
    private final LocalDate date;

    public Expense(double amount, Category category, String name, LocalDate date) {
        this.amount = amount;
        this.category = category;
        this.name = name;
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public Category getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }
}