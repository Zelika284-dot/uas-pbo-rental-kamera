package com.rentalkamera;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.rentalkamera.model.Aksesori;
import com.rentalkamera.model.DetailPenyewaan;
import com.rentalkamera.model.Kamera;
import com.rentalkamera.model.Mahasiswa;
import com.rentalkamera.model.Penyewa;
import com.rentalkamera.model.Penyewaan;
import com.rentalkamera.model.Perlengkapan;
import com.rentalkamera.model.Petugas;
import com.rentalkamera.model.Umum;
import com.rentalkamera.util.Rupiah;

/** Demo konsol Hari 1: inheritance, polymorphism, overloading, dan encapsulation. */
public class Main {

    public static void main(String[] args) {
        demoPenyewa();
        demoPerlengkapan();
        demoPenyewaan();
        demoValidasi();
    }

    // Upcasting: Mahasiswa dan Umum disimpan sebagai Penyewa
    private static void demoPenyewa() {
        System.out.println("=== 1. Polymorphism: aturan per jenis penyewa ===");
        List<Penyewa> daftar = new ArrayList<>();
        daftar.add(new Mahasiswa(1, "Budi Santoso", "081234567890", "202553001", "Sistem Informasi"));
        daftar.add(new Umum(2, "Siti Aminah", "085612345678", "3319010101900001", "Kudus"));

        for (Penyewa p : daftar) {
            System.out.println(p + " | batas " + p.getBatasSewa() + " unit"
                    + " | diskon " + (int) (p.getDiskon() * 100) + "%");
        }
    }

    // Upcasting: Kamera dan Aksesori disimpan sebagai Perlengkapan
    private static void demoPerlengkapan() {
        System.out.println("\n=== 2. Polymorphism: tarif dan denda per jenis perlengkapan ===");
        List<Perlengkapan> daftar = new ArrayList<>();
        daftar.add(new Kamera("KMR-01", "Canon EOS 200D", 3, "Canon", "24 MP"));
        daftar.add(new Aksesori("AKS-01", "Tripod Velbon", 5, "Tripod"));

        for (Perlengkapan p : daftar) {
            System.out.println(p
                    + " | sewa 3 hari x1 = " + Rupiah.format(p.hitungTarif(3, 1))
                    + " | denda 2 hari x1 = " + Rupiah.format(p.hitungDenda(2, 1)));
        }
    }

    private static void demoPenyewaan() {
        System.out.println("\n=== 3. Transaksi sewa dan pengembalian ===");
        Mahasiswa budi = new Mahasiswa(1, "Budi Santoso", "081234567890", "202553001", "Sistem Informasi");
        Petugas petugas = new Petugas(1, "admin", "admin123", "Petugas Rental");
        Kamera kamera = new Kamera("KMR-01", "Canon EOS 200D", 3, "Canon", "24 MP");
        Aksesori tripod = new Aksesori("AKS-01", "Tripod Velbon", 5, "Tripod");

        Penyewaan sewa = new Penyewaan("PNY-001", LocalDate.of(2026, 12, 21),
                LocalDate.of(2026, 12, 24), budi, petugas);

        // Overloading: dua cara menambah barang
        sewa.tambahItem(kamera, 1);
        sewa.tambahItem(new DetailPenyewaan(tripod, 1));

        System.out.println("Penyewa      : " + sewa.getPenyewa());
        System.out.println("Lama sewa    : " + sewa.getLamaSewa() + " hari");
        System.out.println("Total unit   : " + sewa.getTotalJumlah() + " (batas " + budi.getBatasSewa() + ")");
        System.out.println("Subtotal     : " + Rupiah.format(sewa.getSubtotal()));
        System.out.println("Diskon       : " + Rupiah.format(sewa.getTotalDiskon()));
        System.out.println("Total biaya  : " + Rupiah.format(sewa.getTotalBiaya()));

        sewa.kembalikanSemua(LocalDate.of(2026, 12, 26)); // terlambat 2 hari
        System.out.println("Dikembalikan : 2026-12-26 (terlambat 2 hari)");
        System.out.println("Total denda  : " + Rupiah.format(sewa.getTotalDenda()));
        System.out.println("Status       : " + sewa.getStatus());
    }

    // Encapsulation: setter menolak nilai tidak sah
    private static void demoValidasi() {
        System.out.println("\n=== 4. Encapsulation: validasi setter ===");
        try {
            new Kamera("KMR-02", "Nikon D3500", -1, "Nikon", "24 MP");
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
        try {
            new Mahasiswa(3, "   ", "081234567890", "202553002", "Sistem Informasi");
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
    }
}