// File: src/com/sanchaycinemas/panels/SignupPanel.java
package com.sanchaycinemas.panels;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import com.sanchaycinemas.SanchayCinemas;
import com.sanchaycinemas.DatabaseConnection;

public class SignupPanel extends JPanel {
    private SanchayCinemas mainFrame;
    private JTextField nameField, phoneField, emailField, usernameField;
    private JPasswordField passwordField;

    public SignupPanel(SanchayCinemas mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(new Color(20, 20, 40));
        
        initComponents();
    }

    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel titleLabel = new JLabel("🎬 Create New Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(40, 40, 60));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 215, 0), 2),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(8, 8, 8, 8);
        formGbc.fill = GridBagConstraints.HORIZONTAL;

        formGbc.gridy = 0;
        formGbc.gridx = 0;
        formPanel.add(createLabel("Name:"), formGbc);
        nameField = new JTextField(20);
        formGbc.gridx = 1;
        formPanel.add(nameField, formGbc);

        formGbc.gridy = 1;
        formGbc.gridx = 0;
        formPanel.add(createLabel("Phone Number:"), formGbc);
        phoneField = new JTextField(20);
        formGbc.gridx = 1;
        formPanel.add(phoneField, formGbc);

        formGbc.gridy = 2;
        formGbc.gridx = 0;
        formPanel.add(createLabel("Email ID:"), formGbc);
        emailField = new JTextField(20);
        formGbc.gridx = 1;
        formPanel.add(emailField, formGbc);

        formGbc.gridy = 3;
        formGbc.gridx = 0;
        formPanel.add(createLabel("Username:"), formGbc);
        usernameField = new JTextField(20);
        formGbc.gridx = 1;
        formPanel.add(usernameField, formGbc);

        formGbc.gridy = 4;
        formGbc.gridx = 0;
        formPanel.add(createLabel("Password:"), formGbc);
        passwordField = new JPasswordField(20);
        formGbc.gridx = 1;
        formPanel.add(passwordField, formGbc);

        gbc.gridy = 1;
        gbc.gridwidth = 2;
        add(formPanel, gbc);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(255, 215, 0));
        registerBtn.setForeground(Color.BLACK);
        registerBtn.setFont(new Font("Arial", Font.BOLD, 16));
        registerBtn.setFocusPainted(false);
        registerBtn.setPreferredSize(new Dimension(200, 40));
        gbc.gridy = 2;
        add(registerBtn, gbc);

        JButton backBtn = new JButton("Back to Login");
        backBtn.setBackground(new Color(100, 100, 150));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setFocusPainted(false);
        backBtn.setPreferredSize(new Dimension(180, 35));
        gbc.gridy = 3;
        add(backBtn, gbc);

        registerBtn.addActionListener(event -> handleRegistration());
        backBtn.addActionListener(event -> mainFrame.showPanel("LOGIN"));
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        return label;
    }

    private void handleRegistration() {
        try {
            if (nameField.getText().trim().isEmpty() || 
                phoneField.getText().trim().isEmpty() ||
                emailField.getText().trim().isEmpty() ||
                usernameField.getText().trim().isEmpty() ||
                passwordField.getPassword().length == 0) {
                JOptionPane.showMessageDialog(this, 
                    "Please fill all fields!", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            String phone = phoneField.getText().trim();
            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter a valid 10-digit phone number!", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            String sql = "INSERT INTO users (name, phone, email, username, password) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql);
            stmt.setString(1, nameField.getText().trim());
            stmt.setString(2, phone);
            stmt.setString(3, emailField.getText().trim());
            stmt.setString(4, usernameField.getText().trim());
            stmt.setString(5, new String(passwordField.getPassword()));
            
            stmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, 
                "Registration Successful!\nPlease login with your credentials.", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            mainFrame.showPanel("LOGIN");
            
        } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this, 
                    "Username already exists!", 
                    "Registration Error", 
                    JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Database Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
            ex.printStackTrace();
        }
    }

    private void clearFields() {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        usernameField.setText("");
        passwordField.setText("");
    }
}