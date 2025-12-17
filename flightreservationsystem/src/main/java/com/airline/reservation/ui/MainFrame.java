package com.airline.reservation.ui;

import com.airline.reservation.service.AuthenticationService;
import com.airline.reservation.ui.admin.FlightManagementPanel;
import com.airline.reservation.ui.admin.PassengerListPanel;
import com.airline.reservation.ui.admin.UserManagementPanel;
import com.airline.reservation.ui.components.Sidebar;
import com.airline.reservation.ui.components.StyleConstants;
import com.airline.reservation.ui.passenger.BookingCreationPanel;
import com.airline.reservation.ui.passenger.FlightSearchPanel;
import com.airline.reservation.ui.passenger.MyBookingsPanel;
import com.airline.reservation.ui.staff.BookingPanel;
import com.airline.reservation.ui.staff.FlightViewPanel;
import com.airline.reservation.ui.staff.PassengerManagementPanel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final AuthenticationService authService;
    private JPanel contentPanel;
    private Sidebar sidebar;

    public MainFrame(AuthenticationService authService) {
        this.authService = authService;
        
        setTitle("Flight Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        sidebar = new Sidebar(authService.getCurrentUser().getRole());
        add(sidebar, BorderLayout.WEST);
        
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(StyleConstants.BACKGROUND_LIGHT_GRAY);
        add(contentPanel, BorderLayout.CENTER);
        
        setupMenuListeners();
        
        showDefaultPanel();
    }

    private void setupMenuListeners() {
        switch (authService.getCurrentUser().getRole()) {
            case ADMINISTRATOR:
                sidebar.addMenuItemListener("flights", this::showFlightManagement);
                sidebar.addMenuItemListener("users", this::showUserManagement);
                sidebar.addMenuItemListener("bookings", this::showAllBookings);
                sidebar.addMenuItemListener("passengers", this::showPassengerList);
                break;
                
            case STAFF:
                sidebar.addMenuItemListener("flights", this::showFlightView);
                sidebar.addMenuItemListener("booking", this::showBookingPanel);
                sidebar.addMenuItemListener("passengers", this::showPassengerManagement);
                break;
                
            case PASSENGER:
                sidebar.addMenuItemListener("search", this::showFlightSearch);
                sidebar.addMenuItemListener("mybookings", this::showMyBookings);
                sidebar.addMenuItemListener("book", this::showBookingCreation);
                break;
        }
        
        sidebar.addMenuItemListener("logout", this::performLogout);
    }

    private void showDefaultPanel() {
        switch (authService.getCurrentUser().getRole()) {
            case ADMINISTRATOR:
                showFlightManagement();
                break;
            case STAFF:
                showFlightView();
                break;
            case PASSENGER:
                showFlightSearch();
                break;
        }
    }

    private void showFlightManagement() {
        switchPanel(new FlightManagementPanel());
    }

    private void showUserManagement() {
        switchPanel(new UserManagementPanel());
    }

    private void showAllBookings() {
        switchPanel(new BookingPanel(authService));
    }

    private void showPassengerList() {
        switchPanel(new PassengerListPanel());
    }

    private void showFlightView() {
        switchPanel(new FlightViewPanel());
    }

    private void showBookingPanel() {
        switchPanel(new BookingPanel(authService));
    }

    private void showPassengerManagement() {
        switchPanel(new PassengerManagementPanel());
    }

    private void showFlightSearch() {
        switchPanel(new FlightSearchPanel());
    }

    private void showMyBookings() {
        switchPanel(new MyBookingsPanel(authService));
    }

    private void showBookingCreation() {
        switchPanel(new BookingCreationPanel(authService));
    }

    private void switchPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }
}