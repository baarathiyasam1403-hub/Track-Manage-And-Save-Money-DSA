# FinWise DSA — Java Edition
## Personal Finance Manager with Data Structures & Algorithms

Converted from the **FinWise** web app (`index.html`) to a full **Java DSA project**.

---

## 📁 Project Structure

```
FinWiseDSA/
└── src/main/java/com/finwise/
    ├── model/
    │   ├── Transaction.java      — Finance transaction entity
    │   ├── Budget.java           — Category budget entity
    │   ├── Goal.java             — Savings goal entity
    │   ├── DueReminder.java      — Bill/payment reminder entity
    │   └── SplitBill.java        — Bill-splitting entity
    │
    ├── ds/                       ← Custom DSA Implementations
    │   ├── TransactionLinkedList.java  — Doubly Linked List
    │   ├── UndoStack.java              — Array-based Stack
    │   ├── NotificationQueue.java      — Circular Queue
    │   └── CategoryBST.java            — Binary Search Tree
    │
    ├── util/
    │   └── SortingAlgorithms.java  — Merge, Quick, Bubble, Insertion Sort
    │                                   + Linear & Binary Search
    ├── service/
    │   └── FinanceService.java     — Business logic (uses all DSAs)
    │
    └── main/
        └── FinWiseApp.java         — Console UI entry point
```

---

## 🧮 DSA Mapping

| Web App Feature        | Java DSA                        | Complexity         |
|------------------------|----------------------------------|--------------------|
| Transaction Ledger     | **Doubly Linked List**           | O(1) add/remove    |
| Undo / Redo            | **Array-based Stack**            | O(1) push/pop      |
| Notifications / Alerts | **Circular Queue**               | O(1) enqueue/deq   |
| Category Spending      | **Binary Search Tree (BST)**     | O(log n) avg       |
| Budget Tracker         | **HashMap<String, Budget>**      | O(1) avg lookup    |
| Savings Goals          | **Min-Heap (PriorityQueue)**     | O(log n) insert    |
| Due Reminders          | **Min-Heap by Date**             | O(1) peek next     |
| Sort Transactions      | **Merge Sort** (stable)          | O(n log n)         |
| Sort by Category       | **Quick Sort** (in-place)        | O(n log n) avg     |
| Demo Sorting           | **Bubble / Insertion Sort**      | O(n²)              |
| Keyword Search         | **Linear Search**                | O(n)               |
| Amount Lookup          | **Binary Search**                | O(log n)           |

---

## ▶️ How to Compile and Run

### Using javac (no build tool needed)

```bash
# Navigate to src directory
cd FinWiseDSA/src/main/java

# Compile all files
find . -name "*.java" | xargs javac -d out

# Run
java -cp out com.finwise.main.FinWiseApp
```

### Using an IDE
- IntelliJ IDEA: Open the `FinWiseDSA` folder as a project, set source root to `src/main/java`, then run `FinWiseApp.java`
- Eclipse: Import as a Java project, same source root setup

---

## 💡 DSA Highlights

### Doubly Linked List (TransactionLinkedList)
- Bidirectional traversal: newest-first display uses forward traversal
- O(1) insert at head for each new transaction
- Supports `find(id)` and `delete(id)` in O(n)

### Stack (UndoStack)
- Array-based with bounded capacity (50 items)
- Supports ADD, DELETE, EDIT undo actions
- Auto-drops oldest when full (ring-buffer behaviour)

### Circular Queue (NotificationQueue)
- Fixed-capacity ring buffer with O(1) enqueue/dequeue
- Auto-drops oldest notification when at capacity
- Avoids array shifting unlike naive queue

### BST (CategoryBST)
- Stores category→totalSpent pairs
- In-order traversal produces alphabetically sorted report
- Demonstrates tree-based storage vs HashMap for educational value

### Min-Heaps (Java PriorityQueue)
- Goals: sorted by completion % → least complete surfaces first
- Due Reminders: sorted by date → next bill always at peek

### Sorting Algorithms
- **Merge Sort**: stable, O(n log n), used for date/amount sorting
- **Quick Sort**: in-place, O(n log n) avg, used for category
- **Bubble Sort**: O(n²) with early-exit, educational demo
- **Insertion Sort**: O(n) on nearly-sorted, used for incremental inserts

---

## 📦 Requirements
- Java 17+ (uses switch expressions and text blocks)
- No external dependencies
