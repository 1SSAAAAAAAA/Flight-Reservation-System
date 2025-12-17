package com.airline.reservation.ui.admin;

import com.airline.reservation.model.User;
import com.airline.reservation.model.enums.UserRole;
import com.airline.reservation.service.UserService;
import com.airline.reservation.ui.components.StyleConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class UserManagementPanel extends JPanel {
    private final UserService userService;
    private JTable userTable;
    private DefaultTableModel tableModel;

    public UserManagementPanel() {
        this.userService = new UserService();
        
        setLayout(new BorderLayout());
        setBackground(StyleConstants.BACKGROUND_LIGHT_GRAY);
        
        initializeComponents();
        loadUsers();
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
        
        JButton createButton = new JButton("Create User");
        createButton.setFont(StyleConstants.FONT_REGULAR);
        createButton.setBackground(StyleConstants.PRIMARY_BLUE);
        createButton.setForeground(StyleConstants.WHITE);
        createButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        createButton.setFocusPainted(false);
        createButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createButton.addActionListener(e -> showCreateUserDialog());
        
        JButton editButton = new JButton("Edit User");
        editButton.setFont(StyleConstants.FONT_REGULAR);
        editButton.setBackground(StyleConstants.ACTION_ORANGE);
        editButton.setForeground(StyleConstants.WHITE);
        editButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        editButton.setFocusPainted(false);
        editButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editButton.addActionListener(e -> showEditUserDialog());
        
        JButton deleteButton = new JButton("Deactivate User");
        deleteButton.setFont(StyleConstants.FONT_REGULAR);
        deleteButton.setBackground(StyleConstants.ERROR_RED);
        deleteButton.setForeground(StyleConstants.WHITE);
        deleteButton.setPreferredSize(new Dimension(160, StyleConstants.BUTTON_HEIGHT));
        deleteButton.setFocusPainted(false);
        deleteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteButton.addActionListener(e -> deactivateUser());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, StyleConstants.SPACING_SM, 0));
        buttonPanel.setBackground(StyleConstants.WHITE);
        buttonPanel.add(createButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        
        topPanel.add(buttonPanel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Username", "Full Name", "Email", "Role", "Active"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        userTable = new JTable(tableModel);
        userTable.setFont(StyleConstants.FONT_REGULAR);
        userTable.setRowHeight(StyleConstants.SPACING_LG);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.getTableHeader().setFont(StyleConstants.FONT_REGULAR);
        userTable.getTableHeader().setBackground(StyleConstants.PRIMARY_BLUE);
        userTable.getTableHeader().setForeground(StyleConstants.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD,
            StyleConstants.SPACING_MD
        ));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadUsers() {
        try {
            List<User> users = userService.getAllUsers();
            tableModel.setRowCount(0);
            
            for (User user : users) {
                tableModel.addRow(new Object[]{
                    user.getUserId(),
                    user.getUsername(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole(),
                    user.isActive() ? "Yes" : "No"
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load users: " + ex.getMessage());
        }
    }

    private void showCreateUserDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Create User", true);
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
        
        JTextField usernameField = createTextField();
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(StyleConstants.FONT_REGULAR);
        passwordField.setPreferredSize(new Dimension(0, StyleConstants.INPUT_HEIGHT));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, StyleConstants.INPUT_HEIGHT));
        
        JTextField fullNameField = createTextField();
        JTextField emailField = createTextField();
        
        JComboBox<UserRole> roleCombo = new JComboBox<>(UserRole.values());
        roleCombo.setFont(StyleConstants.FONT_REGULAR);
        roleCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, StyleConstants.INPUT_HEIGHT));
        
        JCheckBox activeCheckbox = new JCheckBox("Active");
        activeCheckbox.setFont(StyleConstants.FONT_REGULAR);
        activeCheckbox.setSelected(true);
        activeCheckbox.setBackground(StyleConstants.WHITE);
        activeCheckbox.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        addFormField(formPanel, "Username:", usernameField);
        addFormField(formPanel, "Password:", passwordField);
        addFormField(formPanel, "Full Name:", fullNameField);
        addFormField(formPanel, "Email:", emailField);
        addFormField(formPanel, "Role:", roleCombo);
        formPanel.add(activeCheckbox);
        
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
                User user = new User();
                user.setUsername(usernameField.getText().trim());
                user.setPassword(new String(passwordField.getPassword()));
                user.setFullName(fullNameField.getText().trim());
                user.setEmail(emailField.getText().trim());
                user.setRole((UserRole) roleCombo.getSelectedItem());
                user.setActive(activeCheckbox.isSelected());
                
                if (userService.createUser(user)) {
                    showSuccess("User created successfully");
                    loadUsers();
                    dialog.dispose();
                } else {
                    showError("Failed to create user");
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

    private void showEditUserDialog() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a user to edit");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                showError("User not found");
                return;
            }
            
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit User", true);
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
            
            JTextField usernameField = createTextField();
            usernameField.setText(user.getUsername());
            
            JPasswordField passwordField = new JPasswordField();
            passwordField.setFont(StyleConstants.FONT_REGULAR);
            passwordField.setPreferredSize(new Dimension(0, StyleConstants.INPUT_HEIGHT));
            passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, StyleConstants.INPUT_HEIGHT));
            passwordField.setText(user.getPassword());
            
            JTextField fullNameField = createTextField();
            fullNameField.setText(user.getFullName());
            
            JTextField emailField = createTextField();
            emailField.setText(user.getEmail());
            
            JComboBox<UserRole> roleCombo = new JComboBox<>(UserRole.values());
            roleCombo.setFont(StyleConstants.FONT_REGULAR);
            roleCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, StyleConstants.INPUT_HEIGHT));
            roleCombo.setSelectedItem(user.getRole());
            
            JCheckBox activeCheckbox = new JCheckBox("Active");
            activeCheckbox.setFont(StyleConstants.FONT_REGULAR);
            activeCheckbox.setSelected(user.isActive());
            activeCheckbox.setBackground(StyleConstants.WHITE);
            activeCheckbox.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            addFormField(formPanel, "Username:", usernameField);
            addFormField(formPanel, "Password:", passwordField);
            addFormField(formPanel, "Full Name:", fullNameField);
            addFormField(formPanel, "Email:", emailField);
            addFormField(formPanel, "Role:", roleCombo);
            formPanel.add(activeCheckbox);
            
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
                    user.setUsername(usernameField.getText().trim());
                    user.setPassword(new String(passwordField.getPassword()));
                    user.setFullName(fullNameField.getText().trim());
                    user.setEmail(emailField.getText().trim());
                    user.setRole((UserRole) roleCombo.getSelectedItem());
                    user.setActive(activeCheckbox.isSelected());
                    
                    if (userService.updateUser(user)) {
                        showSuccess("User updated successfully");
                        loadUsers();
                        dialog.dispose();
                    } else {
                        showError("Failed to update user");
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
            showError("Failed to load user: " + ex.getMessage());
        }
    }

    private void deactivateUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a user to deactivate");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to deactivate this user?", 
            "Confirm Deactivate", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (userService.deleteUser(userId)) {
                    showSuccess("User deactivated successfully");
                    loadUsers();
                } else {
                    showError("Failed to deactivate user");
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