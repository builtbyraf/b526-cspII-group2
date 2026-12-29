# Library Book Inventory and Borrowing Records Management System

A Java console-based CRUD and inventory management application with MySQL/JDBC integration built by **Group 2 — Joysis Tech Voc Inc. (B526)** for managing library books, authors, categories, borrowing records, inventory audit logs, and user accounts with role-based access (`ADMIN` and `USER`).

## Quick Start

1. Start **Apache** and **MySQL** in XAMPP, create `library_inventory_db`, and import `database/library_inventory_db.sql`.
2. Confirm `src/main/java/com/joysistvi/libraryinventory/config/DatabaseConfig.java` uses `jdbc:mysql://localhost:3306/library_inventory_db`, user `root`, and empty password (`""`).
3. Clone and compile with Maven (Java 17, UTF-8):

```bash
git clone https://github.com/builtbyraf/b526-cspII-group2.git
cd b526-cspII-group2
mvn compile
```

4. Run `com.joysistvi.libraryinventory.App` from IntelliJ IDEA (recommended), or run via classpath after packaging/resolving Maven dependencies (no `exec-maven-plugin` is configured in `pom.xml`).

## Diagrams & Documentation

- **Use Case Diagram:** [`docs/library_use_case_diagram.png`](docs/library_use_case_diagram.png)
- **Entity-Relationship Diagram:** [`docs/library_inventory_db_erd.png`](docs/library_inventory_db_erd.png)
- **Manual QA Checklist:** [`docs/TEST_CHECKLIST.md`](docs/TEST_CHECKLIST.md)
- * **Presentation Slides (PDF):** [`docs/[GRP2]Library_Book_Inventory_and_Borrowing_System_Presentation.pdf`](docs/%5BGRP2%5DLibrary_Book_Inventory_and_Borrowing_System_Presentation.pdf)
* **Presentation Slides (Editable PPTX):** [`docs/[GRP2]Library_Book_Inventory_and_Borrowing_System_Presentation.pptx`](docs/%5BGRP2%5DLibrary_Book_Inventory_and_Borrowing_System_Presentation.pptx)

## Features & Role Access

| Area | Borrower (`USER`) | Librarian / Admin (`ADMIN`) |
| --- | --- | --- |
| **Auth & Session** | Register account, log in (3-attempt limit, BCrypt + active check), log out | Log in (3-attempt limit, BCrypt + active check), auto summary dashboard, session re-check on exit from Users Management, log out |
| **Books** | Browse active/available books, search, view details & stock | Full CRUD, search, archive/restore, stock adjustments (`qtyChange` + optional remarks), audit logs |
| **Authors & Categories** | View via catalog context | Full CRUD (including bio clear `-` on authors), search, archive/restore, foreign-key (`1451`) delete guards |
| **Borrow Records** | Borrow available book (`+7`-day default due date), view active/overdue & history, return own book (today default) | Issue to active `USER` borrowers, process return, update due dates, view active/overdue/all records, delete `RETURNED` records |
| **Users & Logs** | Own session context | Full CRUD (blank password keeps existing hash on edit), email/role checks, last-active-`ADMIN` lockout guard, archive/restore, read-only CLI inventory logs |

## Tech Stack & Architecture

- **Stack:** Java 17 CLI, Apache Maven (`library-book-inventory-borrowing-system` `1.0-SNAPSHOT`), MySQL/MariaDB (`library_inventory_db`), `mysql-connector-j` (`8.4.0`), `jbcrypt` (`0.4`).
- **Layers:** `cliview` (console views), `config` (`DatabaseConfig.java`), `model` (entities), `repository` (`PreparedStatement` CRUD & stock helpers), `service` (interfaces + `*ServiceImpl` business rules), `ui` (`ConsoleGrid.java`), and `App.java` entry point.

```text
b526-cspII-group2/
├── database/
│   └── library_inventory_db.sql
├── docs/
│   ├── TEST_CHECKLIST.md
│   ├── library_inventory_db_erd.png
│   └── library_use_case_diagram.png
├── src/main/java/com/joysistvi/libraryinventory/
│   ├── cliview/
│   │   ├── AuthorView.java
│   │   ├── BookView.java
│   │   ├── BorrowRecordView.java
│   │   ├── CategoryView.java
│   │   ├── InventoryLogView.java
│   │   └── UserView.java
│   ├── config/
│   │   └── DatabaseConfig.java
│   ├── model/
│   │   ├── Author.java
│   │   ├── Book.java
│   │   ├── BorrowRecord.java
│   │   ├── Category.java
│   │   ├── InventoryLog.java
│   │   └── User.java
│   ├── repository/
│   │   ├── AuthorRepository.java
│   │   ├── BookRepository.java
│   │   ├── BorrowRecordRepository.java
│   │   ├── CategoryRepository.java
│   │   ├── InventoryLogRepository.java
│   │   └── UserRepository.java
│   ├── service/
│   │   ├── AuthorService.java
│   │   ├── AuthorServiceImpl.java
│   │   ├── BookService.java
│   │   ├── BookServiceImpl.java
│   │   ├── BorrowRecordService.java
│   │   ├── BorrowRecordServiceImpl.java
│   │   ├── CategoryService.java
│   │   ├── CategoryServiceImpl.java
│   │   ├── InventoryLogService.java
│   │   ├── InventoryLogServiceImpl.java
│   │   ├── UserService.java
│   │   └── UserServiceImpl.java
│   ├── ui/
│   │   └── ConsoleGrid.java
│   └── App.java
├── .gitignore
├── README.md
└── pom.xml
```

## Database Schema

| Table | Key Constraints | Notes |
| --- | --- | --- |
| `authors` | `PK(id)`, `full_name VARCHAR(100)`, `bio TEXT`, `is_archived` | Soft-deletable author profiles (uniqueness enforced in Java) |
| `categories` | `PK(id)`, `UNIQUE(name)`, `is_archived` | Soft-deletable book categories |
| `books` | `PK(id)`, `UNIQUE(title, author_id)`, `FK(author_id)`, `FK(category_id)` | Tracks `total_copies`, `available_copies`, `is_archived` |
| `users` | `PK(id)`, `UNIQUE(email)`, BCrypt `password_hash`, `role` | Role-based `ADMIN` and `USER` accounts |
| `borrow_records` | `PK(id)`, `FK(user_id)`, `FK(book_id)`, nullable `return_date`, `status` | Tracks borrowing, overdue state, and returns |
| `inventory_logs` | `PK(id)`, `FK(book_id)`, `action`, `quantity_change`, `remarks` | Append-only in CLI (`InventoryLogRepository` also retains CRUD methods) |

## Core Business Rules

- **Authentication & Sessions:** Login trims and lowercases emails, rejects blank credentials without burning an attempt, caps failures at 3 attempts, verifies BCrypt hashes (handling invalid hashes cleanly), and logs out an `ADMIN` upon exiting Users Management if their account was deleted, archived, or demoted.
- **Catalog & Uniqueness:** Enforces case-insensitive duplicate checks (including archived hints), `UNIQUE(name)`, `UNIQUE(title, author_id)`, and `UNIQUE(email)`; validates field limits (`100`/`1000` authors, `50` categories, `150` book titles, `100`/`100` user name/email, `255` remarks, min 8-char password).
- **Dates & Status:** Uses `YYYY-MM-DD`; borrowing defaults due date to `+7` days, returning defaults `return_date` to today, unreturned loans past `due_date` display as `OVERDUE` in lists (`updateDueDate()` persists `OVERDUE` to MySQL, or resets back to `BORROWED` when moved to today or later).
- **Stock, Rollbacks & Deletes:** Validates `ADDED`/`RETURNED` (`+`) and `BORROWED`/`LOST` (`-`) log deltas, applies compensating rollbacks on borrow/return SQL failures (book/borrow log write failures print a warning without rolling back), blocks deleting active borrows, guards `1451` foreign-key deletes with archive guidance, and blocks demoting, archiving, or deleting the last active `ADMIN`.

## Troubleshooting & Known Notes

- **Database connection failure:** Ensure XAMPP MySQL is running on `localhost:3306` and `library_inventory_db` has been imported before launching `App`.
- **Seeded `ADMIN` email format:** In the sample dump, the seeded admin uses `'admin'` as its login identifier. `loginUser()` accepts it (skips regex), though editing that admin via **Users Management** requires changing the email to a valid format (`EMAIL_REGEX`).
- **Transactions & audit logs:** Repository calls open per-operation connections rather than a shared multi-step transaction; service methods use compensating rollbacks on borrow/return errors. `InventoryLogRepository` retains `update`/`deleteById` methods, though the CLI exposes no edit/delete actions.
- **Summary counts:** `Active Users` on the summary dashboard includes both active `USER` and `ADMIN` accounts.

## Team — Group 2 (B526)

- **Developers:** John Rafael Lirio, Jhim Deiniel Manalo, Henry Cerilla
- **QA & Documentation:** Lyzza Soto, Daniela Valdez, Ethel Jan Estaris
