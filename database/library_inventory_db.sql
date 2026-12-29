-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 29, 2026 at 03:47 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `library_inventory_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `authors`
--

CREATE TABLE `authors` (
  `id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `bio` text DEFAULT NULL,
  `is_archived` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `authors`
--

INSERT INTO `authors` (`id`, `full_name`, `bio`, `is_archived`, `created_at`) VALUES
(1, 'Jose Rizal', 'Filipino nationalist, novelist, and polymath.', 0, '2026-12-23 05:53:46'),
(2, 'Ambeth Ocampo', 'Filipino historian, academic, and journalist.', 0, '2026-12-23 05:53:46'),
(3, 'J.K. Rowling', 'British author of the Harry Potter fantasy series.', 0, '2026-12-23 05:53:46'),
(4, 'George Orwell', 'English novelist and essayist known for 1984 and Animal Farm.', 0, '2026-12-23 05:53:46'),
(5, 'Harper Lee', 'American novelist known for To Kill a Mockingbird.', 0, '2026-12-23 05:53:46'),
(6, 'Robert C. Martin', 'American software engineer and author of Clean Code.', 0, '2026-12-23 05:53:46'),
(7, 'Herbert Schildt', 'American author known for programming books on Java and C++.', 0, '2026-12-23 05:53:46'),
(8, 'Carl Sagan', 'American astronomer, astrophysicist, and science communicator.', 0, '2026-12-23 05:53:46'),
(9, 'Anne Frank', 'German-Dutch diarist whose wartime writings became a classic.', 0, '2026-12-23 05:53:46'),
(10, 'James Clear', 'American writer focused on habits and continuous improvement.', 0, '2026-12-23 05:53:46'),
(12, 'Nick Joaquin', 'Filipino writer and National Artist for Literature known for his stories and essays on Manila.', 0, '2026-12-23 15:48:57'),
(13, 'F. Sionil Jose', 'Filipino novelist celebrated for the Rosales Saga and depictions of Philippine society.', 0, '2026-12-23 15:48:57'),
(14, 'Joshua Bloch', 'American software engineer and author of Effective Java.', 0, '2026-12-23 15:48:57'),
(15, 'Martin Fowler', 'British software developer and author known for Refactoring and software architecture.', 0, '2026-12-23 15:48:57'),
(16, 'Thomas H. Cormen', 'American computer scientist and co-author of Introduction to Algorithms.', 0, '2026-12-23 15:48:57'),
(17, 'Frank Herbert', 'American science fiction author best known for the Dune series.', 0, '2026-12-23 15:48:57'),
(18, 'J.R.R. Tolkien', 'English writer and philologist famous for The Hobbit and The Lord of the Rings.', 0, '2026-12-23 15:48:57'),
(19, 'Stephen Hawking', 'English theoretical physicist and author of A Brief History of Time.', 0, '2026-12-23 15:48:57'),
(20, 'Jane Austen', 'English novelist known for classics such as Pride and Prejudice.', 0, '2026-12-23 15:48:57'),
(21, 'Dale Carnegie', 'American writer and lecturer best known for How to Win Friends and Influence People.', 0, '2026-12-23 15:48:57'),
(22, 'Francisco Balagtas', 'Filipino poet widely known for the classic epic Florante at Laura.', 0, '2026-12-23 15:56:29'),
(23, 'Lualhati Bautista', 'Filipino novelist known for socially conscious works set during Martial Law.', 0, '2026-12-23 15:56:29'),
(24, 'Bob Ong', 'Contemporary Filipino author known for humorous essays and novels.', 0, '2026-12-23 15:56:29'),
(25, 'Carlos Bulosan', 'Filipino-American writer and labor activist best known for America Is in the Heart.', 0, '2026-12-23 15:56:29'),
(26, 'Edgardo M. Reyes', 'Filipino novelist acclaimed for realist depictions of Manila life.', 0, '2026-12-23 15:56:29'),
(27, 'Teodoro Agoncillo', 'Prominent Filipino historian known for works on Philippine history and the revolution.', 0, '2026-12-23 15:56:29');

-- --------------------------------------------------------

--
-- Table structure for table `books`
--

CREATE TABLE `books` (
  `id` int(11) NOT NULL,
  `title` varchar(150) NOT NULL,
  `author_id` int(11) NOT NULL,
  `category_id` int(11) NOT NULL,
  `total_copies` int(11) NOT NULL DEFAULT 1,
  `available_copies` int(11) NOT NULL DEFAULT 1,
  `is_archived` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ;

--
-- Dumping data for table `books`
--

INSERT INTO `books` (`id`, `title`, `author_id`, `category_id`, `total_copies`, `available_copies`, `is_archived`, `created_at`) VALUES
(1, 'Noli Me Tangere', 1, 6, 8, 8, 0, '2026-12-23 05:54:38'),
(2, 'Rizal Without the Overcoat', 2, 4, 3, 3, 0, '2026-12-23 05:54:38'),
(3, 'Harry Potter and the Sorcerer\'s Stone', 3, 1, 5, 5, 0, '2026-12-23 05:54:38'),
(4, '1984', 4, 1, 4, 4, 0, '2026-12-23 05:54:38'),
(5, 'To Kill a Mockingbird', 5, 6, 4, 3, 0, '2026-12-23 05:54:38'),
(6, 'Clean Code', 6, 3, 5, 4, 0, '2026-12-23 05:54:38'),
(7, 'Java: The Complete Reference', 7, 3, 3, 3, 0, '2026-12-23 05:54:38'),
(8, 'Cosmos', 8, 2, 3, 3, 0, '2026-12-23 05:54:38'),
(9, 'The Diary of a Young Girl', 9, 5, 3, 3, 0, '2026-12-23 05:54:38'),
(10, 'Atomic Habits', 10, 8, 4, 3, 0, '2026-12-23 05:54:38'),
(11, 'El Filibusterismo', 1, 6, 9, 9, 0, '2026-12-23 14:04:35'),
(12, 'Makamisa', 1, 6, 3, 3, 0, '2026-12-23 15:56:29'),
(13, 'Aguinaldo\'s Breakfast', 2, 4, 3, 3, 0, '2026-12-23 15:56:29'),
(14, 'Looking Back', 2, 4, 4, 4, 0, '2026-12-23 15:56:29'),
(15, 'The Woman Who Had Two Navels', 12, 6, 4, 4, 0, '2026-12-23 15:56:29'),
(16, 'Cave and Shadows', 12, 1, 3, 3, 0, '2026-12-23 15:56:29'),
(17, 'Po-on', 13, 6, 4, 4, 0, '2026-12-23 15:56:29'),
(18, 'The Pretenders', 13, 6, 4, 4, 0, '2026-12-23 15:56:29'),
(19, 'Florante at Laura', 22, 6, 6, 6, 0, '2026-12-23 15:56:29'),
(20, 'Dekada \'70', 23, 6, 5, 5, 0, '2026-12-23 15:56:29'),
(21, 'Bata, Bata... Pa\'no Ka Ginawa?', 23, 6, 4, 4, 0, '2026-12-23 15:56:29'),
(22, 'ABNKKBSNPLAko?!', 24, 5, 6, 6, 0, '2026-12-23 15:56:29'),
(23, 'Macarthur', 24, 1, 4, 4, 0, '2026-12-23 15:56:29'),
(24, 'Kapitan Sino', 24, 1, 4, 4, 0, '2026-12-23 15:56:29'),
(25, 'America Is in the Heart', 25, 5, 4, 4, 0, '2026-12-23 15:56:29'),
(26, 'Sa Mga Kuko ng Liwanag', 26, 6, 5, 5, 0, '2026-12-23 15:56:29'),
(27, 'History of the Filipino People', 27, 4, 4, 4, 0, '2026-12-23 15:56:29'),
(28, 'Effective Java', 14, 3, 4, 4, 0, '2026-12-23 15:56:29'),
(29, 'Refactoring', 15, 3, 3, 3, 0, '2026-12-23 15:56:29'),
(30, 'Introduction to Algorithms', 16, 3, 4, 4, 0, '2026-12-23 15:56:29'),
(31, 'Dune', 17, 1, 3, 3, 0, '2026-12-23 15:56:29'),
(32, 'The Hobbit', 18, 1, 5, 5, 0, '2026-12-23 15:56:29'),
(33, 'A Brief History of Time', 19, 2, 3, 3, 0, '2026-12-23 15:56:29'),
(34, 'Pride and Prejudice', 20, 6, 4, 4, 0, '2026-12-23 15:56:29'),
(35, 'How to Win Friends and Influence People', 21, 8, 4, 4, 0, '2026-12-23 15:56:29'),
(36, 'Cabinet of Curiosities', 2, 4, 3, 3, 0, '2026-12-23 15:59:38'),
(37, 'Culture and History', 12, 4, 4, 4, 0, '2026-12-23 15:59:38'),
(38, 'Mass', 13, 6, 4, 4, 0, '2026-12-23 15:59:38'),
(39, 'Clean Agile', 6, 3, 4, 3, 0, '2026-12-23 15:59:38'),
(40, 'Harry Potter and the Half-Blood Prince', 3, 1, 4, 4, 0, '2026-12-23 15:59:38'),
(41, 'Harry Potter and the Deathly Hallows', 3, 1, 5, 5, 0, '2026-12-23 15:59:38'),
(42, 'Homage to Catalonia', 4, 4, 3, 3, 0, '2026-12-23 15:59:38'),
(43, 'The Two Towers', 18, 1, 4, 4, 0, '2026-12-23 15:59:38'),
(44, 'Children of Dune', 17, 1, 3, 3, 0, '2026-12-23 15:59:38'),
(45, 'Emma', 20, 6, 0, 0, 0, '2026-12-23 15:59:38'),
(46, 'Sample Book', 1, 5, 5, 5, 0, '2026-12-29 03:05:50');

-- --------------------------------------------------------

--
-- Table structure for table `borrow_records`
--

CREATE TABLE `borrow_records` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `book_id` int(11) NOT NULL,
  `borrow_date` date NOT NULL,
  `due_date` date NOT NULL,
  `return_date` date DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'BORROWED'
) ;

--
-- Dumping data for table `borrow_records`
--

INSERT INTO `borrow_records` (`id`, `user_id`, `book_id`, `borrow_date`, `due_date`, `return_date`, `status`) VALUES
(1, 2, 8, '2026-12-23', '2026-12-30', '2026-12-23', 'RETURNED'),
(2, 2, 5, '2026-12-23', '2027-01-08', NULL, 'BORROWED'),
(3, 3, 6, '2026-12-23', '2026-12-30', NULL, 'BORROWED'),
(4, 4, 10, '2026-12-23', '2026-12-30', NULL, 'BORROWED'),
(5, 3, 39, '2026-12-29', '2027-01-05', NULL, 'BORROWED'),
(6, 2, 31, '2026-12-29', '2027-01-07', '2026-12-29', 'RETURNED'),
(7, 5, 19, '2026-12-29', '2027-01-07', '2026-12-29', 'RETURNED'),
(8, 5, 32, '2026-12-29', '2027-01-05', '2026-12-29', 'RETURNED');

-- --------------------------------------------------------

--
-- Table structure for table `categories`
--

CREATE TABLE `categories` (
  `id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL,
  `is_archived` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `categories`
--

INSERT INTO `categories` (`id`, `name`, `is_archived`, `created_at`) VALUES
(1, 'Fiction', 0, '2026-12-23 03:55:28'),
(2, 'Science & Technology', 0, '2026-12-23 03:55:59'),
(3, 'Computer Science', 0, '2026-12-23 03:56:08'),
(4, 'History', 0, '2026-12-23 03:56:19'),
(5, 'Biography', 0, '2026-12-23 03:56:29'),
(6, 'Literature & Classics', 0, '2026-12-23 03:56:38'),
(7, 'Reference', 1, '2026-12-23 03:56:49'),
(8, 'Self-Help & Productivity', 0, '2026-12-23 03:56:57'),
(9, 'Philippine Literature', 0, '2026-12-23 16:02:02'),
(10, 'Science Fiction', 0, '2026-12-23 16:02:02'),
(11, 'Fantasy', 0, '2026-12-23 16:02:02'),
(12, 'Software Engineering', 0, '2026-12-23 16:02:02'),
(13, 'Philosophy', 0, '2026-12-23 16:02:02'),
(14, 'Psychology', 0, '2026-12-23 16:02:02'),
(15, 'Business', 0, '2026-12-23 16:02:02'),
(16, 'Poetry', 0, '2026-12-23 16:02:02'),
(17, 'Young Adult', 0, '2026-12-23 16:02:02'),
(18, 'Essays', 0, '2026-12-23 16:02:02');

-- --------------------------------------------------------

--
-- Table structure for table `inventory_logs`
--

CREATE TABLE `inventory_logs` (
  `id` int(11) NOT NULL,
  `book_id` int(11) NOT NULL,
  `action` varchar(20) NOT NULL,
  `quantity_change` int(11) NOT NULL,
  `remarks` varchar(255) DEFAULT NULL,
  `logged_at` timestamp NOT NULL DEFAULT current_timestamp()
) ;

--
-- Dumping data for table `inventory_logs`
--

INSERT INTO `inventory_logs` (`id`, `book_id`, `action`, `quantity_change`, `remarks`, `logged_at`) VALUES
(1, 1, 'ADDED', 4, 'Initial stock for \"Noli Me Tangere\"', '2026-12-23 06:00:28'),
(2, 2, 'ADDED', 3, 'Initial stock for \"Rizal Without the Overcoat\"', '2026-12-23 06:00:28'),
(3, 3, 'ADDED', 5, 'Initial stock for \"Harry Potter and the Sorcerer\'s Stone\"', '2026-12-23 06:00:28'),
(4, 4, 'ADDED', 4, 'Initial stock for \"1984\"', '2026-12-23 06:00:28'),
(5, 5, 'ADDED', 4, 'Initial stock for \"To Kill a Mockingbird\"', '2026-12-23 06:00:28'),
(6, 6, 'ADDED', 5, 'Initial stock for \"Clean Code\"', '2026-12-23 06:00:28'),
(7, 7, 'ADDED', 3, 'Initial stock for \"Java: The Complete Reference\"', '2026-12-23 06:00:28'),
(8, 8, 'ADDED', 3, 'Initial stock for \"Cosmos\"', '2026-12-23 06:00:28'),
(9, 9, 'ADDED', 3, 'Initial stock for \"The Diary of a Young Girl\"', '2026-12-23 06:00:28'),
(10, 10, 'ADDED', 4, 'Initial stock for \"Atomic Habits\"', '2026-12-23 06:00:28'),
(11, 8, 'BORROWED', -1, 'Borrowed by John Rafael Lirio (Record #1)', '2026-12-23 14:00:54'),
(12, 5, 'BORROWED', -1, 'Borrowed by John Rafael Lirio (Record #2)', '2026-12-23 14:02:36'),
(13, 8, 'RETURNED', 1, 'Returned by John Rafael Lirio (Record #1)', '2026-12-23 14:02:48'),
(14, 11, 'ADDED', 9, 'Initial stock for \"El Filibusterismo\"', '2026-12-23 14:04:35'),
(15, 1, 'ADDED', 4, 'Stock updated via book edit for \"Noli Me Tangere\"', '2026-12-23 14:06:13'),
(16, 6, 'BORROWED', -1, 'Borrowed by Jhim Deiniel Manalo (Record #3)', '2026-12-23 14:35:16'),
(17, 10, 'BORROWED', -1, 'Borrowed by Daniela Valdez (Record #4)', '2026-12-23 06:36:00'),
(18, 7, 'RETURNED', 3, NULL, '2026-12-23 14:54:47'),
(19, 12, 'ADDED', 3, 'Initial stock for \"Makamisa\"', '2026-12-23 15:56:29'),
(20, 13, 'ADDED', 3, 'Initial stock for \"Aguinaldo\'s Breakfast\"', '2026-12-23 15:56:29'),
(21, 14, 'ADDED', 4, 'Initial stock for \"Looking Back\"', '2026-12-23 15:56:29'),
(22, 15, 'ADDED', 4, 'Initial stock for \"The Woman Who Had Two Navels\"', '2026-12-23 15:56:29'),
(23, 16, 'ADDED', 3, 'Initial stock for \"Cave and Shadows\"', '2026-12-23 15:56:29'),
(24, 17, 'ADDED', 4, 'Initial stock for \"Po-on\"', '2026-12-23 15:56:29'),
(25, 18, 'ADDED', 4, 'Initial stock for \"The Pretenders\"', '2026-12-23 15:56:29'),
(26, 19, 'ADDED', 6, 'Initial stock for \"Florante at Laura\"', '2026-12-23 15:56:29'),
(27, 20, 'ADDED', 5, 'Initial stock for \"Dekada \'70\"', '2026-12-23 15:56:29'),
(28, 21, 'ADDED', 4, 'Initial stock for \"Bata, Bata... Pa\'no Ka Ginawa?\"', '2026-12-23 15:56:29'),
(29, 22, 'ADDED', 6, 'Initial stock for \"ABNKKBSNPLAko?!\"', '2026-12-23 15:56:29'),
(30, 23, 'ADDED', 4, 'Initial stock for \"Macarthur\"', '2026-12-23 15:56:29'),
(31, 24, 'ADDED', 4, 'Initial stock for \"Kapitan Sino\"', '2026-12-23 15:56:29'),
(32, 25, 'ADDED', 4, 'Initial stock for \"America Is in the Heart\"', '2026-12-23 15:56:29'),
(33, 26, 'ADDED', 5, 'Initial stock for \"Sa Mga Kuko ng Liwanag\"', '2026-12-23 15:56:29'),
(34, 27, 'ADDED', 4, 'Initial stock for \"History of the Filipino People\"', '2026-12-23 15:56:29'),
(35, 28, 'ADDED', 4, 'Initial stock for \"Effective Java\"', '2026-12-23 15:56:29'),
(36, 29, 'ADDED', 3, 'Initial stock for \"Refactoring\"', '2026-12-23 15:56:29'),
(37, 30, 'ADDED', 4, 'Initial stock for \"Introduction to Algorithms\"', '2026-12-23 15:56:29'),
(38, 31, 'ADDED', 3, 'Initial stock for \"Dune\"', '2026-12-23 15:56:29'),
(39, 32, 'ADDED', 5, 'Initial stock for \"The Hobbit\"', '2026-12-23 15:56:29'),
(40, 33, 'ADDED', 3, 'Initial stock for \"A Brief History of Time\"', '2026-12-23 15:56:29'),
(41, 34, 'ADDED', 4, 'Initial stock for \"Pride and Prejudice\"', '2026-12-23 15:56:29'),
(42, 35, 'ADDED', 4, 'Initial stock for \"How to Win Friends and Influence People\"', '2026-12-23 15:56:29'),
(50, 36, 'ADDED', 3, 'Initial stock for \"Cabinet of Curiosities\"', '2026-12-23 15:59:38'),
(51, 37, 'ADDED', 4, 'Initial stock for \"Culture and History\"', '2026-12-23 15:59:38'),
(52, 38, 'ADDED', 4, 'Initial stock for \"Mass\"', '2026-12-23 15:59:38'),
(53, 39, 'ADDED', 4, 'Initial stock for \"Clean Agile\"', '2026-12-23 15:59:38'),
(54, 40, 'ADDED', 4, 'Initial stock for \"Harry Potter and the Half-Blood Prince\"', '2026-12-23 15:59:38'),
(55, 41, 'ADDED', 5, 'Initial stock for \"Harry Potter and the Deathly Hallows\"', '2026-12-23 15:59:38'),
(56, 42, 'ADDED', 3, 'Initial stock for \"Homage to Catalonia\"', '2026-12-23 15:59:38'),
(57, 43, 'ADDED', 4, 'Initial stock for \"The Two Towers\"', '2026-12-23 15:59:38'),
(58, 44, 'ADDED', 3, 'Initial stock for \"Children of Dune\"', '2026-12-23 15:59:38'),
(59, 45, 'ADDED', 4, 'Initial stock for \"Emma\"', '2026-12-23 15:59:38'),
(60, 39, 'BORROWED', -1, 'Borrowed by Jhim Deiniel Manalo (Record #5)', '2026-12-29 01:36:08'),
(61, 45, 'LOST', -4, 'Manual stock adjustment for \"Emma\"', '2026-12-29 01:42:53'),
(62, 31, 'BORROWED', -1, 'Borrowed by John Rafael Lirio (Record #6)', '2026-12-29 01:46:29'),
(63, 31, 'RETURNED', 1, 'Returned by John Rafael Lirio (Record #6)', '2026-12-29 01:47:39'),
(64, 19, 'BORROWED', -1, 'Borrowed by Demo (Record #7)', '2026-12-29 03:03:03'),
(65, 19, 'RETURNED', 1, 'Returned by Demo (Record #7)', '2026-12-29 03:04:08'),
(66, 46, 'ADDED', 5, 'Initial stock for \"Sample Book\"', '2026-12-29 03:05:50'),
(67, 32, 'BORROWED', -1, 'Borrowed by Demo (Record #8)', '2026-12-29 03:10:18'),
(68, 32, 'RETURNED', 1, 'Returned by Demo (Record #8)', '2026-12-29 03:10:42');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` varchar(20) NOT NULL DEFAULT 'USER',
  `is_archived` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `full_name`, `email`, `password_hash`, `role`, `is_archived`, `created_at`) VALUES
(1, 'Admin', 'admin', '$2a$10$sAGSHME3af3pWSN3HUQtA.zgxZgRcrTgN0q9x76AThWZ10j93NnV6', 'ADMIN', 0, '2026-12-23 03:57:46'),
(2, 'John Rafael Lirio', 'rafael.lirio@library.local', '$2a$10$jQnh2kxc1gvcPAyEbVID2O4NirlXiOuQN6Jo5d8naBI4oyYC3l4bK', 'USER', 0, '2026-12-23 03:58:20'),
(3, 'Jhim Deiniel Manalo', 'jhim@example.com', '$2a$10$Zz6ygUj2HYDtCC6y9gBL0uyTyXfx/Scu1z3kWpkgLbO6RLMhyrhRy', 'USER', 0, '2026-12-23 03:59:07'),
(4, 'Daniela Valdez', 'daniela@gmail.com', '$2a$10$FwfT9Ser0KPc049WF18wku6aouvujr4vUoNUO5p6FjqXYwRN8ggpm', 'USER', 0, '2026-12-23 03:59:53'),
(5, 'Demo', 'demo@gmail.com', '$2a$10$eUfdj1YRZhZMNg6nQ55x1OIjWpxaQfk9cqujw9rcia6Pof8cJgoYa', 'USER', 0, '2026-12-29 02:28:01');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `authors`
--
ALTER TABLE `authors`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `books`
--
ALTER TABLE `books`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_books_title_author` (`title`,`author_id`),
  ADD KEY `author_id` (`author_id`),
  ADD KEY `category_id` (`category_id`);

--
-- Indexes for table `borrow_records`
--
ALTER TABLE `borrow_records`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `book_id` (`book_id`);

--
-- Indexes for table `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Indexes for table `inventory_logs`
--
ALTER TABLE `inventory_logs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `book_id` (`book_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `authors`
--
ALTER TABLE `authors`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=28;

--
-- AUTO_INCREMENT for table `books`
--
ALTER TABLE `books`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `borrow_records`
--
ALTER TABLE `borrow_records`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `categories`
--
ALTER TABLE `categories`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT for table `inventory_logs`
--
ALTER TABLE `inventory_logs`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `books`
--
ALTER TABLE `books`
  ADD CONSTRAINT `books_ibfk_1` FOREIGN KEY (`author_id`) REFERENCES `authors` (`id`),
  ADD CONSTRAINT `books_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`);

--
-- Constraints for table `borrow_records`
--
ALTER TABLE `borrow_records`
  ADD CONSTRAINT `borrow_records_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `borrow_records_ibfk_2` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`);

--
-- Constraints for table `inventory_logs`
--
ALTER TABLE `inventory_logs`
  ADD CONSTRAINT `inventory_logs_ibfk_1` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
