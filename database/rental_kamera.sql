-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 21 Des 2026 pada 11.49
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `rental_kamera`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `detail_penyewaan`
--

CREATE TABLE `detail_penyewaan` (
  `id` int(11) NOT NULL,
  `no_penyewaan` varchar(20) NOT NULL,
  `kode_perlengkapan` varchar(15) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `tgl_kembali` date DEFAULT NULL,
  `denda` decimal(12,2) NOT NULL DEFAULT 0.00
) ;

--
-- Dumping data untuk tabel `detail_penyewaan`
--

INSERT INTO `detail_penyewaan` (`id`, `no_penyewaan`, `kode_perlengkapan`, `jumlah`, `tgl_kembali`, `denda`) VALUES
(1, 'PNY-001', 'KMR-01', 1, '2026-12-26', 100000.00),
(2, 'PNY-001', 'AKS-01', 1, '2026-12-26', 20000.00),
(3, 'PNY-002', 'KMR-02', 2, NULL, 0.00),
(4, 'PNY-002', 'AKS-02', 1, NULL, 0.00),
(5, 'PNY-003', 'KMR-03', 1, '2026-12-20', 0.00),
(6, 'PNY-003', 'AKS-03', 1, '2026-12-20', 0.00);

-- --------------------------------------------------------

--
-- Struktur dari tabel `penyewa`
--

CREATE TABLE `penyewa` (
  `id` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `no_hp` varchar(15) NOT NULL,
  `jenis` enum('Mahasiswa','Umum') NOT NULL,
  `nim` varchar(20) DEFAULT NULL,
  `prodi` varchar(60) DEFAULT NULL,
  `no_ktp` varchar(20) DEFAULT NULL,
  `alamat` varchar(200) DEFAULT NULL
) ;

--
-- Dumping data untuk tabel `penyewa`
--

INSERT INTO `penyewa` (`id`, `nama`, `no_hp`, `jenis`, `nim`, `prodi`, `no_ktp`, `alamat`) VALUES
(1, 'Budi Santoso', '081234567890', 'Mahasiswa', '202553001', 'Sistem Informasi', NULL, NULL),
(2, 'Rina Wulandari', '081298765432', 'Mahasiswa', '202553002', 'Sistem Informasi', NULL, NULL),
(3, 'Dimas Pratama', '082111223344', 'Mahasiswa', '202553003', 'Teknik Informatika', NULL, NULL),
(4, 'Siti Aminah', '085612345678', 'Umum', NULL, NULL, '3319010101900001', 'Kudus'),
(5, 'Agus Hermawan', '087755667788', 'Umum', NULL, NULL, '3319020202850002', 'Jepara'),
(6, 'Dewi Lestari', '081355667788', 'Umum', NULL, NULL, '3319030303950003', 'Pati');

-- --------------------------------------------------------

--
-- Struktur dari tabel `penyewaan`
--

CREATE TABLE `penyewaan` (
  `no` varchar(20) NOT NULL,
  `tanggal_sewa` date NOT NULL,
  `tgl_rencana_kembali` date NOT NULL,
  `id_penyewa` int(11) NOT NULL,
  `id_petugas` int(11) NOT NULL,
  `status` enum('AKTIF','SELESAI') NOT NULL DEFAULT 'AKTIF'
) ;

--
-- Dumping data untuk tabel `penyewaan`
--

INSERT INTO `penyewaan` (`no`, `tanggal_sewa`, `tgl_rencana_kembali`, `id_penyewa`, `id_petugas`, `status`) VALUES
('PNY-001', '2026-12-21', '2026-12-24', 1, 1, 'SELESAI'),
('PNY-002', '2026-12-22', '2026-12-25', 4, 1, 'AKTIF'),
('PNY-003', '2026-12-18', '2026-12-20', 2, 2, 'SELESAI');

-- --------------------------------------------------------

--
-- Struktur dari tabel `perlengkapan`
--

CREATE TABLE `perlengkapan` (
  `kode` varchar(15) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `stok` int(11) NOT NULL DEFAULT 0,
  `jenis` enum('Kamera','Aksesori') NOT NULL,
  `merk` varchar(50) DEFAULT NULL,
  `resolusi` varchar(30) DEFAULT NULL,
  `jenis_aksesori` varchar(50) DEFAULT NULL
) ;

--
-- Dumping data untuk tabel `perlengkapan`
--

INSERT INTO `perlengkapan` (`kode`, `nama`, `stok`, `jenis`, `merk`, `resolusi`, `jenis_aksesori`) VALUES
('AKS-01', 'Tripod Velbon', 5, 'Aksesori', NULL, NULL, 'Tripod'),
('AKS-02', 'Lensa 50mm f/1.8', 2, 'Aksesori', NULL, NULL, 'Lensa'),
('AKS-03', 'Memory Card 64GB', 6, 'Aksesori', NULL, NULL, 'Memori'),
('KMR-01', 'Canon EOS 200D', 3, 'Kamera', 'Canon', '24 MP', NULL),
('KMR-02', 'Nikon D3500', 0, 'Kamera', 'Nikon', '24 MP', NULL),
('KMR-03', 'Sony Alpha A6000', 2, 'Kamera', 'Sony', '24 MP', NULL);

-- --------------------------------------------------------

--
-- Struktur dari tabel `petugas`
--

CREATE TABLE `petugas` (
  `id` int(11) NOT NULL,
  `username` varchar(30) NOT NULL,
  `password` char(64) NOT NULL,
  `nama` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `petugas`
--

INSERT INTO `petugas` (`id`, `username`, `password`, `nama`) VALUES
(1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Petugas Rental'),
(2, 'kasir', 'f02b7c1e519e4fa436147f7e1399974f9510aa9c8e0cb8be29151eb540f9d214', 'Kasir Rental');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `detail_penyewaan`
--
ALTER TABLE `detail_penyewaan`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_detail_penyewaan` (`no_penyewaan`),
  ADD KEY `fk_detail_perlengkapan` (`kode_perlengkapan`);

--
-- Indeks untuk tabel `penyewa`
--
ALTER TABLE `penyewa`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nim` (`nim`),
  ADD UNIQUE KEY `no_ktp` (`no_ktp`);

--
-- Indeks untuk tabel `penyewaan`
--
ALTER TABLE `penyewaan`
  ADD PRIMARY KEY (`no`),
  ADD KEY `fk_penyewaan_penyewa` (`id_penyewa`),
  ADD KEY `fk_penyewaan_petugas` (`id_petugas`);

--
-- Indeks untuk tabel `perlengkapan`
--
ALTER TABLE `perlengkapan`
  ADD PRIMARY KEY (`kode`);

--
-- Indeks untuk tabel `petugas`
--
ALTER TABLE `petugas`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `detail_penyewaan`
--
ALTER TABLE `detail_penyewaan`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `penyewa`
--
ALTER TABLE `penyewa`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `petugas`
--
ALTER TABLE `petugas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `detail_penyewaan`
--
ALTER TABLE `detail_penyewaan`
  ADD CONSTRAINT `fk_detail_penyewaan` FOREIGN KEY (`no_penyewaan`) REFERENCES `penyewaan` (`no`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_detail_perlengkapan` FOREIGN KEY (`kode_perlengkapan`) REFERENCES `perlengkapan` (`kode`);

--
-- Ketidakleluasaan untuk tabel `penyewaan`
--
ALTER TABLE `penyewaan`
  ADD CONSTRAINT `fk_penyewaan_penyewa` FOREIGN KEY (`id_penyewa`) REFERENCES `penyewa` (`id`),
  ADD CONSTRAINT `fk_penyewaan_petugas` FOREIGN KEY (`id_petugas`) REFERENCES `petugas` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
