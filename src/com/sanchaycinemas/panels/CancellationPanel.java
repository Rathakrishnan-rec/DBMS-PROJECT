// File: src/com/sanchaycinemas/panels/CancellationPanel.java
package com.sanchaycinemas.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import com.sanchaycinemas.DatabaseConnection;
import com.sanchaycinemas.SanchayCinemas;

/**
 * Ticket Cancellation Panel
 */
public class CancellationPanel extends JPanel {
// ... (rest of class fields and constructor)
    private int userId;
    private DefaultTableModel model;
    private JTable table;

    public CancellationPanel(int userId) {
        this.userId = userId;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        initComponents();
        loadBookings();
    }

    private void initComponents() {
// ... (rest of initComponents methods)
        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(20, 20, 40));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("❌ Ticket Cancellation");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(255, 215, 0));
        titlePanel.add(title);
        
        add(titlePanel, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(
            new String[]{"Booking ID", "Movie", "Date", "Screen", "Seats", "Amount"}, 0) {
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
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton viewBtn = new JButton("👁 View & Cancel");
        viewBtn.setBackground(new Color(200, 0, 0));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setFont(new Font("Arial", Font.BOLD, 13));
        viewBtn.setFocusPainted(false);
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(new Color(0, 102, 204));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 13));
        refreshBtn.setFocusPainted(false);

        buttonPanel.add(refreshBtn);
        buttonPanel.add(viewBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Action Listeners
        viewBtn.addActionListener(event -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                Object firstCell = model.getValueAt(selectedRow, 0);
                if (firstCell instanceof String && ((String)firstCell).contains("No bookings")) {
                    JOptionPane.showMessageDialog(this, "No bookings available!");
                    return;
                }
                int bookingId = (int) firstCell;
                showCancellationDialog(bookingId);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a booking to cancel!");
            }
        });

        refreshBtn.addActionListener(event -> loadBookings());
    }

    // CHANGED TO PUBLIC for DashboardPanel access
    public void loadBookings() {
        model.setRowCount(0);
        
        try {
            String sql = "SELECT * FROM bookings WHERE user_id = ? AND status = 'CONFIRMED' ORDER BY booking_date";
            PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            boolean hasBookings = false;
            while (rs.next()) {
                hasBookings = true;
                model.addRow(new Object[]{
                    rs.getInt("booking_id"),
                    rs.getString("movie_title"),
                    rs.getString("booking_date"),
                    rs.getString("screen"),
                    rs.getString("seats"),
                    "₹" + rs.getInt("total_amount")
                });
            }
            
            if (!hasBookings) {
                model.addRow(new Object[]{"No bookings to cancel", "", "", "", "", ""});
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading bookings: " + e.getMessage());
            e.printStackTrace();
        }
    }
// ... (rest of showCancellationDialog, createLabel, createValueLabel, and cancelBooking methods)
    private void showCancellationDialog(int bookingId) {
        try {
            String sql = "SELECT * FROM bookings WHERE booking_id = ?";
            PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql);
            stmt.setInt(1, bookingId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                    "Cancel Booking", true);
                dialog.setLayout(new BorderLayout());
                dialog.setSize(450, 450);
                dialog.setLocationRelativeTo(this);

                // Header
                JPanel headerPanel = new JPanel();
                headerPanel.setBackground(new Color(200, 0, 0));
                headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
                
                JLabel headerLabel = new JLabel("⚠️ Confirm Cancellation");
                headerLabel.setFont(new Font("Arial", Font.BOLD, 22));
                headerLabel.setForeground(Color.WHITE);
                headerPanel.add(headerLabel);
                
                dialog.add(headerPanel, BorderLayout.NORTH);

                // Details Panel
                JPanel detailsPanel = new JPanel(new GridLayout(7, 2, 10, 10));
                detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                detailsPanel.setBackground(Color.WHITE);

                detailsPanel.add(createLabel("Booking ID:"));
                detailsPanel.add(createValueLabel("#" + bookingId));
                
                detailsPanel.add(createLabel("Movie:"));
                detailsPanel.add(createValueLabel(rs.getString("movie_title")));
                
                detailsPanel.add(createLabel("Date:"));
                detailsPanel.add(createValueLabel(rs.getString("booking_date")));
                
                detailsPanel.add(createLabel("Screen:"));
                detailsPanel.add(createValueLabel(rs.getString("screen")));
                
                detailsPanel.add(createLabel("Seats:"));
                detailsPanel.add(createValueLabel(rs.getString("seats")));
                
                detailsPanel.add(createLabel("Total Amount:"));
                JLabel amountLabel = createValueLabel("₹" + rs.getInt("total_amount"));
                amountLabel.setForeground(new Color(200, 0, 0));
                amountLabel.setFont(new Font("Arial", Font.BOLD, 16));
                detailsPanel.add(amountLabel);

                dialog.add(detailsPanel, BorderLayout.CENTER);

                // Button Panel
                JPanel btnPanel = new JPanel(new FlowLayout());
                btnPanel.setBackground(Color.WHITE);

                JButton cancelBtn = new JButton("✓ Confirm Cancellation");
                cancelBtn.setBackground(new Color(200, 0, 0));
                cancelBtn.setForeground(Color.WHITE);
                cancelBtn.setFont(new Font("Arial", Font.BOLD, 13));
                cancelBtn.setFocusPainted(false);
                
                JButton closeBtn = new JButton("Close");
                closeBtn.setBackground(new Color(100, 100, 150));
                closeBtn.setForeground(Color.WHITE);
                closeBtn.setFont(new Font("Arial", Font.BOLD, 13));
                closeBtn.setFocusPainted(false);

                cancelBtn.addActionListener(event -> {
                    int confirm = 0;
                    try {
                        confirm = JOptionPane.showConfirmDialog(dialog, 
                            "Are you sure you want to cancel this booking?\n" +
                            "Refund amount: ₹" + rs.getInt("total_amount") + "\n\n" +
                            "This action cannot be undone!", 
                            "Confirm Cancellation", 
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                    } catch (HeadlessException | SQLException e) {
                       
                        e.printStackTrace();
                    }
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        cancelBooking(bookingId);
                        dialog.dispose();
                        loadBookings();
                        
                        // LOGIC TO REFRESH MY TICKETS PANEL AFTER CANCELLATION
                        Frame topFrame = (Frame) SwingUtilities.getWindowAncestor(this);
                        if (topFrame instanceof SanchayCinemas) {
                            SanchayCinemas mainFrame = (SanchayCinemas) topFrame;
                            DashboardPanel dashboard = mainFrame.getDashboardPanel();
                            if (dashboard != null) {
                                // This will refresh MyTicketsPanel which shows ALL tickets
                                // (Cancelled and Confirmed)
                                dashboard.refreshData(); 
                            }
                        }
                    }
                });

                closeBtn.addActionListener(event -> dialog.dispose());

                btnPanel.add(cancelBtn);
                btnPanel.add(closeBtn);
                dialog.add(btnPanel, BorderLayout.SOUTH);

                dialog.setVisible(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        return label;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setForeground(new Color(51, 51, 51));
        return label;
    }

    private void cancelBooking(int bookingId) {
        try {
            String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?";
            PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql);
            stmt.setInt(1, bookingId);
            stmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, 
                "Booking Cancelled Successfully!\n" +
                "Refund will be processed within 5-7 business days.",
                "Cancellation Confirmed",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Cancellation Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}