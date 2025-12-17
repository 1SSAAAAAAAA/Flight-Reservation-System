package com.airline.reservation.ui.passenger;

import com.airline.reservation.model.Flight;
import com.airline.reservation.service.FlightService;
import com.airline.reservation.ui.components.StyleConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FlightSearchPanel extends JPanel {
    private final FlightService flightService;
    private JTable flightTable;
    private DefaultTableModel tableModel;
    private JTextField originField;
    private JTextField destinationField;
    private JTextField dateField;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public FlightSearchPanel() {
        this.flightService = new FlightService();
        
        setLayout(new BorderLayout());
        setBackground(StyleConstants.BACKGROUND_LIGHT_GRAY);
        
        initializeComponents();
        loadAllFlights();
    }

    private void initializeComponents() {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(StyleConstants.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD
        ));
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, StyleConstants.SPACING_SM, 0));
        searchPanel.setBackground(StyleConstants.WHITE);
        
        JLabel originLabel = new JLabel("Origin:");
        originLabel.setFont(StyleConstants.FONT_REGULAR);
        originLabel.setForeground(StyleConstants.TEXT_DARK_GRAY);
        searchPanel.add(originLabel);
        
        originField = new JTextField();
        originField.setFont(StyleConstants.FONT_REGULAR);
        originField.setPreferredSize(new Dimension(160, StyleConstants.INPUT_HEIGHT));
        searchPanel.add(originField);
        
        JLabel destinationLabel = new JLabel("Destination:");
        destinationLabel.setFont(StyleConstants.FONT_REGULAR);
        destinationLabel.setForeground(StyleConstants.TEXT_DARK_GRAY);
        searchPanel.add(destinationLabel);
        
        destinationField = new JTextField();
        destinationField.setFont(StyleConstants.FONT_REGULAR);
        destinationField.setPreferredSize(new Dimension(160, StyleConstants.INPUT_HEIGHT));
        searchPanel.add(destinationField);
        
        JLabel dateLabel = new JLabel("Date (yyyy-MM-dd):");
        dateLabel.setFont(StyleConstants.FONT_REGULAR);
        dateLabel.setForeground(StyleConstants.TEXT_DARK_GRAY);
        searchPanel.add(dateLabel);
        
        dateField = new JTextField();
        dateField.setFont(StyleConstants.FONT_REGULAR);
        dateField.setPreferredSize(new Dimension(160, StyleConstants.INPUT_HEIGHT));
        searchPanel.add(dateField);
        
        JButton searchButton = new JButton("Search");
        searchButton.setFont(StyleConstants.FONT_REGULAR);
        searchButton.setBackground(StyleConstants.PRIMARY_BLUE);
        searchButton.setForeground(StyleConstants.WHITE);
        searchButton.setPreferredSize(new Dimension(120, StyleConstants.BUTTON_HEIGHT));
        searchButton.setFocusPainted(false);
        searchButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchButton.addActionListener(e -> searchFlights());
        searchPanel.add(searchButton);
        
        JButton clearButton = new JButton("Clear");
        clearButton.setFont(StyleConstants.FONT_REGULAR);
        clearButton.setBackground(StyleConstants.BORDER_GRAY);
        clearButton.setForeground(StyleConstants.TEXT_DARK_GRAY);
        clearButton.setPreferredSize(new Dimension(120, StyleConstants.BUTTON_HEIGHT));
        clearButton.setFocusPainted(false);
        clearButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearButton.addActionListener(e -> {
            originField.setText("");
            destinationField.setText("");
            dateField.setText("");
            loadAllFlights();
        });
        searchPanel.add(clearButton);
        
        topPanel.add(searchPanel);
        add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"Flight Number", "Origin", "Destination", "Departure", "Arrival", "Available Seats", "Status"};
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

    private void loadAllFlights() {
        try {
            List<Flight> flights = flightService.getAllFlights();
            displayFlights(flights);
        } catch (SQLException ex) {
            showError("Failed to load flights: " + ex.getMessage());
        }
    }

    private void searchFlights() {
        try {
            String origin = originField.getText().trim();
            String destination = destinationField.getText().trim();
            String dateStr = dateField.getText().trim();
            
            LocalDateTime departureDate = null;
            if (!dateStr.isEmpty()) {
                departureDate = LocalDateTime.parse(dateStr + " 00:00", formatter);
            }
            
            List<Flight> flights = flightService.searchFlights(
                origin.isEmpty() ? null : origin,
                destination.isEmpty() ? null : destination,
                departureDate
            );
            
            displayFlights(flights);
            
        } catch (Exception ex) {
            showError("Search error: " + ex.getMessage());
        }
    }

    private void displayFlights(List<Flight> flights) {
        tableModel.setRowCount(0);
        
        for (Flight flight : flights) {
            try {
                int available = flightService.getAvailableSeatsCount(flight.getFlightId());
                tableModel.addRow(new Object[]{
                    flight.getFlightNumber(),
                    flight.getOrigin(),
                    flight.getDestination(),
                    flight.getDepartureTime().format(formatter),
                    flight.getArrivalTime().format(formatter),
                    available,
                    flight.getStatus()
                });
            } catch (SQLException ex) {
                showError("Error loading flight details: " + ex.getMessage());
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}