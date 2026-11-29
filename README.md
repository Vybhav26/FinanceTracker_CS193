# Finance Tracker

A simple Java Swing application that helps to manager expenses and monthly budgets

## The Problem

College students run on a tight budget, and often don’t have a proper tracking system to see if they’re spending their money wisely. A bank app shows a balance and a list of past charges, but not by category against a plan. A running total of expenses also simply hides the pace/rate of what you spend in a month (e.g., : $400 spent by the 10th feels fine until you notice it adds up to a $1,200 month). Spreadsheets can answer this, but a student would have to spend a lot of time correcting it or accounting for additions often, valuable time that gets taken out of their day-to-day life.

## How It Works

A student can log each expense by category, and set a monthly budget alert with a limit for each category, and are able to see which categories are near or over their limit, and where the month is headed at the current rate at which they’re spending money. And everything would be saved to a text file to have a separate copy of expenses spending.

System Diagram:
![System diagram](docs/diagram.png)

Eisenhower Table can be found at:
docs/EisenhowerTable.png

## Tech Stack + Some details

- **Language:** Java (JDK 25 or later)
- **GUI:** Swing (Java Inbuilt GUI) 
- **Libraries:** Only standard Java libraries (java.time, java.util, java.io); nothing extra to install
- **External tools:** N/A
- **Data:** Two text files for expenses and budgets
- **Tools:** VS Code, Git, and GitHub. Compile with javac

## Setup

Make sure you have Java 25 or newer (`java -version`). Then, from a terminal:

```bash
git clone https://github.com/Vybhav26/ExpenseTracker
cd ExpenseTracker
javac -d out src/*.java
java -cp out Main
```

On Windows PowerShell, use `src\*.java` in the compile line.

Run these from the project folder (not from inside `src`), because the app keeps its data in a `data` folder next to where you run it. The `data` folder is created automatically the first time.

## Usage

1) Open the application. It shows the current month.

2) Enter an expense with its date (YYYY-MM-DD), category, amount, and description, then click **Add Expense**.

3) Use the month and year dropdowns to view the expenses of any month. Select a row to edit it (then **Update Selected**) or remove it (**Delete Selected**).

4) Set your limits:
   - **Monthly budget:** type the amount in the Amount field, then click **Set Monthly Budget**.
   - **Category limit:** type the category and the limit (in the Amount field), then click **Set Category Limit**.

5) Monitor spending in the Summary panel: what you've spent, what's left, your status, the projected month-end total, and a progress bar for the monthly budget and for each category limit. Bars turn red when a category is over its limit.

Messages (like an invalid date) show up in the terminal where you started the app.
If you want to delete a Category limit, delete its `CATEGORY|...` line from `data/budget.txt` (with the app closed).
## Roadmap

- Set up the Git repository and create the basic expense and budget classes -- **Completed First Commit**
- Build the main window with an expense form and table -- **Completed in commit 8**
- Add expense storage, filtering, and budget calculations -- **Completed in commit 17**
- Add saving and loading with text files -- **Completed in commit 18**
- Add a summary showing spending and budget information -- **Completed in commit 20**
- Add filters, sorting, editing, and deleting expenses -- **Completed in commit 23**
- Create the budget panel with spending limits and progress bars -- **Completed in commit 25**
- Test the program and write the README -- **Seen in Final Commit**

## Changes from Diagram:

- **Filtering and totals moved into `ExpenseManager`.** 
- **Projection moved from `Budget` to `ExpenseManager`.** Projecting month-end spending needs the month's expenses, so it lives in `getProjectedSpending`.
- **`Budget` simplified.** `calculateRemaining()` was dropped (the GUI subtracts spent from the limit).
- **No HashMap.** Category limits are stored in two parallel `ArrayList`s (names and limits), since the level of complexity wasn't needed.
- **File formatting moved into `FileManager`.** `Expense` no longer has `toFileLine()` and `fromFileLine()`. `FileManager` writes and reads the lines, and `load` methods return the loaded data.
- **Added beyond the diagram:** month and year selector, editing expenses, category limits saved in `budget.txt`, input validation, skipping bad lines when loading, progress bars (the Schedule feature), and tests.

## Demo Video

[Project walkthrough](https://drive.google.com/file/d/1EGTqBub8fd1qAKOeqIU-0rC0aP390zUG/view?usp=sharing)

## Author

Vybhav Parthan, https://github.com/Vybhav26