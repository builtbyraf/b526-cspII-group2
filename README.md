# Library Book Inventory and Borrowing Records Management System

A Java console-based CRUD and inventory management application with MySQL/JDBC integration built by **Group 2 — Joysis Tech Voc Inc. (B526)** for managing library books, authors, categories, borrowing records, inventory audit logs, and user accounts with role-based access (`ADMIN` and `USER`).

> \*\*Status:\*\* Ready for QA sign-off — complete verification notes and tester dates in `docs/TEST\_CHECKLIST.md` before final submission.

## Quick Start

1. Start **Apache** and **MySQL** in XAMPP, create `library\_inventory\_db`, and import `database/library\_inventory\_db.sql`.
2. Confirm `src/main/java/com/joysistvi/libraryinventory/config/DatabaseConfig.java` uses `jdbc:mysql://localhost:3306/library\_inventory\_db`, user `root`, and empty password (`""`).
3. Clone and compile with Maven (Java 17, UTF-8):

```bash
   git clone https://github.com/builtbyraf/b526-cspII-group2.git
   cd b526-cspII-group2
   mvn compile
   ```

4. Run `com.joysistvi.libraryinventory.App` from IntelliJ IDEA (recommended), or run via classpath after packaging/resolving Maven dependencies (no `exec-maven-plugin` is configured in `pom.xml`).

## Diagrams \& Documentation

* **Use Case Diagram:** `docs/library\_use\_case\_diagram.png`
* **Entity-Relationship Diagram:** `docs/library\_inventory\_db\_erd.png`
* **Manual QA Checklist:** [`docs/TEST\_CHECKLIST.md`](docs/TEST_CHECKLIST.md)

## Features \& Role Access

|Area|Borrower (`USER`)|Librarian / Admin (`ADMIN`)|
|-|-|-|
|**Auth \& Session**|Register account, log in (3-attempt limit, BCrypt + active check), log out|Log in (3-attempt limit, BCrypt + active check), auto summary dashboard, session re-check after user edits, log out|
|**Books**|Browse active/available books, search, view details \& stock|Full CRUD, search, archive/restore, stock adjustments (`qtyChange` + optional remarks), audit logs|
|**Authors \& Categories**|View via catalog context|Full CRUD (including bio clear `-` on authors), search, archive/restore, foreign-key (`1451`) delete guards|
|**Borrow Records**|Borrow available book (`+7`-day default due date), view active/overdue \& history, return own book (today default)|Issue to active `USER` borrowers, process return, update due dates, view active/overdue/all records, delete `RETURNED` records|
|**Users \& Logs**|Own session context|Full CRUD (blank password keeps existing hash on edit), email/role checks, last-active-`ADMIN` lockout guard, archive/restore, read-only CLI inventory logs|

## Tech Stack \& Architecture

* **Stack:** Java 17 CLI, Apache Maven (`library-book-inventory-borrowing-system` `1.0-SNAPSHOT`), MySQL/MariaDB (`library\_inventory\_db`), `mysql-connector-j` (`8.4.0`), `jbcrypt` (`0.4`).
* **Layers:** `cliview` (console views), `config` (`DatabaseConfig.java`), `model` (entities), `repository` (`PreparedStatement` CRUD \& stock helpers), `service` (interfaces + `\*ServiceImpl` business rules), `ui` (`ConsoleGrid.java`), and `App.java` entry point.

```text
b526-cspII-group2/
├── database/
│   └── library\_inventory\_db.sql
├── docs/
│   ├── TEST\_CHECKLIST.md
│   ├── library\_inventory\_db\_erd.png
│   └── library\_use\_case\_diagram.jpg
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

|Table|Key Constraints|Notes|
|-|-|-|
|`authors`|`PK(id)`, `full\_name VARCHAR(100)`, `bio TEXT`, `is\_archived`|Soft-deletable author profiles|
|`categories`|`PK(id)`, `UNIQUE(name)`, `is\_archived`|Soft-deletable book categories|
|`books`|`PK(id)`, `UNIQUE(title, author\_id)`, `FK(author\_id)`, `FK(category\_id)`|Tracks `total\_copies`, `available\_copies`, `is\_archived`|
|`users`|`PK(id)`, `UNIQUE(email)`, BCrypt `password\_hash`, `role`|Role-based `ADMIN` and `USER` accounts|
|`borrow\_records`|`PK(id)`, `FK(user\_id)`, `FK(book\_id)`, nullable `return\_date`, `status`|Tracks borrowing, overdue state, and returns|
|`inventory\_logs`|`PK(id)`, `FK(book\_id)`, `action`, `quantity\_change`, `remarks`|Append-only in CLI (`InventoryLogRepository` also includes CRUD methods)|

## Core Business Rules

* **Authentication \& Sessions:** Login trims and lowercases emails, rejects blank credentials without burning an attempt, caps failures at 3 attempts, verifies BCrypt hashes with invalid-hash handling, and logs out an `ADMIN` if their account is archived, deactivated, or demoted.
* **Catalog \& Uniqueness:** Enforces case-insensitive duplicate checks (including archived hints), `UNIQUE(name)`, `UNIQUE(title, author\_id)`, and `UNIQUE(email)`; validates field limits (`100`/`1000` authors, `50` categories, `150` book titles, `100`/`100` user name/email, `255` remarks, min 8-char password).
* **Dates \& Status:** Uses `YYYY-MM-DD`; borrowing defaults due date to `+7` days, returning defaults `return\_date` to today, and unreturned loans past `due\_date` render as `OVERDUE`.
* **Stock, Rollbacks \& Deletes:** Validates `ADDED`/`RETURNED` (`+`) and `BORROWED`/`LOST` (`-`) log deltas, applies compensating rollbacks on borrow/return failures (while book log writes warn on failure), blocks deleting active borrows, guards `1451` foreign-key deletes with archive guidance, and blocks demoting, archiving, or deleting the last active `ADMIN`.

## Troubleshooting \& Known Notes

* **Database connection failure:** Ensure XAMPP MySQL is running on `localhost:3306` and `library\_inventory\_db` has been imported before launching `App`.
* **Transactions \& audit logs:** Repository calls open per-operation connections rather than a shared multi-step transaction; service methods use compensating rollbacks on borrow/return errors. `InventoryLogRepository` retains `update`/`deleteById` methods, though the CLI exposes no edit/delete actions.
* **Seeded dump note:** Track any minor SQL dump discrepancies (such as the seeded log remarks note in `docs/TEST\_CHECKLIST.md`) during final QA sign-off.

## Team — Group 2 (B526)

* **Developers:** John Rafael Lirio, Jhim Deiniel Manalo, Henry Cerillas
* **QA \& Documentation:** Lyzza Soto, Daniela Valdez, Ethel Jan Estaris

