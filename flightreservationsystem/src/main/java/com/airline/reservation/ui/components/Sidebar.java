package com.airline.reservation.ui.components;

import com.airline.reservation.model.enums.UserRole;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class Sidebar extends JPanel {
    private final List<SidebarItem> items;
    private SidebarItem selectedItem;
    private UserRole userRole;

    public Sidebar(UserRole userRole) {
        this.userRole = userRole;
        this.items = new ArrayList<>();
        
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(StyleConstants.PRIMARY_BLUE);
        setPreferredSize(new Dimension(StyleConstants.SIDEBAR_WIDTH, 0));
        
        initializeSidebar();
    }

    private void initializeSidebar() {
        add(Box.createVerticalStrut(StyleConstants.SPACING_LG));
        
        JLabel titleLabel = new JLabel("Flight System");
        titleLabel.setFont(StyleConstants.FONT_TITLE);
        titleLabel.setForeground(StyleConstants.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);
        
        add(Box.createVerticalStrut(StyleConstants.SPACING_XL));
        
        if (userRole == UserRole.ADMINISTRATOR) {
            addMenuItem("Flight Management", "flights");
            addMenuItem("User Management", "users");
            addMenuItem("All Bookings", "bookings");
            addMenuItem("Passenger List", "passengers");
        } else if (userRole == UserRole.STAFF) {
            addMenuItem("View Flights", "flights");
            addMenuItem("Create Booking", "booking");
            addMenuItem("Manage Passengers", "passengers");
        } else if (userRole == UserRole.PASSENGER) {
            addMenuItem("Search Flights", "search");
            addMenuItem("My Bookings", "mybookings");
            addMenuItem("Book Flight", "book");
        }
        
        add(Box.createVerticalGlue());
        
        addMenuItem("Logout", "logout");
        add(Box.createVerticalStrut(StyleConstants.SPACING_LG));
    }

    private void addMenuItem(String text, String actionCommand) {
        SidebarItem item = new SidebarItem(text, actionCommand);
        items.add(item);
        add(item);
    }

    public void addMenuItemListener(String actionCommand, Runnable action) {
        for (SidebarItem item : items) {
            if (item.getActionCommand().equals(actionCommand)) {
                item.addActionListener(e -> {
                    setSelectedItem(item);
                    action.run();
                });
            }
        }
    }

    private void setSelectedItem(SidebarItem item) {
        if (selectedItem != null) {
            selectedItem.setSelected(false);
        }
        selectedItem = item;
        selectedItem.setSelected(true);
    }

    private class SidebarItem extends JPanel {
        private final String text;
        private final String actionCommand;
        private boolean isSelected;
        private final List<java.awt.event.ActionListener> listeners;

        public SidebarItem(String text, String actionCommand) {
            this.text = text;
            this.actionCommand = actionCommand;
            this.listeners = new ArrayList<>();
            
            setLayout(new BorderLayout());
            setMaximumSize(new Dimension(StyleConstants.SIDEBAR_WIDTH, StyleConstants.BUTTON_HEIGHT));
            setBackground(StyleConstants.PRIMARY_BLUE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            
            JLabel label = new JLabel("  " + text);
            label.setFont(StyleConstants.FONT_REGULAR);
            label.setForeground(StyleConstants.WHITE);
            add(label, BorderLayout.CENTER);
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    notifyListeners();
                }
                
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!isSelected) {
                        setBackground(StyleConstants.SECONDARY_TEAL);
                    }
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    if (!isSelected) {
                        setBackground(StyleConstants.PRIMARY_BLUE);
                    }
                }
            });
        }

        public void addActionListener(java.awt.event.ActionListener listener) {
            listeners.add(listener);
        }

        private void notifyListeners() {
            java.awt.event.ActionEvent event = new java.awt.event.ActionEvent(this, 
                java.awt.event.ActionEvent.ACTION_PERFORMED, actionCommand);
            for (java.awt.event.ActionListener listener : listeners) {
                listener.actionPerformed(event);
            }
        }

        public void setSelected(boolean selected) {
            this.isSelected = selected;
            setBackground(selected ? StyleConstants.SECONDARY_TEAL : StyleConstants.PRIMARY_BLUE);
        }

        public String getActionCommand() {
            return actionCommand;
        }
    }
}