package com.rentalkamera;

import java.sql.SQLException;
import java.util.List;

import com.rentalkamera.dao.PenyewaDao;
import com.rentalkamera.model.Mahasiswa;
import com.rentalkamera.model.Penyewa;

/** Uji sementara PenyewaDao dari konsol. Boleh dihapus setelah form CRUD jadi. */
public class TesPenyewaDao {

    public static void main(String[] args) {
        PenyewaDao dao = new PenyewaDao();
        try {
            System.out.println("=== Semua penyewa ===");
            cetak(dao.cariSemua());

            System.out.println("\n=== cari(\"budi\") ===");
            cetak(dao.cari("budi"));

            System.out.println("\n=== cari(\"\", \"Umum\") ===");
            cetak(dao.cari("", "Umum"));

            System.out.println("\n=== Simpan, ubah, hapus ===");
            String nimUji = "999" + (System.currentTimeMillis() % 100000);
            Mahasiswa baru = new Mahasiswa(0, "Penyewa Uji", "081200000000", nimUji, "Sistem Informasi");
            dao.simpan(baru);
            System.out.println("Disimpan, id = " + baru.getId());

            baru.setNama("Penyewa Uji Diubah");
            dao.ubah(baru);
            System.out.println("Setelah diubah: " + dao.cari(nimUji).get(0));

            dao.hapus(baru);
            System.out.println("Setelah dihapus, ditemukan: " + dao.cari(nimUji).size() + " data");
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }

    private static void cetak(List<Penyewa> daftar) {
        for (Penyewa p : daftar) {
            System.out.println(p.getId() + " | " + p);
        }
    }
}