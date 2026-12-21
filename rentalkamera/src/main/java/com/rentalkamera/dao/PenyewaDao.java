package com.rentalkamera.dao;

import com.rentalkamera.model.Mahasiswa;
import com.rentalkamera.model.Penyewa;
import com.rentalkamera.model.Umum;
import com.rentalkamera.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel penyewa. Semua query memakai PreparedStatement (D3). */
public class PenyewaDao implements Dao<Penyewa> {

    private static final String KOLOM_CARI = "(nama LIKE ? OR nim LIKE ? OR no_ktp LIKE ?)";

    @Override
    public void simpan(Penyewa p) throws SQLException {
        String sql = "INSERT INTO penyewa (nama, no_hp, jenis, nim, prodi, no_ktp, alamat) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, p);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1)); // id otomatis dari MySQL
                }
            }
        }
    }

    @Override
    public void ubah(Penyewa p) throws SQLException {
        String sql = "UPDATE penyewa SET nama = ?, no_hp = ?, jenis = ?, nim = ?, prodi = ?, "
                + "no_ktp = ?, alamat = ? WHERE id = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.setInt(8, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Penyewa p) throws SQLException {
        String sql = "DELETE FROM penyewa WHERE id = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Penyewa> cariSemua() throws SQLException {
        String sql = "SELECT * FROM penyewa ORDER BY id";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return ambilDaftar(rs);
        }
    }

    // F1: method overloading, dua cara mencari penyewa

    /** Cari berdasarkan nama, NIM, atau No KTP. */
    public List<Penyewa> cari(String kataKunci) throws SQLException {
        String sql = "SELECT * FROM penyewa WHERE " + KOLOM_CARI + " ORDER BY id";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pola = "%" + kataKunci.trim() + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                return ambilDaftar(rs);
            }
        }
    }

    /** Cari berdasarkan kata kunci, dibatasi untuk satu jenis (Mahasiswa atau Umum). */
    public List<Penyewa> cari(String kataKunci, String jenis) throws SQLException {
        String sql = "SELECT * FROM penyewa WHERE jenis = ? AND " + KOLOM_CARI + " ORDER BY id";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pola = "%" + kataKunci.trim() + "%";
            ps.setString(1, jenis);
            ps.setString(2, pola);
            ps.setString(3, pola);
            ps.setString(4, pola);
            try (ResultSet rs = ps.executeQuery()) {
                return ambilDaftar(rs);
            }
        }
    }

    /** Mengisi parameter 1-7 dari objek. Data khusus subclass diambil lewat getter polimorfis. */
    private void isiParameter(PreparedStatement ps, Penyewa p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getNoHp());
        ps.setString(3, p.getJenis());
        ps.setString(4, p.getNim());     // null untuk Umum
        ps.setString(5, p.getProdi());   // null untuk Umum
        ps.setString(6, p.getNoKtp());   // null untuk Mahasiswa
        ps.setString(7, p.getAlamat());  // null untuk Mahasiswa
    }

    private List<Penyewa> ambilDaftar(ResultSet rs) throws SQLException {
        List<Penyewa> daftar = new ArrayList<>();
        while (rs.next()) {
            daftar.add(petakan(rs));
        }
        return daftar;
    }

    /** Mengubah satu baris tabel menjadi objek Mahasiswa atau Umum (upcasting ke Penyewa). */
    private Penyewa petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        if ("Mahasiswa".equals(rs.getString("jenis"))) {
            return new Mahasiswa(id, nama, noHp, rs.getString("nim"), rs.getString("prodi"));
        }
        return new Umum(id, nama, noHp, rs.getString("no_ktp"), rs.getString("alamat"));
    }
}
