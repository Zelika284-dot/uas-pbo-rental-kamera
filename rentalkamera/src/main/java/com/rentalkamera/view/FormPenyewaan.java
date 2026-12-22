package com.rentalkamera.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.rentalkamera.dao.PenyewaDao;
import com.rentalkamera.dao.PerlengkapanDao;
import com.rentalkamera.model.DetailPenyewaan;
import com.rentalkamera.model.Penyewa;
import com.rentalkamera.model.Penyewaan;
import com.rentalkamera.model.Perlengkapan;
import com.rentalkamera.model.Petugas;
import com.rentalkamera.service.PenyewaanService;
import com.rentalkamera.util.Rupiah;

/**
 * Form transaksi master-detail. Tab 1: sewa baru (header + banyak barang).
 * Tab 2: pengembalian. Form tidak berisi SQL maupun aturan bisnis; semuanya lewat PenyewaanService.
 */
public class FormPenyewaan extends JFrame {

    private final Petugas petugas;
    private final PenyewaanService service = new PenyewaanService();
    private final PenyewaDao penyewaDao = new PenyewaDao();
    private final PerlengkapanDao perlengkapanDao = new PerlengkapanDao();

    // ----- Tab sewa baru -----
    private final List<DetailPenyewaan> draft = new ArrayList<>(); // barang yang sudah ditambahkan
    private final JLabel lblNomor = new JLabel("-");
    private final JComboBox<Penyewa> cmbPenyewa = new JComboBox<>();
    private final JTextField txtTglSewa = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField txtTglKembali = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
    private final JComboBox<Perlengkapan> cmbBarang = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField("1", 5);
    private final DefaultTableModel modelItem = buatModel(
            "Kode", "Nama", "Jenis", "Jumlah", "Subtotal");
    private final JTable tabelItem = new JTable(modelItem);
    private final JLabel lblBatas = new JLabel(" ");
    private final JLabel lblLama = new JLabel("-");
    private final JLabel lblSubtotal = new JLabel("-");
    private final JLabel lblDiskon = new JLabel("-");
    private final JLabel lblTotal = new JLabel("-");

    // ----- Tab pengembalian -----
    private List<Penyewaan> aktif = new ArrayList<>();
    private final DefaultTableModel modelAktif = buatModel(
            "No", "Penyewa", "Tgl Sewa", "Rencana Kembali", "Jumlah Barang");
    private final JTable tabelAktif = new JTable(modelAktif);
    private final JTextField txtTglAktual = new JTextField(LocalDate.now().toString(), 10);

    public FormPenyewaan(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Transaksi Penyewaan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(860, 600);
        setLocationRelativeTo(null);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Sewa Baru", buatTabSewa());
        tab.addTab("Pengembalian", buatTabKembali());
        add(tab, BorderLayout.CENTER);
        tab.addChangeListener(e -> {
            if (tab.getSelectedIndex() == 1) {
                muatAktif();
            }
        });

        muatMaster();
        siapkanTransaksiBaru();
    }

    private static DefaultTableModel buatModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // ================= Tab Sewa Baru =================

    private JPanel buatTabSewa() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Header transaksi
        JPanel header = new JPanel(new GridBagLayout());
        header.setBorder(BorderFactory.createTitledBorder("Header Transaksi"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        tambahBaris(header, g, 0, "No Transaksi", lblNomor, "Petugas", new JLabel(petugas.getNama()));
        tambahBaris(header, g, 1, "Penyewa", cmbPenyewa, "Tgl Sewa (yyyy-MM-dd)", txtTglSewa);
        tambahBaris(header, g, 2, "", new JLabel(), "Rencana Kembali", txtTglKembali);
        cmbPenyewa.setPrototypeDisplayValue(null);
        cmbPenyewa.addActionListener(e -> hitungUlang());
        txtTglSewa.addActionListener(e -> hitungUlang());
        txtTglKembali.addActionListener(e -> hitungUlang());

        // Tambah barang
        JPanel tambah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        tambah.setBorder(BorderFactory.createTitledBorder("Detail Barang"));
        tambah.add(new JLabel("Barang:"));
        tambah.add(cmbBarang);
        tambah.add(new JLabel("Jumlah:"));
        tambah.add(txtJumlah);
        JButton btnTambah = new JButton("Tambah");
        JButton btnHapusItem = new JButton("Hapus Baris");
        btnTambah.addActionListener(e -> tambahBarang());
        btnHapusItem.addActionListener(e -> hapusBaris());
        tambah.add(btnTambah);
        tambah.add(btnHapusItem);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(header, BorderLayout.NORTH);
        atas.add(tambah, BorderLayout.SOUTH);
        root.add(atas, BorderLayout.NORTH);

        tabelItem.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        root.add(new JScrollPane(tabelItem), BorderLayout.CENTER);

        // Ringkasan + tombol
        JPanel ringkasan = new JPanel(new GridBagLayout());
        ringkasan.setBorder(BorderFactory.createTitledBorder("Ringkasan"));
        GridBagConstraints r = new GridBagConstraints();
        r.insets = new Insets(2, 6, 2, 6);
        r.anchor = GridBagConstraints.WEST;
        tambahBaris(ringkasan, r, 0, "Lama sewa", lblLama, "Subtotal", lblSubtotal);
        tambahBaris(ringkasan, r, 1, "Diskon", lblDiskon, "Total bayar", lblTotal);
        r.gridx = 0;
        r.gridy = 2;
        r.gridwidth = 4;
        ringkasan.add(lblBatas, r);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnSimpan = new JButton("Simpan Transaksi");
        JButton btnBaru = new JButton("Transaksi Baru");
        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnBaru.addActionListener(e -> siapkanTransaksiBaru());
        tombol.add(btnBaru);
        tombol.add(btnSimpan);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(ringkasan, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);
        root.add(bawah, BorderLayout.SOUTH);
        return root;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints g, int baris,
                             String label1, java.awt.Component isi1, String label2, java.awt.Component isi2) {
        g.gridy = baris;
        g.gridwidth = 1;
        g.fill = GridBagConstraints.NONE;
        g.gridx = 0;
        panel.add(new JLabel(label1), g);
        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        panel.add(isi1, g);
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        g.gridx = 2;
        panel.add(new JLabel(label2), g);
        g.gridx = 3;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        panel.add(isi2, g);
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
    }

    private void muatMaster() {
        try {
            cmbPenyewa.removeAllItems();
            for (Penyewa p : penyewaDao.cariSemua()) {
                cmbPenyewa.addItem(p);
            }
            cmbBarang.removeAllItems();
            for (Perlengkapan p : perlengkapanDao.cariSemua()) {
                cmbBarang.addItem(p);
            }
        } catch (SQLException e) {
            kesalahanDb(e);
        }
    }

    private void siapkanTransaksiBaru() {
        draft.clear();
        txtTglSewa.setText(LocalDate.now().toString());
        txtTglKembali.setText(LocalDate.now().plusDays(1).toString());
        txtJumlah.setText("1");
        try {
            lblNomor.setText(service.nomorBerikut());
            // stok di combo harus segar setelah transaksi sebelumnya
            Object dipilih = cmbBarang.getSelectedItem();
            muatMaster();
            if (dipilih != null) {
                cmbBarang.setSelectedItem(dipilih);
            }
        } catch (SQLException e) {
            kesalahanDb(e);
        }
        segarkanItem();
    }

    private void tambahBarang() {
        Perlengkapan barang = (Perlengkapan) cmbBarang.getSelectedItem();
        if (barang == null) {
            peringatan("Pilih barang terlebih dahulu.");
            return;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
        } catch (NumberFormatException e) {
            peringatan("Jumlah harus berupa angka bulat.");
            return;
        }
        try {
            // Bila barang yang sama ditambahkan lagi, jumlahnya digabung menjadi satu baris
            for (DetailPenyewaan d : draft) {
                if (d.getPerlengkapan().getKode().equals(barang.getKode())) {
                    jumlah += d.getJumlah();
                    draft.remove(d);
                    break;
                }
            }
            draft.add(new DetailPenyewaan(barang, jumlah)); // setter memvalidasi jumlah > 0
        } catch (IllegalArgumentException e) {
            peringatan(e.getMessage());
            return;
        }
        segarkanItem();
    }

    private void hapusBaris() {
        int baris = tabelItem.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih dulu baris barang yang ingin dihapus.");
            return;
        }
        draft.remove(baris);
        segarkanItem();
    }

    private void segarkanItem() {
        modelItem.setRowCount(0);
        int hari = lamaSewaAman();
        for (DetailPenyewaan d : draft) {
            Perlengkapan p = d.getPerlengkapan();
            modelItem.addRow(new Object[]{p.getKode(), p.getNama(), p.getJenis(), d.getJumlah(),
                    Rupiah.format(d.getSubtotal(hari))});
        }
        hitungUlang();
    }

    /** Membuat objek Penyewaan dari isi form. Bisa melempar IllegalArgumentException (validasi model). */
    private Penyewaan buatPenyewaan() {
        Penyewa penyewa = (Penyewa) cmbPenyewa.getSelectedItem();
        if (penyewa == null) {
            throw new IllegalArgumentException("Pilih penyewa terlebih dahulu.");
        }
        LocalDate sewa;
        LocalDate kembali;
        try {
            sewa = LocalDate.parse(txtTglSewa.getText().trim());
            kembali = LocalDate.parse(txtTglKembali.getText().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, contoh 2026-12-22.");
        }
        Penyewaan p = new Penyewaan(lblNomor.getText(), sewa, kembali, penyewa, petugas);
        for (DetailPenyewaan d : draft) {
            p.tambahItem(d); // overloading: versi yang menerima DetailPenyewaan
        }
        return p;
    }

    private int lamaSewaAman() {
        try {
            return buatPenyewaan().getLamaSewa();
        } catch (IllegalArgumentException e) {
            return 1;
        }
    }

    /** Menghitung ringkasan di layar. Bila isian belum valid, ringkasan dikosongkan. */
    private void hitungUlang() {
        try {
            Penyewaan p = buatPenyewaan();
            lblLama.setText(p.getLamaSewa() + " hari");
            lblSubtotal.setText(Rupiah.format(p.getSubtotal()));
            lblDiskon.setText(Rupiah.format(p.getTotalDiskon()));
            lblTotal.setText(Rupiah.format(p.getTotalBiaya()));
            lblBatas.setText("Barang dipilih: " + p.getTotalJumlah() + " dari batas "
                    + p.getPenyewa().getBatasSewa() + " (" + p.getPenyewa().getJenis() + ")");
        } catch (IllegalArgumentException e) {
            lblLama.setText("-");
            lblSubtotal.setText("-");
            lblDiskon.setText("-");
            lblTotal.setText("-");
            lblBatas.setText(e.getMessage());
        }
    }

    private void simpanTransaksi() {
        try {
            Penyewaan p = buatPenyewaan();
            service.sewa(p); // cek batas + stok, lalu simpan dalam satu transaksi
            JOptionPane.showMessageDialog(this,
                    "Transaksi " + p.getNo() + " berhasil disimpan.\nTotal bayar: " + Rupiah.format(p.getTotalBiaya()),
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            siapkanTransaksiBaru();
        } catch (IllegalArgumentException e) {
            peringatan(e.getMessage()); // aturan bisnis / validasi
        } catch (SQLException e) {
            kesalahanDb(e);
        }
    }

    // ================= Tab Pengembalian =================

    private JPanel buatTabKembali() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        root.add(new JLabel("Transaksi yang belum dikembalikan (pilih satu):"), BorderLayout.NORTH);

        tabelAktif.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        root.add(new JScrollPane(tabelAktif), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bawah.add(new JLabel("Tanggal kembali (yyyy-MM-dd):"));
        bawah.add(txtTglAktual);
        JButton btnKembali = new JButton("Proses Pengembalian");
        JButton btnMuat = new JButton("Muat Ulang");
        btnKembali.addActionListener(e -> prosesKembali());
        btnMuat.addActionListener(e -> muatAktif());
        bawah.add(btnKembali);
        bawah.add(btnMuat);
        root.add(bawah, BorderLayout.SOUTH);
        return root;
    }

    private void muatAktif() {
        try {
            aktif = service.daftarAktif();
            modelAktif.setRowCount(0);
            for (Penyewaan p : aktif) {
                modelAktif.addRow(new Object[]{p.getNo(), p.getPenyewa().getNama(), p.getTanggalSewa(),
                        p.getTanggalRencanaKembali(), p.getTotalJumlah()});
            }
        } catch (SQLException e) {
            kesalahanDb(e);
        }
    }

    private void prosesKembali() {
        int baris = tabelAktif.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih dulu transaksi yang akan dikembalikan.");
            return;
        }
        Penyewaan p = aktif.get(baris);
        try {
            LocalDate aktual;
            try {
                aktual = LocalDate.parse(txtTglAktual.getText().trim());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, contoh 2026-12-22.");
            }
            service.kembalikan(p, aktual);

            StringBuilder rincian = new StringBuilder("Transaksi " + p.getNo() + " selesai.\n\n");
            for (DetailPenyewaan d : p.getDetails()) {
                rincian.append(d.getPerlengkapan().getNama()).append(" x").append(d.getJumlah())
                        .append(" : denda ").append(Rupiah.format(d.getDenda())).append('\n');
            }
            rincian.append("\nTotal denda: ").append(Rupiah.format(p.getTotalDenda()));
            JOptionPane.showMessageDialog(this, rincian.toString(), "Pengembalian Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
            muatAktif();
            muatMaster(); // stok sudah bertambah
        } catch (IllegalArgumentException e) {
            peringatan(e.getMessage());
        } catch (SQLException e) {
            kesalahanDb(e);
        }
    }

    // ================= Pesan =================

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    private void kesalahanDb(SQLException e) {
        String pesan = e.getMessage();
        if (e.getErrorCode() == 1452) {
            pesan = "Data penyewa atau barang tidak ditemukan di database.";
        }
        JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + pesan
                + "\n\nTransaksi dibatalkan, tidak ada data yang berubah.", "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}