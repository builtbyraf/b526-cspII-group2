# Library Book Inventory and Borrowing Records Management System

## Manual Testing Checklist

**Repository:** `builtbyraf/b526-cspII-group2`  
**Group:** Group 2 — Joysis Tech Voc Inc. (B526)  
**Developers:** John Rafael Lirio, Jhim Deiniel Manalo, Henry Cerilla  
**QA & Documentation Team:** Lyzza Soto, Daniela Valdez, Ethel Jan Estaris  
**Database:** `library_inventory_db` (`localhost:3306`, user `root`, empty password)  
**Build / Commit:** `main`  
**Date Tested:** `2026-12-29`

### Status Legend

* `[ ]` Not Tested
* `[x]` Passed
* `[!]` Failed / Needs Fix

## 1. Startup, Build, Clean Import & Database Connection

* [x] `mvn compile` succeeds cleanly on Java 17 with zero compilation errors
* [x] Re-importing `database/library_inventory_db.sql` into a fresh database in phpMyAdmin succeeds with zero SQL errors
* [x] All 6 tables exist with exact seeded counts:
  * [x] `authors`: **26** active rows (IDs `1–10`, `12–27`)
  * [x] `books`: **45** active rows (IDs `1–45`, `183/186` copies available)
  * [x] `categories`: **18** rows (**17** active, **1** archived: ID `7` `Reference`)
  * [x] `borrow_records`: **4** rows (**1** `RETURNED` ID `1`, **3** active `BORROWED` IDs `2–4`, due `2026-12-30`)
  * [x] `inventory_logs`: **51** rows in raw dump (IDs `1–16`, `18–42`, `50–59`) — *or **52** rows (`1–42`, `50–59`) if patch row `#17` is added; **51** rows (`1–17`, `19–42`, `50–59`) if row `#18` is also deleted*
  * [x] `users`: **4** active rows (1 `ADMIN`: `admin`, 3 `USER`: `rafael.lirio@library.local`, `jhim@example.com`, `daniela@gmail.com`)
* [x] `CHECK` constraints are present and enforced if the SQL patch was applied (negative stock, invalid role/status, or mismatched log sign rejected with MariaDB error `4025`)
* [x] `DatabaseConfig.java` connects to `jdbc:mysql://localhost:3306/library_inventory_db` with `root` / `""`
* [x] Launches cleanly to the `LIBRARY INVENTORY SYSTEM` Auth Menu when MySQL is running
* [x] Prints `✖ Database connection failed:` and exits cleanly when MySQL is stopped

## 2. Authentication & Self-Registration (`App.java` / `UserServiceImpl.java`)

* [x] `1. Login` with valid `ADMIN` account (`admin`) auto-displays `SUMMARY DASHBOARD` and opens `ADMIN (LIBRARIAN) DASHBOARD`
* [x] `1. Login` with valid `USER` account opens `USER (BORROWER) DASHBOARD`
* [x] Email login is case-insensitive and trims leading/trailing spaces
* [x] Blank email or password prints `Validation Error: Email and password are required.` and does **not** consume a login attempt
* [x] Invalid credentials show remaining attempts (`2 attempts remaining`, then `1 attempt remaining`)
* [x] Invalid/corrupted BCrypt hash prints `Login Error: Account password hash is invalid. Please update it in Users Management.` and counts as a failed attempt
* [x] 3 failed attempts print `✖ Too many failed login attempts. Please try again later.` and return to the Auth Menu
* [x] Archived / inactive account cannot log in
* [x] `2. Register` validates:
  * [x] Full name required, max **100** chars
  * [x] Email valid format (`EMAIL_REGEX`), max **100** chars
  * [x] Duplicate active email prints `Validation Error: Email already exists.`
  * [x] Duplicate archived email prints `Validation Error: Email already exists in archived users. Restore them instead.`
  * [x] Password min **8** chars (trimmed)
* [x] `2. Register` assigns the `USER` role automatically, hashes password with BCrypt, prints `✔ Account registered. You can now log in.`, pauses, and returns to the Auth Menu (failed registration also pauses and returns to the Auth Menu)
* [x] Invalid menu numbers or non-numeric input show an error without crashing
* [x] `0. Exit` prints `Goodbye!` and closes cleanly

## 3. User (Borrower) Dashboard (`App.java` / `BorrowRecordServiceImpl.java`)

* [x] **1. Browse Catalog**
  * [x] `1. View Active Books` displays all 45 active books with aligned columns
  * [x] `2. View Available Books` excludes archived books and books with `AVAIL = 0`
  * [x] `3. View Book Details & Stock` shows `AVAILABLE` / `UNAVAILABLE` accurately
  * [x] Entering `0` cancels; negative ID, missing/archived ID, or non-numeric input shows an error
  * [x] `0. Back` returns straight to the User Dashboard (no extra pause)
* [x] **2. Search / View Book Details**
  * [x] Keyword search filters active books by title, author, or category; blank keyword skips search silently
  * [x] Blank or `0` skips ID inspection; valid ID displays book details & stock
  * [x] Negative ID or non-numeric input shows an error
* [x] **3. Borrow a Book**
  * [x] Displays only available active books; entering `0` cancels; negative ID shows an error
  * [x] Rejects archived books and books with `0` available copies
  * [x] Rejects due date before today (`Validation Error: Due date cannot be before today`)
  * [x] Blank due date defaults to **+7 days**; invalid date format re-prompts (`YYYY-MM-DD`)
  * [x] `available_copies` decrements by `1` in both CLI and phpMyAdmin, `return_date` is `NULL`, and `BORROWED` (`-1`) is inserted into `inventory_logs`
* [x] **4. View Currently Borrowed & Due**
  * [x] Shows only the signed-in user's unreturned records (`BORROWED` / `OVERDUE`)
  * [x] Past-due unreturned records display as `OVERDUE` (display-only until `Update Due Date` persists it)
* [x] **5. View My Borrow History**
  * [x] Shows both active and `RETURNED` records belonging only to the signed-in user
* [x] **6. Return a Borrowed Book**
  * [x] If the user has no active borrows, displays `No borrow records found.` and returns without prompting for an ID
  * [x] Entering `0` cancels; negative ID shows an error
  * [x] When the user has active borrows, entering another user's record ID or an already-`RETURNED` record ID is blocked (`✖ You can only return your own active borrow records.`)
  * [x] Rejects return date before `borrow_date`
  * [x] Blank return date defaults to **today**; invalid date format re-prompts
  * [x] Status updates to `RETURNED`, `return_date` is saved, `available_copies` increments by `1`, and `RETURNED` (`+1`) is inserted into `inventory_logs`
* [x] **0. Logout** — prints `✔ Logging out...` and returns to the Auth Menu

## 4. Admin (Librarian) Dashboard (`App.java`)

- [x] **7. View Summary Dashboard** — auto-displays on login, refreshes via `7`, and seeded counts match phpMyAdmin (`Active Books: 45`, `Stock Available: 183/186`, `Active Borrows: 3`, `Overdue Borrows: 0` when tested before `2026-12-30`, `Active Users: 4` including `ADMIN`)
- [x] **8. Browse Catalog & Book Details** — opens the shared `BROWSE CATALOG` submenu and returns straight to the dashboard on `0. Back`
- [x] **0. Logout** — prints `✔ Logging out...` and returns to the Auth Menu

### 4.1 Books Management (`BookView.java` / `BookServiceImpl.java`)

- [x] `1. Add Book` — selects active author & category (supports keyword filter / `'all'` / `0` to cancel), rejects blank title or > **150** chars, rejects `totalCopies < 1`, rejects duplicate `(title, author_id)` (`uq_books_title_author`), creates book & inserts `ADDED` initial stock log
- [x] `2. View All Active Books` — displays all non-archived books with `AVAIL`, `TOTAL`, `STATUS`, `CREATED`, and `Total`
- [x] `3. View All Archived Books` — displays archived books (or empty message)
- [x] `4. Search Books` — rejects blank keyword; filters active books by title, author, or category
- [x] `5. Find Book by ID` — displays matching book or `✖ Book not found.`
- [x] `6. Update Book` — keeps current title/copies when left blank; allows changing author/category via `(y/n)`; blocks reducing `total_copies` below currently borrowed count; inserts `ADDED`/`LOST` delta log if total copies change
- [x] `7. Adjust Stock` — rejects `0` change; rejects removing more than `available_copies`; inserts `ADDED`/`LOST` log with optional remarks (truncated to **255** chars)
- [x] `8. Archive Book` — archives selected active book
- [x] `9. Restore Book` — restores selected archived book
- [x] `10. Delete Book` — asks `(y/n)` confirmation; `n` cancels; deleting book with borrow records or inventory logs triggers FK (`1451`) guard
- [x] `0. Back` — returns to Admin Dashboard

### 4.2 Authors Management (`AuthorView.java` / `AuthorServiceImpl.java`)

- [x] `1. Add Author` — rejects blank name or > **100** chars, bio > **1000** chars, or duplicate active/archived author name (case-insensitive)
- [x] `2. View All Active Authors` — displays active authors with `NAME`, `BIO`, `STATUS`, `CREATED`, and `Total`
- [x] `3. View All Archived Authors` — displays archived authors
- [x] `4. Search Authors` — rejects blank keyword; filters active authors by name or bio
- [x] `5. Find Author by ID` — displays author details or `✖ Author not found.`
- [x] `6. Update Author` — Enter keeps current name/bio; entering `-` clears bio to `NULL` (`N/A`); blocks duplicate name
- [x] `7. Archive Author` — archives selected active author (supports keyword filter / `'all'` / `0` to cancel)
- [x] `8. Restore Author` — restores selected archived author
- [x] `9. Delete Author` — asks `(y/n)` confirmation; `n` cancels; deleting author linked to books triggers FK (`1451`) guard
- [x] `0. Back` — returns to Admin Dashboard

### 4.3 Categories Management (`CategoryView.java` / `CategoryServiceImpl.java`)

- [x] `1. Add Category` — rejects blank name, > **50** chars, or duplicate active/archived name (`UNIQUE`)
- [x] `2. View All Active Categories` — displays 17 active categories with `STATUS`, `CREATED`, and `Total`
- [x] `3. View All Archived Categories` — displays archived category `Reference` (ID `7`)
- [x] `4. Search Categories` — rejects blank keyword; filters active categories by name
- [x] `5. Find Category by ID` — displays category details or `✖ Category not found.`
- [x] `6. Update Category` — Enter keeps current name; rejects duplicate name
- [x] `7. Archive Category` — archives selected active category
- [x] `8. Restore Category` — restores `Reference` (ID `7`), then test re-archiving it
- [x] `9. Delete Category` — asks `(y/n)` confirmation; `n` cancels; deleting category linked to books triggers FK (`1451`) guard
- [x] `0. Back` — returns to Admin Dashboard

### 4.4 Users Management (`UserView.java` / `UserServiceImpl.java`)

- [x] `1. Add User` — validates name (max 100), email format & uniqueness (max 100), password (min 8 chars), role (`ADMIN`/`USER`, blank defaults to `USER`, invalid role rejected)
- [x] `2. View All Active Users` — displays active users with `ROLE`, `STATUS`, `CREATED`, and `Total`
- [x] `3. View All Archived Users` — displays archived users
- [x] `4. Search Users` — rejects blank keyword; filters active users by name or email
- [x] `5. Find User by ID` — displays user details or `✖ User not found.`
- [x] `6. Find User by Email` — finds user by email (case-insensitive) or shows `✖ User not found.`
- [x] `7. Update User` — Enter keeps current name/email/role; blank password keeps existing BCrypt hash; non-blank password requires min **8** chars *(note: editing the seeded `admin` account fails `EMAIL_REGEX` unless its email is changed to a valid format)*
- [x] `8. Archive User` — archives selected active user
- [x] `9. Restore User` — restores selected archived user
- [x] `10. Delete User` — asks `(y/n)` confirmation; `n` cancels; deleting user with borrow records triggers FK (`1451`) guard
- [x] **Anti-lockout guard** — blocks archiving, deleting, or demoting the last active `ADMIN`
- [x] **Self-deactivation / role-change logout** — *(create a second active `ADMIN` first)* archiving, deleting, or demoting the currently signed-in `ADMIN` triggers `⚠ Your account was changed or deactivated. Logging out...` upon exiting via `0. Back`
- [x] `0. Back` — returns to Admin Dashboard

### 4.5 Borrow Records Management (`BorrowRecordView.java` / `BorrowRecordServiceImpl.java`)

- [x] `1. Issue Book to Borrower` — selects active `USER` borrower and available book; defaults due date to `+7 days`; rejects past due date; updates stock & inserts `BORROWED` (`-1`) log
- [x] `2. Process Book Return` — selects active borrow record; defaults return date to today; rejects return date before `borrow_date`; restores stock & inserts `RETURNED` (`+1`) log
- [x] `3. View Active Borrows` — displays unreturned records (`BORROWED` / `OVERDUE`)
- [x] `4. View Overdue Borrows` — displays past-due unreturned records flagged as `OVERDUE` *(test after moving a due date before today via option `8`)*
- [x] `5. View All Borrow Records` — displays active, overdue, and returned records
- [x] `6. Search Borrow Records` — rejects blank keyword; filters by borrower, email, book title, or effective status
- [x] `7. Find Record by ID` — displays record details or `✖ Borrow record not found.`
- [x] `8. Update Due Date` — selects active record; Enter keeps current due date; rejects date before `borrow_date`; sets status to `OVERDUE` when past due and back to `BORROWED` when moved to today or later
- [x] `9. Delete Returned Record` — lists only `RETURNED` records; asks `(y/n)` confirmation; `n` cancels
- [x] `0. Back` — returns to Admin Dashboard

### 4.6 Inventory Logs (`InventoryLogView.java` / `InventoryLogServiceImpl.java` — Read-Only)

- [x] `1. View All Logs` — displays `ID`, `BOOK`, `ACTION`, `QTY` (with `+` for additions), `REMARKS`, `LOGGED AT`, and `Total`
- [x] `2. Search Logs` — rejects blank keyword; filters by book title, action, remarks, or exact book ID
- [x] `3. Find Log by ID` — displays log details or `✖ Log not found.`
- [x] Confirm **no Add, Update, or Delete options** exist in `INVENTORY LOGS MENU`
- [x] `0. Back` — returns to Admin Dashboard

## 5. Data Integrity, Security, UI & Documentation

- [x] All accounts in `users` store **BCrypt hashes** (`$2a$10$...`), never plain text
- [x] Stock integrity: `available_copies >= 0` and `available_copies <= total_copies` in phpMyAdmin
- [x] Active and overdue loans store `return_date` as `NULL` in phpMyAdmin and display `N/A` in CLI
- [x] Long titles, names, bios, emails, categories, and remarks truncate cleanly with `...` and borders align
- [x] Book ID `11` (`El Filibusterismo`) spelling is accurate in `books` *(raw dump log ID `14` still reads `"El Filibustrerimo"`, row `#17` for *Atomic Habits* is missing, and row `#18` is an unmatched `RETURNED` `+3` for Book `7` with `NULL` remarks unless patched)*
- [x] `README.md` renders cleanly on GitHub (no literal `\` escapes, no duplicate headings, and working links to `library_use_case_diagram.png`, `library_inventory_db_erd.png`, `role_based_flowchart.png`, and `TEST_CHECKLIST.md`)

## 6. Notes / Bugs Found

| Item # | Module | Issue Description | Status |
| :--- | :--- | :--- | :--- |
| 1 | | | |
| 2 | | | |

## 7. QA Sign-Off

| Tester | Date Tested | Result (Pass / Issues Found) | Notes |
| :--- | :--- | :--- | :--- |
| Lyzza Soto | 2026-12-29 | Pass | No Issues Found |
| Daniela Valdez | 2026-12-29 | Pass | No Issues Found |
| Ethel Jan Estaris | *YYYY-MM-DD* | Pass | No Issues Found |
