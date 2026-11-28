import java.time.LocalDate;
import java.time.YearMonth;

public class ExpenseMathCheck {

    public static void main(String[] args){

        // Test 1: a negative amount is rejected
        boolean rejected = false;
        try{
            new Expense(LocalDate.of(2026, 11, 21), "Food", -5.00, "Bad");
        }catch(IllegalArgumentException e){
            rejected = true;
        }
        check("Negative amount rejected", rejected);

        // Test 2: budget status levels
        Budget budget = new Budget(1000);
        check("On Track", budget.getStatus(500, 1000).equals("On Track"));
        check("Near Limit", budget.getStatus(850, 1000).equals("Near Limit"));
        check("Over Budget", budget.getStatus(1200, 1000).equals("Over Budget"));

        // Set up: November has Food 20 + Transportation 30, October has Food 99
        ExpenseManager manager = new ExpenseManager();
        manager.addExpense(new Expense(LocalDate.of(2026, 11, 3), "Food", 20.00, "Lunch"));
        manager.addExpense(new Expense(LocalDate.of(2026, 11, 10), "Transportation", 30.00, "Bus pass"));
        manager.addExpense(new Expense(LocalDate.of(2026, 10, 28), "Food", 99.00, "Old month"));
        YearMonth november = YearMonth.of(2026, 11);

        // Test 3: totals only count the chosen month (and category)
        check("Monthly total", manager.getTotalSpent(november) == 50.00);
        check("Category total", manager.getTotalSpentByCategory(november, "food") == 20.00);

        // Test 4: 50 spent by Nov 10 = 5 per day x 30 days
        check("Projected spending", manager.getProjectedSpending(november, LocalDate.of(2026, 11, 10)) == 150.00);
    }

    private static void check(String name, boolean passed){
        if(passed){
            System.out.println("PASS: " + name);
        }else{
            System.out.println("FAIL: " + name);
        }
    }
}