package com.rentalkamera.view;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

import com.rentalkamera.model.Petugas;

/** Menu utama aplikasi, tampil setelah login berhasil. */
public class MenuUtama extends JFrame {

    private final Petugas petugas;

    public MenuUtama(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Rental Kamera - Menu Utama");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(640, 400);
        setLocationRelativeTo(null);
        setJMenuBar(buatMenuBar());

        JLabel sambutan = new JLabel("Selamat datang, " + petugas.getNama(), SwingConstants.CENTER);
        sambutan.setFont(sambutan.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        sambutan.setBorder(BorderFactory.createEmptyBorder(30, 10, 10, 10));
        add(sambutan, BorderLayout.NORTH);

        JLabel petunjuk = new JLabel("Pilih menu di bagian atas untuk memulai.", SwingConstants.CENTER);
        add(petunjuk, BorderLayout.CENTER);
    }

    private JMenuBar buatMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu data = new JMenu("Data");
        data.add(buatItem("Penyewa", () -> new FormPenyewa().setVisible(true)));
        data.add(buatItem("Perlengkapan", () -> new FormPerlengkapan().setVisible(true)));
        bar.add(data);

        JMenu transaksi = new JMenu("Transaksi");
        transaksi.add(buatItem("Penyewaan", () -> new FormPenyewaan(petugas).setVisible(true)));
        bar.add(transaksi);

        JMenu laporan = new JMenu("Laporan");
        laporan.add(buatItem("Bukti Penyewaan", () -> new FormLaporanBukti().setVisible(true)));
        laporan.add(buatItem("Rekap per Periode", () -> new FormLaporanRekap().setVisible(true)));
        bar.add(laporan);

        JMenu akun = new JMenu("Akun");
        akun.add(buatItem("Keluar", this::keluar));
        bar.add(akun);

        return bar;
    }

    private JMenuItem buatItem(String teks, Runnable aksi) {
        JMenuItem item = new JMenuItem(teks);
        item.addActionListener(e -> aksi.run());
        return item;
    }

    private void belumTersedia(String nama) {
        JOptionPane.showMessageDialog(this, nama + " akan dibuat pada tahap berikutnya.",
                "Belum tersedia", JOptionPane.INFORMATION_MESSAGE);
    }

    private void keluar() {
        int pilihan = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari akun "
                + petugas.getUsername() + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            dispose();
        }
    }
}