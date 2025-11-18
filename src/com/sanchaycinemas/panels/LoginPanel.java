// File: src/com/sanchaycinemas/panels/LoginPanel.java
package com.sanchaycinemas.panels;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import com.sanchaycinemas.SanchayCinemas;
import com.sanchaycinemas.DatabaseConnection;

public class LoginPanel extends JPanel {
    private SanchayCinemas mainFrame;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPanel(SanchayCinemas mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(new Color(20, 20, 40));
        
        initComponents();
    }

    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(20, 20, 40));
        
        JLabel cinemaIcon = new JLabel("🎬");
        cinemaIcon.setFont(new Font("Arial", Font.PLAIN, 60));
        cinemaIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel titleLabel = new JLabel("SSS CINEMAS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Experience Cinema Like Never Before");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titlePanel.add(cinemaIcon);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(subtitleLabel);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titlePanel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        add(Box.createRigidArea(new Dimension(0, 30)), gbc);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(40, 40, 60));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 215, 0), 2),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(10, 10, 10, 10);
        formGbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userLabel.setForeground(Color.WHITE);
        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formPanel.add(userLabel, formGbc);

        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        formGbc.gridx = 1;
        formPanel.add(usernameField, formGbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passLabel.setForeground(Color.WHITE);
        formGbc.gridx = 0;
        formGbc.gridy = 1;
        formPanel.add(passLabel, formGbc);

        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        formGbc.gridx = 1;
        formPanel.add(passwordField, formGbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(255, 215, 0));
        loginBtn.setForeground(Color.BLACK);
        loginBtn.setFont(new Font("Arial", Font.BOLD, 16));
        loginBtn.setFocusPainted(false);
        loginBtn.setPreferredSize(new Dimension(200, 40));
        formGbc.gridx = 0;
        formGbc.gridy = 2;
        formGbc.gridwidth = 2;
        formPanel.add(loginBtn, formGbc);

        gbc.gridy = 2;
        gbc.gridwidth = 2;
        add(formPanel, gbc);

        JButton signupBtn = new JButton("Create New Account");
        signupBtn.setBackground(new Color(100, 100, 150));
        signupBtn.setForeground(Color.WHITE);
        signupBtn.setFont(new Font("Arial", Font.BOLD, 14));
        signupBtn.setFocusPainted(false);
        signupBtn.setPreferredSize(new Dimension(200, 35));
        gbc.gridy = 3;
        add(signupBtn, gbc);

        loginBtn.addActionListener(event -> handleLogin());
        signupBtn.addActionListener(event -> mainFrame.showPanel("SIGNUP"));
        passwordField.addActionListener(event -> handleLogin());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter both username and password!", 
                "Input Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String sql = "SELECT user_id, name FROM users WHERE username = ? AND password = ?";
            PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");
                String name = rs.getString("name");
                
                JOptionPane.showMessageDialog(this, 
                    "Welcome to Sanchay Cinemas, " + name + "!", 
                    "Login Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                mainFrame.setLoggedInUser(name, userId);
                
                usernameField.setText("");
                passwordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Invalid username or password!", 
                    "Login Failed", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Database Error: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}