package com.rentalkamera.model;

/**
 * Superclass abstract untuk semua penyewa (hierarki aktor, F3).
 * Aturan batas sewa dan diskon ditentukan oleh subclass (polymorphism, F4).
 */
public abstract class Penyewa {

    private int id;
    private String nama;
    private String noHp;

    // F1: constructor kosong
    public Penyewa() {
    }

    // F1: constructor berparameter
    public Penyewa(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    /** Jumlah maksimal unit perlengkapan dalam satu penyewaan. */
    public abstract int getBatasSewa();

    /** Diskon sewa dalam bentuk pecahan, 0.20 berarti 20%. */
    public abstract double getDiskon();

    /** Nama jenis penyewa, dipakai untuk kolom jenis di tabel penyewa. */
    public abstract String getJenis();

    // Data khusus subclass. Default null; di-override oleh subclass yang memilikinya.
    // Dengan begini DAO bisa menyimpan semua jenis penyewa tanpa instanceof.
    public String getNim() {
        return null;
    }

    public String getProdi() {
        return null;
    }

    public String getNoKtp() {
        return null;
    }

    public String getAlamat() {
        return null;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    // F2: setter menolak nilai tidak sah
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama penyewa tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa angka 8-15 digit");
        }
        this.noHp = noHp;
    }

    @Override
    public String toString() {
        return getJenis() + " - " + nama + " (" + noHp + ")";
    }
}