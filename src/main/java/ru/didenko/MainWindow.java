
package ru.didenko;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MainWindow extends JFrame {

    private final ExpenseManager manager = new ExpenseManager();

    private final JTextField sumField = new JTextField(8);
    private final JTextField nameField = new JTextField(10);
    private final JTextField dateField =
            new JTextField(LocalDate.now().toString(), 8);

    private final JComboBox<Category> categoryBox =
            new JComboBox<Category>(Category.values());

    private final JComboBox<Object> filterBox =
            new JComboBox<Object>();

    private final JTextArea expensesArea = new JTextArea();
    private final JTextArea statsArea = new JTextArea(15, 25);

    public MainWindow() {
        setTitle("Учёт личных трат");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        filterBox.addItem("Все категории");

        for (Category category : Category.values()) {
            filterBox.addItem(category);
        }

        JPanel top = new JPanel();

        top.add(new JLabel("Сумма:"));
        top.add(sumField);

        top.add(new JLabel("Категория:"));
        top.add(categoryBox);

        top.add(new JLabel("Название:"));
        top.add(nameField);

        top.add(new JLabel("Дата:"));
        top.add(dateField);

        JButton addButton = new JButton("Добавить");
        top.add(addButton);

        JPanel bottom = new JPanel();

        bottom.add(new JLabel("Показать категорию:"));
        bottom.add(filterBox);

        JButton showButton = new JButton("Показать");
        bottom.add(showButton);

        expensesArea.setEditable(false);
        statsArea.setEditable(false);

        JButton exportAllButton =
                new JButton("Экспорт всех в Excel");
        bottom.add(exportAllButton);

        JButton exportCategoryButton =
                new JButton("Экспорт категории в Excel");
        bottom.add(exportCategoryButton);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(expensesArea), BorderLayout.CENTER);
        add(new JScrollPane(statsArea), BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addExpense();
            }
        });

        showButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showExpenses();
            }
        });

        exportAllButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportToExcel(false);
            }
        });

        exportCategoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportToExcel(true);
            }
        });

        setSize(900, 500);
        setLocationRelativeTo(null);

        showExpenses();
    }

    private void addExpense() {
        double sum;

        try {
            sum = Double.parseDouble(
                    sumField.getText().replace(',', '.'));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Сумма должна быть числом");
            return;
        }

        if (Double.isNaN(sum) || Double.isInfinite(sum) || sum <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Сумма должна быть конечным числом больше нуля");
            return;
        }

        LocalDate date;

        try {
            date = LocalDate.parse(dateField.getText());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this, "Дата должна быть в формате ГГГГ-ММ-ДД");
            return;
        }

        Category category = (Category) categoryBox.getSelectedItem();

        Expense expense = new Expense(
                sum,
                category,
                nameField.getText(),
                date
        );

        manager.addExpense(expense);

        sumField.setText("");
        nameField.setText("");

        showExpenses();
    }

    private void showExpenses() {
        expensesArea.setText("");

        Object selected = filterBox.getSelectedItem();

        for (Expense expense : manager.getAllExpenses()) {

            if (selected instanceof Category
                    && expense.getCategory() != selected) {
                continue;
            }

            expensesArea.append(
                    expense.getDate() + "  "
                    + expense.getCategory().getImya() + "  "
                    + expense.getName() + "  "
                    + String.format("%.2f", expense.getAmount())
                    + "\n"
            );
        }

        statsArea.setText(
                "Всего потрачено: "
                + String.format("%.2f", manager.getTotal())
                + "\n\n"
        );

        for (Category category : Category.values()) {
            statsArea.append(
                    category.getImya() + ": "
                    + String.format("%.2f",
                    manager.getTotalByCategory(category))
                    + " ("
                    + String.format("%.1f",
                    manager.getPercentByCategory(category))
                    + "%)\n"
            );
        }

        if (selected instanceof Category) {
            Category chosen = (Category) selected;

            statsArea.append(
                    "\nВыбрана категория: "
                    + chosen.getImya() + "\n"
            );

            statsArea.append(
                    "Сумма: "
                    + String.format("%.2f",
                    manager.getTotalByCategory(chosen))
                    + "\n"
            );

            statsArea.append(
                    "Доля: "
                    + String.format("%.1f",
                    manager.getPercentByCategory(chosen))
                    + "%\n"
            );
        }
    }

    private void exportToExcel(boolean onlyCategory) {
        List<Expense> list;

        if (onlyCategory) {
            Object selected = filterBox.getSelectedItem();

            if (!(selected instanceof Category)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Сначала выберите категорию в списке");
                return;
            }

            list = manager.getByCategory((Category) selected);
        } else {
            list = manager.getAllExpenses();
        }

        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Нет трат для выгрузки");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(
                new java.io.File("expenses.xlsx"));

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        String path = chooser.getSelectedFile().getAbsolutePath();

        if (!path.toLowerCase().endsWith(".xlsx")) {
            path = path + ".xlsx";
        }

        try {
            ExcelExporter.export(list, path);

            JOptionPane.showMessageDialog(
                    this, "Файл сохранён:\n" + path);

        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Не удалось сохранить файл: " + ex.getMessage());
        }
    }
}
