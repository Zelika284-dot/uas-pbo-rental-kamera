package com.rentalkamera.model;

/** Aksesori (tripod, lensa, memori, dll): sewa Rp20.000 per unit per hari, denda Rp10.000 per unit per hari. */
public class Aksesori extends Perlengkapan {

    private static final double TARIF_PER_HARI = 20_000;
    private static final double DENDA_PER_HARI = 10_000;

    private String jenisAksesori;

    public Aksesori() {
        super();
    }

    public Aksesori(String kode, String nama, int stok, String jenisAksesori) {
        super(kode, nama, stok);
        setJenisAksesori(jenisAksesori);
    }

    @Override
    public double hitungTarif(int hari, int jumlah) {
        if (hari <= 0 || jumlah <= 0) {
            throw new IllegalArgumentException("Hari dan jumlah harus lebih dari 0");
        }
        return TARIF_PER_HARI * hari * jumlah;
    }

    @Override
    public double hitungDenda(int hariTerlambat, int jumlah) {
        if (hariTerlambat <= 0) {
            return 0;
        }
        return DENDA_PER_HARI * hariTerlambat * jumlah;
    }

    @Override
    public String getJenis() {
        return "Aksesori";
    }

    @Override
    public String getJenisAksesori() {
        return jenisAksesori;
    }

    public void setJenisAksesori(String jenisAksesori) {
        if (jenisAksesori == null || jenisAksesori.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis aksesori tidak boleh kosong");
        }
        this.jenisAksesori = jenisAksesori.trim();
    }
}