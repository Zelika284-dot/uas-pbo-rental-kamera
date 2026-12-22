package com.rentalkamera.view;

import com.rentalkamera.dao.PerlengkapanDao;
import com.rentalkamera.model.Aksesori;
import com.rentalkamera.model.Kamera;
import com.rentalkamera.model.Perlengkapan;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Form CRUD master Perlengkapan (Kamera dan Aksesori).
 * Form ini tidak berisi SQL: semua akses data lewat PerlengkapanDao.
 */
public class FormPerlengkapan extends JFrame {

    private static final String SEMUA = "Semua";
    private static final String KAMERA = "Kamera";
    private static final String AKSESORI = "Aksesori";

    private final PerlengkapanDao dao = new PerlengkapanDao();
    private List<Perlengkapan> data = new ArrayList<>();
    private Perlengkapan terpilih; // baris yang sedang dipilih di tabel

    // Input
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{KAMERA, AKSESORI});
    private final JTextField txtKode = new JTextField(18);
    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtStok = new JTextField(18);
    private final JTextField txtMerk = new JTextField(18);
    private final JTextField txtResolusi = new JTextField(18);
    private final JTextField txtJenisAksesori = new JTextField(18);

    // Pencarian
    private final JTextField txtCari = new JTextField(20);
    private final JComboBox<String> cmbFilterJenis = new JComboBox<>(new String[]{SEMUA, KAMERA, AKSESORI});

    // Tabel
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"Kode", "Jenis", "Nama", "Stok", "Merk / Jenis Aksesori", "Resolusi"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // tabel hanya untuk dibaca
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    public FormPerlengkapan() {
        setTitle("Data Perlengkapan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 520);
        setLocationRelativeTo(null);

        add(buatPanelCari(), BorderLayout.NORTH);
        JPanel sisiKiri = new JPanel(new BorderLayout());
        sisiKiri.add(buatPanelForm(), BorderLayout.NORTH); // form menempel di atas
        add(sisiKiri, BorderLayout.WEST);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        aturLebarKolom();

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });
        cmbJenis.addActionListener(e -> aturKolomSesuaiJenis());

        aturKolomSesuaiJenis();
        muatData();
    }

    // ---------- Tata letak ----------

    private JPanel buatPanelCari() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panel.add(new JLabel("Cari (kode / nama / merk):"));
        panel.add(txtCari);
        panel.add(new JLabel("Jenis:"));
        panel.add(cmbFilterJenis);

        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatData());
        panel.add(btnCari);

        JButton btnSemua = new JButton("Tampilkan Semua");
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterJenis.setSelectedItem(SEMUA);
            muatData();
        });
        panel.add(btnSemua);

        txtCari.addActionListener(e -> muatData()); // Enter di kolom cari
        return panel;
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Data Perlengkapan"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        String[] label = {"Jenis", "Kode", "Nama", "Stok", "Merk", "Resolusi", "Jenis Aksesori"};
        java.awt.Component[] isian = {cmbJenis, txtKode, txtNama, txtStok, txtMerk, txtResolusi, txtJenisAksesori};
        for (int i = 0; i < label.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel(label[i]), gbc);
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL; // semua kolom input selebar sama
            panel.add(isian[i], gbc);
        }
        gbc.fill = GridBagConstraints.NONE;

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        gbc.gridx = 0;
        gbc.gridy = label.length;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 4, 6);
        panel.add(tombol, gbc);
        return panel;
    }

    // ---------- Aksi ----------

    private void simpan() {
        try {
            Perlengkapan baru = buatDariForm(txtKode.getText());
            // Tolak kode duplikat sebelum menyentuh tabel
            if (dao.kodeSudahAda(baru.getKode())) {
                peringatan("Kode \"" + baru.getKode() + "\" sudah terdaftar. Gunakan kode lain.");
                return;
            }
            dao.simpan(baru);
            info("Data perlengkapan berhasil disimpan.");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException e) {
            peringatan(e.getMessage()); // validasi dari setter model (F2)
        } catch (SQLException e) {
            tampilkanErrorSql(e);
        }
    }

    private void ubah() {
        if (terpilih == null) {
            peringatan("Pilih dulu data di tabel yang ingin diubah.");
            return;
        }
        try {
            Perlengkapan diubah = buatDariForm(terpilih.getKode()); // kode tidak boleh berubah
            dao.ubah(diubah);
            info("Data perlengkapan berhasil diubah.");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException e) {
            peringatan(e.getMessage());
        } catch (SQLException e) {
            tampilkanErrorSql(e);
        }
    }

    private void hapus() {
        if (terpilih == null) {
            peringatan("Pilih dulu data di tabel yang ingin dihapus.");
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus perlengkapan \"" + terpilih.getNama() + "\"?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.hapus(terpilih);
            info("Data perlengkapan berhasil dihapus.");
            bersihkan();
            muatData();
        } catch (SQLException e) {
            tampilkanErrorSql(e);
        }
    }

    /** Mengambil data dari database sesuai kata kunci dan filter jenis, lalu menampilkannya di tabel. */
    private void muatData() {
        try {
            String kataKunci = txtCari.getText().trim();
            String jenis = (String) cmbFilterJenis.getSelectedItem();
            if (SEMUA.equals(jenis)) {
                data = kataKunci.isEmpty() ? dao.cariSemua() : dao.cari(kataKunci);
            } else {
                data = dao.cari(kataKunci, jenis);
            }
            isiTabel();
        } catch (SQLException e) {
            tampilkanErrorSql(e);
        }
    }

    // ---------- Bantu ----------

    private void aturLebarKolom() {
        int[] lebar = {80, 90, 200, 60, 170, 100};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    private void isiTabel() {
        modelTabel.setRowCount(0);
        for (Perlengkapan p : data) {
            // getMerk() dan getJenisAksesori() polimorfis: yang tidak dimiliki mengembalikan null
            String keterangan = p.getMerk() != null ? p.getMerk() : p.getJenisAksesori();
            modelTabel.addRow(new Object[]{p.getKode(), p.getJenis(), p.getNama(), p.getStok(),
                    keterangan, nilai(p.getResolusi())});
        }
    }

    private void pilihBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            return;
        }
        terpilih = data.get(baris);
        cmbJenis.setSelectedItem(terpilih.getJenis());
        txtKode.setText(terpilih.getKode());
        txtKode.setEnabled(false); // kode adalah kunci, tidak boleh diubah
        txtNama.setText(terpilih.getNama());
        txtStok.setText(String.valueOf(terpilih.getStok()));
        txtMerk.setText(nilai(terpilih.getMerk()));
        txtResolusi.setText(nilai(terpilih.getResolusi()));
        txtJenisAksesori.setText(nilai(terpilih.getJenisAksesori()));
        aturKolomSesuaiJenis();
    }

    /** Membuat objek Kamera atau Aksesori dari isi form. Validasi dilakukan oleh setter di model. */
    private Perlengkapan buatDariForm(String kode) {
        int stok = bacaStok();
        String nama = txtNama.getText();
        if (KAMERA.equals(cmbJenis.getSelectedItem())) {
            return new Kamera(kode, nama, stok, txtMerk.getText(), txtResolusi.getText().trim());
        }
        return new Aksesori(kode, nama, stok, txtJenisAksesori.getText());
    }

    private int bacaStok() {
        try {
            return Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat");
        }
    }

    /** Kamera mengisi Merk dan Resolusi; Aksesori mengisi Jenis Aksesori. */
    private void aturKolomSesuaiJenis() {
        boolean kamera = KAMERA.equals(cmbJenis.getSelectedItem());
        txtMerk.setEnabled(kamera);
        txtResolusi.setEnabled(kamera);
        txtJenisAksesori.setEnabled(!kamera);
        if (kamera) {
            txtJenisAksesori.setText("");
        } else {
            txtMerk.setText("");
            txtResolusi.setText("");
        }
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        cmbJenis.setSelectedItem(KAMERA);
        txtKode.setText("");
        txtKode.setEnabled(true);
        txtNama.setText("");
        txtStok.setText("");
        txtMerk.setText("");
        txtResolusi.setText("");
        txtJenisAksesori.setText("");
        aturKolomSesuaiJenis();
    }

    private String nilai(String teks) {
        return teks == null ? "" : teks;
    }

    /** Mengubah error MySQL menjadi pesan yang mudah dipahami (Q1). */
    private void tampilkanErrorSql(SQLException e) {
        String pesan;
        if (e.getErrorCode() == 1062) {
            pesan = "Data duplikat: kode perlengkapan sudah terdaftar.";
        } else if (e.getErrorCode() == 1451) {
            pesan = "Perlengkapan ini tidak bisa dihapus karena sudah dipakai dalam transaksi penyewaan.";
        } else {
            pesan = e.getMessage();
        }
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan database", JOptionPane.ERROR_MESSAGE);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}