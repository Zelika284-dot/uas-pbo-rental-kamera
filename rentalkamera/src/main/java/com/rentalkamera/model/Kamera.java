package com.rentalkamera.model;

/** Kamera: sewa Rp100.000 per unit per hari, denda Rp50.000 per unit per hari. */
public class Kamera extends Perlengkapan {

    private static final double TARIF_PER_HARI = 100_000;
    private static final double DENDA_PER_HARI = 50_000;

    private String merk;
    private String resolusi;

    public Kamera() {
        super();
    }

    public Kamera(String kode, String nama, int stok, String merk, String resolusi) {
        super(kode, nama, stok);
        setMerk(merk);
        setResolusi(resolusi);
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
        return "Kamera";
    }

    @Override
    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        if (merk == null || merk.trim().isEmpty()) {
            throw new IllegalArgumentException("Merk tidak boleh kosong");
        }
        this.merk = merk.trim();
    }

    @Override
    public String getResolusi() {
        return resolusi;
    }

    public void setResolusi(String resolusi) {
        this.resolusi = resolusi;
    }
}