package com.kiit.sclfms.ui;

import com.kiit.sclfms.store.DataStore;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private JTextField nameField, rollField, usernameField;
    private JPasswordField passwordField;

    public RegisterFrame() {
        setTitle("SCLFMS - Register");
        setSize(360, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JLabel title = new JLabel("Create a new account");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(title, gbc);
        gbc.gridwidth = 1;
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Full Name:"), gbc);
        nameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Roll No:"), gbc);
        rollField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(rollField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);
        row++;

        JButton registerBtn = new JButton("Register");
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(registerBtn, gbc);

        add(panel);

        registerBtn.addActionListener(e -> attemptRegister());
    }

    private void attemptRegister() {
        String name = nameField.getText().trim();
        String roll = rollField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || roll.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        boolean success = DataStore.getInstance().registerUser(name, roll, username, password);
        if (!success) {
            JOptionPane.showMessageDialog(this, "That username is already taken.",
                    "Registration Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.");
        dispose();
    }
}
