package com.rentalkamera.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.rentalkamera.dao.LaporanDao;
import com.rentalkamera.dao.LaporanDao.BarisRekap;
import com.rentalkamera.util.Rupiah;

/**
 * Laporan L2: rekap penyewaan per periode (tanggal awal dan akhir).
 * Cetak memakai JTable.print(); pilih printer "Microsoft Print to PDF" untuk menyimpan PDF.
 */
public class FormLaporanRekap extends JFrame {

    private final LaporanDao dao = new LaporanDao();
    private final JTextField txtAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Jenis", "Jumlah Transaksi", "Total Unit", "Total Denda"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final JLabel lblTotal = new JLabel(" ");
    private String judulCetak = "Rekap Penyewaan";

    public FormLaporanRekap() {
        setTitle("Laporan L2 - Rekap Penyewaan per Periode");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 480);
        setLocationRelativeTo(null);

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        atas.add(new JLabel("Tanggal awal (yyyy-MM-dd):"));
        atas.add(txtAwal);
        atas.add(new JLabel("Tanggal akhir:"));
        atas.add(txtAkhir);
        JButton btnTampil = new JButton("Tampilkan");
        JButton btnCetak = new JButton("Cetak / Simpan PDF");
        btnTampil.addActionListener(e -> tampilkan());
        btnCetak.addActionListener(e -> cetak());
        atas.add(btnTampil);
        atas.add(btnCetak);
        add(atas, BorderLayout.NORTH);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bawah.add(lblTotal);
        add(bawah, BorderLayout.SOUTH);
    }

    private void tampilkan() {
        try {
            LocalDate awal = LocalDate.parse(txtAwal.getText().trim());
            LocalDate akhir = LocalDate.parse(txtAkhir.getText().trim());
            if (akhir.isBefore(awal)) {
                peringatan("Tanggal akhir tidak boleh sebelum tanggal awal.");
                return;
            }
            List<BarisRekap> data = dao.rekapPerPeriode(awal, akhir);

            modelTabel.setRowCount(0);
            int sumUnit = 0;
            double sumDenda = 0;
            for (BarisRekap b : data) {
                modelTabel.addRow(new Object[]{b.getKode(), b.getNama(), b.getJenis(), b.getJumlahTransaksi(),
                        b.getTotalUnit(), Rupiah.format(b.getTotalDenda())});
                sumUnit += b.getTotalUnit();
                sumDenda += b.getTotalDenda();
            }
            judulCetak = "Rekap Penyewaan " + awal + " s/d " + akhir;
            if (data.isEmpty()) {
                lblTotal.setText("Tidak ada penyewaan pada periode " + awal + " sampai " + akhir + ".");
            } else {
                lblTotal.setText("Periode " + awal + " s/d " + akhir + " | Jenis barang: " + data.size()
                        + " | Total unit disewa: " + sumUnit + " | Total denda: " + Rupiah.format(sumDenda));
            }
        } catch (DateTimeParseException e) {
            peringatan("Format tanggal harus yyyy-MM-dd, contoh 2026-12-01.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + e.getMessage(), "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetak() {
        if (modelTabel.getRowCount() == 0) {
            peringatan("Tampilkan dulu rekap yang berisi data sebelum dicetak.");
            return;
        }
        try {
            tabel.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(judulCetak),
                    new MessageFormat("Halaman {0}"));
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Pencetakan gagal: " + e.getMessage(), "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }
}