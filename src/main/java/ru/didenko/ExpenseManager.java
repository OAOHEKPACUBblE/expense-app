package ru.didenko;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ExpenseManager {
    private final List<Expense> expenses = new ArrayList<>();

    public void addExpense(Expense expense) {
        expenses.add(expense);
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public List<Expense> getByCategory(Category category) {
        List<Expense> result = new ArrayList<>();
        for (Expense e : expenses) {
            if (e.getCategory() == category) {
                result.add(e);
            }
        }
        return result;
    }

    public List<Expense> getByDate(LocalDate date) {
        List<Expense> result = new ArrayList<>();
        for (Expense e : expenses) {
            if (e.getDate().equals(date)) {
                result.add(e);
            }
        }
        return result;
    }

    public double getTotal() {
        double sum = 0;
        for (Expense e : expenses) {
            sum += e.getAmount();
        }
        return sum;
    }

    public double getTotalByCategory(Category category) {
        double sum = 0;
        for (Expense e : expenses) {
            if (e.getCategory() == category) {
                sum += e.getAmount();
            }
        }
        return sum;
    }

    public double getPercentByCategory(Category category) {
        double total = getTotal();
        if (total == 0) {
            return 0;
        }
        return getTotalByCategory(category) / total * 100;
    }

    public Map<Category, Double> getTotalsByCategory() {
        Map<Category, Double> totals = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            totals.put(c, getTotalByCategory(c));
        }
        return totals;
    }
}