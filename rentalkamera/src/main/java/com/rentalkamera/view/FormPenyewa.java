package com.rentalkamera.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

import com.rentalkamera.dao.PenyewaDao;
import com.rentalkamera.model.Mahasiswa;
import com.rentalkamera.model.Penyewa;
import com.rentalkamera.model.Umum;

/**
 * Form CRUD master Penyewa (Mahasiswa dan Umum).
 * Form ini tidak berisi SQL: semua akses data lewat PenyewaDao.
 */
public class FormPenyewa extends JFrame {

    private static final String SEMUA = "Semua";
    private static final String MAHASISWA = "Mahasiswa";
    private static final String UMUM = "Umum";

    private final PenyewaDao dao = new PenyewaDao();
    private List<Penyewa> data = new ArrayList<>();
    private Penyewa terpilih; // baris yang sedang dipilih di tabel

    // Input
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{MAHASISWA, UMUM});
    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtNoHp = new JTextField(18);
    private final JTextField txtNim = new JTextField(18);
    private final JTextField txtProdi = new JTextField(18);
    private final JTextField txtNoKtp = new JTextField(18);
    private final JTextField txtAlamat = new JTextField(18);

    // Pencarian
    private final JTextField txtCari = new JTextField(20);
    private final JComboBox<String> cmbFilterJenis = new JComboBox<>(new String[]{SEMUA, MAHASISWA, UMUM});

    // Tabel
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"ID", "Jenis", "Nama", "No HP", "NIM / No KTP", "Prodi / Alamat"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // tabel hanya untuk dibaca
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    public FormPenyewa() {
        setTitle("Data Penyewa");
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
        panel.add(new JLabel("Cari (nama / NIM / No KTP):"));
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
        panel.setBorder(BorderFactory.createTitledBorder("Data Penyewa"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;


        String[] label = {"Jenis", "Nama", "No HP", "NIM", "Prodi", "No KTP", "Alamat"};
        java.awt.Component[] isian = {cmbJenis, txtNama, txtNoHp, txtNim, txtProdi, txtNoKtp, txtAlamat};
        for (int i = 0; i < label.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            panel.add(new JLabel(label[i]), gbc);
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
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
            Penyewa baru = buatDariForm(0); // id 0, MySQL yang membuat id
            dao.simpan(baru);
            info("Data penyewa berhasil disimpan.");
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
            Penyewa diubah = buatDariForm(terpilih.getId());
            dao.ubah(diubah);
            info("Data penyewa berhasil diubah.");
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
                "Hapus penyewa \"" + terpilih.getNama() + "\"?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.hapus(terpilih);
            info("Data penyewa berhasil dihapus.");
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
        int[] lebar = {40, 90, 150, 110, 150, 150};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    private void isiTabel() {
        modelTabel.setRowCount(0);
        for (Penyewa p : data) {
            // getNim() dan getNoKtp() polimorfis: yang tidak dimiliki mengembalikan null
            String identitas = p.getNim() != null ? p.getNim() : p.getNoKtp();
            String keterangan = p.getProdi() != null ? p.getProdi() : p.getAlamat();
            modelTabel.addRow(new Object[]{p.getId(), p.getJenis(), p.getNama(), p.getNoHp(),
                    identitas, keterangan});
        }
    }

    private void pilihBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            return;
        }
        terpilih = data.get(baris);
        cmbJenis.setSelectedItem(terpilih.getJenis());
        txtNama.setText(terpilih.getNama());
        txtNoHp.setText(terpilih.getNoHp());
        txtNim.setText(nilai(terpilih.getNim()));
        txtProdi.setText(nilai(terpilih.getProdi()));
        txtNoKtp.setText(nilai(terpilih.getNoKtp()));
        txtAlamat.setText(nilai(terpilih.getAlamat()));
        aturKolomSesuaiJenis();
    }

    /** Membuat objek Mahasiswa atau Umum dari isi form. Validasi dilakukan oleh setter di model. */
    private Penyewa buatDariForm(int id) {
        String nama = txtNama.getText();
        String noHp = txtNoHp.getText().trim();
        if (MAHASISWA.equals(cmbJenis.getSelectedItem())) {
            return new Mahasiswa(id, nama, noHp, txtNim.getText(), txtProdi.getText());
        }
        return new Umum(id, nama, noHp, txtNoKtp.getText(), txtAlamat.getText());
    }

    /** Mahasiswa mengisi NIM dan Prodi; Umum mengisi No KTP dan Alamat. */
    private void aturKolomSesuaiJenis() {
        boolean mahasiswa = MAHASISWA.equals(cmbJenis.getSelectedItem());
        txtNim.setEnabled(mahasiswa);
        txtProdi.setEnabled(mahasiswa);
        txtNoKtp.setEnabled(!mahasiswa);
        txtAlamat.setEnabled(!mahasiswa);
        if (mahasiswa) {
            txtNoKtp.setText("");
            txtAlamat.setText("");
        } else {
            txtNim.setText("");
            txtProdi.setText("");
        }
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        cmbJenis.setSelectedItem(MAHASISWA);
        txtNama.setText("");
        txtNoHp.setText("");
        txtNim.setText("");
        txtProdi.setText("");
        txtNoKtp.setText("");
        txtAlamat.setText("");
        aturKolomSesuaiJenis();
    }

    private String nilai(String teks) {
        return teks == null ? "" : teks;
    }

    /** Mengubah error MySQL menjadi pesan yang mudah dipahami (Q1). */
    private void tampilkanErrorSql(SQLException e) {
        String pesan;
        if (e.getErrorCode() == 1062) {
            pesan = "Data duplikat: NIM atau No KTP sudah terdaftar.";
        } else if (e.getErrorCode() == 1451) {
            pesan = "Penyewa ini tidak bisa dihapus karena sudah memiliki transaksi penyewaan.";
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