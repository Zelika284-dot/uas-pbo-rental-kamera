package com.rentalkamera.model;

/** Penyewa dari kalangan mahasiswa: batas 2 unit, diskon 20%. */
public class Mahasiswa extends Penyewa {

    private static final int BATAS_SEWA = 2;
    private static final double DISKON = 0.20;

    private String nim;
    private String prodi;

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp); // F3: memanggil constructor superclass
        setNim(nim);
        setProdi(prodi);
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
        return "Mahasiswa";
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong");
        }
        this.nim = nim.trim();
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        if (prodi == null || prodi.trim().isEmpty()) {
            throw new IllegalArgumentException("Program studi tidak boleh kosong");
        }
        this.prodi = prodi.trim();
    }
}