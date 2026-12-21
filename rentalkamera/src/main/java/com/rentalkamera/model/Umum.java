package com.rentalkamera.model;

/** Penyewa umum (non-mahasiswa): batas 4 unit, tanpa diskon. */
public class Umum extends Penyewa {

    private static final int BATAS_SEWA = 4;
    private static final double DISKON = 0.0;

    private String noKtp;
    private String alamat;

    public Umum() {
        super();
    }

    public Umum(int id, String nama, String noHp, String noKtp, String alamat) {
        super(id, nama, noHp); // F3
        setNoKtp(noKtp);
        setAlamat(alamat);
    }

    @Override
    public int getBatasSewa() {
        return BATAS_SEWA;
    }

    @Override
    public double getDiskon() {
        return DISKON;
    }

    @Override
    public String getJenis() {
        return "Umum";
    }

    public String getNoKtp() {
        return noKtp;
    }

    public void setNoKtp(String noKtp) {
        if (noKtp == null || noKtp.trim().isEmpty()) {
            throw new IllegalArgumentException("No KTP tidak boleh kosong");
        }
        this.noKtp = noKtp.trim();
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        if (alamat == null || alamat.trim().isEmpty()) {
            throw new IllegalArgumentException("Alamat tidak boleh kosong");
        }
        this.alamat = alamat.trim();
    }
}