package com.airline.reservation.ui.staff;

import com.airline.reservation.model.Booking;
import com.airline.reservation.model.Flight;
import com.airline.reservation.model.Passenger;
import com.airline.reservation.model.Seat;
import com.airline.reservation.model.enums.UserRole;
import com.airline.reservation.service.AuthenticationService;
import com.airline.reservation.service.BookingService;
import com.airline.reservation.service.FlightService;
import com.airline.reservation.service.PassengerService;
import com.airline.reservation.ui.components.StyleConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookingPanel extends JPanel {
    private final BookingService bookingService;
    private final FlightService flightService;
    private final PassengerService passengerService;
    private final AuthenticationService authService;
    private JTable bookingTable;
    private DefaultTableModel tableModel;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public BookingPanel(AuthenticationService authService) {
        this.bookingService = new BookingService();
        this.flightService = new FlightService();
        this.passengerService = new PassengerService();
        this.authService = authService;
        
        setLayout(new BorderLayout());
        setBackground(StyleConstants.BACKGROUND_LIGHT_GRAY);
        
        initializeComponents();
        loadBookings();
    }

    private void initializeComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(StyleConstants.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD
        ));
        
        JButton createButton = new JButton("Create Booking");
        createButton.setFont(StyleConstants.FONT_REGULAR);
        createButton.setBackground(StyleConstants.PRIMARY_BLUE);
        createButton.setForeground(StyleConstants.WHITE);
        createButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        createButton.setFocusPainted(false);
        createButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createButton.addActionListener(e -> showCreateBookingDialog());
        
        JButton viewButton = new JButton("View Details");
        viewButton.setFont(StyleConstants.FONT_REGULAR);
        viewButton.setBackground(StyleConstants.SECONDARY_TEAL);
        viewButton.setForeground(StyleConstants.WHITE);
        viewButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        viewButton.setFocusPainted(false);
        viewButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewButton.addActionListener(e -> viewBookingDetails());
        
        JButton cancelButton = new JButton("Cancel Booking");
        cancelButton.setFont(StyleConstants.FONT_REGULAR);
        cancelButton.setBackground(StyleConstants.ERROR_RED);
        cancelButton.setForeground(StyleConstants.WHITE);
        cancelButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelButton.addActionListener(e -> cancelBooking());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, StyleConstants.SPACING_SM, 0));
        buttonPanel.setBackground(StyleConstants.WHITE);
        buttonPanel.add(createButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(cancelButton);
        
        topPanel.add(buttonPanel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"Booking ID", "Reference", "Flight Number", "User ID", "Status", "Created"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        bookingTable = new JTable(tableModel);
        bookingTable.setFont(StyleConstants.FONT_REGULAR);
        bookingTable.setRowHeight(StyleConstants.SPACING_LG);
        bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingTable.getTableHeader().setFont(StyleConstants.FONT_REGULAR);
        bookingTable.getTableHeader().setBackground(StyleConstants.PRIMARY_BLUE);
        bookingTable.getTableHeader().setForeground(StyleConstants.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(bookingTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD
        ));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadBookings() {
        try {
            List<Booking> bookings = bookingService.getAllBookings();
            tableModel.setRowCount(0);
            
            for (Booking booking : bookings) {
                Flight flight = flightService.getFlightById(booking.getFlightId());
                tableModel.addRow(new Object[]{
                    booking.getBookingId(),
                    booking.getBookingReference(),
                    flight != null ? flight.getFlightNumber() : "N/A",
                    booking.getUserId(),
                    booking.getStatus(),
                    booking.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load bookings: " + ex.getMessage());
        }
    }

    private void showCreateBookingDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Create Booking", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(640, 720);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(StyleConstants.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD
        ));
        
        JComboBox<FlightItem> flightCombo = new JComboBox<>();
        flightCombo.setFont(StyleConstants.FONT_REGULAR);
        flightCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, StyleConstants.INPUT_HEIGHT));
        
        try {
            List<Flight> flights = flightService.getAllFlights();
            for (Flight flight : flights) {
                flightCombo.addItem(new FlightItem(flight));
            }
        } catch (SQLException ex) {
            showError("Failed to load flights: " + ex.getMessage());
        }
        
        JTextField passengerNameField = createTextField();
        JTextField dobField = createTextField();
        JTextField emailField = createTextField();
        JTextField phoneField = createTextField();
        
        JComboBox<SeatItem> seatCombo = new JComboBox<>();
        seatCombo.setFont(StyleConstants.FONT_REGULAR);
        seatCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, StyleConstants.INPUT_HEIGHT));
        
        flightCombo.addActionListener(e -> {
            FlightItem selectedFlight = (FlightItem) flightCombo.getSelectedItem();
            if (selectedFlight != null) {
                try {
                    List<Seat> seats = bookingService.getBookingSeats(0);
                    seatCombo.removeAllItems();
                    
                    FlightService fs = new FlightService();
                    List<Seat> availableSeats = new com.airline.reservation.dao.SeatDAO()
                        .findAvailableSeatsByFlightId(selectedFlight.getFlight().getFlightId());
                    
                    for (Seat seat : availableSeats) {
                        seatCombo.addItem(new SeatItem(seat));
                    }
                } catch (SQLException ex) {
                    showError("Failed to load seats: " + ex.getMessage());
                }
            }
        });
        
        addFormField(formPanel, "Flight:", flightCombo);
        addFormField(formPanel, "Passenger Name:", passengerNameField);
        addFormField(formPanel, "Date of Birth (yyyy-MM-dd):", dobField);
        addFormField(formPanel, "Email:", emailField);
        addFormField(formPanel, "Phone:", phoneField);
        addFormField(formPanel, "Seat:", seatCombo);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(StyleConstants.WHITE);
        
        JButton saveButton = new JButton("Create");
        saveButton.setFont(StyleConstants.FONT_REGULAR);
        saveButton.setBackground(StyleConstants.SUCCESS_GREEN);
        saveButton.setForeground(StyleConstants.WHITE);
        saveButton.setPreferredSize(new Dimension(120, StyleConstants.BUTTON_HEIGHT));
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> {
            try {
                FlightItem selectedFlight = (FlightItem) flightCombo.getSelectedItem();
                SeatItem selectedSeat = (SeatItem) seatCombo.getSelectedItem();
                
                if (selectedFlight == null || selectedSeat == null) {
                    showError("Please select flight and seat");
                    return;
                }
                
                Passenger passenger = new Passenger();
                passenger.setFullName(passengerNameField.getText().trim());
                passenger.setDateOfBirth(LocalDate.parse(dobField.getText().trim(), formatter));
                passenger.setEmail(emailField.getText().trim());
                passenger.setPhone(phoneField.getText().trim());
                
                if (passengerService.createPassenger(passenger)) {
                    String bookingRef = bookingService.createBooking(
                        selectedFlight.getFlight().getFlightId(),
                        authService.getCurrentUser().getUserId()
                    );
                    
                    Booking booking = bookingService.getBookingByReference(bookingRef);
                    
                    if (bookingService.assignSeatToBooking(
                        booking.getBookingId(),
                        selectedSeat.getSeat().getSeatId(),
                        passenger.getPassengerId()
                    )) {
                        showSuccess("Booking created successfully. Reference: " + bookingRef);
                        loadBookings();
                        dialog.dispose();
                    } else {
                        showError("Failed to assign seat");
                    }
                } else {
                    showError("Failed to create passenger");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(StyleConstants.FONT_REGULAR);
        cancelButton.setBackground(StyleConstants.BORDER_GRAY);
        cancelButton.setForeground(StyleConstants.TEXT_DARK_GRAY);
        cancelButton.setPreferredSize(new Dimension(120, StyleConstants.BUTTON_HEIGHT));
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void viewBookingDetails() {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a booking to view");
            return;
        }
        
        int bookingId = (int) tableModel.getValueAt(selectedRow, 0);
        
        try {
            Booking booking = bookingService.getBookingById(bookingId);
            Flight flight = flightService.getFlightById(booking.getFlightId());
            List<Passenger> passengers = passengerService.getPassengersByBookingId(bookingId);
            List<Seat> seats = bookingService.getBookingSeats(bookingId);
            
            StringBuilder details = new StringBuilder();
            details.append("Booking Reference: ").append(booking.getBookingReference()).append("\n");
            details.append("Flight: ").append(flight.getFlightNumber()).append("\n");
            details.append("Route: ").append(flight.getOrigin()).append(" to ").append(flight.getDestination()).append("\n");
            details.append("Departure: ").append(flight.getDepartureTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
            details.append("Status: ").append(booking.getStatus()).append("\n\n");
            details.append("Passengers:\n");
            
            for (int i = 0; i < passengers.size(); i++) {
                Passenger p = passengers.get(i);
                details.append("  - ").append(p.getFullName());
                if (i < seats.size()) {
                    details.append(" (Seat: ").append(seats.get(i).getSeatNumber()).append(")");
                }
                details.append("\n");
            }
            
            JOptionPane.showMessageDialog(this, details.toString(), "Booking Details", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException ex) {
            showError("Failed to load booking details: " + ex.getMessage());
        }
    }

    private void cancelBooking() {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a booking to cancel");
            return;
        }
        
        int bookingId = (int) tableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to cancel this booking?",
            "Confirm Cancel",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (bookingService.cancelBooking(bookingId)) {
                    showSuccess("Booking cancelled successfully");
                    loadBookings();
                } else {
                    showError("Failed to cancel booking");
                }
            } catch (SQLException ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(StyleConstants.FONT_REGULAR);
        field.setPreferredSize(new Dimension(0, StyleConstants.INPUT_HEIGHT));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, StyleConstants.INPUT_HEIGHT));
        return field;
    }

    private void addFormField(JPanel panel, String label, JComponent field) {
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(StyleConstants.FONT_REGULAR);
        jLabel.setForeground(StyleConstants.TEXT_DARK_GRAY);
        jLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        panel.add(jLabel);
        panel.add(Box.createVerticalStrut(StyleConstants.SPACING_XS));
        panel.add(field);
        panel.add(Box.createVerticalStrut(StyleConstants.SPACING_MD));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private static class FlightItem {
        private final Flight flight;

        public FlightItem(Flight flight) {
            this.flight = flight;
        }

        public Flight getFlight() {
            return flight;
        }

        @Override
        public String toString() {
            return flight.getFlightNumber() + " - " + flight.getOrigin() + " to " + flight.getDestination();
        }
    }

    private static class SeatItem {
        private final Seat seat;

        public SeatItem(Seat seat) {
            this.seat = seat;
        }

        public Seat getSeat() {
            return seat;
        }

        @Override
        public String toString() {
            return seat.getSeatNumber();
        }
    }
}