package com.rentalkamera.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Satu baris barang dalam sebuah penyewaan. Hidup di dalam Penyewaan (composition). */
public class DetailPenyewaan {

    private Perlengkapan perlengkapan;
    private int jumlah;
    private LocalDate tglKembali; // null selama belum dikembalikan
    private double denda;

    public DetailPenyewaan() {
    }

    // F1: constructor overloading (dua bentuk)
    public DetailPenyewaan(Perlengkapan perlengkapan, int jumlah) {
        setPerlengkapan(perlengkapan);
        setJumlah(jumlah);
    }

    public DetailPenyewaan(Perlengkapan perlengkapan, int jumlah, LocalDate tglKembali, double denda) {
        this(perlengkapan, jumlah);
        this.tglKembali = tglKembali;
        this.denda = denda;
    }

    /** Biaya sewa baris ini untuk sekian hari. Pemanggilan ini polimorfis. */
    public double getSubtotal(int hari) {
        return perlengkapan.hitungTarif(hari, jumlah);
    }

    /** Mencatat pengembalian dan menghitung denda secara polimorfis. */
    public void kembalikan(LocalDate rencanaKembali, LocalDate tanggalAktual) {
        if (tanggalAktual == null || rencanaKembali == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong");
        }
        long hariTerlambat = Math.max(0, ChronoUnit.DAYS.between(rencanaKembali, tanggalAktual));
        this.denda = perlengkapan.hitungDenda((int) hariTerlambat, jumlah);
        this.tglKembali = tanggalAktual;
    }

    public boolean isSudahKembali() {
        return tglKembali != null;
    }

    public Perlengkapan getPerlengkapan() {
        return perlengkapan;
    }

    public void setPerlengkapan(Perlengkapan perlengkapan) {
        if (perlengkapan == null) {
            throw new IllegalArgumentException("Perlengkapan tidak boleh kosong");
        }
        this.perlengkapan = perlengkapan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public double getDenda() {
        return denda;
    }
}