package com.rentalkamera;

import java.sql.Connection;
import java.sql.SQLException;

import com.rentalkamera.util.Koneksi;

public class TesKoneksi {
    public static void main(String[] args) {
        try (Connection conn = Koneksi.getConnection()) {
            System.out.println("Berhasil terhubung ke: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }
}