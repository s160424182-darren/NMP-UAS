-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 30, 2026 at 01:39 PM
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
-- Database: `sisarasa_db`
--
CREATE DATABASE IF NOT EXISTS `sisarasa_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `sisarasa_db`;

-- --------------------------------------------------------

--
-- Table structure for table `claims`
--

CREATE TABLE `claims` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `offer_id` int(11) NOT NULL,
  `claimed_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `offers`
--

CREATE TABLE `offers` (
  `id` int(11) NOT NULL,
  `title` varchar(150) NOT NULL,
  `merchant_name` varchar(120) NOT NULL,
  `category` varchar(50) NOT NULL,
  `pickup_method` varchar(30) NOT NULL,
  `is_halal` tinyint(1) NOT NULL DEFAULT 1,
  `is_available` tinyint(1) NOT NULL DEFAULT 1,
  `price` int(11) NOT NULL,
  `expired_date` date NOT NULL,
  `description` text NOT NULL,
  `address` varchar(255) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `image_url` varchar(255) NOT NULL,
  `num_likes` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `offers`
--

INSERT INTO `offers` (`id`, `title`, `merchant_name`, `category`, `pickup_method`, `is_halal`, `is_available`, `price`, `expired_date`, `description`, `address`, `phone`, `image_url`, `num_likes`) VALUES
(1, 'Paket Roti Sore Hemat', 'Toko Roti Manis Tenggilis', 'Bakery', 'Pickup', 1, 1, 15000, '2026-12-05', 'Roti panggang segar sisa produksi hari ini, masih sangat layak konsumsi dan dikemas rapi.', 'Jl. Raya Tenggilis Mejoyo No. 45, Surabaya', '6281234567801', 'https://picsum.photos/seed/bakery1/600/400', 12),
(2, 'Nasi Campur Ayam Surplus', 'Warung Bu Sari Ubaya', 'Makanan Berat', 'Pickup', 1, 1, 12000, '2026-12-04', 'Paket nasi campur porsi lengkap menjelang jam tutup kantin dengan potongan harga 50%.', 'Jl. Kali Rungkut No. 12, Surabaya', '6281234567802', 'https://picsum.photos/seed/meal2/600/400', 8),
(3, 'Bundle Kopi Susu & Teh', 'Kopi Senja Rungkut', 'Minuman', 'Delivery', 1, 1, 18000, '2026-12-04', 'Dua botol minuman dingin siap minum dari batch produksi siang hari.', 'Jl. Raya Kendangsari No. 28, Surabaya', '6281234567803', 'https://picsum.photos/seed/drink3/600/400', 5),
(4, 'Surprise Box Kue Tradisional', 'Jajan Pasar Mbak Yuni', 'Snack', 'Pickup', 1, 1, 10000, '2026-12-05', 'Aneka kue basah tradisional pilihan yang masih fresh dari etalase sore.', 'Jl. Raya Jemursari No. 88, Surabaya', '6281234567804', 'https://picsum.photos/seed/snack4/600/400', 15);

-- --------------------------------------------------------

--
-- Table structure for table `offer_items`
--

CREATE TABLE `offer_items` (
  `id` int(11) NOT NULL,
  `offer_id` int(11) NOT NULL,
  `item_name` varchar(100) NOT NULL,
  `qty` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `offer_items`
--

INSERT INTO `offer_items` (`id`, `offer_id`, `item_name`, `qty`) VALUES
(1, 1, 'Roti Coklat Keju', '2 pcs'),
(2, 1, 'Croissant Butter', '1 pcs'),
(3, 2, 'Nasi Putih + Ayam Suwir', '1 porsi'),
(4, 2, 'Tempe Orek & Sambal', '1 porsi'),
(5, 3, 'Es Kopi Susu Gula Aren', '1 botol'),
(6, 3, 'Thai Tea', '1 botol'),
(7, 4, 'Lemper Ayam', '2 pcs'),
(8, 4, 'Kue Lumpur', '2 pcs'),
(9, 4, 'Risoles Mayo', '1 pcs');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `fullname` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `fullname`, `email`, `password`, `phone`) VALUES
(1, 'messi', 'messi@ubaya.ac.id', '$2y$10$l7Ke1ABB/zahB7jwvVoCruikofgFU9femCpGhDT7hFx8pjq9GiYAu', '6281234567890'),
(2, 'Budi', 'budi@ubaya.ac.id', '$2y$10$l7Ke1ABB/zahB7jwvVoCruikofgFU9femCpGhDT7hFx8pjq9GiYAu', '6289876543210'),
(3, 'user1', 'user1@gmail.com', '$2y$10$w6.M.6DLvRs8mHMb0OQT3ehpEwRCJAzGleiM.X2lr/MHfAMtG8TPy', '628111222333'),
(4, 'john', 'john@gmail.com', '$2y$10$g/SHcbs6zEYSUW938ob96uXN982wWnIPnF8Ks/HJK47z2iDF0QvSu', '98372197');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `claims`
--
ALTER TABLE `claims`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_claims_user` (`user_id`),
  ADD KEY `fk_claims_offer` (`offer_id`);

--
-- Indexes for table `offers`
--
ALTER TABLE `offers`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `offer_items`
--
ALTER TABLE `offer_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_offer_items_offer` (`offer_id`);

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
-- AUTO_INCREMENT for table `claims`
--
ALTER TABLE `claims`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `offers`
--
ALTER TABLE `offers`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `offer_items`
--
ALTER TABLE `offer_items`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `claims`
--
ALTER TABLE `claims`
  ADD CONSTRAINT `fk_claims_offer` FOREIGN KEY (`offer_id`) REFERENCES `offers` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_claims_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `offer_items`
--
ALTER TABLE `offer_items`
  ADD CONSTRAINT `fk_offer_items_offer` FOREIGN KEY (`offer_id`) REFERENCES `offers` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
