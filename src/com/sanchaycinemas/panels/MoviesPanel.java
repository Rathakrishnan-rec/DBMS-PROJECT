// File: src/com/sanchaycinemas/panels/MoviesPanel.java
package com.sanchaycinemas.panels;

import javax.swing.*;
import javax.swing.Timer;

import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import com.toedter.calendar.JDateChooser;
import com.sanchaycinemas.DatabaseConnection;
import com.sanchaycinemas.SanchayCinemas; // ADDED IMPORT

public class MoviesPanel extends JPanel {
    private int userId;
    
    private String[][] movies = {
        {"The Dark Knight", "Action/Thriller", "2h 32m", "PG-13"},
        {"Inception", "Sci-Fi/Thriller", "2h 28m", "PG-13"},
        {"Interstellar", "Sci-Fi/Drama", "2h 49m", "PG-13"},
        {"The Shawshank Redemption", "Drama", "2h 22m", "R"}
    };

    public MoviesPanel(int userId) {
        this.userId = userId;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 240, 250));
        
        initComponents();
    }
// ... (rest of initComponents and createMovieCard methods)

    private void initComponents() {
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(20, 20, 40));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("🎬 Now Showing");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(255, 215, 0));
        titlePanel.add(title);
        
        add(titlePanel, BorderLayout.NORTH);

        JPanel moviesGrid = new JPanel(new GridLayout(2, 2, 20, 20));
        moviesGrid.setBackground(new Color(240, 240, 250));
        moviesGrid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        for (String[] movie : movies) {
            moviesGrid.add(createMovieCard(movie[0], movie[1], movie[2], movie[3]));
        }

        JScrollPane scrollPane = new JScrollPane(moviesGrid);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createMovieCard(String title, String genre, String duration, String rating) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBackground(Color.WHITE);

        JLabel movieIcon = new JLabel("🎥");
        movieIcon.setFont(new Font("Arial", Font.PLAIN, 40));
        movieIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel genreLabel = new JLabel(genre);
        genreLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        genreLabel.setForeground(new Color(100, 100, 100));
        genreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel durationLabel = new JLabel("⏱ " + duration + " | " + rating);
        durationLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        durationLabel.setForeground(new Color(100, 100, 100));
        durationLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        detailsPanel.add(movieIcon);
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        detailsPanel.add(titleLabel);
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        detailsPanel.add(genreLabel);
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        detailsPanel.add(durationLabel);

        card.add(detailsPanel, BorderLayout.CENTER);

        JButton bookBtn = new JButton("Book Tickets");
        bookBtn.setBackground(new Color(255, 215, 0));
        bookBtn.setForeground(Color.BLACK);
        bookBtn.setFont(new Font("Arial", Font.BOLD, 14));
        bookBtn.setFocusPainted(false);
        bookBtn.addActionListener(event -> showBookingDialog(title));

        card.add(bookBtn, BorderLayout.SOUTH);

        return card;
    }

    private void showBookingDialog(String movieTitle) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Book Tickets - " + movieTitle, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(20, 20, 40));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel headerLabel = new JLabel("🎬 " + movieTitle);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        headerLabel.setForeground(new Color(255, 215, 0));
        headerPanel.add(headerLabel);
        
        dialog.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel dateLabel = new JLabel("Select Date:");
        dateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(dateLabel, gbc);

        JDateChooser dateChooser = new JDateChooser();
        // FIX: Use java.util.Date() to set minimum date to today
        dateChooser.setMinSelectableDate(new java.util.Date()); 
        dateChooser.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(dateChooser, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel screenLabel = new JLabel("Select Screen:");
        screenLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(screenLabel, gbc);

        JComboBox<String> screenBox = new JComboBox<>(new String[]{"Screen 1", "Screen 2"});
        screenBox.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(screenBox, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JButton continueBtn = new JButton("Continue to Seat Selection");
        continueBtn.setBackground(new Color(255, 215, 0));
        continueBtn.setForeground(Color.BLACK);
        continueBtn.setFont(new Font("Arial", Font.BOLD, 14));
        continueBtn.addActionListener(event -> {
            java.util.Date selectedDate = dateChooser.getDate();
            if (selectedDate == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a date!");
                return;
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String dateStr = sdf.format(selectedDate);
            String screen = (String) screenBox.getSelectedItem();
            
            dialog.dispose();
            showSeatSelection(movieTitle, dateStr, screen);
        });

        dialog.add(continueBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

// ... (rest of showSeatSelection, createLegend, getOccupiedSeats methods)

    private void showSeatSelection(String movieTitle, String date, String screen) {
        JDialog seatDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Select Seats", true);
        seatDialog.setLayout(new BorderLayout());
        seatDialog.setSize(900, 800);
        seatDialog.setLocationRelativeTo(this);

        JPanel headerPanel = new JPanel(new GridLayout(3, 1));
        headerPanel.setBackground(new Color(20, 20, 40));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("🎬 " + movieTitle);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(255, 215, 0));
        
        JLabel infoLabel = new JLabel(screen + " | " + date);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        infoLabel.setForeground(Color.WHITE);
        
        JLabel screenLabel = new JLabel("🖥️ SCREEN", SwingConstants.CENTER);
        screenLabel.setFont(new Font("Arial", Font.BOLD, 18));
        screenLabel.setForeground(new Color(255, 215, 0));
        
        headerPanel.add(titleLabel);
        headerPanel.add(infoLabel);
        headerPanel.add(screenLabel);
        
        seatDialog.add(headerPanel, BorderLayout.NORTH);

        JPanel seatPanel = new JPanel(new GridBagLayout());
        seatPanel.setBackground(new Color(240, 240, 250));
        seatPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);

        JPanel legendPanel = new JPanel(new FlowLayout());
        legendPanel.setBackground(new Color(240, 240, 250));
        legendPanel.add(createLegend("Available", new Color(200, 255, 200)));
        legendPanel.add(createLegend("Selected", new Color(255, 215, 0)));
        legendPanel.add(createLegend("Occupied", new Color(200, 200, 200)));
        legendPanel.add(createLegend("First Class (₹200)", new Color(150, 200, 255)));
        legendPanel.add(createLegend("Second Class (₹150)", new Color(255, 200, 150)));
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 11;
        seatPanel.add(legendPanel, gbc);

        Set<String> occupiedSeats = getOccupiedSeats(movieTitle, date, screen);
        List<JButton> selectedSeats = new ArrayList<>();

        char[] rows = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O'};
        
        for (int i = 0; i < rows.length; i++) {
            gbc.gridwidth = 1;
            gbc.gridx = 0;
            gbc.gridy = i + 1;
            JLabel rowLabel = new JLabel(String.valueOf(rows[i]));
            rowLabel.setFont(new Font("Arial", Font.BOLD, 16));
            seatPanel.add(rowLabel, gbc);

            for (int j = 1; j <= 10; j++) {
                String seatNumber = rows[i] + String.valueOf(j);
                JButton seatBtn = new JButton(String.valueOf(j));
                seatBtn.setPreferredSize(new Dimension(50, 50));
                seatBtn.setFont(new Font("Arial", Font.BOLD, 12));
                
                boolean isFirstClass = i < 6;
                
                if (occupiedSeats.contains(seatNumber)) {
                    seatBtn.setBackground(new Color(200, 200, 200));
                    seatBtn.setEnabled(false);
                } else {
                    seatBtn.setBackground(isFirstClass ? 
                        new Color(200, 230, 255) : new Color(255, 230, 200));
                    
                    seatBtn.addActionListener(e -> {
                        if (selectedSeats.contains(seatBtn)) {
                            selectedSeats.remove(seatBtn);
                            seatBtn.setBackground(isFirstClass ? 
                                new Color(200, 230, 255) : new Color(255, 230, 200));
                        } else {
                            selectedSeats.add(seatBtn);
                            seatBtn.setBackground(new Color(255, 215, 0));
                        }
                    });
                }
                
                gbc.gridx = j;
                seatPanel.add(seatBtn, gbc);
            }
        }

        JScrollPane scrollPane = new JScrollPane(seatPanel);
        seatDialog.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel totalLabel = new JLabel("Total: ₹0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 20));
        
        JButton confirmBtn = new JButton("Confirm Booking");
        confirmBtn.setBackground(new Color(0, 180, 0));
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setFont(new Font("Arial", Font.BOLD, 16));
        confirmBtn.setFocusPainted(false);
        
        Timer timer = new Timer(100, e -> {
            int total = 0;
            StringBuilder seats = new StringBuilder();
            for (JButton btn : selectedSeats) {
                Container parent = btn.getParent();
                int row = ((GridBagLayout) parent.getLayout()).getConstraints(btn).gridy - 1;
                char rowChar = rows[row];
                boolean isFirstClass = row < 6;
                total += isFirstClass ? 200 : 150;
                
                if (seats.length() > 0) seats.append(", ");
                seats.append(rowChar).append(btn.getText());
            }
            totalLabel.setText("Total: ₹" + total + " | Seats: " + 
                (seats.length() > 0 ? seats.toString() : "None"));
        });
        timer.start();
        
        confirmBtn.addActionListener(e -> {
            if (selectedSeats.isEmpty()) {
                JOptionPane.showMessageDialog(seatDialog, "Please select at least one seat!");
                return;
            }
            
            timer.stop();
            bookTickets(movieTitle, date, screen, selectedSeats, rows);
            seatDialog.dispose();
        });
        
        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(confirmBtn, BorderLayout.EAST);
        
        seatDialog.add(bottomPanel, BorderLayout.SOUTH);
        seatDialog.setVisible(true);
    }
    
    private JPanel createLegend(String text, Color color) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(new Color(240, 240, 250));
        
        JLabel colorBox = new JLabel("   ");
        colorBox.setOpaque(true);
        colorBox.setBackground(color);
        colorBox.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        
        panel.add(colorBox);
        panel.add(new JLabel(text));
        
        return panel;
    }

    private Set<String> getOccupiedSeats(String movieTitle, String date, String screen) {
        Set<String> occupied = new HashSet<>();
        try {
            String sql = "SELECT seats FROM bookings WHERE movie_title = ? AND booking_date = ? AND screen = ? AND status = 'CONFIRMED'";
            PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql);
            stmt.setString(1, movieTitle);
            stmt.setString(2, date);
            stmt.setString(3, screen);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String[] seats = rs.getString("seats").split(",");
                for (String seat : seats) {
                    occupied.add(seat.trim());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return occupied;
    }

    private void bookTickets(String movieTitle, String date, String screen, 
                            List<JButton> selectedSeats, char[] rows) {
        try {
            int total = 0;
            StringBuilder seatNumbers = new StringBuilder();
            
            for (JButton btn : selectedSeats) {
                Container parent = btn.getParent();
                int row = ((GridBagLayout) parent.getLayout()).getConstraints(btn).gridy - 1;
                char rowChar = rows[row];
                boolean isFirstClass = row < 6;
                total += isFirstClass ? 200 : 150;
                
                if (seatNumbers.length() > 0) seatNumbers.append(",");
                seatNumbers.append(rowChar).append(btn.getText());
            }
            
            String sql = "INSERT INTO bookings (user_id, movie_title, booking_date, screen, seats, total_amount, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 'CONFIRMED')";
            PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setString(2, movieTitle);
            stmt.setString(3, date);
            stmt.setString(4, screen);
            stmt.setString(5, seatNumbers.toString());
            stmt.setInt(6, total);
            stmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, 
                "Booking Confirmed!\n\n" +
                "Movie: " + movieTitle + "\n" +
                "Date: " + date + "\n" +
                "Screen: " + screen + "\n" +
                "Seats: " + seatNumbers.toString() + "\n" +
                "Total: ₹" + total,
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

            // LOGIC TO REFRESH DASHBOARD PANELS (MyTickets and Cancellation)
            Frame topFrame = (Frame) SwingUtilities.getWindowAncestor(this);
            if (topFrame instanceof SanchayCinemas) {
                SanchayCinemas mainFrame = (SanchayCinemas) topFrame;
                DashboardPanel dashboard = mainFrame.getDashboardPanel();
                if (dashboard != null) {
                    dashboard.refreshData();
                }
            }
                
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Booking Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}