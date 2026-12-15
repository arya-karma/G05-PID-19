# NextStop — CLI Travel Itinerary, Budget & Packing Planner

**NextStop** is a multi-user Command-Line Interface (CLI) travel planning application built in Core Java and backed by a normalized **MySQL** relational database (`nextstop_db`). It allows users to securely register and sign in, plan multi-day trips under strict budget limits, schedule categorized day-wise activities, track packing checklists, sort itineraries, and analyze category-wise expenses.

---

## Project Details

* **Course:** Programming in Java (`25CSE0202`)
* **Team Members:**
  * **Arya Vishwakarma** (`2510990511`)
  * **Khushi Goel** (`2510990885`)
* **Tech Stack:** Core Java (OOP, Collections, JDBC, `java.security`), MySQL, MySQL Connector/J

---

## Key Features

* **Multi-User Authentication & Security:**
  * Sign Up and Sign In flows with passwords hashed using **SHA-256** (`java.security.MessageDigest`) before storage.
  * Per-user trip isolation backed by an in-memory `HashMap<String, Trip>` session cache.
* **Trip Management (CRUD):**
  * Create trips with unique Trip IDs, destinations, durations, and total budgets (`Rs.`).
  * View all saved trips with live remaining budget balances and delete trips cleanly (`ON DELETE CASCADE`).
* **Budget-Capped Activity Scheduling:**
  * Schedule day-wise activities across `TRANSPORT`, `STAY`, `FOOD`, `SIGHTSEEING`, and `OTHER` categories.
  * Enforces real-time budget limits and throws a custom `BudgetExceededException` if an activity exceeds the remaining balance.
* **Itinerary Sorting & Expense Analytics:**
  * Sort scheduled activities chronologically by day (`Comparator.comparingInt`) or by highest cost first (`Comparator.comparingDouble`).
  * Generates category-wise spending breakdowns and budget percentage shares using `EnumMap<ActivityCategory, Double>`.
* **Trip Packing Checklist:**
  * Add packing items with quantities and mark items as packed (`[X]`) or unpacked (`[ ]`) with persistent MySQL updates.

---

## Project Architecture (5-Package DAO Design)

```text
Nextstop_java/
├── src/
│   └── com/nextstop/
│       ├── model/                          # Domain Entities & OOP Hierarchy
│       │   ├── PlanItem.java               # Abstract base class
│       │   ├── ActivityCategory.java       # Enum for expense categories
│       │   ├── Activity.java               # Extends PlanItem (Inheritance & Polymorphism)
│       │   ├── PackingItem.java            # Packing checklist item entity
│       │   ├── Trip.java                   # Aggregate root (sorting & EnumMap analytics)
│       │   └── User.java                   # User account entity
│       ├── dao/                            # Data Access Objects (Parameterized JDBC)
│       │   ├── DBConnection.java           # Centralized JDBC connection factory
│       │   ├── UserDAO.java                # CRUD operations for `users`
│       │   ├── TripDAO.java                # CRUD operations for `trips`
│       │   ├── ActivityDAO.java            # CRUD operations for `activities`
│       │   └── PackingItemDAO.java         # CRUD & updates for `packing_items`
│       ├── exception/                      # Custom Checked Exceptions
│       │   ├── BudgetExceededException.java
│       │   └── InvalidTripDataException.java
│       ├── service/                        # Business Logic, Validation & Session Cache
│       │   └── NextStopService.java
│       └── NextStopApp.java                # CLI Presentation Layer & Menu Loop
├── lib/                                    # MySQL Connector/J (.jar)
├── bin/                                    # Compiled .class bytecode (ignored in Git)
├── .gitignore
└── README.md
