// File: src/com/sanchaycinemas/panels/MyTicketsPanel.java
package com.sanchaycinemas.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import com.sanchaycinemas.DatabaseConnection;

/**
 * My Tickets Panel - Shows all booked tickets with details
 */
public class MyTicketsPanel extends JPanel {
    private int userId;
    private DefaultTableModel model;
    private JTable table;

    public MyTicketsPanel(int userId) {
        this.userId = userId;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        initComponents();
        loadTickets();
    }

    private void initComponents() {
// ... (rest of initComponents methods)

        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(20, 20, 40));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("🎫 My Tickets");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(255, 215, 0));
        titlePanel.add(title);
        
        add(titlePanel, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(
            new String[]{"Booking ID", "Movie", "Date", "Screen", "Seats", "Amount", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(20, 20, 40));
        table.getTableHeader().setForeground(Color.WHITE);
        
        // Custom renderer for amount column
        table.getColumnModel().getColumn(5).setCellRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel("₹" + value.toString());
            label.setOpaque(true);
            label.setFont(new Font("Arial", Font.BOLD, 13));
            
            if (isSelected) {
                label.setBackground(tbl.getSelectionBackground());
                label.setForeground(tbl.getSelectionForeground());
            } else {
                label.setBackground(Color.WHITE);
                label.setForeground(new Color(0, 150, 0));
            }
            
            label.setHorizontalAlignment(SwingConstants.CENTER);
            return label;
        });
        
        // Custom renderer for status column
        table.getColumnModel().getColumn(6).setCellRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(value.toString());
            label.setOpaque(true);
            label.setFont(new Font("Arial", Font.BOLD, 12));
            
            if (isSelected) {
                label.setBackground(tbl.getSelectionBackground());
                label.setForeground(tbl.getSelectionForeground());
            } else {
                label.setBackground(Color.WHITE);
                if ("CONFIRMED".equals(value.toString())) {
                    label.setForeground(new Color(0, 150, 0));
                } else if ("CANCELLED".equals(value.toString())) {
                    label.setForeground(new Color(200, 0, 0));
                }
            }
            
            label.setHorizontalAlignment(SwingConstants.CENTER);
            return label;
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(new Color(0, 102, 204));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 13));
        refreshBtn.setFocusPainted(false);

        JButton viewBtn = new JButton("👁 View Details");
        viewBtn.setBackground(new Color(255, 215, 0));
        viewBtn.setForeground(Color.BLACK);
        viewBtn.setFont(new Font("Arial", Font.BOLD, 13));
        viewBtn.setFocusPainted(false);

        buttonPanel.add(refreshBtn);
        buttonPanel.add(viewBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Action Listeners
        refreshBtn.addActionListener(event -> loadTickets());
        
        viewBtn.addActionListener(event -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int bookingId = (int) model.getValueAt(selectedRow, 0);
                showTicketDetails(bookingId);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a ticket to view details!");
            }
        });
        
        // Double-click to view details
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        int bookingId = (int) model.getValueAt(row, 0);
                        showTicketDetails(bookingId);
                    }
                }
            }
        });
    }

    // CHANGED TO PUBLIC for DashboardPanel access
    public void loadTickets() { 
        model.setRowCount(0);
        
        try {
            String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date DESC, created_at DESC";
            PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("booking_id"),
                    rs.getString("movie_title"),
                    rs.getString("booking_date"),
                    rs.getString("screen"),
                    rs.getString("seats"),
                    rs.getInt("total_amount"),
                    rs.getString("status")
                });
            }
            
            if (model.getRowCount() == 0) {
                model.addRow(new Object[]{"No tickets found", "", "", "", "", "", ""});
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading tickets: " + e.getMessage());
            e.printStackTrace();
        }
    }

// ... (rest of showTicketDetails and createSectionTitle methods)
    private void showTicketDetails(int bookingId) {
        try {
            String sql = "SELECT b.*, u.name, u.phone, u.email " +
                        "FROM bookings b " +
                        "JOIN users u ON b.user_id = u.user_id " +
                        "WHERE b.booking_id = ?";
            PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql);
            stmt.setInt(1, bookingId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                    "Ticket Details", true);
                dialog.setLayout(new BorderLayout());
                dialog.setSize(500, 600);
                dialog.setLocationRelativeTo(this);

                // Header
                JPanel headerPanel = new JPanel();
                headerPanel.setBackground(new Color(20, 20, 40));
                headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
                
                JLabel headerLabel = new JLabel("🎫 SANCHAY CINEMAS");
                headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
                headerLabel.setForeground(new Color(255, 215, 0));
                headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                
                JLabel bookingIdLabel = new JLabel("Booking ID: #" + bookingId);
                bookingIdLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                bookingIdLabel.setForeground(Color.WHITE);
                bookingIdLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                
                headerPanel.add(headerLabel);
                headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
                headerPanel.add(bookingIdLabel);
                dialog.add(headerPanel, BorderLayout.NORTH);

                // Main Details Panel
                JPanel mainPanel = new JPanel();
                mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
                mainPanel.setBackground(Color.WHITE);
                mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

                // Customer Details
                mainPanel.add(createSectionTitle("👤 Customer Details"));
                mainPanel.add(createDetailRow("Name:", rs.getString("name")));
                mainPanel.add(createDetailRow("Phone:", rs.getString("phone")));
                mainPanel.add(createDetailRow("Email:", rs.getString("email")));
                mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

                // Movie Details
                mainPanel.add(createSectionTitle("🎬 Movie Details"));
                mainPanel.add(createDetailRow("Movie:", rs.getString("movie_title")));
                mainPanel.add(createDetailRow("Date:", rs.getString("booking_date")));
                mainPanel.add(createDetailRow("Screen:", rs.getString("screen")));
                mainPanel.add(createDetailRow("Seats:", rs.getString("seats")));
                mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

                // Payment Details
                mainPanel.add(createSectionTitle("💰 Payment Details"));
                
                // Calculate seat-wise breakdown
                String[] seats = rs.getString("seats").split(",");
                int firstClassCount = 0;
                int secondClassCount = 0;
                
                for (String seat : seats) {
                    char row = seat.trim().charAt(0);
                    if (row >= 'A' && row <= 'F') {
                        firstClassCount++;
                    } else {
                        secondClassCount++;
                    }
                }
                
                if (firstClassCount > 0) {
                    mainPanel.add(createDetailRow("First Class (" + firstClassCount + " × ₹200):", 
                        "₹" + (firstClassCount * 200)));
                }
                if (secondClassCount > 0) {
                    mainPanel.add(createDetailRow("Second Class (" + secondClassCount + " × ₹150):", 
                        "₹" + (secondClassCount * 150)));
                }
                
                JPanel totalPanel = new JPanel(new BorderLayout());
                totalPanel.setBackground(new Color(255, 255, 200));
                totalPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 215, 0), 2),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
                ));
                
                JLabel totalLabel = new JLabel("Total Amount: ₹" + rs.getInt("total_amount"));
                totalLabel.setFont(new Font("Arial", Font.BOLD, 20));
                totalLabel.setForeground(new Color(0, 100, 0));
                totalPanel.add(totalLabel, BorderLayout.CENTER);
                
                mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                mainPanel.add(totalPanel);

                JScrollPane scrollPane = new JScrollPane(mainPanel);
                dialog.add(scrollPane, BorderLayout.CENTER);

                // Footer
                JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                footerPanel.setBackground(Color.WHITE);
                footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                JButton closeButton = new JButton("Close");
                closeButton.addActionListener(e -> dialog.dispose());
                footerPanel.add(closeButton);

                dialog.add(footerPanel, BorderLayout.SOUTH);
                dialog.setVisible(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading ticket details: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private JLabel createSectionTitle(String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(new Color(20, 20, 40));
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return label;
    }

    /**
     * Implemented missing method to create a single row for ticket details.
     */
    private JPanel createDetailRow(String labelText, String valueText) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(500, 30));
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        JLabel value = new JLabel(valueText);
        value.setFont(new Font("Arial", Font.PLAIN, 14));
        value.setForeground(new Color(51, 51, 51));
        
        panel.add(label, BorderLayout.WEST);
        panel.add(value, BorderLayout.EAST);
        
        return panel;
    }
}