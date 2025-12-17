package com.airline.reservation.ui.admin;

import com.airline.reservation.model.Flight;
import com.airline.reservation.model.enums.FlightStatus;
import com.airline.reservation.service.FlightService;
import com.airline.reservation.ui.components.StyleConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FlightManagementPanel extends JPanel {
    private final FlightService flightService;
    private JTable flightTable;
    private DefaultTableModel tableModel;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public FlightManagementPanel() {
        this.flightService = new FlightService();
        
        setLayout(new BorderLayout());
        setBackground(StyleConstants.BACKGROUND_LIGHT_GRAY);
        
        initializeComponents();
        loadFlights();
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
        
        JButton createButton = new JButton("Create Flight");
        createButton.setFont(StyleConstants.FONT_REGULAR);
        createButton.setBackground(StyleConstants.PRIMARY_BLUE);
        createButton.setForeground(StyleConstants.WHITE);
        createButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        createButton.setFocusPainted(false);
        createButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createButton.addActionListener(e -> showCreateFlightDialog());
        
        JButton editButton = new JButton("Edit Flight");
        editButton.setFont(StyleConstants.FONT_REGULAR);
        editButton.setBackground(StyleConstants.ACTION_ORANGE);
        editButton.setForeground(StyleConstants.WHITE);
        editButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        editButton.setFocusPainted(false);
        editButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editButton.addActionListener(e -> showEditFlightDialog());
        
        JButton cancelButton = new JButton("Cancel Flight");
        cancelButton.setFont(StyleConstants.FONT_REGULAR);
        cancelButton.setBackground(StyleConstants.WARNING_YELLOW);
        cancelButton.setForeground(StyleConstants.TEXT_DARK_GRAY);
        cancelButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelButton.addActionListener(e -> cancelFlight());
        
        JButton deleteButton = new JButton("Delete Flight");
        deleteButton.setFont(StyleConstants.FONT_REGULAR);
        deleteButton.setBackground(StyleConstants.ERROR_RED);
        deleteButton.setForeground(StyleConstants.WHITE);
        deleteButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        deleteButton.setFocusPainted(false);
        deleteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteButton.addActionListener(e -> deleteFlight());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, StyleConstants.SPACING_SM, 0));
        buttonPanel.setBackground(StyleConstants.WHITE);
        buttonPanel.add(createButton);
        buttonPanel.add(editButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(deleteButton);
        
        topPanel.add(buttonPanel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Flight Number", "Origin", "Destination", "Departure", "Arrival", "Total Seats", "Available", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        flightTable = new JTable(tableModel);
        flightTable.setFont(StyleConstants.FONT_REGULAR);
        flightTable.setRowHeight(StyleConstants.SPACING_LG);
        flightTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        flightTable.getTableHeader().setFont(StyleConstants.FONT_REGULAR);
        flightTable.getTableHeader().setBackground(StyleConstants.PRIMARY_BLUE);
        flightTable.getTableHeader().setForeground(StyleConstants.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(flightTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD
        ));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadFlights() {
        try {
            List<Flight> flights = flightService.getAllFlights();
            tableModel.setRowCount(0);
            
            for (Flight flight : flights) {
                int available = flightService.getAvailableSeatsCount(flight.getFlightId());
                tableModel.addRow(new Object[]{
                    flight.getFlightId(),
                    flight.getFlightNumber(),
                    flight.getOrigin(),
                    flight.getDestination(),
                    flight.getDepartureTime().format(formatter),
                    flight.getArrivalTime().format(formatter),
                    flight.getTotalSeats(),
                    available,
                    flight.getStatus()
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load flights: " + ex.getMessage());
        }
    }

    private void showCreateFlightDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Create Flight", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(480, 560);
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
        
        JTextField flightNumberField = createTextField();
        JTextField originField = createTextField();
        JTextField destinationField = createTextField();
        JTextField departureField = createTextField();
        JTextField arrivalField = createTextField();
        JTextField seatsField = createTextField();
        
        addFormField(formPanel, "Flight Number:", flightNumberField);
        addFormField(formPanel, "Origin:", originField);
        addFormField(formPanel, "Destination:", destinationField);
        addFormField(formPanel, "Departure (yyyy-MM-dd HH:mm):", departureField);
        addFormField(formPanel, "Arrival (yyyy-MM-dd HH:mm):", arrivalField);
        addFormField(formPanel, "Total Seats:", seatsField);
        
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
                Flight flight = new Flight();
                flight.setFlightNumber(flightNumberField.getText().trim());
                flight.setOrigin(originField.getText().trim());
                flight.setDestination(destinationField.getText().trim());
                flight.setDepartureTime(LocalDateTime.parse(departureField.getText().trim(), formatter));
                flight.setArrivalTime(LocalDateTime.parse(arrivalField.getText().trim(), formatter));
                flight.setTotalSeats(Integer.parseInt(seatsField.getText().trim()));
                flight.setStatus(FlightStatus.SCHEDULED);
                
                if (flightService.createFlight(flight)) {
                    showSuccess("Flight created successfully");
                    loadFlights();
                    dialog.dispose();
                } else {
                    showError("Failed to create flight");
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

    private void showEditFlightDialog() {
        int selectedRow = flightTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a flight to edit");
            return;
        }
        
        int flightId = (int) tableModel.getValueAt(selectedRow, 0);
        
        try {
            Flight flight = flightService.getFlightById(flightId);
            if (flight == null) {
                showError("Flight not found");
                return;
            }
            
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Flight", true);
            dialog.setLayout(new BorderLayout());
            dialog.setSize(480, 560);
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
            
            JTextField flightNumberField = createTextField();
            flightNumberField.setText(flight.getFlightNumber());
            
            JTextField originField = createTextField();
            originField.setText(flight.getOrigin());
            
            JTextField destinationField = createTextField();
            destinationField.setText(flight.getDestination());
            
            JTextField departureField = createTextField();
            departureField.setText(flight.getDepartureTime().format(formatter));
            
            JTextField arrivalField = createTextField();
            arrivalField.setText(flight.getArrivalTime().format(formatter));
            
            JTextField seatsField = createTextField();
            seatsField.setText(String.valueOf(flight.getTotalSeats()));
            
            JComboBox<FlightStatus> statusCombo = new JComboBox<>(FlightStatus.values());
            statusCombo.setSelectedItem(flight.getStatus());
            statusCombo.setFont(StyleConstants.FONT_REGULAR);
            statusCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, StyleConstants.INPUT_HEIGHT));
            
            addFormField(formPanel, "Flight Number:", flightNumberField);
            addFormField(formPanel, "Origin:", originField);
            addFormField(formPanel, "Destination:", destinationField);
            addFormField(formPanel, "Departure (yyyy-MM-dd HH:mm):", departureField);
            addFormField(formPanel, "Arrival (yyyy-MM-dd HH:mm):", arrivalField);
            addFormField(formPanel, "Total Seats:", seatsField);
            addFormField(formPanel, "Status:", statusCombo);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(StyleConstants.WHITE);
            
            JButton saveButton = new JButton("Update");
            saveButton.setFont(StyleConstants.FONT_REGULAR);
            saveButton.setBackground(StyleConstants.SUCCESS_GREEN);
            saveButton.setForeground(StyleConstants.WHITE);
            saveButton.setPreferredSize(new Dimension(120, StyleConstants.BUTTON_HEIGHT));
            saveButton.setFocusPainted(false);
            saveButton.addActionListener(e -> {
                try {
                    flight.setFlightNumber(flightNumberField.getText().trim());
                    flight.setOrigin(originField.getText().trim());
                    flight.setDestination(destinationField.getText().trim());
                    flight.setDepartureTime(LocalDateTime.parse(departureField.getText().trim(), formatter));
                    flight.setArrivalTime(LocalDateTime.parse(arrivalField.getText().trim(), formatter));
                    flight.setTotalSeats(Integer.parseInt(seatsField.getText().trim()));
                    flight.setStatus((FlightStatus) statusCombo.getSelectedItem());
                    
                    if (flightService.updateFlight(flight)) {
                        showSuccess("Flight updated successfully");
                        loadFlights();
                        dialog.dispose();
                    } else {
                        showError("Failed to update flight");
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
            
        } catch (SQLException ex) {
            showError("Failed to load flight: " + ex.getMessage());
        }
    }

    private void cancelFlight() {
        int selectedRow = flightTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a flight to cancel");
            return;
        }
        
        int flightId = (int) tableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to cancel this flight?", 
            "Confirm Cancel", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (flightService.cancelFlight(flightId)) {
                    showSuccess("Flight cancelled successfully");
                    loadFlights();
                } else {
                    showError("Failed to cancel flight");
                }
            } catch (SQLException ex) {
                showError("Error: " + ex.getMessage());
            }
        }
    }

    private void deleteFlight() {
        int selectedRow = flightTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a flight to delete");
            return;
        }
        
        int flightId = (int) tableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this flight? This action cannot be undone.", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (flightService.deleteFlight(flightId)) {
                    showSuccess("Flight deleted successfully");
                    loadFlights();
                } else {
                    showError("Failed to delete flight");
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
}