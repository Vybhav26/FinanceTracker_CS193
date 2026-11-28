import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.time.format.DateTimeParseException;

public class ExpenseTrackerGUI extends JFrame {

    private ArrayList<Expense> shownExpenses;

    private ExpenseManager manager;
    private FileManager fileManager;

    // Table fields
    private DefaultTableModel tableModel;
    private JTable table;

    // Input fields
    private JTextField dateField;
    private JTextField categoryField;
    private JTextField amountField;
    private JTextField descriptionField;

    // Month fields -- Dropdown Box syntax
    private JComboBox<String> monthBox;
    private JComboBox<Integer> yearBox;

    // Summary fields
    private JLabel budgetLabel;
    private JLabel spentLabel;
    private JLabel leftLabel;
    private JLabel statusLabel;
    private JLabel projectedLabel;

    // Replaces Category Area for feature
    private JProgressBar budgetBar;
    private JPanel categoryBars;
    
    private static final String[] MONTH_NAMES = {
        "January", "February", "March", "April",
        "May", "June", "July", "August",
        "September", "October", "November", "December"
    };

    public ExpenseTrackerGUI(ExpenseManager manager, FileManager fileManager) {
        this.manager = manager;
        this.fileManager = fileManager;
        this.shownExpenses = new ArrayList<>();

        setTitle("Expense Tracker");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createComponents();
        // If you reopen the app, You'd need to see your pre-existing data
        refreshAll();
    }

    private void createComponents() {
        setLayout(new BorderLayout(8, 8));

        // Input fields
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 6, 4));

        dateField = new JTextField(LocalDate.now().toString());
        categoryField = new JTextField();
        amountField = new JTextField();
        descriptionField = new JTextField();

        inputPanel.add(new JLabel("Date (YYYY-MM-DD)"));
        inputPanel.add(new JLabel("Category"));
        inputPanel.add(new JLabel("Amount"));
        inputPanel.add(new JLabel("Description"));

        inputPanel.add(dateField);
        inputPanel.add(categoryField);
        inputPanel.add(amountField);
        inputPanel.add(descriptionField);

        // Month and year selector
        JPanel viewPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        monthBox = new JComboBox<>(MONTH_NAMES);
        yearBox = new JComboBox<>();

        LocalDate today = LocalDate.now();

        // In the dropdown, include 'yearsBefore' years before the current year 
        int yearsBefore = 3;
        for (int year = today.getYear() - yearsBefore;
             year <= today.getYear() + 1; 
             year++) {
            yearBox.addItem(year);
        }

        yearBox.setSelectedItem(today.getYear());
        monthBox.setSelectedIndex(today.getMonthValue() - 1);

        viewPanel.add(new JLabel("Showing month:"));
        viewPanel.add(monthBox);
        viewPanel.add(new JLabel("Year:"));
        viewPanel.add(yearBox);

        topPanel.add(inputPanel);
        topPanel.add(viewPanel);

        add(topPanel, BorderLayout.NORTH);

        // Expense table
        String[] columns = {
            "Date", "Category", "Amount", "Description"
        };

        // DefaultTableModel manages the data displayed in the JTable
        // isCellEditable determines whether a cell can be edited by the user
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Add Expense");
        JButton deleteButton = new JButton("Delete Selected");
        JButton updateButton = new JButton("Update Selected");
        JButton budgetButton = new JButton("Set Monthly Budget");
        JButton categoryButton = new JButton("Set Category Limit");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(budgetButton);
        buttonPanel.add(categoryButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Summary panel
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Summary"));
        summaryPanel.setPreferredSize(new Dimension(320, 100));

        // Feature Add, status bars:
        budgetBar = new JProgressBar(0, 100);
        budgetBar.setStringPainted(true);

        budgetLabel = new JLabel("Monthly budget:");
        spentLabel = new JLabel("Spent:");
        leftLabel = new JLabel("Left to spend:");
        statusLabel = new JLabel("Status:");
        projectedLabel = new JLabel("Projected month-end:");

        summaryPanel.add(budgetLabel);
        summaryPanel.add(spentLabel);
        summaryPanel.add(leftLabel);
        summaryPanel.add(statusLabel);
        summaryPanel.add(Box.createVerticalStrut(10));
        summaryPanel.add(projectedLabel);
        summaryPanel.add(Box.createVerticalStrut(10));
        // Feature Addition
        summaryPanel.add(budgetBar);

//        categoryArea = new JTextArea();
//        categoryArea.setEditable(false);
// supposed to by Y.. 
        categoryBars = new JPanel();
        categoryBars.setLayout(new BoxLayout(categoryBars, BoxLayout.X_AXIS));

        JScrollPane categoryScroll = new JScrollPane(categoryBars);

//        JScrollPane categoryScroll = new JScrollPane(categoryArea);
        categoryScroll.setBorder(
            BorderFactory.createTitledBorder("Category limits")
        );

        summaryPanel.add(categoryScroll);

        add(summaryPanel, BorderLayout.EAST);

        // Button actions
        addButton.addActionListener(e -> addExpense());
        deleteButton.addActionListener(e -> deleteExpense());
        updateButton.addActionListener(e -> updateExpense());
        budgetButton.addActionListener(e -> setMonthlyBudget());
        categoryButton.addActionListener(e -> setCategoryLimit());

        // Month selection actions
        monthBox.addActionListener(e -> refreshAll());
        yearBox.addActionListener(e -> refreshAll());

        // Table selection action
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedIntoFields();
            }
        });
    }

    // Temporary Placeholders for the sake of orgonization
    // Refactoring some of the old methods so it relies on ArrayLists, not Hashmaps

    private void addExpense() {
        try {
            Expense expense = readExpenseFromFields();
            manager.addExpense(expense);
            fileManager.saveExpenses(manager.getExpenses());

            clearFields();
            refreshAll();
        } catch (DateTimeParseException e) {
            IO.println("Invalid date. Use YYYY-MM-DD.");
        } catch (NumberFormatException e) {
            IO.println("Amount must be a number.");
        } catch (IllegalArgumentException e) {
            IO.println(e.getMessage());
        }
    }

    private void deleteExpense() {
        int row = table.getSelectedRow();

        if (row == -1) {
            IO.println("Select an expense in the table first.");
            return;
        }

        Expense selected = shownExpenses.get(row);
        manager.removeExpense(selected);
        fileManager.saveExpenses(manager.getExpenses());

        clearFields();
        refreshAll();
    }

    private void updateExpense() {
        int row = table.getSelectedRow();

        if (row == -1) {
            IO.println("Select an expense in the table first.");
            return;
        }

        Expense selected = shownExpenses.get(row);

        try {
            Expense input = readExpenseFromFields();
            manager.editExpense(selected, input.getDate(), input.getCategory(), 
            input.getAmount(), input.getDescription());
            fileManager.saveExpenses(manager.getExpenses());

            clearFields();
            refreshAll();
        } catch (DateTimeParseException e) {
            IO.println("Invalid date. Use YYYY-MM-DD.");
        } catch (NumberFormatException e) {
            IO.println("Amount must be a number.");
        } catch (IllegalArgumentException e) {
            IO.println(e.getMessage());
        }
    }

    // Type the new budget in the Amount field, then click the button.
    private void setMonthlyBudget() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            manager.getBudget().setMonthlyLimit(amount);
            fileManager.saveBudget(manager.getBudget());

            clearFields();
            refreshAll();
        } catch (NumberFormatException e) {
            IO.println("Type the new monthly budget in the Amount field first.");
        } catch (IllegalArgumentException e) {
            IO.println(e.getMessage());
        }
    }

    // Type the category and its limit (in Amount), then click the button.
    private void setCategoryLimit() {
        try {
            String category = categoryField.getText();
            double limit = Double.parseDouble(amountField.getText().trim());
            manager.getBudget().setCategoryLimit(category, limit);
            fileManager.saveBudget(manager.getBudget());

            clearFields();
            refreshAll();
        } catch (NumberFormatException e) {
            IO.println("Type the category in the Category field and its limit in the Amount field first.");
        } catch (IllegalArgumentException e) {
            IO.println(e.getMessage());
        }
    }


    // Builds an Expense from the input fields. Throws if anything is invalid
    /*  
    Logic:
    fetch each value based on Expense.java
    */
    private Expense readExpenseFromFields() {
        LocalDate date = LocalDate.parse(dateField.getText().trim());
        String category = categoryField.getText();
        double amount = Double.parseDouble(amountField.getText().trim());
        String description = descriptionField.getText();

        return new Expense(date, category, amount, description);
    }

    private void clearFields() {
        dateField.setText(LocalDate.now().toString());
        categoryField.setText("");
        amountField.setText("");
        descriptionField.setText("");
        table.clearSelection();
    }

    // Bunch of set text method calls based on Expense.java
    // Copy the selected row into the input fields
    private void loadSelectedIntoFields() {
        int row = table.getSelectedRow();

        if (row == -1 || row >= shownExpenses.size()) {
            return;
        }

        Expense selected = shownExpenses.get(row);

        dateField.setText(selected.getDate().toString());
        categoryField.setText(selected.getCategory());
        amountField.setText(String.format("%.2f", selected.getAmount()));
        descriptionField.setText(selected.getDescription());
    }

    // Get Month 
    private YearMonth getSelectedMonth() {
        int year = (Integer) yearBox.getSelectedItem();
        int month = monthBox.getSelectedIndex() + 1;

        return YearMonth.of(year, month);
    }

    // Refresh table and summary
    private void refreshAll() {
        refreshTable();
        refreshSummary();
        refreshBars();
    }

    // Display expenses for the selected month
    private void refreshTable() {
         shownExpenses = manager.getExpensesForMonth(getSelectedMonth());

        tableModel.setRowCount(0);

        for (Expense expense : shownExpenses) {
            Object[] row = {
                expense.getDate(),
                expense.getCategory(),
                String.format("$%.2f", expense.getAmount()),
                expense.getDescription()
            };

            tableModel.addRow(row);
        }
    }

    private void refreshSummary() {
        YearMonth month = getSelectedMonth();
        Budget budget = manager.getBudget();
        double limit = budget.getMonthlyLimit();
        double spent = manager.getTotalSpent(month);

        budgetLabel.setText(String.format("Monthly budget: $%.2f", limit));
        spentLabel.setText(String.format("Spent: $%.2f", spent));
        leftLabel.setText(String.format("Left to spend: $%.2f", limit - spent));
        statusLabel.setText("Status: " + budget.getStatus(spent, limit));
        projectedLabel.setText(String.format("Projected month-end: $%.2f", manager.getProjectedSpending(month, LocalDate.now())));
    }


    // Progress bars: one for the monthly budget, one per category limit
    private void refreshBars() {
        YearMonth month = getSelectedMonth();
        Budget budget = manager.getBudget();

        // Overall bar
        double spent = manager.getTotalSpent(month);
        budgetBar.setValue((int) Math.round(spent / budget.getMonthlyLimit() * 100));

        // One bar per category limit
        categoryBars.removeAll();

        for (int i = 0; i < budget.getCategoryCount(); i++) {
            String name = budget.getCategoryName(i);
            double limit = budget.getCategoryLimit(name);
            double categorySpent = manager.getTotalSpentByCategory(month, name);
            String status = budget.getStatus(categorySpent, limit);
            int percent = (int) Math.round(categorySpent / limit * 100);

            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(percent);
            bar.setStringPainted(true);
            bar.setString(name + ": " + percent + "% - " + status);

            if (status.equals("Over Budget")) {
                bar.setForeground(Color.RED);
            }

            categoryBars.add(bar);
        }

        categoryBars.revalidate();
        categoryBars.repaint();
    }

    /* 
    // One line per category limit, with its own status
    private void refreshCategories() {
        YearMonth month = getSelectedMonth();
        Budget budget = manager.getBudget();
        String text = "";

        for (int i = 0; i < budget.getCategoryCount(); i++) {
            String name = budget.getCategoryName(i);
            double limit = budget.getCategoryLimit(name);
            double spent = manager.getTotalSpentByCategory(month, name);

            text = text + String.format("%s: $%.2f of $%.2f - %s\n", name, spent, limit, budget.getStatus(spent, limit));
        }

        categoryArea.setText(text);
    }
    */

}
    /*

    Legacy Code when summary panel, and other pannels (except the main one) weren't available


    private void addExpense(){
        LocalDate date = LocalDate.parse(dateField.getText().trim());
        String category = categoryField.getText();
        double amount = Double.parseDouble(amountField.getText().trim());
        String description = descriptionField.getText();

        Expense expense = new Expense(date, category, amount, description);
        manager.addExpense(expense);

        fileManager.saveExpenses(manager.getExpenses());
        
        clearFields();
        refreshTable();
    }

    private void deleteExpense(){
        int row = table.getSelectedRow();

        // The table rows are in the same order as the manager's list.
        Expense selected = manager.getExpenses().get(row);
        manager.removeExpense(selected);

        fileManager.saveExpenses(manager.getExpenses());
        refreshTable();
    }

    private void clearFields(){
        dateField.setText(LocalDate.now().toString());
        categoryField.setText("");
        amountField.setText("");
        descriptionField.setText("");
        table.clearSelection();
    }

    private void refreshTable(){
        tableModel.setRowCount(0);

        for(Expense expense : manager.getExpenses()){
            Object[] row = {
                expense.getDate(),
                expense.getCategory(),
                String.format("$%.2f", expense.getAmount()),
                expense.getDescription()
            };
            tableModel.addRow(row);
        }

        // TODO: replace with a month selector once filtering exists.
        YearMonth thisMonth = YearMonth.now();
        double spent = manager.getTotalSpent(thisMonth);
        double remaining = manager.getRemainingBudget(thisMonth);

        totalLabel.setText(String.format("This month: $%.2f spent, $%.2f left  ", spent, remaining));
    }
    */
