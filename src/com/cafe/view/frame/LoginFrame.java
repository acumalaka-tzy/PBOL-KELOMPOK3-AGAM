package com.cafe.view.frame;

import com.cafe.config.DatabaseConnection;
import com.cafe.model.user.User;
import com.cafe.view.AppContext;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.theme.Theme;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Halaman Login aplikasi Warkop Agam POS dengan validasi akun dan status koneksi database.
 */
public class LoginFrame extends JFrame {
    private final AppContext appContext;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel statusLabel;

    public LoginFrame(AppContext appContext) {
        this.appContext = appContext;

        setTitle("Login — Warkop Agam Medan POS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(480, 520));
        setSize(520, 560);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = new JPanel(new BorderLayout(0, Theme.PADDING_MD));
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(28, 28, 24, 28)));
        card.setPreferredSize(new Dimension(400, 420));

        // Header identitas brand Warkop Agam
        JPanel brandBanner = new JPanel(new BorderLayout(0, 4));
        brandBanner.setBackground(Theme.BRAND_DARK);
        brandBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BRAND_DARK_BORDER, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        JLabel brandTitle = new JLabel("WARKOP AGAM MEDAN", SwingConstants.CENTER);
        brandTitle.setFont(Theme.FONT_TITLE);
        brandTitle.setForeground(Color.WHITE);

        JLabel brandSub = new JLabel("Cafe Management & Point of Sale", SwingConstants.CENTER);
        brandSub.setFont(Theme.FONT_SMALL);
        brandSub.setForeground(new Color(0xE2, 0xD9, 0xCD));

        brandBanner.add(brandTitle, BorderLayout.CENTER);
        brandBanner.add(brandSub, BorderLayout.SOUTH);
        card.add(brandBanner, BorderLayout.NORTH);

        // Form login
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(Theme.FONT_BODY_BOLD);
        userLabel.setForeground(Theme.FOREGROUND);
        gbc.gridy = 0;
        gbc.insets = new Insets(4, 0, 4, 0);
        form.add(userLabel, gbc);

        usernameField = new JTextField();
        usernameField.setFont(Theme.FONT_BODY);
        usernameField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        usernameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan username");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(usernameField, gbc);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(Theme.FONT_BODY_BOLD);
        passLabel.setForeground(Theme.FOREGROUND);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(passLabel, gbc);

        passwordField = new JPasswordField();
        passwordField.setFont(Theme.FONT_BODY);
        passwordField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        passwordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan password");
        passwordField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 18, 0);
        form.add(passwordField, gbc);

        PrimaryButton loginButton = new PrimaryButton("Masuk ke Aplikasi");
        loginButton.setPreferredSize(new Dimension(200, 40));
        loginButton.addActionListener(e -> performLogin());
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(loginButton, gbc);

        card.add(form, BorderLayout.CENTER);

        // Status koneksi database
        boolean dbConnected = DatabaseConnection.testConnection();
        statusLabel = new JLabel(
                dbConnected ? "Database PostgreSQL terhubung" : "Database belum terhubung (periksa db.properties)",
                SwingConstants.CENTER);
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(dbConnected ? Theme.SUCCESS : Theme.ERROR);
        card.add(statusLabel, BorderLayout.SOUTH);

        root.add(card);
        setContentPane(root);

        getRootPane().setDefaultButton(loginButton);
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
    }

    private void performLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = appContext.getAuthService().login(username, password);
            MainFrame mainFrame = new MainFrame(appContext, user);
            mainFrame.setVisible(true);
            dispose();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }
}
