package com.rentalkamera.util;

import java.text.NumberFormat;
import java.util.Locale;

/** Pemformat angka ke bentuk rupiah, misalnya Rp1.250.000. */
public final class Rupiah {

    private Rupiah() {
    }

    public static String format(double nilai) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp" + nf.format(nilai);
    }
}