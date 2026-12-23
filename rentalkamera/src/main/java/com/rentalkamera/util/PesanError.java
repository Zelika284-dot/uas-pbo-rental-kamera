package com.rentalkamera.util;

import java.awt.Component;
import java.sql.SQLException;

import javax.swing.JOptionPane;

/**
 * Satu-satunya tempat yang mengubah SQLException menjadi pesan ramah untuk pengguna.
 * Dipakai oleh semua form, sehingga aturan pesan tidak ditulis ulang di setiap form.
 */
public final class PesanError {

    private static final int DUPLIKAT = 1062;      // nilai unik sudah ada
    private static final int MASIH_DIPAKAI = 1451; // baris induk dihapus padahal masih dipakai
    private static final int INDUK_TIDAK_ADA = 1452; // baris anak merujuk data yang tidak ada

    private PesanError() {
    }

    /** Menampilkan dialog kesalahan database. Pesan khusus dikirim oleh form yang memanggil. */
    public static void tampilkan(Component induk, SQLException e, String pesanDuplikat, String pesanDipakai) {
        String pesan;
        switch (e.getErrorCode()) {
            case DUPLIKAT:
                pesan = pesanDuplikat;
                break;
            case MASIH_DIPAKAI:
                pesan = pesanDipakai;
                break;
            case INDUK_TIDAK_ADA:
                pesan = "Data yang dirujuk tidak ditemukan di database.";
                break;
            default:
                pesan = e.getMessage();
        }
        JOptionPane.showMessageDialog(induk, pesan, "Kesalahan database", JOptionPane.ERROR_MESSAGE);
    }

    /** Versi singkat untuk form yang tidak punya pesan duplikat atau pemakaian khusus. */
    public static void tampilkan(Component induk, SQLException e) {
        tampilkan(induk, e, "Data sudah terdaftar.", "Data masih dipakai oleh data lain.");
    }
}