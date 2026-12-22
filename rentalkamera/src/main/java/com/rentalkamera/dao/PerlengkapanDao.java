package com.rentalkamera.dao;

import com.rentalkamera.model.Aksesori;
import com.rentalkamera.model.Kamera;
import com.rentalkamera.model.Perlengkapan;
import com.rentalkamera.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel perlengkapan. Semua query memakai PreparedStatement (D3). */
public class PerlengkapanDao implements Dao<Perlengkapan> {

    private static final String KOLOM_CARI = "(kode LIKE ? OR nama LIKE ? OR merk LIKE ?)";

    @Override
    public void simpan(Perlengkapan p) throws SQLException {
        String sql = "INSERT INTO perlengkapan (kode, nama, stok, jenis, merk, resolusi, jenis_aksesori) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            isiParameter(ps, p, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Perlengkapan p) throws SQLException {
        String sql = "UPDATE perlengkapan SET nama = ?, stok = ?, jenis = ?, merk = ?, resolusi = ?, "
                + "jenis_aksesori = ? WHERE kode = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, p, 1);
            ps.setString(7, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Perlengkapan p) throws SQLException {
        String sql = "DELETE FROM perlengkapan WHERE kode = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Perlengkapan> cariSemua() throws SQLException {
        String sql = "SELECT * FROM perlengkapan ORDER BY kode";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return ambilDaftar(rs);
        }
    }

    /** Memeriksa apakah kode sudah dipakai (untuk menolak kode duplikat sebelum menyimpan). */
    public boolean kodeSudahAda(String kode) throws SQLException {
        String sql = "SELECT 1 FROM perlengkapan WHERE kode = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // F1: method overloading, dua cara mencari perlengkapan

    /** Cari berdasarkan kode, nama, atau merk. */
    public List<Perlengkapan> cari(String kataKunci) throws SQLException {
        String sql = "SELECT * FROM perlengkapan WHERE " + KOLOM_CARI + " ORDER BY kode";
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

    /** Cari berdasarkan kata kunci, dibatasi untuk satu jenis (Kamera atau Aksesori). */
    public List<Perlengkapan> cari(String kataKunci, String jenis) throws SQLException {
        String sql = "SELECT * FROM perlengkapan WHERE jenis = ? AND " + KOLOM_CARI + " ORDER BY kode";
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

    /**
     * Mengisi parameter berurutan mulai dari indeks awal: nama, stok, jenis, merk, resolusi,
     * jenis_aksesori. Data khusus subclass diambil lewat getter polimorfis (null bila tidak punya).
     */
    private void isiParameter(PreparedStatement ps, Perlengkapan p, int awal) throws SQLException {
        ps.setString(awal, p.getNama());
        ps.setInt(awal + 1, p.getStok());
        ps.setString(awal + 2, p.getJenis());
        ps.setString(awal + 3, p.getMerk());
        ps.setString(awal + 4, p.getResolusi());
        ps.setString(awal + 5, p.getJenisAksesori());
    }

    private List<Perlengkapan> ambilDaftar(ResultSet rs) throws SQLException {
        List<Perlengkapan> daftar = new ArrayList<>();
        while (rs.next()) {
            daftar.add(petakan(rs));
        }
        return daftar;
    }

    /** Mengubah satu baris tabel menjadi objek Kamera atau Aksesori (upcasting ke Perlengkapan). */
    private Perlengkapan petakan(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        int stok = rs.getInt("stok");
        if ("Kamera".equals(rs.getString("jenis"))) {
            return new Kamera(kode, nama, stok, rs.getString("merk"), rs.getString("resolusi"));
        }
        return new Aksesori(kode, nama, stok, rs.getString("jenis_aksesori"));
    }
}