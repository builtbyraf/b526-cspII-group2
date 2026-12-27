# Library Book Inventory and Borrowing Records Management System

## Manual Testing Checklist

**Repository:** `builtbyraf/b526-cspII-group2`  
**Group:** Group 2 — Joysis Tech Voc Inc. (B526)    
**Developers:** John Rafael Lirio, Jhim Deiniel Manalo, Henry Cerilla     
**QA & Documentation Team:** Lyzza Soto, Daniela Valdez, Ethel Jan Estaris    
**Database:** `library_inventory_db` (`localhost:3306`, user `root`, empty password)  
**Build / Commit:** `main`  
**Date Tested:** `YYYY-MM-DD`

### Status Legend

* `[ ]` Not Tested
* `[x]` Passed
* `[!]` Failed / Needs Fix

## 1. Startup, Clean Import & Database Connection

* [ ] Re-importing `database/library_inventory_db.sql` into a fresh database in phpMyAdmin succeeds with zero SQL errors
* [ ] All 6 tables exist with exact seeded counts:
  * [ ] `authors`: **26** active rows (IDs `1–10`, `12–27`)
  * [ ] `books`: **45** active rows (IDs `1–45`)
  * [ ] `categories`: **18** rows (**17** active, **1** archived: ID `7` `Reference`)
  * [ ] `borrow_records`: **4** rows (**1** `RETURNED` ID `1`, **3** active `BORROWED` IDs `2–4`)
  * [ ] `inventory_logs`: **51** rows (IDs `1–16`, `18–42`, `50–59`)
  * [ ] `users`: **4** active rows (1 `ADMIN`: `admin`, 3 `USER`: `rafael.lirio@library.local`, `jhim@example.com`, `daniela@gmail.com`)
* [ ] `DatabaseConfig.java` connects to `jdbc:mysql://localhost:3306/library_inventory_db` with `root` / `""`
* [ ] Launches cleanly to the `LIBRARY INVENTORY SYSTEM` Auth Menu when MySQL is running
* [ ] Prints `✖ Database connection failed:` and exits cleanly when MySQL is stopped

## 2. Authentication & Self-Registration (`App.java` / `UserServiceImpl.java`)

* [ ] `1. Login` with valid `ADMIN` account (`admin`) auto-displays `SUMMARY DASHBOARD` and opens `ADMIN (LIBRARIAN) DASHBOARD`
* [ ] `1. Login` with valid `USER` account opens `USER (BORROWER) DASHBOARD`
* [ ] Email login is case-insensitive and trims leading/trailing spaces
* [ ] Blank email or password prints `Validation Error: Email and password are required.` and does **not** consume a login attempt
* [ ] Invalid credentials show remaining attempts (`2 attempts remaining`, then `1 attempt remaining`)
* [ ] 3 failed attempts print `Too many failed login attempts. Please try again later.` and return to the Auth Menu
* [ ] Archived / inactive account cannot log in
* [ ] `2. Register` validates:
  * [ ] Full name required, max **100** chars
  * [ ] Email valid format (`EMAIL_REGEX`), max **100** chars
  * [ ] Duplicate active email prints `Validation Error: Email already exists.`
  * [ ] Duplicate archived email prints `Validation Error: Email already exists in archived users. Restore them instead.`
  * [ ] Password min **8** chars (trimmed)
* [ ] `2. Register` assigns the `USER` role automatically and hashes password with BCrypt
* [ ] Invalid menu numbers or non-numeric input show an error without crashing
* [ ] `0. Exit` prints `Goodbye!` and closes cleanly

## 3. User (Borrower) Dashboard (`App.java` / `BorrowRecordServiceImpl.java`)

* [ ] **1. Browse Catalog**
  * [ ] `1. View Active Books` displays all 45 active books with aligned columns
  * [ ] `2. View Available Books` excludes archived books and books with `AVAIL = 0`
  * [ ] `3. View Book Details & Stock` shows `AVAILABLE` / `UNAVAILABLE` accurately
  * [ ] Entering `0` cancels; negative ID, missing/archived ID, or non-numeric input shows an error
  * [ ] `0. Back` returns to the User Dashboard
* [ ] **2. Search / View Book Details**
  * [ ] Keyword search filters active books by title, author, or category
  * [ ] Blank or `0` skips ID inspection; valid ID displays book details & stock
  * [ ] Negative ID or non-numeric input shows an error
* [ ] **3. Borrow a Book**
  * [ ] Displays only available active books; entering `0` cancels; negative ID shows an error
  * [ ] Rejects archived books and books with `0` available copies
  * [ ] Rejects due date before today (`Due date cannot be before today`)
  * [ ] Blank due date defaults to **+7 days**; invalid date format re-prompts (`YYYY-MM-DD`)
  * [ ] `available_copies` decrements by `1` in both CLI and phpMyAdmin, `return_date` is `NULL`, and `BORROWED` (`-1`) logs to `inventory_logs`
* [ ] **4. View Currently Borrowed & Due**
  * [ ] Shows only the signed-in user's unreturned records (`BORROWED` / `OVERDUE`)
  * [ ] Past-due unreturned records display as `OVERDUE`
* [ ] **5. View My Borrow History**
  * [ ] Shows both active and `RETURNED` records belonging only to the signed-in user
* [ ] **6. Return a Borrowed Book**
  * [ ] Entering `0` cancels; negative ID shows an error
  * [ ] Entering another user's borrow record ID is blocked
  * [ ] Returning an already-`RETURNED` record is blocked
  * [ ] Rejects return date before `borrow_date`
  * [ ] Blank return date defaults to **today**; invalid date format re-prompts
  * [ ] Status updates to `RETURNED`, `return_date` is saved, `available_copies` increments by `1`, and `RETURNED` (`+1`) logs to `inventory_logs`
* [ ] **0. Logout** — prints `✔ Logging out...` and returns to the Auth Menu

## 4. Admin (Librarian) Dashboard (`App.java`)

* [ ] **7. View Summary Dashboard** — auto-displays on login, refreshes via `7`, and seeded counts match phpMyAdmin (`Active Books: 45`, `Active Borrows: 3`, `Active Users: 4`)
* [ ] **8. Browse Catalog & Book Details** — opens the shared `BROWSE CATALOG` submenu properly
* [ ] **0. Logout** — prints `✔ Logging out...` and returns to the Auth Menu

### 4.1 Books Management (`BookView.java` / `BookServiceImpl.java`)

* [ ] `1. Add Book` — selects active author & category (supports keyword filter / `'all'` / `0` to cancel), rejects blank title or > **150** chars, rejects `totalCopies < 1`, rejects duplicate `(title, author_id)` (`uq_books_title_author`), creates book & logs `ADDED` initial stock
* [ ] `2. View All Active Books` — displays all non-archived books with `AVAIL`, `TOTAL`, `STATUS`, `CREATED`, and `Total`
* [ ] `3. View All Archived Books` — displays archived books (or empty message)
* [ ] `4. Search Books` — rejects blank keyword; filters active books by title, author, or category
* [ ] `5. Find Book by ID` — displays matching book or `✖ Book not found.`
* [ ] `6. Update Book` — keeps current title/copies when left blank; allows changing author/category via `(y/n)`; blocks reducing `total_copies` below currently borrowed count; logs `ADDED`/`LOST` delta if total copies change
* [ ] `7. Adjust Stock` — rejects `0` change; rejects removing more than `available_copies`; logs `ADDED`/`LOST` with optional remarks (truncated to **255** chars)
* [ ] `8. Archive Book` — archives selected active book
* [ ] `9. Restore Book` — restores selected archived book
* [ ] `10. Delete Book` — asks `(y/n)` confirmation; `n` cancels; deleting book with borrow records or inventory logs triggers FK (`1451`) guard
* [ ] `0. Back` — returns to Admin Dashboard

### 4.2 Authors Management (`AuthorView.java` / `AuthorServiceImpl.java`)

* [ ] `1. Add Author` — rejects blank name or > **100** chars, bio > **1000** chars, or duplicate active/archived author name (case-insensitive)
* [ ] `2. View All Active Authors` — displays active authors with `NAME`, `BIO`, `STATUS`, `CREATED`, and `Total`
* [ ] `3. View All Archived Authors` — displays archived authors
* [ ] `4. Search Authors` — rejects blank keyword; filters active authors by name or bio
* [ ] `5. Find Author by ID` — displays author details or `✖ Author not found.`
* [ ] `6. Update Author` — Enter keeps current name/bio; entering `-` clears bio to `NULL` (`N/A`); blocks duplicate name
* [ ] `7. Archive Author` — archives selected active author (supports keyword filter / `'all'` / `0` to cancel)
* [ ] `8. Restore Author` — restores selected archived author
* [ ] `9. Delete Author` — asks `(y/n)` confirmation; `n` cancels; deleting author linked to books triggers FK (`1451`) guard
* [ ] `0. Back` — returns to Admin Dashboard

### 4.3 Categories Management (`CategoryView.java` / `CategoryServiceImpl.java`)

* [ ] `1. Add Category` — rejects blank name, > **50** chars, or duplicate active/archived name (`UNIQUE`)
* [ ] `2. View All Active Categories` — displays 17 active categories with `STATUS`, `CREATED`, and `Total`
* [ ] `3. View All Archived Categories` — displays archived category `Reference` (ID `7`)
* [ ] `4. Search Categories` — rejects blank keyword; filters active categories by name
* [ ] `5. Find Category by ID` — displays category details or `✖ Category not found.`
* [ ] `6. Update Category` — Enter keeps current name; rejects duplicate name
* [ ] `7. Archive Category` — archives selected active category
* [ ] `8. Restore Category` — restores `Reference` (ID `7`), then test re-archiving it
* [ ] `9. Delete Category` — asks `(y/n)` confirmation; `n` cancels; deleting category linked to books triggers FK (`1451`) guard
* [ ] `0. Back` — returns to Admin Dashboard

### 4.4 Users Management (`UserView.java` / `UserServiceImpl.java`)

* [ ] `1. Add User` — validates name (max 100), email format & uniqueness (max 100), password (min 8 chars), role (`ADMIN`/`USER`, blank defaults to `USER`)
* [ ] `2. View All Active Users` — displays active users with `ROLE`, `STATUS`, `CREATED`, and `Total`
* [ ] `3. View All Archived Users` — displays archived users
* [ ] `4. Search Users` — rejects blank keyword; filters active users by name or email
* [ ] `5. Find User by ID` — displays user details or `✖ User not found.`
* [ ] `6. Find User by Email` — finds user by email (case-insensitive) or shows `✖ User not found.`
* [ ] `7. Update User` — Enter keeps current name/email/role; blank password keeps existing BCrypt hash; non-blank password requires min **8** chars
* [ ] `8. Archive User` — archives selected active user
* [ ] `9. Restore User` — restores selected archived user
* [ ] `10. Delete User` — asks `(y/n)` confirmation; `n` cancels; deleting user with borrow records triggers FK (`1451`) guard
* [ ] **Anti-lockout guard** — blocks archiving, deleting, or demoting the last active `ADMIN`
* [ ] **Self-deactivation / role-change logout** — modifying, archiving, or demoting the currently signed-in `ADMIN` triggers `⚠ Your account was changed or deactivated. Logging out...`
* [ ] `0. Back` — returns to Admin Dashboard

### 4.5 Borrow Records Management (`BorrowRecordView.java` / `BorrowRecordServiceImpl.java`)

* [ ] `1. Issue Book to Borrower` — selects active `USER` borrower and available book; defaults due date to `+7 days`; rejects past due date; updates stock & logs `BORROWED` (`-1`)
* [ ] `2. Process Book Return` — selects active borrow record; defaults return date to today; rejects return date before `borrow_date`; restores stock & logs `RETURNED` (`+1`)
* [ ] `3. View Active Borrows` — displays unreturned records (`BORROWED` / `OVERDUE`)
* [ ] `4. View Overdue Borrows` — displays past-due unreturned records flagged as `OVERDUE`
* [ ] `5. View All Borrow Records` — displays active, overdue, and returned records
* [ ] `6. Search Borrow Records` — rejects blank keyword; filters by borrower, email, book title, or effective status
* [ ] `7. Find Record by ID` — displays record details or `✖ Borrow record not found.`
* [ ] `8. Update Due Date` — selects active record; Enter keeps current due date; rejects date before `borrow_date`; updates status to `OVERDUE` if new due date is in the past
* [ ] `9. Delete Returned Record` — lists only `RETURNED` records; asks `(y/n)` confirmation; `n` cancels
* [ ] `0. Back` — returns to Admin Dashboard

### 4.6 Inventory Logs (`InventoryLogView.java` / `InventoryLogServiceImpl.java` — Read-Only)

* [ ] `1. View All Logs` — displays `ID`, `BOOK`, `ACTION`, `QTY` (with `+` for additions), `REMARKS`, `LOGGED AT`, and `Total`
* [ ] `2. Search Logs` — rejects blank keyword; filters by book title, action, remarks, or exact book ID
* [ ] `3. Find Log by ID` — displays log details or `✖ Log not found.`
* [ ] Confirm **no Add, Update, or Delete options** exist in `INVENTORY LOGS MENU`
* [ ] `0. Back` — returns to Admin Dashboard

## 5. Data Integrity, Security & Console UI

* [ ] All accounts in `users` store **BCrypt hashes** (`$2a$10$...`), never plain text
* [ ] Stock integrity: `available_copies >= 0` and `available_copies <= total_copies` in phpMyAdmin
* [ ] Active and overdue loans store `return_date` as `NULL` in phpMyAdmin and display `N/A` in CLI
* [ ] Long titles, names, bios, emails, categories, and remarks truncate cleanly with `...` and borders align
* [ ] Book ID `11` (`El Filibusterismo`) spelling is accurate in `books` *(note: seeded log ID `14` remarks still says `"El Filibustrerimo"`)*

## 6. Notes / Bugs Found

| Item # | Module | Issue Description | Status |
| :--- | :--- | :--- | :--- |
| 1 | | | |
| 2 | | | |

## 7. QA Sign-Off

| Tester | Date Tested | Result (Pass / Issues Found) | Notes |
| :--- | :--- | :--- | :--- |
| Lyzza Soto | *YYYY-MM-DD* | Pending | |
| Daniela Valdez | *YYYY-MM-DD* | Pending | |
| Ethel Jan Estaris | *YYYY-MM-DD* | Pending | |
