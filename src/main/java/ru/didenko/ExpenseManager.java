package ru.didenko;

import java.math.BigDecimal;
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

    public BigDecimal getTotal() {
        BigDecimal sum = BigDecimal.ZERO;

        for (Expense e : expenses) {
            sum = sum.add(e.getAmount());
        }

        return sum;
    }

    public BigDecimal getTotalByCategory(Category category) {
        BigDecimal sum = BigDecimal.ZERO;

        for (Expense e : expenses) {
            if (e.getCategory() == category) {
                sum = sum.add(e.getAmount());
            }
        }

        return sum;
    }

    public double getPercentByCategory(Category category) {
        BigDecimal total = getTotal();

        if (total.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }

        return getTotalByCategory(category)
                .multiply(BigDecimal.valueOf(100))
                .divide(total, 4, java.math.RoundingMode.HALF_UP)
                .doubleValue();
    }

    public Map<Category, BigDecimal> getTotalsByCategory() {
        Map<Category, BigDecimal> totals =
                new EnumMap<>(Category.class);

        for (Category c : Category.values()) {
            totals.put(c, getTotalByCategory(c));
        }

        return totals;
    }
}
