// File: src/com/sanchaycinemas/panels/DashboardPanel.java
package com.sanchaycinemas.panels;

import javax.swing.*;
import java.awt.*;
import com.sanchaycinemas.SanchayCinemas;

public class DashboardPanel extends JPanel {
    private SanchayCinemas mainFrame;
    private int userId;
    private String userName;
    private CardLayout contentLayout;
    private JPanel contentPanel;

    public DashboardPanel(SanchayCinemas mainFrame, int userId, String userName) {
        this.mainFrame = mainFrame;
        this.userId = userId;
        this.userName = userName;
        
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(20, 20, 40));
        topBar.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Corrected Logo and User Icons
        JLabel logoLabel = new JLabel("🎬 SSS CINEMAS"); 
        logoLabel.setFont(new Font("Arial", Font.BOLD, 24));
        logoLabel.setForeground(new Color(255, 215, 0));
        
        JLabel userLabel = new JLabel("Welcome, " + userName + " 👤"); 
        userLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        userLabel.setForeground(Color.WHITE);
        
        topBar.add(logoLabel, BorderLayout.WEST);
        topBar.add(userLabel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(220);
        splitPane.setDividerSize(2);

        JPanel menuPanel = createMenuPanel();
        
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(Color.WHITE);
        
        contentPanel.add(new MoviesPanel(userId), "Dashboard");
        contentPanel.add(new MyTicketsPanel(userId), "My Tickets");
        contentPanel.add(new CancellationPanel(userId), "Ticket Cancellation");

        splitPane.setLeftComponent(menuPanel);
        splitPane.setRightComponent(contentPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createMenuPanel() {
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(new Color(30, 30, 50));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        String[] menuItems = {"Dashboard", "My Tickets", "Ticket Cancellation"};
        String[] icons = {"🎬", "🎫", "❌"}; // Corrected icons

        for (int i = 0; i < menuItems.length; i++) {
            JButton menuButton = new JButton(icons[i] + " " + menuItems[i]);
            menuButton.setMaximumSize(new Dimension(200, 50));
            menuButton.setBackground(new Color(50, 50, 80));
            menuButton.setForeground(Color.WHITE);
            menuButton.setFont(new Font("Arial", Font.BOLD, 14));
            menuButton.setFocusPainted(false);
            menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            menuButton.setBorderPainted(false);
            
            final String menuItem = menuItems[i];
            menuButton.addActionListener(event -> {
                contentLayout.show(contentPanel, menuItem);
                for (Component comp : menuPanel.getComponents()) {
                    if (comp instanceof JButton) {
                        comp.setBackground(new Color(50, 50, 80));
                    }
                }
                menuButton.setBackground(new Color(70, 70, 100));
            });
            
            menuPanel.add(menuButton);
            menuPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        menuPanel.add(Box.createVerticalGlue());

        JButton logoutBtn = new JButton("🚪 Logout"); // Corrected icon
        logoutBtn.setMaximumSize(new Dimension(200, 50));
        logoutBtn.setBackground(new Color(180, 0, 0));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setBorderPainted(false);
        
        logoutBtn.addActionListener(event -> {
            int choice = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to logout?", 
                "Logout", 
                JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                mainFrame.showPanel("LOGIN");
            }
        });
        
        menuPanel.add(logoutBtn);

        return menuPanel;
    }

    /**
     * Finds and calls the loading methods on the MyTicketsPanel and CancellationPanel
     * to refresh their data from the database.
     */
    public void refreshData() { // ADDED METHOD
        Component[] components = contentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof MyTicketsPanel) {
                ((MyTicketsPanel) comp).loadTickets();
            } else if (comp instanceof CancellationPanel) {
                ((CancellationPanel) comp).loadBookings();
            }
        }
    }
}