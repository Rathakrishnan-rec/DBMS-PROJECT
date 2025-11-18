// File: src/com/sanchaycinemas/SanchayCinemas.java
package com.sanchaycinemas;

import javax.swing.*;
import com.sanchaycinemas.panels.DashboardPanel;
import com.sanchaycinemas.panels.LoginPanel;
import com.sanchaycinemas.panels.SignupPanel;

import java.awt.*;

public class SanchayCinemas extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private String loggedInUser;
    private int userId;
    private DashboardPanel dashboardPanel; // ADDED FIELD

    public SanchayCinemas() {
        setTitle("SSS Cinemas - Theater Management System");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        LoginPanel loginPanel = new LoginPanel(this);
        SignupPanel signupPanel = new SignupPanel(this);
        
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(signupPanel, "SIGNUP");

        add(mainPanel);
        setVisible(true);
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
    }

    public void setLoggedInUser(String name, int userId) {
        this.loggedInUser = name;
        this.userId = userId;
        
        // INSTANTIATE AND STORE REFERENCE
        this.dashboardPanel = new DashboardPanel(this, userId, name); 
        mainPanel.add(this.dashboardPanel, "DASHBOARD");
        cardLayout.show(mainPanel, "DASHBOARD");
    }

    // ADDED GETTER METHOD
    public DashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }

    public String getLoggedInUser() {
        return loggedInUser;
    }

    public int getUserId() {
        return userId;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("==========================================");
        System.out.println("  SSS CINEMAS - System Starting...  ");
        System.out.println("==========================================");
        
        if (DatabaseConnection.testConnection()) {
            System.out.println("✓ Database connection successful!");
            System.out.println("✓ Starting application...\n");
            SwingUtilities.invokeLater(() -> new SanchayCinemas());
        } else {
            System.err.println("✗ Database connection failed!");
            JOptionPane.showMessageDialog(null, 
                "Database Connection Failed!\n\n" +
                "Please check:\n" +
                "1. MySQL is running\n" +
                "2. Database 'sanchay_cinemas' exists\n" +
                "3. Run the schema.sql file\n" +
                "4. Update credentials in DatabaseConnection.java",
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}