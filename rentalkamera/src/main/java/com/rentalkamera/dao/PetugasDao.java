package com.rentalkamera.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.rentalkamera.model.Petugas;
import com.rentalkamera.util.Koneksi;

/** Akses tabel petugas, dipakai untuk login. */
public class PetugasDao {

    /**
     * Mencari petugas dengan username dan password yang cocok.
     * Password di database disimpan sebagai hash SHA-256, jadi dibandingkan lewat SHA2() di SQL.
     *
     * @return objek Petugas bila cocok, atau null bila username/password salah
     */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas "
                + "WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                }
                return null;
            }
        }
    }
}