package com.rentalkamera.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya tempat yang membuat koneksi ke MySQL. */
public class Koneksi {

    private static final String FILE_PROPERTI = "db.properties";

    private Koneksi() {
    }

    public static Connection getConnection() throws SQLException {
        Properties prop = new Properties();
        try (InputStream in = Koneksi.class.getClassLoader().getResourceAsStream(FILE_PROPERTI)) {
            if (in == null) {
                throw new SQLException("File " + FILE_PROPERTI + " tidak ditemukan");
            }
            prop.load(in);
        } catch (IOException e) {
            throw new SQLException("Gagal membaca " + FILE_PROPERTI, e);
        }

        try {
            return DriverManager.getConnection(
                    prop.getProperty("db.url"),
                    prop.getProperty("db.user"),
                    prop.getProperty("db.password"));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke MySQL. "
                    + "Pastikan MySQL menyala dan db.properties benar. (" + e.getMessage() + ")", e);
        }
    }
}