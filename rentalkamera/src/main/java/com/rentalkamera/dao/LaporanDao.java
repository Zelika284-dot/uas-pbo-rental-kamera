package com.rentalkamera.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.rentalkamera.util.Koneksi;

/** Query laporan (hanya membaca). Semua query memakai PreparedStatement. */
public class LaporanDao {

    /** Satu baris rekap: pemakaian satu perlengkapan pada suatu periode. */
    public static class BarisRekap {
        private final String kode;
        private final String nama;
        private final String jenis;
        private final int jumlahTransaksi;
        private final int totalUnit;
        private final double totalDenda;

        public BarisRekap(String kode, String nama, String jenis, int jumlahTransaksi, int totalUnit,
                          double totalDenda) {
            this.kode = kode;
            this.nama = nama;
            this.jenis = jenis;
            this.jumlahTransaksi = jumlahTransaksi;
            this.totalUnit = totalUnit;
            this.totalDenda = totalDenda;
        }

        public String getKode() {
            return kode;
        }

        public String getNama() {
            return nama;
        }

        public String getJenis() {
            return jenis;
        }

        public int getJumlahTransaksi() {
            return jumlahTransaksi;
        }

        public int getTotalUnit() {
            return totalUnit;
        }

        public double getTotalDenda() {
            return totalDenda;
        }
    }

    /**
     * L2: rekap penyewaan per perlengkapan pada periode tertentu.
     * JOIN 3 tabel (penyewaan, detail_penyewaan, perlengkapan) + GROUP BY + COUNT dan SUM.
     */
    public List<BarisRekap> rekapPerPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT p.kode, p.nama, p.jenis, "
                + "COUNT(DISTINCT h.no) AS jumlah_transaksi, "
                + "SUM(d.jumlah) AS total_unit, "
                + "SUM(d.denda) AS total_denda "
                + "FROM penyewaan h "
                + "JOIN detail_penyewaan d ON d.no_penyewaan = h.no "
                + "JOIN perlengkapan p ON p.kode = d.kode_perlengkapan "
                + "WHERE h.tanggal_sewa BETWEEN ? AND ? "
                + "GROUP BY p.kode, p.nama, p.jenis "
                + "ORDER BY total_unit DESC, p.kode";

        List<BarisRekap> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new BarisRekap(rs.getString("kode"), rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("jumlah_transaksi"), rs.getInt("total_unit"), rs.getDouble("total_denda")));
                }
            }
        }
        return hasil;
    }
}