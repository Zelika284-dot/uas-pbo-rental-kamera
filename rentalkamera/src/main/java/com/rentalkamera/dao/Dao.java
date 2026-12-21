package com.rentalkamera.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak operasi dasar akses data. Setiap DAO (PenyewaDao, PerlengkapanDao, ...)
 * mengimplementasikan interface ini sehingga bentuknya seragam (F5).
 */
public interface Dao<T> {

    void simpan(T obj) throws SQLException;

    void ubah(T obj) throws SQLException;

    void hapus(T obj) throws SQLException;

    List<T> cariSemua() throws SQLException;
}