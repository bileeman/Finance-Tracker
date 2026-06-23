package com.finance;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import com.finance.service.UserService;

public class RegisterFrame extends JFrame {

    private static final Color BG_DARK = new Color(0x0F, 0x12, 0x1A);
    private static final Color ACCENT = new Color(0x4A, 0xDE, 0xA8);
    private static final Color INPUT_BG = new Color(0x1E, 0x25, 0x35);
    private static final Color INPUT_BORDER = new Color(0x2D, 0x37, 0x4E);
    private static final Color TEXT_PRIMARY = new Color(0xF0, 0xF4, 0xFF);
    private static final Color TEXT_MUTED = new Color(0x88, 0x92, 0xA4);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField emailField;
    private JButton registerButton;

    public RegisterFrame() {

        setTitle("Finance — Register");
        setSize(450, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BG_DARK);

        JPanel panel = new JPanel(new GridLayout(6, 2, 12, 14));
        panel.setBackground(BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel header = new JLabel("◈  Create account");
        header.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.setForeground(ACCENT);
        panel.add(header);
        panel.add(new JLabel(""));

        usernameField = styled(new JTextField());
        emailField = styled(new JTextField());
        passwordField = styled(new JPasswordField());

        panel.add(lbl("Username")); panel.add(usernameField);
        panel.add(lbl("Email")); panel.add(emailField);
        panel.add(lbl("Password")); panel.add(passwordField);

        registerButton = new JButton("Create Account");
        registerButton.setBackground(ACCENT);
        registerButton.setForeground(BG_DARK);
        registerButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        registerButton.setFocusPainted(false);
        registerButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(new JLabel(""));
        panel.add(registerButton);

        JLabel footer = new JLabel("Already have an account?  Sign in →");
        footer.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footer.setForeground(TEXT_MUTED);
        footer.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        footer.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { dispose(); new LoginFrame(); }
        });
        panel.add(footer);
        panel.add(new JLabel(""));

        add(panel);
        registerButton.addActionListener(e -> register());
        getRootPane().setDefaultButton(registerButton);
        SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
        setVisible(true);
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private <T extends JTextField> T styled(T field) {
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return field;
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
