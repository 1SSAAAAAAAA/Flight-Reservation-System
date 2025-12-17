package com.airline.reservation.ui.admin;

import com.airline.reservation.model.Flight;
import com.airline.reservation.model.Passenger;
import com.airline.reservation.service.FlightService;
import com.airline.reservation.service.PassengerService;
import com.airline.reservation.ui.components.StyleConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PassengerListPanel extends JPanel {
    private final PassengerService passengerService;
    private final FlightService flightService;
    private JTable passengerTable;
    private DefaultTableModel tableModel;
    private JComboBox<FlightItem> flightCombo;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public PassengerListPanel() {
        this.passengerService = new PassengerService();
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
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, StyleConstants.SPACING_SM, 0));
        filterPanel.setBackground(StyleConstants.WHITE);
        
        JLabel flightLabel = new JLabel("Select Flight:");
        flightLabel.setFont(StyleConstants.FONT_REGULAR);
        flightLabel.setForeground(StyleConstants.TEXT_DARK_GRAY);
        filterPanel.add(flightLabel);
        
        flightCombo = new JComboBox<>();
        flightCombo.setFont(StyleConstants.FONT_REGULAR);
        flightCombo.setPreferredSize(new Dimension(320, StyleConstants.INPUT_HEIGHT));
        flightCombo.addActionListener(e -> loadPassengers());
        filterPanel.add(flightCombo);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(StyleConstants.FONT_REGULAR);
        refreshButton.setBackground(StyleConstants.PRIMARY_BLUE);
        refreshButton.setForeground(StyleConstants.WHITE);
        refreshButton.setPreferredSize(new Dimension(120, StyleConstants.BUTTON_HEIGHT));
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> {
            loadFlights();
            loadPassengers();
        });
        filterPanel.add(refreshButton);
        
        topPanel.add(filterPanel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Full Name", "Date of Birth", "Email", "Phone"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        passengerTable = new JTable(tableModel);
        passengerTable.setFont(StyleConstants.FONT_REGULAR);
        passengerTable.setRowHeight(StyleConstants.SPACING_LG);
        passengerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        passengerTable.getTableHeader().setFont(StyleConstants.FONT_REGULAR);
        passengerTable.getTableHeader().setBackground(StyleConstants.PRIMARY_BLUE);
        passengerTable.getTableHeader().setForeground(StyleConstants.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(passengerTable);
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
            flightCombo.removeAllItems();
            
            for (Flight flight : flights) {
                flightCombo.addItem(new FlightItem(flight));
            }
        } catch (SQLException ex) {
            showError("Failed to load flights: " + ex.getMessage());
        }
    }

    private void loadPassengers() {
        FlightItem selectedItem = (FlightItem) flightCombo.getSelectedItem();
        if (selectedItem == null) {
            tableModel.setRowCount(0);
            return;
        }
        
        try {
            List<Passenger> passengers = passengerService.getPassengersByFlightId(selectedItem.getFlight().getFlightId());
            tableModel.setRowCount(0);
            
            for (Passenger passenger : passengers) {
                tableModel.addRow(new Object[]{
                    passenger.getPassengerId(),
                    passenger.getFullName(),
                    passenger.getDateOfBirth().format(formatter),
                    passenger.getEmail(),
                    passenger.getPhone()
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load passengers: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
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
}