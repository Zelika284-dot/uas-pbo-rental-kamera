package com.rentalkamera.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.rentalkamera.dao.PenyewaanDao;
import com.rentalkamera.model.DetailPenyewaan;
import com.rentalkamera.model.Penyewaan;
import com.rentalkamera.util.Rupiah;

/**
 * Laporan L1: bukti penyewaan untuk satu nomor transaksi.
 * Data dibaca lewat PenyewaanDao; angka total dihitung oleh model (Penyewaan), bukan oleh form.
 * Tombol "Cetak / Simpan PDF" membuka dialog cetak Java; pilih printer "Microsoft Print to PDF"
 * untuk menyimpan sebagai file PDF.
 */
public class FormLaporanBukti extends JFrame {

    private final PenyewaanDao dao = new PenyewaanDao();
    private final JComboBox<String> cmbNomor = new JComboBox<>();
    private final JEditorPane tampilan = new JEditorPane("text/html", "");

    public FormLaporanBukti() {
        setTitle("Laporan L1 - Bukti Penyewaan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(640, 640);
        setLocationRelativeTo(null);

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        atas.add(new JLabel("No Transaksi:"));
        atas.add(cmbNomor);
        JButton btnTampil = new JButton("Tampilkan");
        JButton btnCetak = new JButton("Cetak / Simpan PDF");
        btnTampil.addActionListener(e -> tampilkan());
        btnCetak.addActionListener(e -> cetak());
        atas.add(btnTampil);
        atas.add(btnCetak);
        add(atas, BorderLayout.NORTH);

        tampilan.setEditable(false);
        add(new JScrollPane(tampilan), BorderLayout.CENTER);

        muatNomor();
    }

    private void muatNomor() {
        try {
            cmbNomor.removeAllItems();
            List<Penyewaan> semua = dao.cariSemua();
            for (Penyewaan p : semua) {
                cmbNomor.addItem(p.getNo());
            }
        } catch (SQLException e) {
            kesalahanDb(e);
        }
    }

    private void tampilkan() {
        String no = (String) cmbNomor.getSelectedItem();
        if (no == null) {
            JOptionPane.showMessageDialog(this, "Belum ada transaksi.", "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Penyewaan p = dao.cariByNo(no);
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Transaksi " + no + " tidak ditemukan.", "Perhatian",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            tampilan.setText(buatHtml(p));
            tampilan.setCaretPosition(0);
        } catch (SQLException e) {
            kesalahanDb(e);
        }
    }

    private void cetak() {
        if (tampilan.getText().trim().isEmpty() || !tampilan.getText().contains("BUKTI PENYEWAAN")) {
            JOptionPane.showMessageDialog(this, "Tampilkan dulu bukti yang ingin dicetak.", "Perhatian",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            tampilan.print(); // dialog cetak; pilih "Microsoft Print to PDF" untuk menyimpan PDF
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Pencetakan gagal: " + e.getMessage(), "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Menyusun isi bukti dalam HTML sederhana. Semua angka berasal dari method model. */
    public static String buatHtml(Penyewaan p) {
        StringBuilder h = new StringBuilder();
        h.append("<html><body style='font-family:sans-serif;font-size:12pt'>");
        h.append("<h2 align='center'>BUKTI PENYEWAAN</h2>");
        h.append("<p align='center'>Rental Kamera</p><hr>");
        h.append("<table>");
        baris(h, "No Transaksi", p.getNo());
        baris(h, "Tanggal Sewa", p.getTanggalSewa().toString());
        baris(h, "Rencana Kembali", p.getTanggalRencanaKembali().toString() + " (" + p.getLamaSewa() + " hari)");
        baris(h, "Penyewa", p.getPenyewa().getNama() + " (" + p.getPenyewa().getJenis() + ")");
        baris(h, "No HP", p.getPenyewa().getNoHp());
        baris(h, "Petugas", p.getPetugas().getNama());
        baris(h, "Status", p.getStatus());
        h.append("</table><br>");

        h.append("<table border='1' cellpadding='4' cellspacing='0' width='100%'>");
        h.append("<tr bgcolor='#dddddd'><th>Kode</th><th>Nama</th><th>Jumlah</th><th>Subtotal</th>"
                + "<th>Tgl Kembali</th><th>Denda</th></tr>");
        int hari = p.getLamaSewa();
        for (DetailPenyewaan d : p.getDetails()) {
            h.append("<tr><td>").append(esc(d.getPerlengkapan().getKode())).append("</td><td>")
                    .append(esc(d.getPerlengkapan().getNama())).append("</td><td align='right'>")
                    .append(d.getJumlah()).append("</td><td align='right'>")
                    .append(Rupiah.format(d.getSubtotal(hari))).append("</td><td>")
                    .append(d.getTglKembali() == null ? "-" : d.getTglKembali().toString())
                    .append("</td><td align='right'>").append(Rupiah.format(d.getDenda())).append("</td></tr>");
        }
        h.append("</table><br><table>");
        baris(h, "Subtotal sewa", Rupiah.format(p.getSubtotal()));
        baris(h, "Diskon", Rupiah.format(p.getTotalDiskon()));
        baris(h, "Total sewa", Rupiah.format(p.getTotalBiaya()));
        baris(h, "Total denda", Rupiah.format(p.getTotalDenda()));
        baris(h, "<b>Total bayar</b>", "<b>" + Rupiah.format(p.getTotalBiaya() + p.getTotalDenda()) + "</b>");
        h.append("</table></body></html>");
        return h.toString();
    }

    private static void baris(StringBuilder h, String label, String nilai) {
        h.append("<tr><td>").append(label).append("</td><td>: ")
                .append(label.startsWith("<b>") ? nilai : esc(nilai)).append("</td></tr>");
    }

    /** Mencegah karakter khusus pada nama merusak tampilan HTML. */
    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void kesalahanDb(SQLException e) {
        JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + e.getMessage(), "Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }
}