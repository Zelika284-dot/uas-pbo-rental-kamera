package com.rentalkamera.model;

/**
 * Superclass abstract untuk semua barang yang disewakan (hierarki objek, F3).
 * Tarif sewa dan denda dihitung oleh subclass (polymorphism, F4).
 */
public abstract class Perlengkapan {

    private String kode;
    private String nama;
    private int stok;

    public Perlengkapan() {
    }

    public Perlengkapan(String kode, String nama, int stok) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
    }

    /** Biaya sewa untuk sejumlah unit selama sekian hari. */
    public abstract double hitungTarif(int hari, int jumlah);

    /** Denda keterlambatan untuk sejumlah unit selama sekian hari terlambat. */
    public abstract double hitungDenda(int hariTerlambat, int jumlah);

    /** Nama jenis perlengkapan, dipakai untuk kolom jenis di tabel perlengkapan. */
    public abstract String getJenis();

    /** Dipanggil saat barang disewa. */
    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        if (jumlah > stok) {
            throw new IllegalArgumentException("Stok " + nama + " tidak cukup (tersisa " + stok + ")");
        }
        stok -= jumlah;
    }

    /** Dipanggil saat barang dikembalikan. */
    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        stok += jumlah;
    }

    // Data khusus subclass. Default null; di-override oleh subclass yang memilikinya.
    // Dengan begini DAO bisa menyimpan semua jenis perlengkapan tanpa instanceof.
    public String getMerk() {
        return null;
    }

    public String getResolusi() {
        return null;
    }

    public String getJenisAksesori() {
        return null;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode perlengkapan tidak boleh kosong");
        }
        this.kode = kode.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama perlengkapan tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    @Override
    public String toString() {
        return getJenis() + " " + kode + " - " + nama + " (stok " + stok + ")";
    }
}