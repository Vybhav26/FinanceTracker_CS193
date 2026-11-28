import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;

public class ExpenseManager{

    private ArrayList<Expense> expenses;
    private Budget budget;

    public ExpenseManager(){
        expenses = new ArrayList<>();
        budget = new Budget(1000.00);
    }

    public void addExpense(Expense expense){
        expenses.add(expense);
    }

    public void removeExpense(Expense expense){
        expenses.remove(expense);
    }

    //builds a new Expense first,
    // so bad input throws before the old expense is changed
    public void editExpense(Expense expense, LocalDate date, String category, double amount, String description){
        Expense updated = new Expense(date, category, amount, description);

        expense.setDate(updated.getDate());
        expense.setCategory(updated.getCategory());
        expense.setAmount(updated.getAmount());
        expense.setDescription(updated.getDescription());
    }

    // Returns a copy so outside code can't change the real list by accident.
    public ArrayList<Expense> getExpenses(){
        return new ArrayList<>(expenses);
    }

    // Add expenses within a given month
    public ArrayList<Expense> getExpensesForMonth(YearMonth month){
        ArrayList<Expense> result = new ArrayList<>();

        for(Expense expense : expenses){
            if(YearMonth.from(expense.getDate()).equals(month)){
                result.add(expense);
            }
        }

        return result;
    }

    // Only expenses in the given month and year count.
    public double getTotalSpent(YearMonth month){
        double total = 0;

        for(Expense expense : getExpensesForMonth(month)){
            total += expense.getAmount();
        }

        return total;
    }

    public double getTotalSpentByCategory(YearMonth month, String category){
        double total = 0;

        for(Expense expense : getExpensesForMonth(month)){
            if(expense.getCategory().equalsIgnoreCase(category)){
                total += expense.getAmount();
            }
        }

        return total;
    }

    // Projected spending = daily average x days in the month.
    // For any month except the current one, the real total is already known, so return that instead.
    public double getProjectedSpending(YearMonth month, LocalDate today){
        double spent = getTotalSpent(month);

        if(!month.equals(YearMonth.from(today))){
            return spent;
        }

        double dailyAverage = spent / today.getDayOfMonth();
        return dailyAverage * month.lengthOfMonth();
    }

    public Budget getBudget(){
        return budget;
    }

    public void setBudget(Budget budget){
        this.budget = budget;
    }
}