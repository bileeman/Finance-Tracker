package com.finance;

import javax.swing.*;
import java.awt.*;
import com.finance.service.UserService;

public class RegisterFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField emailField;
    private JButton registerButton;

    public RegisterFrame() {

        setTitle("Register");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        // Username
        panel.add(new JLabel("Username"));
        usernameField = new JTextField();
        panel.add(usernameField);

        // Email
        panel.add(new JLabel("Email"));
        emailField = new JTextField();
        panel.add(emailField);

        // Password
        panel.add(new JLabel("Password"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        // Register Button
        registerButton = new JButton("Create Account");
        panel.add(new JLabel(""));
        panel.add(registerButton);

        add(panel);

        registerButton.addActionListener(e -> register());

        setVisible(true);
    }

    private void register() {

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isBlank() || email.isBlank() || password.isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill all fields."
            );
            return;
        }

        UserService service = new UserService();

        if (service.register(username, email, password)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Account Created Successfully"
            );

            dispose();

            // Return to login screen
            new LoginFrame();
            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Username already exists."
            );
        }
    }
}