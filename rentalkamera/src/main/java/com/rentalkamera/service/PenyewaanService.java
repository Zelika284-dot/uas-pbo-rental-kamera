package com.rentalkamera.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import com.rentalkamera.dao.PenyewaanDao;
import com.rentalkamera.dao.PerlengkapanDao;
import com.rentalkamera.model.DetailPenyewaan;
import com.rentalkamera.model.Penyewaan;
import com.rentalkamera.model.Perlengkapan;

/**
 * Aturan bisnis transaksi penyewaan (D4).
 * Form hanya memanggil class ini; class ini yang memeriksa aturan lalu menyuruh DAO menyimpan.
 * Tidak ada instanceof / if jenis di sini: batas sewa dan denda didapat dari method polimorfis.
 * Pelanggaran aturan dilaporkan lewat IllegalArgumentException.
 */
public class PenyewaanService {

    private final PenyewaanDao penyewaanDao = new PenyewaanDao();
    private final PerlengkapanDao perlengkapanDao = new PerlengkapanDao();

    public String nomorBerikut() throws SQLException {
        return penyewaanDao.nomorBerikut();
    }

    /** Memeriksa semua aturan, lalu menyimpan transaksi baru. */
    public void sewa(Penyewaan p) throws SQLException {
        if (p.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu barang ke transaksi.");
        }

        // Aturan 1: jumlah barang tidak boleh melebihi batas sewa jenis penyewa (override getBatasSewa)
        int batas = p.getPenyewa().getBatasSewa();
        if (p.getTotalJumlah() > batas) {
            throw new IllegalArgumentException("Jumlah barang (" + p.getTotalJumlah() + ") melebihi batas sewa "
                    + p.getPenyewa().getJenis() + ", yaitu " + batas + " barang.");
        }

        // Aturan 2: stok harus cukup. Stok dibaca ulang dari database (bukan dari data lama di layar)
        Map<String, Integer> stokTerkini = new HashMap<>();
        for (Perlengkapan pr : perlengkapanDao.cariSemua()) {
            stokTerkini.put(pr.getKode(), pr.getStok());
        }
        for (DetailPenyewaan d : p.getDetails()) {
            Integer stok = stokTerkini.get(d.getPerlengkapan().getKode());
            if (stok == null) {
                throw new IllegalArgumentException("Barang " + d.getPerlengkapan().getKode() + " tidak ditemukan.");
            }
            if (d.getJumlah() > stok) {
                throw new IllegalArgumentException("Stok " + d.getPerlengkapan().getNama() + " tidak cukup (tersedia "
                        + stok + ", diminta " + d.getJumlah() + ").");
            }
        }

        penyewaanDao.simpan(p); // satu transaksi JDBC
    }

    /** Mencatat pengembalian: denda dihitung polimorfis di model, lalu DAO menyimpan + menambah stok. */
    public void kembalikan(Penyewaan p, LocalDate tanggalAktual) throws SQLException {
        if (!"AKTIF".equals(p.getStatus())) {
            throw new IllegalArgumentException("Transaksi " + p.getNo() + " sudah dikembalikan.");
        }
        if (tanggalAktual == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh kosong.");
        }
        if (tanggalAktual.isBefore(p.getTanggalSewa())) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal sewa.");
        }
        p.kembalikanSemua(tanggalAktual); // tiap detail memanggil hitungDenda() milik Kamera / Aksesori
        penyewaanDao.simpanPengembalian(p);
    }

    public java.util.List<Penyewaan> daftarAktif() throws SQLException {
        return penyewaanDao.cariAktif();
    }
}