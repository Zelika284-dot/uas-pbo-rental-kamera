package com.rentalkamera.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header transaksi sewa.
 * - aggregation ke Penyewa (penyewa tetap ada walau transaksi dihapus)
 * - association ke Petugas
 * - composition ke DetailPenyewaan (detail hanya ada di dalam Penyewaan)
 */
public class Penyewaan {

    private String no;
    private LocalDate tanggalSewa;
    private LocalDate tanggalRencanaKembali;
    private Penyewa penyewa;
    private Petugas petugas;
    private String status; // AKTIF atau SELESAI
    private final List<DetailPenyewaan> details = new ArrayList<>();

    public Penyewaan() {
        this.status = "AKTIF";
    }

    public Penyewaan(String no, LocalDate tanggalSewa, LocalDate tanggalRencanaKembali,
                     Penyewa penyewa, Petugas petugas) {
        this();
        setNo(no);
        setTanggalSewa(tanggalSewa);
        setTanggalRencanaKembali(tanggalRencanaKembali);
        setPenyewa(penyewa);
        setPetugas(petugas);
    }

    // F1: method overloading, dua cara menambah barang
    public void tambahItem(Perlengkapan perlengkapan, int jumlah) {
        tambahItem(new DetailPenyewaan(perlengkapan, jumlah));
    }

    public void tambahItem(DetailPenyewaan detail) {
        if (detail == null) {
            throw new IllegalArgumentException("Detail tidak boleh kosong");
        }
        details.add(detail);
    }

    /** Lama sewa dalam hari, minimal 1. */
    public int getLamaSewa() {
        long hari = ChronoUnit.DAYS.between(tanggalSewa, tanggalRencanaKembali);
        return (int) Math.max(1, hari);
    }

    public int getTotalJumlah() {
        int total = 0;
        for (DetailPenyewaan d : details) {
            total += d.getJumlah();
        }
        return total;
    }

    /** Total sewa sebelum diskon. */
    public double getSubtotal() {
        double total = 0;
        int hari = getLamaSewa();
        for (DetailPenyewaan d : details) {
            total += d.getSubtotal(hari);
        }
        return total;
    }

    public double getTotalDiskon() {
        return getSubtotal() * penyewa.getDiskon();
    }

    /** Total sewa setelah diskon penyewa. */
    public double getTotalBiaya() {
        return getSubtotal() - getTotalDiskon();
    }

    /** Total denda: loop atas daftar detail tanpa instanceof atau if jenis. */
    public double getTotalDenda() {
        double total = 0;
        for (DetailPenyewaan d : details) {
            total += d.getDenda();
        }
        return total;
    }

    /** Mengembalikan semua barang pada tanggal tertentu dan menutup transaksi. */
    public void kembalikanSemua(LocalDate tanggalAktual) {
        for (DetailPenyewaan d : details) {
            d.kembalikan(tanggalRencanaKembali, tanggalAktual);
        }
        this.status = "SELESAI";
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        if (no == null || no.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor penyewaan tidak boleh kosong");
        }
        this.no = no.trim();
    }

    public LocalDate getTanggalSewa() {
        return tanggalSewa;
    }

    public void setTanggalSewa(LocalDate tanggalSewa) {
        if (tanggalSewa == null) {
            throw new IllegalArgumentException("Tanggal sewa tidak boleh kosong");
        }
        this.tanggalSewa = tanggalSewa;
    }

    public LocalDate getTanggalRencanaKembali() {
        return tanggalRencanaKembali;
    }

    public void setTanggalRencanaKembali(LocalDate tanggalRencanaKembali) {
        if (tanggalRencanaKembali == null) {
            throw new IllegalArgumentException("Tanggal rencana kembali tidak boleh kosong");
        }
        if (tanggalSewa != null && tanggalRencanaKembali.isBefore(tanggalSewa)) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal sewa");
        }
        this.tanggalRencanaKembali = tanggalRencanaKembali;
    }

    public Penyewa getPenyewa() {
        return penyewa;
    }

    public void setPenyewa(Penyewa penyewa) {
        if (penyewa == null) {
            throw new IllegalArgumentException("Penyewa tidak boleh kosong");
        }
        this.penyewa = penyewa;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas tidak boleh kosong");
        }
        this.petugas = petugas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!"AKTIF".equals(status) && !"SELESAI".equals(status)) {
            throw new IllegalArgumentException("Status harus AKTIF atau SELESAI");
        }
        this.status = status;
    }

    /** Daftar detail hanya bisa dibaca dari luar; tambah lewat tambahItem(). */
    public List<DetailPenyewaan> getDetails() {
        return Collections.unmodifiableList(details);
    }
}