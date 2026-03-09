package com.finwise.main;

import com.finwise.model.*;
import com.finwise.service.FinanceService;
import com.finwise.util.SortingAlgorithms.SortKey;
import com.finwise.util.SortingAlgorithms.Order;

import java.time.LocalDate;
import java.util.*;

/**
 * FinWise DSA — Console Application Entry Point
 *
 * Maps FinWise web app features to Java DSA structures:
 * ┌──────────────────────────┬─────────────────────────────────────┐
 * │  Feature (Web)           │  DSA (Java)                         │
 * ├──────────────────────────┼─────────────────────────────────────┤
 * │  Transaction Ledger      │  Doubly Linked List                 │
 * │  Undo                    │  Stack (Array-based)                │
 * │  Notifications / Alerts  │  Circular Queue                     │
 * │  Category Spending       │  Binary Search Tree (BST)           │
 * │  Budget Tracker          │  HashMap<String, Budget>            │
 * │  Savings Goals           │  PriorityQueue / Min-Heap           │
 * │  Due Reminders           │  PriorityQueue / Min-Heap           │
 * │  Sort Transactions       │  Merge Sort, Quick Sort             │
 * │  Search                  │  Linear Search, Binary Search       │
 * └──────────────────────────┴─────────────────────────────────────┘
 */
public class FinWiseApp {

    private static final FinanceService svc = new FinanceService();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        seedDemoData();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1  -> transactionMenu();
                case 2  -> budgetMenu();
                case 3  -> goalMenu();
                case 4  -> dueRemindersMenu();
                case 5  -> sortMenu();
                case 6  -> searchMenu();
                case 7  -> showDashboard();
                case 8  -> showNotifications();
                case 9  -> showCategoryReport();
                case 0  -> running = false;
                default -> System.out.println("  Invalid choice.");
            }
        }
        System.out.println("\n  👋 Goodbye! Keep tracking your finances.\n");
    }

    // ════════════════════════════════════════════════════════════════
    //  TRANSACTION MENU  →  Doubly Linked List + Stack
    // ════════════════════════════════════════════════════════════════
    private static void transactionMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n  ── Transactions (Doubly Linked List) ──────────────");
            System.out.println("  1. Add Transaction");
            System.out.println("  2. Delete Transaction");
            System.out.println("  3. View All Transactions");
            System.out.println("  4. Undo Last Action  (Stack)");
            System.out.println("  5. View Undo History (Stack)");
            System.out.println("  0. Back");
            int c = readInt("  > ");
            switch (c) {
                case 1 -> {
                    System.out.print("  Description : "); String desc = sc.nextLine().trim();
                    double amount   = readDouble("  Amount (₹)  : ");
                    System.out.print("  Category    : "); String cat = sc.nextLine().trim();
                    System.out.print("  Type (income/expense): "); String type = sc.nextLine().trim();
                    Transaction t = svc.addTransaction(desc, amount, cat, type);
                    System.out.println("  ✅ Added: " + t);
                }
                case 2 -> {
                    System.out.print("  Transaction ID to delete: "); String id = sc.nextLine().trim();
                    System.out.println(svc.deleteTransaction(id) ? "  ✅ Deleted." : "  ❌ Not found.");
                }
                case 3 -> {
                    List<Transaction> all = svc.getLedger().toList();
                    if (all.isEmpty()) { System.out.println("  (no transactions)"); break; }
                    System.out.println("\n  All Transactions (newest first):");
                    all.forEach(tx -> System.out.println("  " + tx));
                }
                case 4 -> System.out.println("  " + svc.undo());
                case 5 -> svc.getUndoStack().printHistory();
                case 0 -> back = true;
                default -> System.out.println("  Invalid.");
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    //  BUDGET MENU  →  HashMap
    // ════════════════════════════════════════════════════════════════
    private static void budgetMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n  ── Budgets (HashMap) ───────────────────────────────");
            System.out.println("  1. Set Budget for Category");
            System.out.println("  2. View All Budgets");
            System.out.println("  0. Back");
            int c = readInt("  > ");
            switch (c) {
                case 1 -> {
                    System.out.print("  Category : "); String cat = sc.nextLine().trim();
                    double lim = readDouble("  Limit (₹): ");
                    svc.setBudget(cat, lim);
                    System.out.println("  ✅ Budget set.");
                }
                case 2 -> {
                    Collection<Budget> budgets = svc.getAllBudgets();
                    if (budgets.isEmpty()) { System.out.println("  (no budgets)"); break; }
                    System.out.println("\n  Budgets:");
                    budgets.forEach(b -> System.out.println("  " + b));
                }
                case 0 -> back = true;
                default -> System.out.println("  Invalid.");
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    //  GOALS MENU  →  Min-Heap PriorityQueue
    // ════════════════════════════════════════════════════════════════
    private static void goalMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n  ── Savings Goals (Min-Heap) ───────────────────────");
            System.out.println("  1. Add New Goal");
            System.out.println("  2. Contribute to Goal");
            System.out.println("  3. View All Goals");
            System.out.println("  4. Most Urgent Goal (heap peek)");
            System.out.println("  0. Back");
            int c = readInt("  > ");
            switch (c) {
                case 1 -> {
                    System.out.print("  Goal name  : "); String name = sc.nextLine().trim();
                    double target = readDouble("  Target (₹) : ");
                    System.out.print("  Deadline (YYYY-MM): "); String dl = sc.nextLine().trim();
                    svc.addGoal(name, target, dl);
                    System.out.println("  ✅ Goal added.");
                }
                case 2 -> {
                    System.out.print("  Goal name  : "); String name = sc.nextLine().trim();
                    double amt = readDouble("  Amount (₹) : ");
                    System.out.println(svc.contributeToGoal(name, amt) ? "  ✅ Contributed!" : "  ❌ Goal not found.");
                }
                case 3 -> {
                    List<Goal> all = svc.getAllGoals();
                    if (all.isEmpty()) { System.out.println("  (no goals)"); break; }
                    System.out.println("\n  Goals (least complete first):");
                    all.forEach(g -> System.out.println("  " + g));
                }
                case 4 -> {
                    Goal g = svc.getMostUrgentGoal();
                    System.out.println(g == null ? "  (no goals)" : "  Most urgent: " + g);
                }
                case 0 -> back = true;
                default -> System.out.println("  Invalid.");
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    //  DUE REMINDERS  →  Min-Heap PriorityQueue by date
    // ════════════════════════════════════════════════════════════════
    private static void dueRemindersMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n  ── Due Reminders (Min-Heap by Date) ──────────────");
            System.out.println("  1. Add Reminder");
            System.out.println("  2. View All Reminders");
            System.out.println("  3. Next Due (heap peek)");
            System.out.println("  0. Back");
            int c = readInt("  > ");
            switch (c) {
                case 1 -> {
                    System.out.print("  Title      : "); String title = sc.nextLine().trim();
                    double amt = readDouble("  Amount (₹) : ");
                    System.out.print("  Due date (YYYY-MM-DD): "); String ds = sc.nextLine().trim();
                    svc.addDueReminder(title, amt, LocalDate.parse(ds));
                    System.out.println("  ✅ Reminder added.");
                }
                case 2 -> {
                    List<DueReminder> all = svc.getAllDueReminders();
                    if (all.isEmpty()) { System.out.println("  (no reminders)"); break; }
                    System.out.println("\n  Due Reminders (earliest first):");
                    all.forEach(r -> System.out.println("  " + r));
                }
                case 3 -> {
                    DueReminder r = svc.getNextDueReminder();
                    System.out.println(r == null ? "  (no reminders)" : "  Next due: " + r);
                }
                case 0 -> back = true;
                default -> System.out.println("  Invalid.");
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    //  SORT MENU  →  Merge Sort / Quick Sort / Bubble Sort
    // ════════════════════════════════════════════════════════════════
    private static void sortMenu() {
        System.out.println("\n  ── Sort Transactions ──────────────────────────────");
        System.out.println("  1. By Date      (Merge Sort — stable O(n log n))");
        System.out.println("  2. By Amount    (Merge Sort — stable O(n log n))");
        System.out.println("  3. By Category  (Quick Sort — O(n log n) avg)");
        System.out.println("  4. By Amount ↑  (Bubble Sort demo — O(n²))");
        int c = readInt("  > ");

        List<Transaction> result;
        String algo = "";
        switch (c) {
            case 1 -> { result = svc.getTransactionsSorted(SortKey.DATE, Order.DESC);     algo = "Merge Sort by Date ↓"; }
            case 2 -> { result = svc.getTransactionsSorted(SortKey.AMOUNT, Order.DESC);   algo = "Merge Sort by Amount ↓"; }
            case 3 -> { result = svc.getTransactionsSorted(SortKey.CATEGORY, Order.ASC);  algo = "Quick Sort by Category ↑"; }
            case 4 -> {
                List<Transaction> list = new ArrayList<>(svc.getLedger().toList());
                com.finwise.util.SortingAlgorithms.bubbleSort(list, SortKey.AMOUNT, Order.ASC);
                result = list; algo = "Bubble Sort by Amount ↑";
            }
            default -> { System.out.println("  Invalid."); return; }
        }

        System.out.println("\n  " + algo + " (" + result.size() + " records):");
        result.forEach(t -> System.out.println("  " + t));
    }

    // ════════════════════════════════════════════════════════════════
    //  SEARCH MENU  →  Linear + Binary Search
    // ════════════════════════════════════════════════════════════════
    private static void searchMenu() {
        System.out.println("\n  ── Search ─────────────────────────────────────────");
        System.out.println("  1. Keyword Search    (Linear Search — O(n))");
        System.out.println("  2. Amount Search     (Binary Search — O(log n))");
        int c = readInt("  > ");
        switch (c) {
            case 1 -> {
                System.out.print("  Keyword: "); String kw = sc.nextLine().trim();
                List<Transaction> r = svc.searchTransactions(kw);
                System.out.println("  Found " + r.size() + " result(s):");
                r.forEach(t -> System.out.println("  " + t));
            }
            case 2 -> {
                double amt = readDouble("  Amount (₹): ");
                int idx = svc.binarySearchAmount(amt);
                System.out.println(idx >= 0 ? "  Found at sorted index: " + idx : "  No exact match.");
            }
            default -> System.out.println("  Invalid.");
        }
    }

    // ════════════════════════════════════════════════════════════════
    //  DASHBOARD  →  Aggregation over Linked List
    // ════════════════════════════════════════════════════════════════
    private static void showDashboard() {
        System.out.println("\n  ╔════════════════════════════════════════╗");
        System.out.printf("  ║  💰 Balance       ₹%12.2f         ║%n", svc.getBalance());
        System.out.printf("  ║  📈 Total Income  ₹%12.2f         ║%n", svc.getTotalIncome());
        System.out.printf("  ║  📉 Total Expense ₹%12.2f         ║%n", svc.getTotalExpenses());
        System.out.printf("  ║  📋 Transactions  %15d         ║%n", svc.getLedger().size());
        System.out.printf("  ║  🎯 Goals         %15d         ║%n", svc.getAllGoals().size());
        System.out.printf("  ║  🔔 Notifications %15d         ║%n", svc.getNotifications().size());
        System.out.println("  ╚════════════════════════════════════════╝");
    }

    // ════════════════════════════════════════════════════════════════
    //  NOTIFICATIONS  →  Circular Queue
    // ════════════════════════════════════════════════════════════════
    private static void showNotifications() {
        System.out.println("\n  ── Notifications (Circular Queue) ─────────────────");
        svc.getNotifications().printAll();
    }

    // ════════════════════════════════════════════════════════════════
    //  CATEGORY REPORT  →  BST In-order Traversal
    // ════════════════════════════════════════════════════════════════
    private static void showCategoryReport() {
        System.out.println("\n  ── Category Report (BST In-Order Traversal) ────────");
        svc.getCategoryTree().printReport();
    }

    // ════════════════════════════════════════════════════════════════
    //  SEED DATA
    // ════════════════════════════════════════════════════════════════
    private static void seedDemoData() {
        // Transactions
        svc.addTransaction("Salary",          50000, "Income",      "income");
        svc.addTransaction("Freelance",        8000, "Income",      "income");
        svc.addTransaction("Rent",            15000, "Housing",     "expense");
        svc.addTransaction("Groceries",        3500, "Food",        "expense");
        svc.addTransaction("Netflix",           649, "Entertainment","expense");
        svc.addTransaction("Electricity Bill", 1200, "Utilities",   "expense");
        svc.addTransaction("Gym Membership",   1500, "Health",      "expense");
        svc.addTransaction("Online Course",    2999, "Education",   "expense");
        svc.addTransaction("Dining Out",       1800, "Food",        "expense");
        svc.addTransaction("Petrol",            800, "Transport",   "expense");

        // Budgets
        svc.setBudget("Food",        5000);
        svc.setBudget("Housing",    16000);
        svc.setBudget("Entertainment", 1000);
        svc.setBudget("Health",      2000);
        svc.setBudget("Education",   3000);

        // Goals
        svc.addGoal("Emergency Fund", 100000, "2025-12");
        svc.addGoal("New Laptop",      60000, "2025-06");
        svc.addGoal("Vacation Fund",   30000, "2025-08");
        svc.contributeToGoal("New Laptop",     25000);
        svc.contributeToGoal("Emergency Fund", 10000);

        // Due Reminders
        LocalDate now = LocalDate.now();
        svc.addDueReminder("Credit Card Bill", 8500, now.plusDays(5));
        svc.addDueReminder("Internet Bill",     999, now.plusDays(2));
        svc.addDueReminder("Insurance Premium", 3200, now.plusDays(15));

        System.out.println("  ✅ Demo data loaded.\n");
    }

    // ════════════════════════════════════════════════════════════════
    //  UI HELPERS
    // ════════════════════════════════════════════════════════════════
    private static void printBanner() {
        System.out.println("""
                
                ╔══════════════════════════════════════════════════════╗
                ║          💼  F I N W I S E  —  D S A  Edition       ║
                ║          Personal Finance Manager in Java            ║
                ╠══════════════════════════════════════════════════════╣
                ║  DSA Structures Used:                                ║
                ║   • Doubly Linked List  — Transaction Ledger         ║
                ║   • Stack (Array)       — Undo History               ║
                ║   • Circular Queue      — Notifications              ║
                ║   • Binary Search Tree  — Category Spending          ║
                ║   • HashMap             — Budget Tracking            ║
                ║   • Min-Heap (PQ)       — Goals & Due Reminders      ║
                ║   • Merge / Quick Sort  — Transaction Sorting        ║
                ║   • Linear / Binary Search — Transaction Search      ║
                ╚══════════════════════════════════════════════════════╝
                """);
    }

    private static void printMainMenu() {
        System.out.println("""
                
                  ── Main Menu ───────────────────────────────────────
                  1. Transactions   (Doubly Linked List + Stack)
                  2. Budgets        (HashMap)
                  3. Savings Goals  (Min-Heap)
                  4. Due Reminders  (Min-Heap by Date)
                  5. Sort Transactions  (Merge / Quick / Bubble Sort)
                  6. Search         (Linear / Binary Search)
                  7. Dashboard Summary
                  8. Notifications  (Circular Queue)
                  9. Category Report (BST)
                  0. Exit
                """);
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        try { int v = Integer.parseInt(sc.nextLine().trim()); return v; }
        catch (NumberFormatException e) { return -1; }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Double.parseDouble(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  Please enter a valid number."); }
        }
    }
}
