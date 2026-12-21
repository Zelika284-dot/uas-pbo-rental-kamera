package com.rentalkamera.view;

import com.rentalkamera.dao.PetugasDao;
import com.rentalkamera.model.Petugas;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

/** Form login petugas. Form ini tidak berisi SQL; semua akses data lewat PetugasDao. */
public class LoginForm extends JFrame {

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JButton btnLogin = new JButton("Login");
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginForm() {
        setTitle("Login - Rental Kamera");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(buatPanel());
        getRootPane().setDefaultButton(btnLogin); // tombol Enter = klik Login
        btnLogin.addActionListener(e -> prosesLogin());
        pack();
        setResizable(false);
        setLocationRelativeTo(null); // tampil di tengah layar
    }

    private JPanel buatPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        JLabel judul = new JLabel("Rental Kamera");
        judul.setFont(judul.getFont().deriveFont(java.awt.Font.BOLD, 22f));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(judul, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Username"), gbc);
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        gbc.gridy = 3;
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(btnLogin, gbc);

        return panel;
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Validasi input kosong
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah.",
                        "Login gagal", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                return;
            }
            new MenuUtama(petugas).setVisible(true);
            dispose(); // tutup form login
        } catch (SQLException e) {
            // Pesan ramah bila MySQL tidak terhubung (Q1)
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        }
    }
}