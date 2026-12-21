package com.rentalkamera;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.rentalkamera.view.LoginForm;

/** Titik masuk aplikasi GUI. Jalankan class ini untuk membuka form login. */
public class Aplikasi {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Jika gagal, pakai tampilan bawaan Java; tidak masalah
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}