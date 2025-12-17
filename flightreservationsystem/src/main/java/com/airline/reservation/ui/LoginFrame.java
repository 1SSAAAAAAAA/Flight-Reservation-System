package com.airline.reservation.ui;

import com.airline.reservation.model.User;
import com.airline.reservation.service.AuthenticationService;
import com.airline.reservation.ui.components.StyleConstants;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private final AuthenticationService authService;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        this.authService = new AuthenticationService();
        
        setTitle("Flight Reservation System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initializeComponents();
    }

    private void initializeComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(StyleConstants.BACKGROUND_LIGHT_GRAY);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridBagLayout());
        centerPanel.setBackground(StyleConstants.BACKGROUND_LIGHT_GRAY);
        
        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));
        loginPanel.setBackground(StyleConstants.WHITE);
        loginPanel.setBorder(BorderFactory.createEmptyBorder(
            StyleConstants.SPACING_XL,
            StyleConstants.SPACING_XL,
            StyleConstants.SPACING_XL,
            StyleConstants.SPACING_XL
        ));
        
        JLabel titleLabel = new JLabel("Login");
        titleLabel.setFont(StyleConstants.FONT_TITLE);
        titleLabel.setForeground(StyleConstants.TEXT_DARK_GRAY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(titleLabel);
        
        loginPanel.add(Box.createVerticalStrut(StyleConstants.SPACING_XL));
        
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(StyleConstants.FONT_REGULAR);
        usernameLabel.setForeground(StyleConstants.TEXT_DARK_GRAY);
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginPanel.add(usernameLabel);
        
        loginPanel.add(Box.createVerticalStrut(StyleConstants.SPACING_XS));
        
        usernameField = new JTextField();
        usernameField.setFont(StyleConstants.FONT_REGULAR);
        usernameField.setPreferredSize(new Dimension(320, StyleConstants.INPUT_HEIGHT));
        usernameField.setMaximumSize(new Dimension(320, StyleConstants.INPUT_HEIGHT));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginPanel.add(usernameField);
        
        loginPanel.add(Box.createVerticalStrut(StyleConstants.SPACING_MD));
        
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(StyleConstants.FONT_REGULAR);
        passwordLabel.setForeground(StyleConstants.TEXT_DARK_GRAY);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginPanel.add(passwordLabel);
        
        loginPanel.add(Box.createVerticalStrut(StyleConstants.SPACING_XS));
        
        passwordField = new JPasswordField();
        passwordField.setFont(StyleConstants.FONT_REGULAR);
        passwordField.setPreferredSize(new Dimension(320, StyleConstants.INPUT_HEIGHT));
        passwordField.setMaximumSize(new Dimension(320, StyleConstants.INPUT_HEIGHT));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginPanel.add(passwordField);
        
        loginPanel.add(Box.createVerticalStrut(StyleConstants.SPACING_LG));
        
        JButton loginButton = new JButton("Login");
        loginButton.setFont(StyleConstants.FONT_MEDIUM);
        loginButton.setBackground(StyleConstants.PRIMARY_BLUE);
        loginButton.setForeground(StyleConstants.WHITE);
        loginButton.setPreferredSize(new Dimension(320, StyleConstants.BUTTON_HEIGHT));
        loginButton.setMaximumSize(new Dimension(320, StyleConstants.BUTTON_HEIGHT));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> performLogin());
        loginPanel.add(loginButton);
        
        loginPanel.add(Box.createVerticalStrut(StyleConstants.SPACING_MD));
        
        JLabel infoLabel = new JLabel("<html><div style='text-align: center;'>Default credentials:<br>admin/admin123, staff1/staff123, passenger1/pass123</div></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(StyleConstants.TEXT_DARK_GRAY);
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(infoLabel);
        
        centerPanel.add(loginPanel);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        passwordField.addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password");
            return;
        }

        try {
            User user = authService.login(username, password);
            if (user != null) {
                dispose();
                SwingUtilities.invokeLater(() -> {
                    MainFrame mainFrame = new MainFrame(authService);
                    mainFrame.setVisible(true);
                });
            } else {
                showError("Invalid username or password");
                passwordField.setText("");
            }
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}