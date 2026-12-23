package com.rentalkamera.dao;

import com.rentalkamera.model.DetailPenyewaan;
import com.rentalkamera.model.Penyewa;
import com.rentalkamera.model.Penyewaan;
import com.rentalkamera.model.Perlengkapan;
import com.rentalkamera.model.Petugas;
import com.rentalkamera.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Akses tabel penyewaan (header) dan detail_penyewaan (detail).
 * Operasi yang menyentuh lebih dari satu tabel dijalankan dalam SATU transaksi JDBC (D4):
 * setAutoCommit(false) -> semua query -> commit; bila ada kegagalan -> rollback.
 */
public class PenyewaanDao implements Dao<Penyewaan> {

    // Potongan kondisi tetap (bukan input pengguna); nilainya selalu lewat tanda tanya (?)
    private static final String WHERE_STATUS = "WHERE h.status = ? ";
    private static final String WHERE_NO = "WHERE h.no = ? ";

    private final PenyewaDao penyewaDao = new PenyewaDao();
    private final PerlengkapanDao perlengkapanDao = new PerlengkapanDao();

    /**
     * Menyimpan header + semua detail + mengurangi stok, semuanya dalam satu transaksi.
     * Bila salah satu langkah gagal, tidak ada yang tersimpan.
     */
    @Override
    public void simpan(Penyewaan p) throws SQLException {
        String sqlHeader = "INSERT INTO penyewaan (no, tanggal_sewa, tgl_rencana_kembali, id_penyewa, id_petugas, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_penyewaan (no_penyewaan, kode_perlengkapan, jumlah) VALUES (?, ?, ?)";
        // "AND stok >= ?" menjaga stok tidak pernah minus walau ada dua petugas menyewa bersamaan
        String sqlStok = "UPDATE perlengkapan SET stok = stok - ? WHERE kode = ? AND stok >= ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false); // mulai transaksi

            try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                ps.setString(1, p.getNo());
                ps.setDate(2, Date.valueOf(p.getTanggalSewa()));
                ps.setDate(3, Date.valueOf(p.getTanggalRencanaKembali()));
                ps.setInt(4, p.getPenyewa().getId());
                ps.setInt(5, p.getPetugas().getId());
                ps.setString(6, p.getStatus());
                ps.executeUpdate();
            }

            for (DetailPenyewaan d : p.getDetails()) {
                try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                    ps.setString(1, p.getNo());
                    ps.setString(2, d.getPerlengkapan().getKode());
                    ps.setInt(3, d.getJumlah());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                    ps.setInt(1, d.getJumlah());
                    ps.setString(2, d.getPerlengkapan().getKode());
                    ps.setInt(3, d.getJumlah());
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalArgumentException(
                                "Stok " + d.getPerlengkapan().getNama() + " tidak cukup. Transaksi dibatalkan.");
                    }
                }
            }

            conn.commit(); // semua berhasil -> simpan permanen
        } catch (SQLException | RuntimeException e) {
            batalkan(conn, e); // ada yang gagal -> batalkan semua
            throw e;
        } finally {
            tutup(conn);
        }
    }

    /**
     * Mencatat pengembalian: tgl_kembali + denda tiap detail, stok bertambah, status SELESAI.
     * Denda sudah dihitung polimorfis di model (Penyewaan.kembalikanSemua) sebelum method ini dipanggil.
     */
    public void simpanPengembalian(Penyewaan p) throws SQLException {
        String sqlDetail = "UPDATE detail_penyewaan SET tgl_kembali = ?, denda = ? "
                + "WHERE no_penyewaan = ? AND kode_perlengkapan = ?";
        String sqlStok = "UPDATE perlengkapan SET stok = stok + ? WHERE kode = ?";
        String sqlHeader = "UPDATE penyewaan SET status = ? WHERE no = ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            for (DetailPenyewaan d : p.getDetails()) {
                try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                    ps.setDate(1, Date.valueOf(d.getTglKembali()));
                    ps.setDouble(2, d.getDenda());
                    ps.setString(3, p.getNo());
                    ps.setString(4, d.getPerlengkapan().getKode());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                    ps.setInt(1, d.getJumlah());
                    ps.setString(2, d.getPerlengkapan().getKode());
                    ps.executeUpdate();
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                ps.setString(1, p.getStatus());
                ps.setString(2, p.getNo());
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException | RuntimeException e) {
            batalkan(conn, e);
            throw e;
        } finally {
            tutup(conn);
        }
    }

    /** Mengubah data header saja (tanggal rencana kembali dan status). */
    @Override
    public void ubah(Penyewaan p) throws SQLException {
        String sql = "UPDATE penyewaan SET tgl_rencana_kembali = ?, status = ? WHERE no = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(p.getTanggalRencanaKembali()));
            ps.setString(2, p.getStatus());
            ps.setString(3, p.getNo());
            ps.executeUpdate();
        }
    }

    /**
     * Menghapus transaksi. Barang yang belum kembali dikembalikan dulu ke stok,
     * lalu header dihapus (detail ikut terhapus karena ON DELETE CASCADE). Satu transaksi.
     */
    @Override
    public void hapus(Penyewaan p) throws SQLException {
        String sqlStok = "UPDATE perlengkapan pr JOIN detail_penyewaan d ON d.kode_perlengkapan = pr.kode "
                + "SET pr.stok = pr.stok + d.jumlah WHERE d.no_penyewaan = ? AND d.tgl_kembali IS NULL";
        String sqlHapus = "DELETE FROM penyewaan WHERE no = ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                ps.setString(1, p.getNo());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlHapus)) {
                ps.setString(1, p.getNo());
                ps.executeUpdate();
            }
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            batalkan(conn, e);
            throw e;
        } finally {
            tutup(conn);
        }
    }

    @Override
    public List<Penyewaan> cariSemua() throws SQLException {
        return muat(null, null);
    }

    /** Transaksi yang barangnya belum dikembalikan (status AKTIF). */
    public List<Penyewaan> cariAktif() throws SQLException {
        return muat(WHERE_STATUS, "AKTIF");
    }

    /** Satu transaksi lengkap beserta detailnya, atau null bila nomor tidak ada (untuk laporan L1). */
    public Penyewaan cariByNo(String no) throws SQLException {
        List<Penyewaan> hasil = muat(WHERE_NO, no);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** Nomor transaksi berikutnya, misalnya PNY-004 bila yang terakhir PNY-003. */
    public String nomorBerikut() throws SQLException {
        String sql = "SELECT no FROM penyewaan ORDER BY no DESC LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int terakhir = 0;
            if (rs.next()) {
                try {
                    terakhir = Integer.parseInt(rs.getString("no").replaceAll("\\D", ""));
                } catch (NumberFormatException e) {
                    terakhir = 0;
                }
            }
            return String.format("PNY-%03d", terakhir + 1);
        }
    }

    // ---------- pembantu ----------

    /** Membaca header (dan detailnya). kondisi null berarti semua transaksi. */
    private List<Penyewaan> muat(String kondisi, String nilai) throws SQLException {
        // Master dibaca lewat DAO masing-masing lalu dicocokkan lewat id / kode
        Map<Integer, Penyewa> penyewaById = new HashMap<>();
        for (Penyewa pw : penyewaDao.cariSemua()) {
            penyewaById.put(pw.getId(), pw);
        }
        Map<String, Perlengkapan> alatByKode = new HashMap<>();
        for (Perlengkapan pr : perlengkapanDao.cariSemua()) {
            alatByKode.put(pr.getKode(), pr);
        }

        String sqlHeader = "SELECT h.no, h.tanggal_sewa, h.tgl_rencana_kembali, h.id_penyewa, h.status, "
                + "pt.id AS id_petugas, pt.username, pt.password, pt.nama AS nama_petugas "
                + "FROM penyewaan h JOIN petugas pt ON pt.id = h.id_petugas "
                + (kondisi == null ? "" : kondisi)
                + "ORDER BY h.no";
        String sqlDetail = "SELECT kode_perlengkapan, jumlah, tgl_kembali, denda FROM detail_penyewaan "
                + "WHERE no_penyewaan = ? ORDER BY id";

        List<Penyewaan> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
            if (kondisi != null) {
                ps.setString(1, nilai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Petugas petugas = new Petugas(rs.getInt("id_petugas"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama_petugas"));
                    Penyewaan p = new Penyewaan(rs.getString("no"),
                            rs.getDate("tanggal_sewa").toLocalDate(),
                            rs.getDate("tgl_rencana_kembali").toLocalDate(),
                            penyewaById.get(rs.getInt("id_penyewa")), petugas);
                    p.setStatus(rs.getString("status"));
                    hasil.add(p);
                }
            }
            for (Penyewaan p : hasil) {
                try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                    psDetail.setString(1, p.getNo());
                    try (ResultSet rs = psDetail.executeQuery()) {
                        while (rs.next()) {
                            Date kembali = rs.getDate("tgl_kembali");
                            p.tambahItem(new DetailPenyewaan(
                                    alatByKode.get(rs.getString("kode_perlengkapan")),
                                    rs.getInt("jumlah"),
                                    kembali == null ? null : kembali.toLocalDate(),
                                    rs.getDouble("denda")));
                        }
                    }
                }
            }
        }
        return hasil;
    }

    /** Membatalkan transaksi. Kegagalan rollback dicatat sebagai suppressed agar error asli tidak hilang. */
    private void batalkan(Connection conn, Exception penyebab) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                penyebab.addSuppressed(ex);
            }
        }
    }

    /** Selalu dijalankan: kembalikan autoCommit lalu tutup koneksi agar tidak bocor. */
    private void tutup(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
                // koneksi akan ditutup, tidak ada yang perlu dilakukan
            }
            try {
                conn.close();
            } catch (SQLException ignored) {
                // tidak ada yang perlu dilakukan
            }
        }
    }
}